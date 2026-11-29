import Foundation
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
}
