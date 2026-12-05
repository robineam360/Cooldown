import CooldownCore
import Foundation
import Observation
import UIKit

/// The app's state: accounts, the latest readings the fetch repository wrote, and the two sign-in flows.
@MainActor @Observable
final class AppModel {
    var accounts: [Account] = []
    /// The account on screen, or `AppModel.summaryKey` for the All tab (CCRM-98 (Summary Tab)).
    var selectedKey: String? {
        didSet {
            if let key = selectedKey, key != Self.summaryKey, !isDemo { Prefs.lastAccountKey = key }
            // CCRM-124 (Tap to All): leaving the All tab ends the one-time All view.
            if selectedKey != Self.summaryKey { oneTimeAll = false }
        }
    }
    static let summaryKey = "__all__"
    var showsSummary: Bool { selectedKey == Self.summaryKey }
    /// CCRM-124 (Tap to All) rev B §4: a Live Activity tap anywhere but a ring opens the All tab with All selected for this
    /// visit — `summaryFilter` is not rewritten. It holds until the user leaves the All tab or the app; a segment tapped
    /// during the visit is an ordinary choice, remembered as always, and ends it.
    var oneTimeAll = false
    /// The Summary filter the All tab draws: All during the one-time view, else the remembered one.
    var summaryFilterInForce: String? { oneTimeAll ? SummaryFilter.all.rawValue : Prefs.summaryFilter }

    /// A `cooldown://` link (widgets, the Live Activity, the Island): an account opens on its page; `summary` opens the All
    /// tab with All selected — or, with fewer than two accounts (no Summary), the first account.
    /// CCBG-117 (Sheet Swap): while a sign-in sheet is up every link is dropped — Settings would replace the sheet and lose
    /// the code being typed, and an account or the All tab would change the screen behind it unseen.
    func open(_ route: DeepLink.Route) {
        guard !signInShowing else { return }
        switch route {
        case .account(let key):
            selectedKey = Self.validSelection(key, accounts: accounts)
        case .summary:
            let target = Self.validSelection(Self.summaryKey, accounts: accounts)
            selectedKey = target
            oneTimeAll = target == Self.summaryKey
        case .settingsAccounts:
            settingsRequested = true
        }
    }

    /// CCRM-123 (Widget Group Filter): an Overview whose group has no accounts asks for Settings (Accounts is its first
    /// section); the root view presents it and clears the request.
    var settingsRequested = false

    /// CCBG-117 (Sheet Swap): a sign-in sheet (Claude, ChatGPT or Gemini) is up; the root view keeps it current.
    var signInShowing = false

    /// A segment tapped on the All tab: remembered, and the one-time All view ends.
    func chooseSummaryFilter(_ filter: SummaryFilter) {
        Prefs.summaryFilter = filter.rawValue
        oneTimeAll = false
    }
    /// The account the toolbar's Layout and Share act on: the one on screen, else the first.
    var currentAccountKey: String? {
        if let key = selectedKey, key != Self.summaryKey, account(key) != nil { return key }
        return accounts.first?.key
    }
    /// CCRM-96 (Weekly First): the one-time "Weekly now leads" notice is showing.
    var noticeOwed = false
    /// CCRM-116 (Inner Panes) §4: per tab, the id of the first visible Summary row, so the phone page and the inner
    /// screen's Usage pane hand the scroll position to each other on a fold (by row, not by pt offset). Not saved.
    var topRow: [String: String] = [:]
    /// CCRM-116 §4: the Pace map's pinned callout lives here, so a fold (which swaps the page for the panes) keeps it.
    var mapPin: String?
    var nowMs: Int64 = AppModel.clock()
    private(set) var snapshots: [String: Snapshot] = [:]
    private(set) var states: [String: AccountState] = [:]
    private(set) var histories: [String: [HistoryPoint]] = [:]
    private(set) var records: [String: [HistoryStats.Record]] = [:]
    /// Each account's card layout (the layout sheet), kept on this device.
    private(set) var layouts: [String: CardLayout] = [:]
    var isRefreshing = false

