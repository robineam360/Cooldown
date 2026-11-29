import CooldownCore
import SwiftUI
import Testing
import WidgetKit

@testable import Cooldown

/// CCRM-123 (Widget Group Filter), `design/2026-11-29-beta-feedback-wireframes.html` §3c: the Overview's Accounts
/// parameter (All · Personal · Work, default All), the filter before the grid plan, the empty group's face (no fall back
/// to All, Q8), the corner glyph only when filtered (Q9), and the renders (to SHOT_DIR when set; the captures live in
/// design/research/2026-11-29-ccrm123/ios/).
@MainActor
@Suite("CCRM-123 Overview group filter", .serialized)
struct WidgetGroupFilterTests {
    let r = SurfaceRenderTests()

    /// In your order: Teams (Work), Personal, ChatGPT (Personal, no 5h), Gemini (Work).
    var teams: Face { r.face("Teams", .claude, pct: 34, pace: 53, minutes: 140, weeklyPct: 52, weeklyPace: 20, tag: .work) }
    var personal: Face { r.face("Personal", .claude, pct: 12, pace: 60, minutes: 195, weeklyPct: 50, weeklyPace: 70, tag: .personal) }
    var chatgpt: Face { r.face("ChatGPT", .chatgpt, pct: nil, pace: nil, weeklyPct: 31, weeklyPace: 80, weeklyOnly: true, tag: .personal) }
    var gemini: Face { r.face("Gemini", .antigravity, pct: 40, pace: 30, minutes: 210, weeklyPct: 61, weeklyPace: 50, tag: .work) }
    var all: [Face] { [teams, personal, chatgpt, gemini] }

    func labels(_ content: OverviewGroup.Content) -> [String] {
        switch content {
        case .noAccounts: ["<no accounts>"]
        case .groupEmpty(let tag): ["<\(tag.rawValue) empty>"]
        case .faces(let faces): faces.map(\.account.label)
        }
    }

    // MARK: - Rules

    @Test("the group narrows the accounts, your order kept")
    func filter() {
        #expect(labels(OverviewGroup.content(all, group: .all)) == ["Teams", "Personal", "ChatGPT", "Gemini"])
        #expect(labels(OverviewGroup.content(all, group: .work)) == ["Teams", "Gemini"])
        #expect(labels(OverviewGroup.content(all, group: .personal)) == ["Personal", "ChatGPT"])
        #expect(labels(OverviewGroup.content([teams], group: .work)) == ["Teams"], "a group of one (Medium draws the Strip)")
    }

    @Test("an emptied group is the empty face, never a fall back to All; no accounts at all is the no-accounts face")
    func emptyGroup() {
        #expect(OverviewGroup.content([personal, chatgpt], group: .work) == .groupEmpty(.work))
        #expect(OverviewGroup.content([teams], group: .personal) == .groupEmpty(.personal), "one account, the other group")
        #expect(OverviewGroup.content([], group: .work) == .noAccounts)
        #expect(OverviewGroup.content([], group: .all) == .noAccounts)
        #expect(OverviewGroup.url([personal], group: .work) == DeepLink.settingsAccounts, "the tap opens Settings › Accounts")
        #expect(OverviewGroup.url(all, group: .work) == nil && OverviewGroup.url(all, group: .all) == nil)
        #expect(DeepLink.route(from: DeepLink.settingsAccounts) == .settingsAccounts)
    }

    @Test("default All: a new Overview's query answers All, and a placed one (nothing stored) reads as All")
    func defaultAll() async {
        #expect(await AccountGroupQuery().defaultResult()?.id == SummaryFilter.all.rawValue)
        #expect(OverviewWidgetIntent().filter == .all)
        #expect(FaceEntry(date: .now, faces: all, key: nil).group == .all)
        #expect(OverviewGroup.content(all, group: OverviewWidgetIntent().filter) == .faces(all))
    }

    @Test("the options: a group no account carries says \"No accounts yet\" and can still be chosen; All never does")
    func options() {
        let personalOnly = AccountGroupEntity.options(tags: [.personal, .personal])
        #expect(personalOnly.map(\.id) == ["all", "personal", "work"])
        #expect(personalOnly.map(\.empty) == [false, false, true])
        #expect(AccountGroupEntity.options(tags: []).map(\.empty) == [false, true, true])
        #expect(AccountGroupEntity.options(tags: [.work, .personal]).allSatisfy { !$0.empty })
        #expect(AccountGroupEntity(id: "work").filter == .work && AccountGroupEntity(id: "bogus").filter == .all)
    }

    @Test("the corner glyph only when filtered: never on All, never on the empty face or with no accounts")
    func glyph() {
        #expect(OverviewGroup.mark(all, group: .all) == nil)
        #expect(OverviewGroup.mark(all, group: .work) == .work)
        #expect(OverviewGroup.mark(all, group: .personal) == .personal)
        #expect(OverviewGroup.mark([personal], group: .work) == nil)
        #expect(OverviewGroup.mark([], group: .work) == nil)
        #expect(OverviewGroup.symbol(.work) == "briefcase" && OverviewGroup.symbol(.personal) == "person")
    }

    @Test("the empty face's link opens Settings: the model asks for the sheet")
    func settingsLink() {
        let model = AppModel(demo: .standard)
        #expect(!model.settingsRequested)
        model.open(.settingsAccounts)
        #expect(model.settingsRequested)
    }

    // MARK: - Renders

    /// As `SurfaceRenderTests.save`, with the background `WidgetFrame` draws: the card colour and, when filtered, the
    /// glyph centred 11 pt from the top and leading edges (in the 16 pt system margin).
    func save<V: View>(_ name: String, _ view: V, width: CGFloat, height: CGFloat, scheme: ColorScheme, mark: AccountTag?) {
        let palette = Palette.current(scheme)
        let framed = view
            .padding(16)
            .frame(width: width, height: height)
            .background {
                ZStack(alignment: .topLeading) {
                    palette.card
                    if let mark { GroupMark(tag: mark, colour: palette.sub) }
                }
                .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
            }
            .environment(\.palette, palette)
            .environment(\.colorScheme, scheme)
        let renderer = ImageRenderer(content: framed)
        renderer.scale = 2
        let image = renderer.uiImage
        #expect(image != nil, "\(name) did not render")
        if let dir = ProcessInfo.processInfo.environment["SHOT_DIR"], let png = image?.pngData() {
            try? png.write(to: URL(fileURLWithPath: dir).appendingPathComponent("\(name).png"))
        }
    }

    @Test("render: Overview Medium, Large and Extra Large — All, Work, emptied Work, Work of one — dark and light")
    func renders() {
        let sizes: [(String, WidgetFamily, CGFloat, CGFloat)] = [
            ("medium", .systemMedium, 338, 158), ("large", .systemLarge, 338, 354), ("xl", .systemExtraLarge, 724, 346),
        ]
        let cases: [(String, [Face], SummaryFilter)] = [
            ("all", all, .all), ("work", all, .work), ("work-empty", [personal, chatgpt], .work), ("work-one", [teams, personal], .work),
        ]
        for scheme in [ColorScheme.dark, .light] {
            let t = scheme == .dark ? "dark" : "light"
            for (size, family, w, h) in sizes {
                for (name, faces, group) in cases {
                    let entry = FaceEntry(date: r.now, faces: faces, key: nil, group: group)
                    save("ccrm123-ov-\(size)-\(name)-\(t)", OverviewFace(entry: entry, familyOverride: family),
                         width: w, height: h, scheme: scheme, mark: OverviewGroup.mark(faces, group: group))
                }
            }
        }
    }
}
