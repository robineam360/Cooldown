import Foundation
import Security
import Testing

@testable import CooldownCore

/// CCBG-109 (Widget Refresh Stall): the widget extension fetches too, so the app and the widget share one
/// cross-process lock, and a widget timeline fetches only the accounts that are due.
@Suite("Widget refresh and the cross-process fetch lock")
struct WidgetRefreshTests {

    func tempLock() -> FetchLock {
        let dir = FileManager.default.temporaryDirectory.appending(path: "cooldown-lock-\(UUID().uuidString)")
        return FetchLock(storage: Storage(directory: dir))
    }

    @Test("a second holder waits out its timeout while the first holds the lock, then gets it")
    func exclusive() async throws {
        let lock = tempLock()
        let ran = await lock.withLock(timeoutMs: 1_000) { () -> Bool? in
            // A second open of the same file in the same process conflicts (flock is per open file description).
            await lock.withLock(timeoutMs: 150) { true }
        }
        #expect(ran == .some(nil))
        let after = await lock.withLock(timeoutMs: 150) { true }
        #expect(after == true)
    }

    @Test("a waiter gets the lock once the holder lets go")
    func waits() async throws {
        let lock = tempLock()
        async let first: Bool? = lock.withLock(timeoutMs: 1_000) {
            try? await Task.sleep(nanoseconds: 200_000_000)
            return true
        }
        try await Task.sleep(nanoseconds: 50_000_000)
        let second = await lock.withLock(timeoutMs: 2_000) { true }
        #expect(await first == true)
        #expect(second == true)
    }