    let storage: Storage
    let repo: UsageRepository?
    let api: APIClient
    private let accountsStore: AccountsStore
    let isDemo: Bool
    /// The reviewer sample data (parity rev B §7): the built-in demo entered from the app, as opposed to the screenshot demo.
    var isSample = false

    init(demo: DemoScenario? = DemoScenario.fromLaunchArguments()) {
        // The User-Agent's version, and CCRM-55's client secret from the uncommitted xcconfig (never logged).
        AppInfo.configure(version: Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String,
                          build: Bundle.main.object(forInfoDictionaryKey: "CFBundleVersion") as? String, commit: nil)
        Antigravity.configure(clientSecret: Bundle.main.object(forInfoDictionaryKey: "AntigravityClientSecret") as? String)
        api = APIClient()
        if let demo {
            isDemo = true
            storage = Storage(directory: FileManager.default.temporaryDirectory.appending(path: "cooldown-demo"))
            repo = nil
            accountsStore = AccountsStore(storage: storage)
            DemoData.load(demo, into: self)
        } else {
            isDemo = false
            let shared = Shared.storage
            storage = shared
            // CCBG-109 (Widget Refresh Stall): the widget extension fetches too; the shared lock keeps one fetch at a time
            // across both processes. CCBG-119 (Forget Race): a fetch writes nothing for an account no longer listed.
            repo = UsageRepository(api: api, credentials: CredentialStore.shared(accessGroup: Shared.keychainGroup), storage: shared,
                                   lock: FetchLock(storage: shared), isKnown: { AccountsStore.lists($0, storage: shared) })
            accountsStore = AccountsStore(storage: storage)
            accounts = accountsStore.load()
            // CCRM-96 (Weekly First): settled once, at the first v2.0 launch — owed only to installs that already
            // had an account (an upgrade from v1.9); a new install never sees it.
            if Prefs.weeklyFirstNotice == nil {
                Prefs.weeklyFirstNotice = WeeklyFirstNotice.settle(hadAccountsBefore: !accounts.isEmpty)
            }
            noticeOwed = Prefs.weeklyFirstNotice == WeeklyFirstNotice.pending && !accounts.isEmpty
            // CCRM-122 (Third Account) §2e: the Live Activity count's default, settled once (existing install 2, or 1
            // from exactly one v2.0 pick; fresh install 1).
            Prefs.settleLiveActivityCount(hadAccountsBefore: !accounts.isEmpty)
            Display.repairMode()
            selectedKey = Self.launchKey(accounts: accounts, openOnSummary: Prefs.openOnSummary, last: Prefs.lastAccountKey)
            reload()
            runFilterMemory()
        }
    }

    static func clock() -> Int64 { Int64(Date().timeIntervalSince1970 * 1000) }

    /// CCRM-98 (Summary Tab): with two or more accounts and Open on the summary on, the All tab; otherwise the last
    /// account looked at (or the first).
    static func launchKey(accounts: [Account], openOnSummary: Bool, last: String?) -> String? {
        if SummaryRank.opensOnSummary(accountCount: accounts.count, openOnSummary: openOnSummary) { return summaryKey }
        return accounts.first { $0.key == last }?.key ?? accounts.first?.key
    }

    /// The notice's two buttons; either dismisses it for good. "Keep 5h first" sets every account's Headline to 5-hour.
    func answerNotice(keepFiveHourFirst: Bool) {
        if keepFiveHourFirst { for a in accounts { Prefs.setHeadline(a.key, .fiveHour) } }
        if !isDemo { Prefs.weeklyFirstNotice = WeeklyFirstNotice.done }
        noticeOwed = false
        displayChanged()
    }

    /// The account's face — the same numbers, binding and Headline the widgets draw.
    func face(_ key: String) -> Face? {
        guard let account = account(key) else { return nil }
        return Face.build(account: account, snapshot: snapshots[key], state: states[key] ?? AccountState(),
                          history: histories[key] ?? [], nowMs: nowMs)
    }

