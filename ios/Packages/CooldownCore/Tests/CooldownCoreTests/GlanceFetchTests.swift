import Foundation
import Testing

@testable import CooldownCore

/// CCBG-114 (Glance Fetch Cut): the app's opening fetch runs in SwiftUI's `.task(id: phase)`, which is cancelled when the
/// phase changes. The app target cannot be unit-tested on the Mac, so the rule it uses (`FetchWait`) is tested here,
/// against the real repository: a caller that is not followed may be cancelled and the fetch still finishes and writes.
@Suite("A refresh whose caller is cancelled")
struct GlanceFetchTests {

    /// Starts a fetch the way `AppModel.refresh` does (an unstructured task awaited through `FetchWait`), cancels the
    /// caller while the usage request is on the wire, and returns the fetch's result.
    func cancelledCaller(followingCaller: Bool) async -> (UsageRepository.Result, Harness) {
        let h = Harness()
        let api = SlowAPI(h.api, delayNs: 300_000_000)
        let clock = h.clock
        let repo = UsageRepository(api: api, credentials: h.creds, storage: h.storage, lock: FetchLock(storage: h.storage),
                                   now: { clock.now })
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        let work = Task { await repo.refresh("teams", manual: false) }
        let caller = Task { await FetchWait.value(of: work, followingCaller: followingCaller) }
        try? await Task.sleep(nanoseconds: 50_000_000)
        caller.cancel()                                     // the phase went .inactive: SwiftUI cancels the .task
        _ = await caller.value
        return (await work.value, h)
    }

    @Test("not followed: the caller's cancellation does not reach the fetch, which finishes and saves")
    func finishesWhenNotFollowed() async {
        let (result, h) = await cancelledCaller(followingCaller: false)
        #expect(result.outcome == .success)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastSuccessAtMs == t0)
        #expect(SnapshotStore(storage: h.storage).load("teams") != nil)
    }

    @Test("followed (the background refresh task): the caller's cancellation stops the fetch, nothing written")
    func stopsWhenFollowed() async {
        let (result, h) = await cancelledCaller(followingCaller: true)
        #expect(result.outcome == .superseded)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
    }

    @Test("not followed, the fetch can still be stopped by cancelling it (the background assertion's expiry)")
    func workCancelStillStops() async {
        let h = Harness()
        let clock = h.clock
        let repo = UsageRepository(api: SlowAPI(h.api, delayNs: 300_000_000), credentials: h.creds, storage: h.storage,
                                   now: { clock.now })
        let work = Task { await repo.refresh("teams", manual: false) }
        let caller = Task { await FetchWait.value(of: work, followingCaller: false) }
        try? await Task.sleep(nanoseconds: 50_000_000)
        work.cancel()
        #expect(await caller.value.outcome == .superseded)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
    }
}

/// CCBG-119 (Forget Race): removing an account while a fetch for it runs in the other process.
@Suite("Forgetting an account during a fetch")
struct ForgetRaceTests {

    final class Listed: @unchecked Sendable {
        private let lock = NSLock()
        private var keys: Set<String>
        init(_ keys: Set<String>) { self.keys = keys }
        func remove(_ key: String) { _ = lock.withLock { keys.remove(key) } }
        func contains(_ key: String) -> Bool { lock.withLock { keys.contains(key) } }
    }

    @Test("forget waits for the running fetch, then clears; the fetch, finding the account gone, wrote nothing")
    func forgetDuringFetch() async throws {
        let h = Harness()
        let listed = Listed(["teams"])
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let widget = UsageRepository(api: SlowAPI(h.api, delayNs: 300_000_000), credentials: h.creds, storage: h.storage,
                                     lock: lock, isKnown: { listed.contains($0) }, now: { clock.now })
        let app = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock,
                                  isKnown: { listed.contains($0) }, now: { clock.now })
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        let fetch = Task { await widget.refresh("teams", manual: false) }
        try await Task.sleep(nanoseconds: 50_000_000)       // the widget holds the lock, its request on the wire
        listed.remove("teams")                              // AppModel.remove: off the list first
        await app.forget("teams")                           // then forget, inside the lock
        #expect(await fetch.value.outcome == .superseded)
        #expect(h.creds.load(profileKey: "teams") == nil)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
        #expect(SnapshotStore(storage: h.storage).load("teams") == nil)
        #expect(HistoryStore(storage: h.storage).points(Profile(key: "teams", label: "teams")).isEmpty)
    }

    @Test("a renewal that lands after the account was removed is not saved")
    func renewalAfterRemoval() async throws {
        let h = Harness(expiresAtMs: t0 + 60_000)
        let listed = Listed(["teams"])
        let api = ScriptedAPI(usageHangs: false, renewGated: true)
        let clock = h.clock
        let repo = UsageRepository(api: api, credentials: h.creds, storage: h.storage, lock: FetchLock(storage: h.storage),
                                   isKnown: { listed.contains($0) }, now: { clock.now })
        let fetch = Task { await repo.refresh("teams", manual: false) }
        try await api.waitForRenewal()
        listed.remove("teams")
        h.creds.clear(profileKey: "teams")                  // forget could not get the lock in time and cleared anyway
        api.releaseRenewal(HTTPResult(code: 200, body: tokenBody(access: "a1", refresh: "r1")))
        #expect(await fetch.value.outcome == .superseded)
        #expect(h.creds.load(profileKey: "teams") == nil)   // no live refresh token left for a removed account
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
    }

    @Test("a fetch that gets the lock after the account went does not run")
    func fetchAfterRemoval() async {
        let h = Harness()
        let clock = h.clock
        let repo = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, isKnown: { _ in false },
                                   now: { clock.now })
        #expect(await repo.refresh("teams", manual: false).outcome == .superseded)
        #expect(h.api.usageTokens.isEmpty)
        #expect(AccountStateStore(storage: h.storage).load("teams").lastAttemptAtMs == 0)
    }
}

