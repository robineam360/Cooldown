import CooldownCore
import Foundation
import Testing

@testable import Cooldown

/// The iOS pre-release review fixes, 2026-12-05 (`design/research/2026-12-05-pre-release-review/ios.md`).
@MainActor
@Suite("Pre-release review fixes")
struct PreReleaseFixTests {

    static func face(_ key: String = "teams", pct: Double? = 42.3, weeklyPct: Double? = 18, reset: Date? = Date(timeIntervalSince1970: 1_790_003_600),
                     status: Face.Status = .fresh) -> Face {
        Face(account: Account(key: key, label: key, provider: .claude), pct: pct, pace: 40, reset: reset, runOut: nil,
             weeklyPct: weeklyPct, weeklyPace: 20, weeklyReset: Date(timeIntervalSince1970: 1_790_259_200),
             fetchedAt: Date(timeIntervalSince1970: 1_790_000_000), status: status)
    }

    // MARK: - CCBG-115 (Reload-All Budget)

    @Test("CCBG-115: no reload when what the faces show is unchanged, whatever the fetch time or a drifting reset")
    func noReloadWhenUnchanged() {
        let before = [Self.face()]
        // A new reading with the same figures, its reset a few seconds later (resets drift), fetched later.
        let after = [Face(account: before[0].account, pct: 42.4, pace: 41, reset: before[0].reset!.addingTimeInterval(3),
                          runOut: nil, weeklyPct: 18, weeklyPace: 20.5, weeklyReset: before[0].weeklyReset,
                          fetchedAt: Date(timeIntervalSince1970: 1_790_000_300), status: .fresh)]
        #expect(WidgetReload.kinds(before: before, after: after, running: WidgetKind.number).isEmpty)
    }

    @Test("CCBG-115: a changed figure or status reloads every other kind, never the running one")
    func reloadsOthersOnChange() {
        let before = [Self.face()]
        for after in [[Self.face(pct: 43.1)], [Self.face(weeklyPct: 19)],
                      [Self.face(status: .signIn)], [Self.face(reset: nil)], [Self.face(), Self.face("other")]] {
            let kinds = WidgetReload.kinds(before: before, after: after, running: WidgetKind.overview)
            #expect(Set(kinds) == Set(WidgetKind.all).subtracting([WidgetKind.overview]))
        }
        // "As of" going away (a stale reading made fresh) is a shown change too.
        #expect(!WidgetReload.kinds(before: [Self.face(status: .aging)], after: [Self.face()], running: WidgetKind.lock).isEmpty)
    }

    // MARK: - CCBG-116 (False Reset Frame)

    /// A Weekly-led row (every row since CCRM-103): Weekly 61% resetting at `weekly`, the 5h companion 87% at `five`.
    static func row(_ label: String = "Teams", weekly: Date?, five: Date?, noFive: Bool = false) -> CooldownActivityAttributes.Row {
        var row = CooldownActivityAttributes.Row(face(label))
        row.label = label
        row.weeklyLeads = true
        row.pct = 61
        row.reset = weekly
        row.weeklyPct = noFive ? nil : 87
        row.fiveReset = noFive ? nil : five
        row.noFive = noFive ? true : nil
        return row
    }

    @Test("CCBG-116: rows that went with nothing reset (a group with no window running, an account removed) end at once")
    func noFrameWithoutReset() {
        let now = Date()
        let future = now.addingTimeInterval(3_600)
        #expect(CooldownActivityAttributes.ended(after: [Self.row(weekly: future, five: future)], now: now) == nil)
        #expect(CooldownActivityAttributes.ended(after: [], now: now) == nil)
    }

