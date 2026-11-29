import CooldownCore
import SwiftUI
import Testing

@testable import Cooldown

/// CCRM-122 (Third Account) and CCRM-124 (Tap to All), `design/2026-11-29-beta-feedback-wireframes.html` rev C §2d, §2e
/// and §4b, iOS cells: the Live Activity's accounts (group × Summary order × count, re-ranked on every update; an empty
/// group ends it and it starts again once the group has accounts), the stored defaults, the deep links (a ring → its
/// account; the rest → the All tab with All selected, the remembered filter not rewritten), and the renders (to SHOT_DIR
/// when set; the captures live in design/research/2026-11-29-ccrm122/ios/).
@MainActor
@Suite("CCRM-122/124 Live Activity group and taps", .serialized)
struct ThirdAccountTests {
    let r = SurfaceRenderTests()

    /// §2a′'s sample, in your order: Teams (Work), Personal, ChatGPT (Personal, no 5h), Gemini (Work).
    var teams: Face { r.face("Teams", .claude, pct: 34, pace: 53, minutes: 140, weeklyPct: 52, weeklyPace: 20, tag: .work) }
    var personal: Face { r.face("Personal", .claude, pct: 12, pace: 60, minutes: 195, weeklyPct: 50, weeklyPace: 70, tag: .personal) }
    var chatgpt: Face { r.face("ChatGPT", .chatgpt, pct: nil, pace: nil, weeklyPct: 31, weeklyPace: 80, weeklyOnly: true, tag: .personal) }
    var gemini: Face { r.face("Gemini", .antigravity, pct: 40, pace: 30, minutes: 210, weeklyPct: 61, weeklyPace: 50, tag: .work) }
    var all: [Face] { [teams, personal, chatgpt, gemini] }

    func labels(_ plan: LiveActivities.Plan) -> [String] {
        guard case .rows(let rows) = plan else { return ["<group empty>"] }
        return rows.map(\.label)
    }

    // MARK: - Selection

    @Test("group × order × count: the group's accounts in the Summary's ranking, the first `count`")
    func selection() {
        #expect(labels(LiveActivities.plan(all, group: .all, order: .yours, count: 3)) == ["Teams", "Personal", "ChatGPT"])
        #expect(labels(LiveActivities.plan(all, group: .all, order: .used, count: 3)) == ["Gemini", "Teams", "Personal"])
        #expect(labels(LiveActivities.plan(all, group: .all, order: .room, count: 3)) == ["ChatGPT", "Personal", "Gemini"])
        #expect(labels(LiveActivities.plan(all, group: .all, order: .used, count: 2)) == ["Gemini", "Teams"])
        #expect(labels(LiveActivities.plan(all, group: .all, order: .used, count: 1)) == ["Gemini"])
        #expect(labels(LiveActivities.plan(all, group: .work, order: .yours, count: 3)) == ["Teams", "Gemini"], "a group of two shows two")
        #expect(labels(LiveActivities.plan(all, group: .work, order: .used, count: 3)) == ["Gemini", "Teams"])
        #expect(labels(LiveActivities.plan(all, group: .personal, order: .room, count: 2)) == ["ChatGPT", "Personal"])
    }

