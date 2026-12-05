import Foundation

/// CCRM-94 (iOS App): one fetch, for one account, the way the mobile family does it — ported from
/// Android's `UsageRepository.doFetch` (the mobile reference), not from the Mac's desktop repository,
/// whose local logins, live readings, activity triggers and fetch budget a phone has no use for.
///
/// Rules, in order (spec core API-CONTRACT §5–6, BEHAVIOR-SPEC §8, §10; spec mobile §1):
/// 1. No credentials → `.noCredentials`.
/// 2. Gates: an automatic fetch waits out the 429 backoff; any fetch inside `minIntervalMs` of the last
///    success is refused (`.tooSoon`). A manual fetch bypasses the backoff — someone is looking.
/// 3. Renew first when the access token expires within 5 minutes.
/// 4. A Claude account parked on a no-usage plan reads its profile instead of the usage endpoint, until
///    the plan changes.
/// 5. Fetch; on an auth failure renew once and retry.
/// 6. Success: state, history sample, reset detection (closed windows to `SessionLog`), snapshot.
///    Failure: state and snapshot status only — the last good numbers stay.
/// All fetches are serialised, so two accounts or a tap and a refresh never race on token rotation.
public actor UsageRepository {

    /// spec mobile §1: 180 s since the last success, for manual and automatic fetches alike on iOS.
    public static let minIntervalMs: Int64 = 180_000
    /// How often the plan tag is re-read when nothing forces it.
    public static let planRecheckMs: Int64 = 24 * 60 * 60_000

    let api: any UsageAPI
    let credentials: any CredentialStoring
    let states: AccountStateStore
    let snapshots: SnapshotStore
    let history: HistoryStore
    let sessions: SessionLog
    let now: @Sendable () -> Int64
    private let gate = SerialGate()
    /// CCBG-109 (Widget Refresh Stall): the cross-process lock the app and its widget extension share, so only one
    /// process fetches (and renews a token) at a time. nil in tests that run one repository.
    let lock: FetchLock?
    /// How long a fetch waits for the other process's fetch before it gives up (`.inFlight`, nothing written).
    let lockWaitMs: Int64
    /// CCBG-119 (Forget Race): whether an account is still in the account list (the App Group's `accounts.json`, read
    /// afresh, so a removal in the other process counts). nil in tests that keep no list: every key counts as known.
    let isKnown: (@Sendable (String) -> Bool)?

    public init(
        api: any UsageAPI, credentials: any CredentialStoring, storage: Storage,
        lock: FetchLock? = nil, lockWaitMs: Int64 = 30_000,
        isKnown: (@Sendable (String) -> Bool)? = nil,
        now: @escaping @Sendable () -> Int64 = { Int64(Date().timeIntervalSince1970 * 1000) }
    ) {
        self.isKnown = isKnown
        self.lock = lock
        self.lockWaitMs = lockWaitMs
        self.api = api
        self.credentials = credentials
        self.states = AccountStateStore(storage: storage)
        self.snapshots = SnapshotStore(storage: storage)
        self.history = HistoryStore(storage: storage)
        self.sessions = SessionLog(storage: storage)
        self.now = now
    }

    /// The result of one fetch, plus any windows that closed with it (for reset alerts).
    public struct Result: Sendable, Equatable {
        public let outcome: FetchOutcome
        public let closed: [ClosedWindow]
    }

    /// CCBG-109 (Widget Refresh Stall): a renewal is not started with less than this left before a caller's deadline,
    /// so one that starts has time to finish and save the rotated token before the caller gives up.
    public static let renewalReserveMs: Int64 = 5_000

    /// One fetch. `deadlineMs` (on this repository's clock) bounds the wait for the cross-process lock and stops a
    /// renewal from starting late; past it, or once the calling task is cancelled, nothing new starts and the fetch
    /// returns `.superseded` having written nothing, so the account stays due. A renewal already sent always runs to
    /// its end and saves the rotated token before the lock is released.
    public func refresh(_ profileKey: String, manual: Bool, deadlineMs: Int64? = nil) async -> Result {
        await gate.run {
            if Task.isCancelled { return Self.skipped }
            var wait = self.lockWaitMs
            if let deadlineMs {
                wait = min(wait, deadlineMs - self.now())
                if wait <= 0 { return Self.skipped }
            }
            guard let lock = self.lock else { return await self.fetch(profileKey, manual: manual, deadlineMs: deadlineMs) }
            // Inside the lock the fetch re-reads the state and the token, so a fetch that waited for the other
            // process's sees its success (`.tooSoon`) and its rotated refresh token, never the spent one.
            return await lock.withLock(timeoutMs: wait) {
                await self.fetch(profileKey, manual: manual, deadlineMs: deadlineMs)
            } ?? (Task.isCancelled ? Self.skipped : Result(outcome: .inFlight, closed: []))
        }
    }

    /// Every account in turn. No account starts after `deadlineMs` or once the calling task is cancelled; `onResult`
    /// hears each result as it lands (a caller that stops waiting still knows what finished).
    public func refreshAll(_ profileKeys: [String], manual: Bool, deadlineMs: Int64? = nil,
                           onResult: (@Sendable (String, Result) -> Void)? = nil) async -> [String: Result] {
        var results: [String: Result] = [:]
        for key in profileKeys {
            if Task.isCancelled { break }
            if let deadlineMs, now() >= deadlineMs { break }
            let result = await refresh(key, manual: manual, deadlineMs: deadlineMs)
            results[key] = result
            onResult?(key, result)
        }
        return results
    }

    /// Nothing was attempted and nothing written: cancelled, out of time, or the Keychain could not be read just now.
    static let skipped = Result(outcome: .superseded, closed: [])

    public func state(_ profileKey: String) -> AccountState { states.load(profileKey) }
    public func snapshot(_ profileKey: String) -> Snapshot? { snapshots.load(profileKey) }

    /// Signing out: the token, the state, the snapshot and the history all go.
    ///
    /// CCBG-119 (Forget Race): inside the cross-process lock, so a fetch the other process (or this one) is running
    /// finishes before anything is cleared; the caller removes the account from the account list first, so a fetch that
    /// gets the lock afterwards finds it gone (`isKnown`) and writes nothing. If the lock cannot be had in time the
    /// account is cleared anyway, and any fetch still running re-checks before it writes.
    public func forget(_ profileKey: String) async {
        guard let lock else { return clear(profileKey) }
        if await lock.withLock(timeoutMs: lockWaitMs, { self.clear(profileKey) }) == nil { clear(profileKey) }
    }

    private nonisolated func clear(_ profileKey: String) {
        credentials.clear(profileKey: profileKey)
        states.clear(profileKey)
        snapshots.clear(profileKey)
        let profile = Profile(key: profileKey, label: profileKey)
        history.clear(profile)
        sessions.clear(profile)
    }

    /// CCBG-119: whether the account is still listed; a fetch writes nothing for one that was removed meanwhile.
    private func stillKnown(_ key: String) -> Bool { isKnown?(key) ?? true }

    /// After a sign-in: save the grant and start the account clean.
    public func adopt(_ grant: TokenGrant, profileKey: String) throws {
        try credentials.save(grant.credentials, profileKey: profileKey)
        var state = AccountState()
        state.email = grant.email
        state.plan = grant.plan
        state.tier = grant.tier
        states.save(state, profileKey)
    }

    // MARK: - The fetch

    private func fetch(_ key: String, manual: Bool, deadlineMs: Int64? = nil) async -> Result {
        let t0 = now()
        // CCBG-119 (Forget Race): an account removed while this fetch waited for the lock is not fetched at all.
        if !stillKnown(key) { return Self.skipped }
        var state = states.load(key)
        if Task.isCancelled { return Self.skipped }
        let creds: Credentials
        switch credentials.loadResult(profileKey: key) {
        case .found(let found):
            creds = found
        case .absent:
            return finish(key, &state, .noCredentials, at: t0)
        case .denied(let status), .failed(let status):
            // CCBG-109: a Keychain that cannot be read right now (errSecInteractionNotAllowed before the first unlock,
            // or any other transient status) is not "signed out". Write nothing, so the account stays due and the
            // next widget timeline or app refresh tries again; `.noCredentials` would park it until the app ran.
            return Result(outcome: .error("Keychain unavailable (\(status))"), closed: [])
        }

        // 2. Gates. Neither writes anything: nothing was attempted.
        if !manual, t0 < state.backoffUntilMs {
            return Result(outcome: .backedOff(minutesLeft: (state.backoffUntilMs - t0) / 60_000 + 1), closed: [])
        }
        if state.lastSuccessAtMs > 0, t0 - state.lastSuccessAtMs < Self.minIntervalMs {
            return Result(outcome: .tooSoon(secondsLeft: (Self.minIntervalMs - (t0 - state.lastSuccessAtMs)) / 1000,
                                            floor: .rateLimit), closed: [])
        }

        // 3. Renew ahead of expiry.
        var current = creds
        if creds.expiresAtMs > 0, creds.expiresAtMs < t0 + RateLimits.expiryMarginMs {
            if !mayStartRenewal(deadlineMs) { return Self.skipped }
            guard let renewed = await renew(key, creds, &state) else { return renewalFailed(key, &state, at: t0) }
            current = renewed
            // The rotated token is saved; if the caller has given up, stop here and leave the account due.
            if Task.isCancelled { return Self.skipped }
        }

        // 4. Parked on a no-usage plan: read the profile, not the usage endpoint.
        if current.provider == .claude, state.lastKind == "plan" || PlanTag.isBlockedPlan(state.plan) {
            let tag = await readPlan(current, &state, at: t0)
            if Task.isCancelled { return Self.skipped }
            if tag == nil || tag?.usageBlocked == true {
                return finish(key, &state, .plan(Self.planCopy(state.plan)), at: t0)
            }
        }

        // 5. Fetch, renewing once on an auth failure.
        do {
            var response = try await api.fetchUsage(current)
            if Task.isCancelled { return Self.skipped }
            if Self.isAuthFailure(response.code, current.provider) {
                if !mayStartRenewal(deadlineMs) { return Self.skipped }
                guard let renewed = await renew(key, credentials.load(profileKey: key) ?? current, &state) else {
                    return renewalFailed(key, &state, at: t0)
                }
                current = renewed
                if Task.isCancelled { return Self.skipped }
                response = try await api.fetchUsage(current)
                if Task.isCancelled { return Self.skipped }
            }
            return await handle(response, key: key, creds: current, state: &state, at: t0)
        } catch {
            // A request cut off by the caller's cancellation is not a network failure: write nothing.
            if Task.isCancelled || error is CancellationError || (error as? URLError)?.code == .cancelled {
                return Self.skipped
            }
            return finish(key, &state, .network(error.localizedDescription), at: t0)
        }
    }

    private func handle(_ response: HTTPResult, key: String, creds: Credentials, state: inout AccountState, at t0: Int64) async -> Result {
        let parsed: UsageData? = response.code == 200 ? parse(response.body, creds.provider, at: t0) : nil
        if let parsed {
            if !stillKnown(key) { return Self.skipped }
            let at = now()
            state.lastSuccessAtMs = at
            state.consecutive429 = 0
            state.backoffUntilMs = 0
            state.firstRenewalFailAtMs = 0
            state.reauthNeeded = false
            let profile = Profile(key: key, label: key)
            history.record(profile, data: parsed, atMs: at)
            let closed = ResetDetection.observe(&state, data: parsed, nowMs: at)
            // CCRM-121 (No 5h Hidden): a reading with a window says whether the plan has a 5h; one with none (credits
            // only) says nothing, so the last known answer stays.
            if parsed.session != nil || parsed.weekly != nil { state.hasFiveHour = parsed.session != nil }
            for window in closed {
                sessions.record(profile, kind: window.kind, resetAtMs: window.resetAtMs,
                                peakPct: window.peakPct, hitLimit: window.hitLimit, nowMs: at)
            }
            if creds.provider == .chatgpt, let tag = ChatGPTUsageParser.planTag(response.body) {
                state.plan = tag.plan
            } else if creds.provider == .claude, at - state.planCheckedAtMs > Self.planRecheckMs {
                _ = await readPlan(creds, &state, at: at)
            }
            let body = creds.provider == .chatgpt ? ChatGPTUsageParser.redactedBodyForStorage(response.body) : response.body
            if !stillKnown(key) { return Self.skipped }     // removed during the plan read
            snapshots.save(Snapshot(profileKey: key, provider: creds.provider, body: body, fetchedAtMs: at,
                                    lastAttemptAtMs: at, lastKind: "success", lastMessage: "", plan: state.plan))
            let result = finish(key, &state, .success, at: at)
            return Result(outcome: result.outcome, closed: closed)
        }
        switch response.code {
        case 200 where creds.provider == .antigravity:
            return finish(key, &state, .invalidResponse(Self.antigravityChangedMessage(response.body)), at: t0)
        case 200:
            return finish(key, &state, .invalidResponse("Unrecognized response shape"), at: t0)
        case 429:
            // 5 min × 2^n, n = the 429s before this one (API-CONTRACT §6).
            state.backoffUntilMs = t0 + RateLimits.backoffMs(consecutive429: state.consecutive429)
            state.consecutive429 += 1
            return finish(key, &state, .rateLimited, at: t0)
        case _ where Self.isAuthFailure(response.code, creds.provider):
            state.reauthNeeded = true
            return finish(key, &state, .authNeeded, at: t0)
        case 403 where creds.provider == .claude && PlanTag.isPlanRefusal(response.body):
            _ = await readPlan(creds, &state, at: t0)
            if state.plan == nil { state.plan = "Free" }
            // An account with no windows has no number to be stale from (Android CCBG-27).
            snapshots.clear(key)
            return finish(key, &state, .plan(Self.planCopy(state.plan)), at: t0)
        default:
            return finish(key, &state, .server(code: response.code), at: t0)
        }
    }

    private func parse(_ body: String, _ provider: Provider, at nowMs: Int64) -> UsageData? {
        switch provider {
        case .claude: UsageParser.parse(body)
        case .chatgpt: ChatGPTUsageParser.parse(body, nowMs: nowMs)
        case .antigravity: AntigravityUsageParser.parse(body, nowMs: nowMs)
        }
    }

    /// API-CONTRACT §10.4: a 200 with no Gemini group (the UA rejected, or Google changed the reply). The message
    /// carries the evidence line; the last good reading stays.
    static func antigravityChangedMessage(_ body: String) -> String {
        "Reply held \(AntigravityUsageParser.groupCount(body)) of 3 groups"
    }

    // MARK: - Renewal

    /// CCBG-109: not after the caller's cancellation, and not with less than `renewalReserveMs` left before its deadline.
    private func mayStartRenewal(_ deadlineMs: Int64?) -> Bool {
        if Task.isCancelled { return false }
        if let deadlineMs, deadlineMs - now() < Self.renewalReserveMs { return false }
        return true
    }

    /// A fresh access token, the rotated family saved at once (API-CONTRACT §6); nil on failure.
    ///
    /// CCBG-109: once sent, a renewal is shielded from the caller's cancellation (an unstructured task does not inherit
    /// it), so its reply is never dropped after the server has rotated the refresh token; the save that follows is
    /// synchronous, with no suspension point between the reply and the Keychain write, all inside the fetch lock.
    private func renew(_ key: String, _ creds: Credentials, _ state: inout AccountState) async -> Credentials? {
        do {
            let api = self.api
            let response = try await Task { try await api.renew(creds) }.value
            guard response.code == 200 else {
                if (400...403).contains(response.code) { state.reauthNeeded = true }
                state.lastMessage = "HTTP \(response.code)"
                return nil
            }
            let grant: TokenGrant? = switch creds.provider {
            case .claude: TokenGrant.claude(body: response.body, previous: creds, nowMs: now())
            case .chatgpt: TokenGrant.chatGPT(body: response.body, previous: creds, nowMs: now())
            case .antigravity: TokenGrant.antigravity(body: response.body, previous: creds, nowMs: now())
            }
            guard let grant else { state.lastMessage = "no token in response"; return nil }
            // CCBG-119 (Forget Race): never save a live refresh token for an account the user removed meanwhile.
            guard stillKnown(key) else { state.lastMessage = "account removed"; return nil }
            try credentials.save(grant.credentials, profileKey: key)
            state.reauthNeeded = false
            state.firstRenewalFailAtMs = 0
            if let email = grant.email { state.email = email }
            return grant.credentials
        } catch {
            state.lastMessage = error.localizedDescription
            return nil
        }
    }

    /// Android `authFailure`: a renewal the server refused means "sign in again"; a transient one is
    /// retried until it has failed for `RateLimits.stuckRefreshMs` (6 h), because the endpoint 429s dead tokens too.
    private func renewalFailed(_ key: String, _ state: inout AccountState, at t0: Int64) -> Result {
        if state.reauthNeeded { return finish(key, &state, .authNeeded, at: t0) }
        if state.firstRenewalFailAtMs == 0 {
            state.firstRenewalFailAtMs = t0
        } else if t0 - state.firstRenewalFailAtMs > RateLimits.stuckRefreshMs {
            state.reauthNeeded = true
            return finish(key, &state, .authNeeded, at: t0)
        }
        // Android maps a renewal failure the same way (UsageRepository.kt): "HTTP <code>" is the server's, anything
        // else a transport failure — never the red "something went wrong in the app" notice.
        if state.lastMessage.hasPrefix("HTTP "), let code = Int(state.lastMessage.dropFirst(5).prefix { $0.isNumber }) {
            return finish(key, &state, .server(code: code), at: t0)
        }
        let detail = state.lastMessage.isEmpty ? "" : " (\(state.lastMessage))"
        return finish(key, &state, .network("token refresh failed\(detail) — will retry"), at: t0)
    }

    // MARK: - Plan

    @discardableResult
    private func readPlan(_ creds: Credentials, _ state: inout AccountState, at t0: Int64) async -> PlanTag? {
        guard let response = try? await api.fetchProfile(accessToken: creds.accessToken), response.code == 200,
              let tag = PlanTag.parse(response.body)
        else { return nil }
        state.plan = tag.plan
        state.tier = tag.tier
        state.planCheckedAtMs = t0
        return tag
    }

    static func planCopy(_ plan: String?) -> String {
        "Claude doesn't report usage on the \(plan ?? "Free") plan — Pro, Max or Team is needed."
    }

    static func isAuthFailure(_ code: Int, _ provider: Provider) -> Bool {
        code == 401 || (provider == .chatgpt && code == 403)
    }

    // MARK: - Bookkeeping

    private func finish(_ key: String, _ state: inout AccountState, _ outcome: FetchOutcome, at t0: Int64) -> Result {
        // CCBG-119 (Forget Race): no state or snapshot for an account removed during the fetch.
        if !stillKnown(key) { return Self.skipped }
        state.lastAttemptAtMs = t0
        state.lastKind = Self.kind(outcome)
        if outcome != .success { state.lastMessage = outcome.message } else { state.lastMessage = "" }
        // CCRM-55: the Antigravity notice shows its evidence ("Reply held 1 of 3 groups"), not the generic line.
        if case .invalidResponse(let detail) = outcome, detail.hasPrefix("Reply held ") { state.lastMessage = detail }
        states.save(state, key)
        if outcome != .success, var snapshot = snapshots.load(key) {
            snapshot.lastAttemptAtMs = t0
            snapshot.lastKind = state.lastKind
            snapshot.lastMessage = state.lastMessage
            snapshot.plan = state.plan
            snapshots.save(snapshot)
        }
        return Result(outcome: outcome, closed: [])
    }

    public static func kind(_ outcome: FetchOutcome) -> String {
        switch outcome {
        case .success: "success"
        case .tooSoon: "tooSoon"
        case .backedOff: "backedOff"
        case .rateLimited: "rateLimited"
        case .authNeeded: "authNeeded"
        case .noCredentials: "noCredentials"
        case .network: "network"
        case .server: "server"
        case .invalidResponse: "invalidResponse"
        case .error: "error"
        case .plan: "plan"
        case .onlineDisabled, .inFlight, .superseded: "skipped"
        }
    }
}