    @Test("CCBG-116: a 5h that reset names the 5h, with the 5h's last reading as the peak")
    func fiveHourFrame() throws {
        let now = Date()
        let ended = try #require(CooldownActivityAttributes.ended(
            after: [Self.row(weekly: now.addingTimeInterval(86_400), five: now.addingTimeInterval(-30))], now: now))
        #expect(ended.windowName == "5h")
        #expect(ended.peak == 87)
        #expect(ended.label == "Teams")
    }

    @Test("CCBG-116: a plan with no 5h whose Weekly reset says Weekly, never 5h (CCRM-121 (No 5h Hidden))")
    func weeklyFrameOnNoFiveHourPlan() throws {
        let now = Date()
        let ended = try #require(CooldownActivityAttributes.ended(
            after: [Self.row("ChatGPT", weekly: now.addingTimeInterval(-30), five: nil, noFive: true)], now: now))
        #expect(ended.windowName == "Weekly")
        #expect(ended.peak == 61)
        #expect(ended.label == "ChatGPT")
    }

    @Test("CCBG-116: of several resets the latest is named; a frame written before the field still reads 5h")
    func latestResetAndOldState() throws {
        let now = Date()
        let rows = [Self.row("Teams", weekly: now.addingTimeInterval(86_400), five: now.addingTimeInterval(-600)),
                    Self.row("Work", weekly: now.addingTimeInterval(-20), five: now.addingTimeInterval(7_200))]
        let ended = try #require(CooldownActivityAttributes.ended(after: rows, now: now))
        #expect(ended.label == "Work")
        #expect(ended.windowName == "Weekly")
        let old = try JSONDecoder().decode(CooldownActivityAttributes.Ended.self,
                                           from: Data(#"{"label":"Teams","provider":"claude","peak":87}"#.utf8))
        #expect(old.windowName == "5h")
    }

    // MARK: - CCBG-117 (Sheet Swap)

    @Test("CCBG-117: while a sign-in sheet is up, a Settings, account or summary link is dropped")
    func linksDroppedDuringSignIn() throws {
        let model = AppModel(demo: .standard)
        let before = model.selectedKey
        let other = try #require(model.accounts.first { $0.key != before })
        model.signInShowing = true
        model.open(.settingsAccounts)
        #expect(!model.settingsRequested)
        model.open(.account(other.key))
        model.open(.summary)
        #expect(model.selectedKey == before)
        #expect(!model.oneTimeAll)
        // Once the sheet is gone, links work again.
        model.signInShowing = false
        model.open(.account(other.key))
        #expect(model.selectedKey == other.key)
        model.open(.settingsAccounts)
        #expect(model.settingsRequested)
    }

    // MARK: - CCBG-119 (Forget Race)

    @Test("CCBG-119: a new account's key is <provider>-<8 lowercase hex>, different at every sign-in")
    func newKeyRule() {
        for provider in [Provider.claude, .chatgpt, .antigravity] {
            let keys = (0..<200).map { _ in AppModel.newKey(provider) }
            #expect(Set(keys).count == keys.count)
            for key in keys {
                let hex = key.dropFirst(provider.rawValue.count + 1)
                #expect(key.hasPrefix("\(provider.rawValue)-"))
                #expect(hex.count == 8 && hex.allSatisfy { "0123456789abcdef".contains($0) })
            }
        }
    }

    @Test("CCBG-119: a removal whose save reached the disk lets the credentials go; one that failed returns the disk's list")
    func removalPersistedBeforeForget() throws {
        let dir = FileManager.default.temporaryDirectory.appending(path: "cooldown-accounts-\(UUID().uuidString)")
        let store = AccountsStore(storage: Storage(directory: dir))
        let a = Account(key: "claude-0000000a", label: "Claude", provider: .claude)
        let b = Account(key: "chatgpt-0000000b", label: "ChatGPT", provider: .chatgpt)
        store.save([a, b])
        store.save([b])
        #expect(store.removalNotSaved(a.key) == nil)
        // A write that fails (here the temp file's path is taken by a folder): `writeAtomically` swallows it.
        store.save([a, b])
        try FileManager.default.createDirectory(at: store.file.appendingPathExtension("tmp"), withIntermediateDirectories: true)
        store.save([b])
        #expect(store.removalNotSaved(a.key) == [a, b])
    }

    @Test("CCBG-117: only the three sign-in sheets hold a sign-in")
    func signInSheets() {
        let signIn = [Sheet.claudeSignIn, .chatGPTSignIn, .geminiSignIn].map(\.isSignIn)
        let others = [Sheet.settings, .addAccount, .layout, .share, .snapshot].map(\.isSignIn)
        #expect(signIn == [true, true, true])
        #expect(others == [false, false, false, false, false])
    }
}
