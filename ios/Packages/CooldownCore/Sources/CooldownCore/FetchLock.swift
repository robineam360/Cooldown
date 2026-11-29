import Foundation

/// CCBG-109 (Widget Refresh Stall): the "one fetch at a time" rule (API-CONTRACT §6) across processes. The iOS app and
/// its widget extension both fetch, and a token renewal rotates the refresh token, so two processes renewing one
/// family at once could break it. `SerialGate` serialises inside one process; this `flock` on a file in the App Group
/// serialises between them. The kernel drops the lock when its holder dies, so a killed extension never wedges it.
///
/// `flock` locks belong to an open file description, so two `withLock` calls in one process exclude each other too.
public struct FetchLock: Sendable {
    public let url: URL

    public init(url: URL) { self.url = url }

    /// The lock file in a storage folder (the App Group on iOS).
    public init(storage: Storage) { self.init(url: storage.file("fetch.lock")) }

    /// Runs `body` holding the lock, waiting up to `timeoutMs` for it without blocking a thread (it polls); nil when
    /// the wait ran out or the file could not be opened, and `body` did not run.
    public func withLock<T: Sendable>(timeoutMs: Int64, _ body: @Sendable () async -> T) async -> T? {
        let fd = open(url.path, O_CREAT | O_RDWR | O_CLOEXEC, 0o644)
        guard fd >= 0 else { return nil }
        defer { close(fd) }
        let deadline = Date().addingTimeInterval(Double(timeoutMs) / 1000)
        while flock(fd, LOCK_EX | LOCK_NB) != 0 {
            guard Date() < deadline, !Task.isCancelled else { return nil }
            try? await Task.sleep(nanoseconds: 50_000_000)
        }
        defer { flock(fd, LOCK_UN) }
        return await body()
    }
}

/// CCBG-109 (Widget Refresh Stall): which accounts a widget timeline may fetch. The widget never fetches more often
/// than the app may (spec mobile §1: 180 s since the last attempt, so a failing account is not retried on every
/// timeline either), never inside a 429 backoff, and never for an account that needs signing in again (only the app
/// can fix that). The repository's own gates still apply after this.
public enum WidgetRefresh {
    /// How long a widget waits for the app's (or another widget's) fetch to finish before giving up.
    public static let lockWaitMs: Int64 = 20_000

    public static func isDue(_ state: AccountState, nowMs: Int64) -> Bool {
        if state.reauthNeeded || state.lastKind == "authNeeded" || state.lastKind == "noCredentials" { return false }
        if nowMs < state.backoffUntilMs { return false }
        let last = max(state.lastAttemptAtMs, state.lastSuccessAtMs)
        return last == 0 || nowMs - last >= UsageRepository.minIntervalMs
    }

    public static func dueKeys(_ keys: [String], states: AccountStateStore, nowMs: Int64) -> [String] {
        keys.filter { isDue(states.load($0), nowMs: nowMs) }
    }
}