/// CCBG-119 (Forget Race), build-check point 1: `forget` cannot get the lock in time (a fetch holds it longer than
/// `lockWaitMs`) and clears outside it. The account is already off the list, so the held fetch, resuming after the
/// clear, writes nothing: every write that can follow an `await` is preceded by a fresh `isKnown` check with no
/// suspension point between the check and the write.
@Suite("Forgetting an account when the lock wait times out")
struct ForgetTimeoutTests {

    func expectNothingLeft(_ h: Harness) {
        #expect(h.creds.load(profileKey: "teams") == nil)
        #expect(AccountStateStore(storage: h.storage).load("teams") == AccountState())
        #expect(SnapshotStore(storage: h.storage).load("teams") == nil)
        #expect(HistoryStore(storage: h.storage).points(Profile(key: "teams", label: "teams")).isEmpty)
    }

    @Test("the held fetch's usage reply lands after the timed-out clear: nothing is written", arguments: [200, 429, 500])
    func usageReplyAfterTimedOutClear(code: Int) async throws {
        let h = Harness()
        let listed = ForgetRaceTests.Listed(["teams"])
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let widget = UsageRepository(api: SlowAPI(h.api, delayNs: 700_000_000), credentials: h.creds, storage: h.storage,
                                     lock: lock, isKnown: { listed.contains($0) }, now: { clock.now })
        let app = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, lockWaitMs: 100,
                                  isKnown: { listed.contains($0) }, now: { clock.now })
        h.api.queueUsage(HTTPResult(code: code, body: code == 200 ? claudeBody(session: 42, sessionReset: t0 + 3_600_000) : ""))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        let fetch = Task { await widget.refresh("teams", manual: false) }
        try await Task.sleep(nanoseconds: 50_000_000)       // the widget holds the lock, its request on the wire
        listed.remove("teams")                              // AppModel.remove: off the list first
        await app.forget("teams")                           // the 100 ms wait runs out: cleared outside the lock
        #expect(h.creds.load(profileKey: "teams") == nil)   // cleared while the fetch still runs
        #expect(h.api.usageTokens.isEmpty)                  // ... before its reply came back
        #expect(await fetch.value.outcome == .superseded)
        #expect(h.api.usageTokens == ["a0"])                // the held fetch did resume and finish
        expectNothingLeft(h)
    }

    @Test("the timed-out clear lands during the held fetch's plan read, after its history sample: nothing is left")
    func clearDuringPlanRead() async throws {
        let h = Harness()
        let listed = ForgetRaceTests.Listed(["teams"])
        let lock = FetchLock(storage: h.storage)
        let clock = h.clock
        let widget = UsageRepository(api: SlowAPI(h.api, delayNs: 0, profileDelayNs: 700_000_000), credentials: h.creds,
                                     storage: h.storage, lock: lock, isKnown: { listed.contains($0) }, now: { clock.now })
        let app = UsageRepository(api: h.api, credentials: h.creds, storage: h.storage, lock: lock, lockWaitMs: 100,
                                  isKnown: { listed.contains($0) }, now: { clock.now })
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        let fetch = Task { await widget.refresh("teams", manual: false) }
        try await Task.sleep(nanoseconds: 150_000_000)      // usage back, history recorded, the plan read on the wire
        #expect(h.api.usageTokens == ["a0"])
        #expect(!HistoryStore(storage: h.storage).points(Profile(key: "teams", label: "teams")).isEmpty)
        listed.remove("teams")
        await app.forget("teams")                           // times out, clears the history sample too
        #expect(h.api.profileCount == 0)                    // the plan read had not come back yet
        #expect(await fetch.value.outcome == .superseded)
        #expect(h.api.profileCount == 1)
        expectNothingLeft(h)
    }
}

/// The fake API with a usage request that takes `delayNs` and a profile read that takes `profileDelayNs` (each stops
/// early only if its own task is cancelled).
final class SlowAPI: UsageAPI, @unchecked Sendable {
    let inner: FakeAPI
    let delayNs: UInt64
    let profileDelayNs: UInt64
    init(_ inner: FakeAPI, delayNs: UInt64, profileDelayNs: UInt64 = 0) {
        self.inner = inner
        self.delayNs = delayNs
        self.profileDelayNs = profileDelayNs
    }
    func fetchUsage(_ credentials: Credentials) async throws -> HTTPResult {
        try await Task.sleep(nanoseconds: delayNs)
        return try await inner.fetchUsage(credentials)
    }
    func renew(_ credentials: Credentials) async throws -> HTTPResult { try await inner.renew(credentials) }
    func fetchProfile(accessToken: String) async throws -> HTTPResult {
        if profileDelayNs > 0 { try await Task.sleep(nanoseconds: profileDelayNs) }
        return try await inner.fetchProfile(accessToken: accessToken)
    }
}