    // MARK: - Reading

    func reload() {
        guard !isDemo else { return }
        let snaps = SnapshotStore(storage: storage), stateStore = AccountStateStore(storage: storage)
        let history = HistoryStore(storage: storage), sessions = SessionLog(storage: storage)
        for account in accounts {
            let profile = Profile(key: account.key, label: account.label)
            snapshots[account.key] = snaps.load(account.key)
            states[account.key] = stateStore.load(account.key)
            histories[account.key] = history.points(profile)
            records[account.key] = sessions.records(profile)
            layouts[account.key] = CardLayout.load(account.key)
        }
        nowMs = Self.clock()
        selectedKey = Self.validSelection(selectedKey, accounts: accounts)
    }

    /// The selection, kept to something on screen: the All tab only while it shows (2+ accounts), an account only
    /// while it exists; otherwise the All tab where it shows (the default since 2026-11-02, Robin: "make the
    /// summary/all as the default one"), else the first account.
    static func validSelection(_ key: String?, accounts: [Account]) -> String? {
        let summary = SummaryRank.tabShown(accountCount: accounts.count)
        if key == summaryKey { return summary ? key : accounts.first?.key }
        if let key, accounts.contains(where: { $0.key == key }) { return key }
        return summary ? summaryKey : accounts.first?.key
    }

    /// Demo mode fills these directly.
    func set(snapshot: Snapshot?, state: AccountState, history: [HistoryPoint], records: [HistoryStats.Record], for key: String) {
        snapshots[key] = snapshot
        states[key] = state
        histories[key] = history
        self.records[key] = records
    }

    func account(_ key: String?) -> Account? { accounts.first { $0.key == key } }

    func layout(_ key: String) -> CardLayout { layouts[key] ?? CardLayout.load(key) }
    /// The layout as the screen draws it: the Headline's default order unless the user reordered (CCRM-96).
    func drawnLayout(_ key: String) -> CardLayout { layout(key).ordered(by: Prefs.headline(key)) }
    func setLayout(_ layout: CardLayout, for key: String) {
        var layout = layout
        // Showing, hiding or folding a card (reordered nil) keeps the stored order: only a move (true) makes the
        // order the user's, and Reset layout (false) hands it back to the Headline.
        if layout.reordered == nil {
            let stored = self.layout(key)
            if !stored.userOrdered { layout.order = stored.order }
            layout.reordered = stored.reordered
        }
        layouts[key] = layout.normalized
        if !isDemo { CardLayout.save(layout, key) }
    }
    var lastCheckedMs: Int64? { states.values.map(\.lastAttemptAtMs).filter { $0 > 0 }.max() }

    func usage(_ key: String) -> UsageData? { snapshots[key]?.usage(nowMs: nowMs) }

    // MARK: - Refreshing

    /// `followsCaller`: whether cancelling the caller stops the fetch. CCBG-114 (Glance Fetch Cut): the opening fetch
    /// passes false, so the phase change that cancels SwiftUI's `.task(id: phase)` does not cut it off — it finishes
    /// under its background assertion, as in v2.0. The `BGAppRefreshTask` keeps the default, so its expiry stops it.
    func refresh(manual: Bool, followsCaller: Bool = true) async {
        guard repo != nil, !isRefreshing else { return }
        isRefreshing = true
        defer { isRefreshing = false }
        let keys = accounts.map(\.key)
        await fetchUnderAssertion(followsCaller: followsCaller) { _ = await $0.refreshAll(keys, manual: manual) }
        reload()
        await Surfaces.update(self)
    }