    @Test("the rows are the top rows of the Summary under the same filter and order — one ranking, not a copy")
    func sameAsSummary() {
        let now = r.now.ms
        for group in SummaryFilter.allCases {
            for order in SummaryOrder.allCases {
                let shown = all.filter { group.tag == nil || $0.account.accountTag == group.tag }
                let summary = SummaryEntry.build(accounts: shown.map(\.account),
                                                 faces: Dictionary(uniqueKeysWithValues: shown.map { ($0.account.key, $0) }),
                                                 plans: [:], histories: [:], nowMs: now, order: order)
                #expect(labels(LiveActivities.plan(all, group: group, order: order, count: 3, nowMs: now))
                        == Array(summary.prefix(3).map(\.account.label)), "\(group) · \(order)")
            }
        }
    }

    @Test("one account: the group controls are hidden, so a stored group is ignored — Work with only a Personal account still shows it")
    func oneAccount() {
        for group in [SummaryFilter.all, .work] {
            #expect(labels(LiveActivities.plan([teams], group: group, order: .used, count: 3)) == ["Teams"], "\(group)")
        }
        #expect(labels(LiveActivities.plan([personal], group: .work, order: .used, count: 3)) == [personal.account.label], "Work + one Personal")
        #expect(LiveActivities.plan([personal, idle("Home", tag: .personal)], group: .work, order: .used, count: 3) == .groupEmpty,
                "two accounts, none Work")
        #expect(labels(LiveActivities.plan([teams, personal], group: .work, order: .used, count: 3)) == ["Teams"], "a group of one")
        #expect(LockPanel.bodyURL([.init(teams)]) == DeepLink.account(teams.account.key))
    }

    /// An account with nothing to draw: no window running and no sign-in to fix.
    func idle(_ label: String, tag: AccountTag) -> Face {
        Face(account: Account(key: "idle-\(label)", label: label, provider: .claude, tag: tag.rawValue), pct: nil, pace: nil,
             reset: nil, runOut: nil, weeklyPct: nil, weeklyPace: nil, weeklyReset: nil, fetchedAt: r.now, status: .noData)
    }

    @Test("eligibility before the count: an ineligible top account never takes the only slot; none eligible → no rows, back when one is")
    func eligibility() {
        let quiet = idle("Quiet", tag: .work)
        // Your order puts Quiet first; with How many 1 the slot goes to the first eligible account, not to nobody.
        #expect(labels(LiveActivities.plan([quiet, teams, gemini], group: .work, order: .yours, count: 1)) == ["Teams"])
        #expect(labels(LiveActivities.plan([quiet, teams, gemini], group: .all, order: .yours, count: 2)) == ["Teams", "Gemini"])
        // Zero eligible: rows([]) — the activity ends (the group is not empty, so it is not groupEmpty) …
        #expect(LiveActivities.plan([quiet, idle("Still", tag: .work)], group: .work, order: .yours, count: 2) == .rows([]))
        // … and starts again at the first update where one is eligible.
        #expect(labels(LiveActivities.plan([quiet, teams], group: .work, order: .yours, count: 2)) == ["Teams"])
    }

    @Test("empty group: no Live Activity; one → empty → one, the stored group kept throughout")
    func emptyGroupCycle() {
        // Work holds one account; retagging it Personal empties the group; tagging it Work again brings the panel back.
        let one = [r.face("Teams", .claude, pct: 34, pace: 53, weeklyPct: 52, weeklyPace: 20, tag: .work), personal]
        let none = [r.face("Teams", .claude, pct: 34, pace: 53, weeklyPct: 52, weeklyPace: 20, tag: .personal), personal]
        #expect(labels(LiveActivities.plan(one, group: .work, order: .yours, count: 2)) == ["Teams"])
        #expect(LiveActivities.plan(none, group: .work, order: .yours, count: 2) == .groupEmpty)
        #expect(labels(LiveActivities.plan(one, group: .work, order: .yours, count: 2)) == ["Teams"])
        #expect(LockScreenRows.footer(enabled: true, gated: true, group: .work, tags: none.map(\.account.accountTag))
                == "No Work accounts, so nothing shows on the Lock Screen. Tag one in Accounts, or choose another group.")
        #expect(LockScreenRows.footer(enabled: true, gated: true, group: .work, tags: one.map(\.account.accountTag)) == LockScreenRows.shownFooter)
    }

    @Test("defaults: group All; count settled once — fresh install 1, existing 2, or 1 from exactly one v2.0 pick; picks never rewritten")
    func defaults() {
        SampleStore.begin()   // the sample's copy of the settings: the user's own are never written
        defer { SampleStore.end() }
        let d = Prefs.defaults
        func clear() { for key in ["liveActivityGroup", "liveActivityCount", "liveActivity.keys"] { d.removeObject(forKey: key) } }
        clear()
        #expect(Prefs.liveActivityGroup == .all && Prefs.liveActivityCount == 1, "fresh install, before the settle")
        #expect(d.object(forKey: "liveActivityCount") == nil && d.object(forKey: "liveActivityGroup") == nil, "nothing written at read")
        Prefs.settleLiveActivityCount(hadAccountsBefore: false)
        #expect(Prefs.liveActivityCount == 1, "fresh install")
        Prefs.settleLiveActivityCount(hadAccountsBefore: true)
        #expect(Prefs.liveActivityCount == 1, "settled once: a later launch never changes it")

        clear()
        Prefs.settleLiveActivityCount(hadAccountsBefore: true)
        #expect(Prefs.liveActivityCount == 2, "existing install that never picked: it showed two rows")

        clear()
        d.set(["teams"], forKey: "liveActivity.keys")
        #expect(Prefs.liveActivityCount == 1, "one pick, before the settle")
        Prefs.settleLiveActivityCount(hadAccountsBefore: true)
        #expect(Prefs.liveActivityCount == 1, "exactly one pick")

        clear()
        d.set(["teams", "personal"], forKey: "liveActivity.keys")
        #expect(Prefs.liveActivityCount == 2, "two picks, before the settle")
        Prefs.settleLiveActivityCount(hadAccountsBefore: true)
        #expect(Prefs.liveActivityCount == 2, "two picks")

        Prefs.liveActivityCount = 3
        Prefs.liveActivityGroup = .work
        Prefs.settleLiveActivityCount(hadAccountsBefore: true)
        #expect(Prefs.liveActivityCount == 3 && Prefs.liveActivityGroup == .work, "a chosen count is never touched")
        #expect(d.stringArray(forKey: "liveActivity.keys") == ["teams", "personal"], "the old picks stay as stored")
    }

    // MARK: - Taps (CCRM-124)

    @Test("links: cooldown://account/<key> → that account, cooldown://summary → All; anything else ignored")
    func routes() throws {
        #expect(DeepLink.route(from: DeepLink.account("claude-1a2b")) == .account("claude-1a2b"))
        #expect(DeepLink.route(from: DeepLink.summary) == .summary)
        #expect(DeepLink.route(from: try #require(URL(string: "cooldown://elsewhere"))) == nil)
        #expect(DeepLink.route(from: try #require(URL(string: "https://summary"))) == nil)
        #expect(DeepLink.key(from: DeepLink.account("teams")) == "teams" && DeepLink.key(from: DeepLink.summary) == nil)
    }

    @Test("the panel body and the Island's single target: All with two or more rows, the account with one")
    func bodyTargets() {
        #expect(LockPanel.bodyURL([.init(teams), .init(personal)]) == DeepLink.summary)
        #expect(LockPanel.bodyURL([.init(teams), .init(personal), .init(gemini)]) == DeepLink.summary)
        #expect(LockPanel.bodyURL([.init(teams)]) == DeepLink.account(teams.account.key))
        #expect(LockPanel.bodyURL([]) == nil)
    }

    @Test("one shown account: the whole activity and the Island (compact and expanded) open that account; the ring is no Link")
    func oneRowTargets() {
        let one: [CooldownActivityAttributes.Row] = [.init(teams)]
        #expect(LockPanel.bodyURL(one) == DeepLink.account(teams.account.key))
        #expect(!LockPanel.ringLinks(one), "the expanded Island's ring opens the account through the activity's URL")
        let two: [CooldownActivityAttributes.Row] = [.init(teams), .init(personal)]
        #expect(LockPanel.ringLinks(two) && LockPanel.bodyURL(two) == DeepLink.summary, "two: ring → #1, the rest → All")
        // A count of 2 with one eligible account is one shown account: the account, not All.
        let plan = LiveActivities.plan([idle("Quiet", tag: .work), teams], group: .all, order: .yours, count: 2)
        guard case .rows(let rows) = plan else { Issue.record("expected rows"); return }
        #expect(rows.count == 1 && LockPanel.bodyURL(rows) == DeepLink.account(teams.account.key) && !LockPanel.ringLinks(rows))
    }

    @Test("the body tap opens All with All selected for that visit; the remembered filter is not rewritten")
    func oneTimeAll() throws {
        SampleStore.begin()
        defer { SampleStore.end() }
        let model = AppModel(demo: .standard)
        model.accounts = [Account(key: "teams", label: "Teams", provider: .claude, tag: "work"),
                          Account(key: "personal", label: "Personal", provider: .claude, tag: "personal")]
        Prefs.summaryFilter = "work"
        model.selectedKey = "personal"
        model.open(.summary)
        #expect(model.selectedKey == AppModel.summaryKey && model.oneTimeAll)
        #expect(model.summaryFilterInForce == "all")
        #expect(SummaryEntry.current(model: model, filter: model.summaryFilterInForce, order: .yours).resolved.filter == .all)
        #expect(Prefs.summaryFilter == "work", "summaryFilter still reads work")
        // Leaving the All tab ends the visit: the next ordinary visit shows the remembered filter again.
        model.selectedKey = "teams"
        #expect(!model.oneTimeAll && model.summaryFilterInForce == "work")
        model.selectedKey = AppModel.summaryKey
        #expect(model.summaryFilterInForce == "work")
        // A segment tapped during the visit is an ordinary choice, remembered as always.
        model.open(.summary)
        model.chooseSummaryFilter(.personal)
        #expect(!model.oneTimeAll && Prefs.summaryFilter == "personal" && model.summaryFilterInForce == "personal")
        // A ring opens its account.
        model.open(.account("teams"))
        #expect(model.selectedKey == "teams" && !model.oneTimeAll)
        // Fewer than two accounts: no Summary, so the first account.
        model.accounts = [Account(key: "teams", label: "Teams", provider: .claude)]
        model.open(.summary)
        #expect(model.selectedKey == "teams" && !model.oneTimeAll)
    }

    // MARK: - Renders

    func panel(_ rows: [Face]) -> some View {
        LockPanel(state: .init(rows: rows.map { .init($0.lead(for: .notification)) }, ended: nil))
            .environment(\.palette, .dark).environment(\.colorScheme, .dark)
    }

    func saveLA(_ name: String, _ rows: [Face], width: CGFloat = 361) {
        // The Live Activity is always drawn dark; 146 pt is the three-row panel, the frame leaves the save's 16 pt margin.
        r.save(name, panel(rows), width: width + 32, height: 160 + 32, scheme: .dark, background: Color(hex: 0x1C1C1E))
    }

    @Test("render: the Live Activity with one, two and three rows, a no-5h row, the states, the narrow width")
    func renderPanel() {
        saveLA("ccrm122-la-one", [gemini])
        saveLA("ccrm122-la-two", [teams, gemini])
        saveLA("ccrm122-la-three", [gemini, teams, personal])
        saveLA("ccrm122-la-three-no5h", [teams, chatgpt, gemini])
        let sign = r.face("Product", .claude, pct: 26, pace: 68, status: .signIn)
        let spent = r.face("Studio", .claude, pct: 20, pace: 40, weeklyPct: 100, weeklyPace: 70)
        let stale = r.face("Side", .claude, pct: 26, pace: 68, status: .stale, fetchedMinutesAgo: 420)
        saveLA("ccrm122-la-three-states", [sign, spent, stale])
        let long = r.face("Personal Max 20x", .claude, pct: 34, pace: 53, minutes: 140, weeklyPct: 52, weeklyPace: 20)
        saveLA("ccrm122-la-three-narrow", [long, personal, gemini], width: 343)
        saveLA("ccrm122-la-three-ipad", [gemini, teams, personal], width: 400)
    }

    /// §2e as the Settings section reads (a List cannot be drawn by `ImageRenderer`, so the same rows in a card).
    func settings(group: SummaryFilter, order: SummaryOrder, count: Int, tags: [AccountTag], notice: SummaryFilter? = nil,
                  scheme: ColorScheme) -> some View {
        let p = Palette.current(scheme)
        return VStack(alignment: .leading, spacing: 6) {
            Text("LOCK SCREEN").font(.system(size: 12)).foregroundStyle(p.sub).padding(.horizontal, 16)
            VStack(alignment: .leading, spacing: 0) {
                HStack { Text("Live Activity"); Spacer(); Capsule().fill(Color.green).frame(width: 51, height: 31) }.frame(minHeight: 44)
                Divider()
                VStack(alignment: .leading, spacing: 0) {
                    LockScreenRows(group: group, order: order, count: count, tags: tags, previewNotice: notice)
                }
            }
            .font(.system(size: 16))
            .padding(.horizontal, 16)
            .background(p.card, in: RoundedRectangle(cornerRadius: 10))
            Text(LockScreenRows.footer(enabled: true, gated: true, group: group, tags: tags))
                .font(.system(size: 12)).foregroundStyle(p.sub).padding(.horizontal, 16)
        }
        .foregroundStyle(p.ink)
    }

    @Test("render: Settings › Lock Screen — the default, Work · most used · 3, a dimmed group with its note, the stored group empty")
    func renderSettings() {
        let mixed: [AccountTag] = [.work, .personal, .personal, .work]
        let personalOnly: [AccountTag] = [.personal, .personal]
        for scheme in [ColorScheme.light, .dark] {
            let t = scheme == .dark ? "dark" : "light"
            let bg = Palette.current(scheme).bg
            r.save("ccrm122-settings-default-\(t)", settings(group: .all, order: .yours, count: 2, tags: mixed, scheme: scheme),
                   width: 393, height: 300, scheme: scheme, background: bg)
            r.save("ccrm122-settings-work-used-3-\(t)", settings(group: .work, order: .used, count: 3, tags: mixed, scheme: scheme),
                   width: 393, height: 300, scheme: scheme, background: bg)
            r.save("ccrm122-settings-dimmed-note-\(t)", settings(group: .all, order: .yours, count: 2, tags: personalOnly,
                                                                 notice: .work, scheme: scheme),
                   width: 393, height: 320, scheme: scheme, background: bg)
            r.save("ccrm122-settings-group-empty-\(t)", settings(group: .work, order: .yours, count: 2, tags: personalOnly, scheme: scheme),
                   width: 393, height: 300, scheme: scheme, background: bg)
        }
    }
}
