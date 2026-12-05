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

/// The fake API with a usage request that takes `delayNs` (and stops early only if its own task is cancelled).
final class SlowAPI: UsageAPI, @unchecked Sendable {
    let inner: FakeAPI
    let delayNs: UInt64
    init(_ inner: FakeAPI, delayNs: UInt64) {
        self.inner = inner
        self.delayNs = delayNs
    }
    func fetchUsage(_ credentials: Credentials) async throws -> HTTPResult {
        try await Task.sleep(nanoseconds: delayNs)
        return try await inner.fetchUsage(credentials)
    }
    func renew(_ credentials: Credentials) async throws -> HTTPResult { try await inner.renew(credentials) }
    func fetchProfile(accessToken: String) async throws -> HTTPResult { try await inner.fetchProfile(accessToken: accessToken) }
}