    /// CCBG-109 (Widget Refresh Stall): the fetch holds a file lock in the App Group; iOS kills an app suspended while
    /// holding one (0xdead10cc), so every fetch the app runs asks for time to finish if the app is sent to the background
    /// mid-fetch — the refreshes and, since CCBG-118 (Lock Held At Suspend), the first fetch after a sign-in. When that
    /// time runs out the fetch is cancelled (no new account, lock wait or request starts; what was cut off writes nothing and stays due) and the
    /// assertion ends at once. A renewal already sent still saves its rotated token inside the lock; if the app is killed
    /// first, the kernel drops the lock and the next refresh starts clean.
    private func fetchUnderAssertion(followsCaller: Bool, _ body: @escaping @Sendable (UsageRepository) async -> Void) async {
        guard let repo else { return }
        let work = Task { await body(repo) }
        let assertion = BackgroundAssertion()
        assertion.id = UIApplication.shared.beginBackgroundTask(withName: "cooldown.fetch") {
            MainActor.assumeIsolated {
                work.cancel()
                assertion.end()
            }
        }
        defer { assertion.end() }
        await FetchWait.value(of: work, followingCaller: followsCaller)
    }

    // MARK: - Accounts

    func save() {
        guard !isDemo else { return }
        accountsStore.save(accounts)
        Task { await Surfaces.update(self) }
    }

    /// Settings changes that only the surfaces read (reset alert modes, the Live Activity switch).
    func surfacesChanged() { Task { await Surfaces.update(self) } }

    func move(from source: IndexSet, to destination: Int) {
        accounts.move(fromOffsets: source, toOffset: destination)
        save()
    }

    /// Bumped whenever a display choice changes (Settings → Appearance, an account's accent or credits switch), so the
    /// main screen redraws with it; widgets and the Live Activity reload through `surfacesChanged`.
    private(set) var displayStamp = 0
    func displayChanged() {
        displayStamp += 1
        surfacesChanged()
    }

    /// Settings → touch and hold → Clear usage history…: the trend points and the closed-window log, this account only.
    func clearHistory(_ key: String) {
        guard let account = account(key) else { return }
        let profile = Profile(key: key, label: account.label)
        HistoryStore(storage: storage).clear(profile)
        SessionLog(storage: storage).clear(profile)
        reload()
        surfacesChanged()
    }

    /// What clearing the rename field restores (spec/mobile/surfaces/app.md: "Clear the field to go back to …").
    func defaultLabel(for key: String) -> String { Account.defaultLabel(for: key, in: accounts) }

    /// The access token's expiry in the Keychain, for the account page's "renews in …" clause; nil in the sample
    /// data, or when nothing readable is stored.
    func tokenExpiresAtMs(_ key: String) -> Int64? {
        guard !isDemo else { return nil }
        return CredentialStore.shared(accessGroup: Shared.keychainGroup).load(profileKey: key)?.expiresAtMs
    }

    /// The rename sheet's e-mail suggestion for an account (see `AccountEmail`).
    func nameSuggestion(for key: String, current: String) -> String? {
        let others = accounts.filter { $0.key != key }.compactMap { states[$0.key]?.email }
        return AccountEmail.suggestion(email: states[key]?.email, others: others, current: current)
    }

    /// A blank name goes back to the default label, as Android's does. The name is capped at 16 characters.
    func rename(_ key: String, to label: String) {
        guard let i = accounts.firstIndex(where: { $0.key == key }) else { return }
        let trimmed = String(label.trimmingCharacters(in: .whitespacesAndNewlines).prefix(AccountEmail.nameLimit))
        accounts[i].label = trimmed.isEmpty ? defaultLabel(for: key) : trimmed
        save()
    }

    /// CCRM-110 (Account Tags): sets an account's tag, Personal or Work. Saved with the accounts (a sample's stays in
    /// memory). Runs the filter memory rule: losing the last Work account while Work is the filter stores All, and tagging
    /// one Work later never brings the filter back.
    func setTag(_ key: String, _ tag: AccountTag) {
        guard let i = accounts.firstIndex(where: { $0.key == key }) else { return }
        accounts[i].tag = tag.rawValue
        save()
        runFilterMemory()
        displayChanged()
    }