    @Test("two repositories sharing the App Group and the lock fetch once: the waiter sees the success")
    func twoProcesses() async throws {
        let h = Harness()
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let app = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, now: { clock.now })
        let widget = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, now: { clock.now })
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)),
                         HTTPResult(code: 200, body: claudeBody(session: 43, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        async let a = app.refresh("teams", manual: false)
        async let w = widget.refresh("teams", manual: false)
        let outcomes = [await a.outcome, await w.outcome]
        #expect(outcomes.filter { $0 == .success }.count == 1)
        #expect(outcomes.contains { if case .tooSoon = $0 { true } else { false } })
        #expect(h.api.usageTokens.count == 1)
        #expect(h.api.maxInFlight == 1)
    }

    @Test("only one process renews: the waiter uses the rotated token, never the spent refresh token")
    func oneRenewal() async throws {
        // The token expires inside the 5-minute margin, so the first fetch renews.
        let h = Harness(expiresAtMs: t0 + 60_000)
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let app = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, now: { clock.now })
        let widget = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, now: { clock.now })
        h.api.queueRenewal(HTTPResult(code: 200, body: tokenBody(access: "a1", refresh: "r1")))
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        async let a = app.refresh("teams", manual: false)
        async let w = widget.refresh("teams", manual: false)
        _ = await (a, w)
        #expect(h.api.renewCount == 1)
        #expect(h.creds.load(profileKey: "teams")?.refreshToken == "r1")
    }

    @Test("a fetch that cannot get the lock in time writes nothing and says in flight")
    func lockTimeout() async throws {
        let h = Harness()
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let widget = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, lockWaitMs: 100,
                                     now: { clock.now })
        let r = await lock.withLock(timeoutMs: 1_000) { await widget.refresh("teams", manual: false) }
        #expect(r?.outcome == .inFlight)
        #expect(h.api.usageTokens.isEmpty)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
    }

    @Test("due: never fetched, or the last attempt is at least the app's 180 s floor ago")
    func due() {
        var s = AccountState()
        #expect(WidgetRefresh.isDue(s, nowMs: t0))
        s.lastAttemptAtMs = t0 - 179_000
        s.lastSuccessAtMs = t0 - 179_000
        #expect(!WidgetRefresh.isDue(s, nowMs: t0))
        #expect(WidgetRefresh.isDue(s, nowMs: t0 + 1_000))
        // A failing account is not retried on every timeline either: the attempt counts, not only the success.
        var failing = AccountState()
        failing.lastSuccessAtMs = t0 - 3_600_000
        failing.lastAttemptAtMs = t0 - 60_000
        failing.lastKind = "network"
        #expect(!WidgetRefresh.isDue(failing, nowMs: t0))
    }

    @Test("not due: inside a 429 backoff, or waiting for a sign-in only the app can do")
    func notDue() {
        var backoff = AccountState()
        backoff.backoffUntilMs = t0 + 60_000
        #expect(!WidgetRefresh.isDue(backoff, nowMs: t0))
        var reauth = AccountState()
        reauth.reauthNeeded = true
        #expect(!WidgetRefresh.isDue(reauth, nowMs: t0))
        var noCreds = AccountState()
        noCreds.lastKind = "noCredentials"
        #expect(!WidgetRefresh.isDue(noCreds, nowMs: t0))
        var parked = AccountState()
        parked.lastKind = "plan"
        parked.lastAttemptAtMs = t0 - 3_600_000
        #expect(WidgetRefresh.isDue(parked, nowMs: t0))
    }

    @Test("dueKeys reads each account's stored state")
    func dueKeys() {
        let dir = FileManager.default.temporaryDirectory.appending(path: "cooldown-due-\(UUID().uuidString)")
        let states = AccountStateStore(storage: Storage(directory: dir))
        var fresh = AccountState()
        fresh.lastAttemptAtMs = t0 - 10_000
        states.save(fresh, "fresh")
        var old = AccountState()
        old.lastAttemptAtMs = t0 - 1_800_000
        states.save(old, "old")
        #expect(WidgetRefresh.dueKeys(["fresh", "old", "new"], states: states, nowMs: t0) == ["old", "new"])
    }

    // MARK: - Review findings on bb6cc4b: deadline, cancellation, a locked Keychain

    @Test("the whole widget run has one deadline: a hung request is cut off, no account starts after it, nothing written")
    func deadline() async throws {
        let h = Harness()
        try h.creds.save(Credentials(accessToken: "b0", refreshToken: "s0", expiresAtMs: t0 + 8 * 3_600_000), profileKey: "other")
        let api = ScriptedAPI(usageHangs: true)
        let clock = h.clock
        let repo = UsageRepository(api: api, credentials: h.creds, storage: h.storage, lock: FetchLock(storage: h.storage),
                                   now: { clock.now })
        let started = Date()
        let results = await WidgetRefresh.run(repo, keys: ["teams", "other"], budgetMs: 200, graceMs: 1_000)
        let took = Date().timeIntervalSince(started)
        #expect(took < 1.0)
        #expect(api.usageCalls == 1)                       // "other" never started
        #expect(results["teams"]?.outcome == .superseded)
        #expect(results["other"] == nil)
        let states = AccountStateStore(storage: h.storage)
        #expect(states.load("teams").lastAttemptAtMs == 0)  // still due for the next timeline
        #expect(WidgetRefresh.isDue(states.load("teams"), nowMs: t0))
        #expect(await FetchLock(storage: h.storage).withLock(timeoutMs: 50) { true } == true)
    }

    @Test("past the deadline nothing starts; a renewal does not start inside the reserve before it")
    func noLateStart() async throws {
        let h = Harness(expiresAtMs: t0 + 60_000)
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let repo = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, now: { clock.now })
        #expect(await repo.refresh("teams", manual: false, deadlineMs: t0).outcome == .superseded)
        #expect(await repo.refresh("teams", manual: false, deadlineMs: t0 + UsageRepository.renewalReserveMs - 1).outcome
                == .superseded)
        #expect(h.api.renewCount == 0)
        #expect(h.api.usageTokens.isEmpty)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
    }

    @Test("a holder cancelled mid-renewal still saves the rotated token, writes no state and lets go of the lock")
    func cancelledMidRenewal() async throws {
        let h = Harness(expiresAtMs: t0 + 60_000)
        let api = ScriptedAPI(usageHangs: false, renewGated: true)
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let repo = UsageRepository(api: api, credentials: h.creds, storage: h.storage, lock: lock, now: { clock.now })
        let holder = Task { await repo.refresh("teams", manual: false) }
        try await api.waitForRenewal()
        holder.cancel()                                     // the app's background time ran out, or the widget's deadline
        try await Task.sleep(nanoseconds: 50_000_000)
        #expect(h.creds.load(profileKey: "teams")?.refreshToken == "r0")  // nothing half-done while the reply is out
        api.releaseRenewal(HTTPResult(code: 200, body: tokenBody(access: "a1", refresh: "r1")))
        let result = await holder.value
        #expect(result.outcome == .superseded)
        #expect(h.creds.load(profileKey: "teams")?.refreshToken == "r1")  // the rotated token is saved, not dropped
        #expect(api.usageCalls == 0)                        // nothing new started after the cancellation
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
        // The next refresh recovers: the lock is free and it fetches with the rotated token.
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        let next = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, lockWaitMs: 100,
                                   now: { clock.now })
        #expect(await next.refresh("teams", manual: false).outcome == .success)
        #expect(h.api.usageTokens == ["a1"])
        #expect(h.api.renewCount == 0)
    }

    @Test("a cancelled caller never starts a renewal")
    func cancelledBeforeRenewal() async throws {
        let h = Harness(expiresAtMs: t0 + 60_000)
        let clock = h.clock
        let repo = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: FetchLock(storage: h.storage),
                                   now: { clock.now })
        let task = Task {
            withUnsafeCurrentTask { $0?.cancel() }
            return await repo.refresh("teams", manual: false)
        }
        #expect(await task.value.outcome == .superseded)
        #expect(h.api.renewCount == 0)
        #expect(h.creds.load(profileKey: "teams")?.refreshToken == "r0")
    }

    @Test("a Keychain locked before first unlock maps to denied, not absent")
    func keychainStatusMapping() {
        #expect(CredentialStore.loadResult(status: errSecInteractionNotAllowed, data: nil) == .denied(errSecInteractionNotAllowed))
        #expect(CredentialStore.loadResult(status: errSecItemNotFound, data: nil) == .absent)
        #expect(CredentialStore.loadResult(status: -25_300 - 1, data: nil) == .failed(-25_301))
    }

    @Test("a transient Keychain read is not 'signed out': nothing written, the account stays due")
    func transientKeychain() async throws {
        for transient in [CredentialLoadResult.denied(errSecInteractionNotAllowed), .failed(-25_301)] {
            let h = Harness()
            let store = FlakyCredentials(h.creds, transient: transient)
            let clock = h.clock
            let repo = UsageRepository(api: h.api, credentials: store, storage: h.storage, lock: FetchLock(storage: h.storage),
                                       now: { clock.now })
            let r = await repo.refresh("teams", manual: false)
            #expect(r.outcome != .noCredentials)
            #expect(UsageRepository.kind(r.outcome) != "noCredentials")
            let state = AccountStateStore(storage: h.storage).load("teams")
            #expect(state.lastKind != "noCredentials")
            #expect(state.lastAttemptAtMs == 0)
            #expect(WidgetRefresh.isDue(state, nowMs: t0))
            #expect(h.api.usageTokens.isEmpty)
            // Once the Keychain opens, the same account fetches.
            store.transient = nil
            h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
            h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
            #expect(await repo.refresh("teams", manual: false).outcome == .success)
        }
    }

    @Test("an absent item is still 'signed out'")
    func absentIsNoCredentials() async {
        let h = Harness()
        h.creds.clear(profileKey: "teams")
        let store = FlakyCredentials(h.creds, transient: nil)
        let repo = UsageRepository(api: h.api, credentials: store, storage: h.storage)
        #expect(await repo.refresh("teams", manual: false).outcome == .noCredentials)
    }
}