/// CCBG-114 (Glance Fetch Cut): how a caller waits for a fetch it started as an unstructured task. Following the caller
/// forwards the caller's cancellation to the fetch (the `BGAppRefreshTask` path, whose expiry must stop it); not
/// following lets the fetch finish whatever happens to the caller — the app's opening fetch, which SwiftUI's
/// `.task(id: phase)` cancels as soon as the phase changes (leaving within a second, Control Center, Notification
/// Center). Such a fetch is still stopped by cancelling `work` itself (the background assertion's expiry).
public enum FetchWait {
    public static func value<T: Sendable>(of work: Task<T, Never>, followingCaller: Bool) async -> T {
        guard followingCaller else { return await work.value }
        return await withTaskCancellationHandler { await work.value } onCancel: { work.cancel() }
    }
}

/// Runs async work one at a time, in arrival order — the "one mutex for all fetches" rule (API-CONTRACT §6).
/// An actor alone isn't enough: it lets a second call in at every `await`.
actor SerialGate {
    private var tail: Task<Void, Never>?

    /// CCBG-109: the caller's cancellation is forwarded to its work (an unstructured task would not inherit it), so a
    /// widget past its deadline or an app whose background time ran out stops waiting and starts nothing new.
    func run<T: Sendable>(_ work: @escaping @Sendable () async -> T) async -> T {
        let previous = tail
        let task = Task<T, Never> {
            await previous?.value
            return await work()
        }
        tail = Task { _ = await task.value }
        return await withTaskCancellationHandler { await task.value } onCancel: { task.cancel() }
    }
}