    /// The tag the Add account sheet's "This account is" control has chosen for the sign-in in progress (CCRM-110, addendum
    /// §Adding and tagging). Personal each time the sheet opens, never remembered; read by `addAccount` for a new account,
    /// ignored for "Sign in again", dropped when the sheet stack closes; the first-launch buttons leave it Personal.
    var pendingTag: AccountTag = .personal

    /// The Summary filter's memory rule (BEHAVIOR-MOBILE §6, the same on both clients; `SummaryFilter.memory`): a stored
    /// `summaryFilter` that the filter in force does not match — unknown, or its group has no accounts — becomes `all`, at
    /// once; a missing value stays missing. It runs whenever the accounts, a tag or the Summary change, and when the Summary
    /// comes on screen — only while the Summary exists, and in the sample against its in-memory copy (`Prefs` reads that).
    /// A screenshot `-demo` launch has no store of its own and leaves the user's key alone.
    func runFilterMemory() {
        guard !isDemo || isSample else { return }
        let stored = Prefs.summaryFilter
        let next = SummaryFilter.memory(tags: accounts.map(\.accountTag), stored: stored)
        if next != stored { Prefs.summaryFilter = next }
    }

    func remove(_ key: String) async {
        if reauthTarget == key { reauthTarget = nil }
        // CCBG-119 (Forget Race): off the account list first, so a fetch in either process that gets the lock after this
        // finds it gone and writes nothing; then `forget` clears its files inside the lock, after any fetch running now.
        accounts.removeAll { $0.key == key }
        runFilterMemory()
        // The account on screen went: the All tab where it shows, else the first account (validSelection).
        selectedKey = Self.validSelection(selectedKey, accounts: accounts)
        save()
        // CCBG-119: `Storage.writeAtomically` swallows a failed write, and the credentials must not go while the list on
        // disk (what the widgets and the other process read) still holds the account. Then the list comes back from
        // disk, so the list and the credentials stay consistent, and nothing is forgotten.
        if !isDemo, let onDisk = accountsStore.removalNotSaved(key) {
            accounts = onDisk
            runFilterMemory()
            selectedKey = Self.validSelection(selectedKey, accounts: accounts)
            reload()
            surfacesChanged()
            return
        }
        await repo?.forget(key)
        reload()
    }

    /// The account a "Sign in again" is for: the next grant of its provider replaces its credentials instead of adding an
    /// account. Cleared by the Add-account sheet and when the account goes.
    var reauthTarget: String?

    /// Starts a "Sign in again": remembers the account, and returns the provider's sign-in sheet.
    func signInAgain(_ account: Account) -> Sheet {
        reauthTarget = account.key
        return Sheet.signIn(for: account.provider)
    }

    /// The account a successful sign-in creates: the provider's name ("Claude", "Claude 2", …) and the tag chosen on the Add
    /// account sheet (CCRM-110: stored explicitly as `personal` or `work`).
    static func newAccount(key: String, provider: Provider, existing: [Account], tag: AccountTag, addedAtMs: Int64) -> Account {
        let count = existing.filter { $0.provider == provider }.count
        let label = count == 0 ? provider.displayName : "\(provider.displayName) \(count + 1)"
        return Account(key: key, label: label, provider: provider, addedAtMs: addedAtMs, tag: tag.rawValue)
    }

    /// A new account's storage key, `"<provider>-<8 hex of a fresh UUID>"`, made at each new sign-in. CCBG-119 (Forget
    /// Race): a key is reused only by "Sign in again" for an account still in the list, so a removed key never comes back
    /// and a late write or a late clear for it can never land on another account.
    static func newKey(_ provider: Provider) -> String {
        "\(provider.rawValue)-\(UUID().uuidString.prefix(8).lowercased())"
    }