/// A usage request that hangs until cancelled, and a renewal held until the test releases it (and that ignores
/// cancellation, as a request already on the wire does).
final class ScriptedAPI: UsageAPI, @unchecked Sendable {
    private let lock = NSLock()
    let usageHangs: Bool
    let renewGated: Bool
    private var renewReply: HTTPResult?
    private var renewEntered = false
    private(set) var usageCalls = 0

    init(usageHangs: Bool, renewGated: Bool = false) {
        self.usageHangs = usageHangs
        self.renewGated = renewGated
    }

    func fetchUsage(_ credentials: Credentials) async throws -> HTTPResult {
        lock.withLock { usageCalls += 1 }
        if usageHangs { try await Task.sleep(nanoseconds: 60_000_000_000) }
        return HTTPResult(code: 500, body: "")
    }
    func renew(_ credentials: Credentials) async throws -> HTTPResult {
        lock.withLock { renewEntered = true }
        while true {
            if let reply = lock.withLock({ renewReply }) { return reply }
            try? await Task.sleep(nanoseconds: 5_000_000)
        }
    }
    func fetchProfile(accessToken: String) async throws -> HTTPResult { HTTPResult(code: 500, body: "") }

    func waitForRenewal() async throws {
        for _ in 0..<400 where !lock.withLock({ renewEntered }) { try await Task.sleep(nanoseconds: 5_000_000) }
        #expect(lock.withLock { renewEntered })
    }
    func releaseRenewal(_ reply: HTTPResult) { lock.withLock { renewReply = reply } }
}

/// A Keychain stand-in that reports a transient read failure until `transient` is cleared.
final class FlakyCredentials: CredentialStoring, @unchecked Sendable {
    private let lock = NSLock()
    private let inner: MemoryCredentials
    private var _transient: CredentialLoadResult?
    var transient: CredentialLoadResult? {
        get { lock.withLock { _transient } }
        set { lock.withLock { _transient = newValue } }
    }
    init(_ inner: MemoryCredentials, transient: CredentialLoadResult?) {
        self.inner = inner
        self._transient = transient
    }
    func load(profileKey: String) -> Credentials? {
        guard case .found(let c) = loadResult(profileKey: profileKey) else { return nil }
        return c
    }
    func loadResult(profileKey: String) -> CredentialLoadResult {
        if let transient { return transient }
        return inner.load(profileKey: profileKey).map(CredentialLoadResult.found) ?? .absent
    }
    func save(_ credentials: Credentials, profileKey: String) throws { try inner.save(credentials, profileKey: profileKey) }
    func clear(profileKey: String) { inner.clear(profileKey: profileKey) }
}