    private func addAccount(provider: Provider, grant: TokenGrant) async throws {
        // Signing in again: the same account, new credentials (clears "sign-in stopped", restarts the 30-day clock).
        if let target = reauthTarget, let i = accounts.firstIndex(where: { $0.key == target && $0.provider == provider }) {
            reauthTarget = nil
            try await repo?.adopt(grant, profileKey: target)
            accounts[i].addedAtMs = Self.clock()
            selectedKey = target
            save()
            // CCBG-118 (Lock Held At Suspend): the first fetch takes the App Group lock, so it runs under the assertion too.
            await fetchUnderAssertion(followsCaller: false) { _ = await $0.refresh(target, manual: true) }
            reload()
            await Surfaces.update(self)
            return
        }
        let key = Self.newKey(provider)
        try await repo?.adopt(grant, profileKey: key)
        accounts.append(Self.newAccount(key: key, provider: provider, existing: accounts, tag: pendingTag, addedAtMs: Self.clock()))
        pendingTag = .personal
        runFilterMemory()
        selectedKey = key
        save()
        await fetchUnderAssertion(followsCaller: false) { _ = await $0.refresh(key, manual: true) }
        reload()
        // Reset alerts are on by default (5h If busy, Weekly Always, as on Android), so ask once, here.
        await ResetAlerts.requestPermission()
        await Surfaces.update(self)
    }

    // MARK: - Claude sign-in (PKCE, browser + pasted code)

    private var claudePending: OAuthSignIn.Pending?

    func beginClaudeSignIn() -> URL? {
        let (url, pending) = OAuthSignIn.begin(profileKey: "new")
        claudePending = pending
        return URL(string: url)
    }

    /// Returns an error sentence, or nil when the account was added.
    func completeClaudeSignIn(pasted: String) async -> String? {
        guard let pending = claudePending else { return "Start again — open the sign-in page first." }
        let (code, state) = OAuthSignIn.splitPastedCode(pasted)
        guard !code.isEmpty else { return "Paste the code Claude showed you." }
        guard state.isEmpty || state == pending.state else { return "That code is from a different sign-in — start again." }
        do {
            let response = try await api.exchangeCode(code: code, state: pending.state, verifier: pending.verifier)
            guard response.code == 200 else { return "Sign-in failed (HTTP \(response.code)) — check the code and try again." }
            guard let grant = TokenGrant.claude(body: response.body, previous: nil, nowMs: Self.clock()) else {
                return "The sign-in response was missing a token."
            }
            try await addAccount(provider: .claude, grant: grant)
            claudePending = nil
            return nil
        } catch {
            return error.localizedDescription
        }
    }

    // MARK: - Gemini sign-in (CCRM-55: Google's page in an ASWebAuthenticationSession, then a pasted 4/ code)

    private var antigravityPending: AntigravitySignIn.Pending?

    /// A fresh attempt; "Start again" calls this again, so an older page's code is refused by its state.
    func beginAntigravitySignIn() -> URL {
        let (url, pending) = AntigravitySignIn.begin()
        antigravityPending = pending
        return url
    }

    static let antigravityCodeFailed = "That code didn’t work — it may have expired or been copied wrong. Start again."
    static let antigravityOtherSignIn = "That code is for a different sign-in — start again."

    /// Returns an error sentence (rev B I4/I5), or nil when the account was added. Never logs the code or a token.
    func completeAntigravitySignIn(pasted: String) async -> String? {
        guard let pending = antigravityPending else { return "Start again — open the sign-in page first." }
        let code: String
        switch AntigravitySignIn.parsePaste(pasted, expectedState: pending.state) {
        case .code(let c): code = c
        case .otherSignIn: return Self.antigravityOtherSignIn
        case .unreadable: return Self.antigravityCodeFailed
        }
        if isDemo { return Self.antigravityCodeFailed }
        do {
            let response = try await api.exchangeAntigravityCode(code: code, verifier: pending.verifier)
            guard response.code == 200,
                  let grant = TokenGrant.antigravity(body: response.body, previous: nil, nowMs: Self.clock()),
                  !grant.credentials.refreshToken.isEmpty
            else { return Self.antigravityCodeFailed }
            let assist = try? await api.loadCodeAssist(accessToken: grant.credentials.accessToken).1
            try await addAccount(provider: .antigravity, grant: grant.withAntigravity(project: assist?.project, plan: assist?.plan))
            antigravityPending = nil
            return nil
        } catch {
            return error.localizedDescription
        }
    }

    // MARK: - ChatGPT sign-in (device code)

    enum DeviceFlow: Equatable {
        case stage(DeviceCodeStage, detail: String?)
        case code(DeviceCodeSignIn.Started)
        case done(label: String, plan: String?)
    }

    func startDeviceSignIn() async -> DeviceFlow {
        if isDemo {
            return .code(.init(deviceAuthId: "demo", userCode: "QK7M-4RDX", intervalSec: 5,
                               verifyUrl: "https://auth.openai.com/codex/device", expiresAtMs: Self.clock() + 872_000, profileKey: "new"))
        }
        do {
            let response = try await api.postDeviceUserCode()
            switch DeviceCodeSignIn.classifyStart(status: response.code, body: response.body, profileKey: "new", nowMs: Self.clock()) {
            case .success(let started): return .code(started)
            case .failure(.unavailable): return .stage(.unavailable, detail: nil)
            case .failure(let error): return .stage(.failed, detail: error.localizedDescription)
            }
        } catch {
            return .stage(.failed, detail: error.localizedDescription)
        }
    }

    /// Polls until the code is used, expires or is refused. Cancel the task to stop.
    func waitForDevice(_ started: DeviceCodeSignIn.Started) async -> DeviceFlow {
        if isDemo {
            // `-deviceStage expired|done` shows the other states; otherwise the demo waits.
            let args = ProcessInfo.processInfo.arguments
            if let i = args.firstIndex(of: "-deviceStage"), i + 1 < args.count {
                return args[i + 1] == "done" ? .done(label: "Personal", plan: "Plus") : .stage(.expired, detail: nil)
            }
            while !Task.isCancelled { try? await Task.sleep(nanoseconds: 1_000_000_000) }
        }
        while !Task.isCancelled {
            try? await Task.sleep(nanoseconds: UInt64(max(started.intervalSec, 1)) * 1_000_000_000)
            guard let response = try? await api.pollDeviceToken(deviceAuthId: started.deviceAuthId, userCode: started.userCode)
            else { continue }
            switch DeviceCodeSignIn.classifyPoll(status: response.code, body: response.body,
                                                 nowMs: Self.clock(), expiresAtMs: started.expiresAtMs) {
            case .pending: continue
            case .expired: return .stage(.expired, detail: nil)
            case .denied(let status): return .stage(.denied, detail: "HTTP \(status)")
            case .granted(let code, let verifier):
                do {
                    let exchange = try await api.exchangeDeviceGrant(authorizationCode: code, codeVerifier: verifier)
                    guard exchange.code == 200,
                          let grant = TokenGrant.chatGPT(body: exchange.body, previous: nil, nowMs: Self.clock())
                    else { return .stage(.denied, detail: "HTTP \(exchange.code)") }
                    try await addAccount(provider: .chatgpt, grant: grant)
                    // API-CONTRACT §11's name ("prolite" → "Pro 100"), never the raw code capitalised.
                    return .done(label: accounts.last?.label ?? "ChatGPT", plan: grant.plan.map(PlanNames.chatgpt))
                } catch {
                    return .stage(.failed, detail: error.localizedDescription)
                }
            }
        }
        return .stage(.expired, detail: nil)
    }
}

/// CCBG-109 (Widget Refresh Stall): one background-task assertion, ended exactly once — by the fetch finishing or by
/// its expiration handler, whichever comes first.
@MainActor
private final class BackgroundAssertion {
    var id: UIBackgroundTaskIdentifier = .invalid
    func end() {
        guard id != .invalid else { return }
        UIApplication.shared.endBackgroundTask(id)
        id = .invalid
    }
}
