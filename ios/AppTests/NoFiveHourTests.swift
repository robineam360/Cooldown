import CooldownCore
import SwiftUI
import Testing
import WidgetKit

@testable import Cooldown

/// CCRM-121 (No 5h Hidden), `design/2026-11-29-beta-feedback-wireframes.html` §1 rev C, iOS cells: a plan with no
/// 5-hour window shows no 5h shape — no ring, no cross, no slot, no 5h-only control — while an account with no reading
/// keeps its ring and "—". The rule, VoiceOver's copy, and the changed faces rendered dark and light (to SHOT_DIR when
/// set; the captures live in design/research/2026-11-29-ccrm121/ios/).
@MainActor
@Suite("CCRM-121 no 5h hidden", .serialized)
struct NoFiveHourTests {
    let r = SurfaceRenderTests()
    var now: Date { r.now }

    var teams: Face { r.face("Teams", .claude, pct: 34, pace: 53, minutes: 140, weeklyPct: 52, weeklyPace: 39) }
    var personal: Face { r.face("Personal", .claude, pct: 12, pace: 60, minutes: 195, weeklyPct: 50, weeklyPace: 68) }
    var chatgpt: Face { r.face("ChatGPT", .chatgpt, pct: nil, pace: nil, weeklyPct: 31, weeklyPace: 44, weeklyOnly: true) }
    var side: Face { r.face("Side", .chatgpt, pct: nil, pace: nil, weeklyPct: 8, weeklyPace: 20, weeklyOnly: true) }

    func entries(_ faces: [Face]) -> [SummaryEntry] {
        SummaryEntry.build(accounts: faces.map(\.account), faces: Dictionary(uniqueKeysWithValues: faces.map { ($0.account.key, $0) }),
                           plans: Dictionary(uniqueKeysWithValues: faces.map { ($0.account.key, $0.account.provider == .chatgpt ? "Plus" : "Max") }),
                           histories: [:], nowMs: now.ms, order: .yours)
    }

    // MARK: - The rule

    @Test("the plan's fact decides: a reading with no 5h hides the 5h; no reading, or a reading with a 5h, keeps it")
    func planHasFive() {
        let week = UsageWindow(percent: 31, resetsAtMs: now.ms + 86_400_000, serverSeverity: nil)
        let five = UsageWindow(percent: 34, resetsAtMs: now.ms + 3_600_000, serverSeverity: nil)
        #expect(!NoFiveHour.planHasFive(UsageData(session: nil, weekly: week, modelCaps: [], credits: nil)))
        #expect(NoFiveHour.planHasFive(UsageData(session: five, weekly: week, modelCaps: [], credits: nil)))
        #expect(NoFiveHour.planHasFive(nil), "no reading yet: the Headline control and the 5h alert row stay")
    }

    @Test("Summary and snapshot rows: a ring unless the plan has no 5h; an unread row keeps its ring")
    func rowRing() {
        for group in [SummaryRank.Group.eligible, .held, .spent] {
            #expect(NoFiveHour.rowShowsRing(group: group, hasSession: true))
            #expect(!NoFiveHour.rowShowsRing(group: group, hasSession: false), "\(group): no 5h, no ring")
        }
        #expect(NoFiveHour.rowShowsRing(group: .noReading, hasSession: false), "unread: the track and \"—\"")
        let list = entries([teams, chatgpt, personal])
        #expect(list.map { NoFiveHour.rowShowsRing(group: $0.group, hasSession: $0.hasSession) } == [true, false, true])
    }

    @Test("the faces carry no 5h for a no-5h plan, and one for an unread account")
    func faces() {
        #expect(chatgpt.grammar.fiveHour == nil, "the Overview tile and Mini draw no ring")
        #expect(CooldownActivityAttributes.Row(chatgpt).five == nil, "the Live Activity row draws no ring and no slot")
        #expect(teams.grammar.fiveHour != nil && CooldownActivityAttributes.Row(teams).five != nil)
        let unread = Face(account: Account(key: "u", label: "Product", provider: .claude), pct: nil, pace: nil, reset: nil, runOut: nil,
                          weeklyPct: nil, weeklyPace: nil, weeklyReset: nil, fetchedAt: nil, status: .noData)
        #expect(unread.grammar.fiveHour != nil, "no reading keeps the ring (\"—\")")
    }

    @Test("VoiceOver: the ring speaks only for a 5h; nothing says \"No 5-hour window\"")
    func spoken() {
        #expect(GrammarRing.spoken(34) == "5-hour window, 34 percent")
        #expect(GrammarRing.spoken(nil) == "5-hour window, no reading")
    }

    // MARK: - Renders, dark and light

    @Test("render: tile, Summary, snapshot, Overview tile and Mini, Live Activity — no 5h beside a 5h, dark and light")
    func renders() throws {
        let all = entries([teams, chatgpt, personal])
        let flush = entries([chatgpt, side])
        let accent = { (f: Face, s: ColorScheme) in f.account.accent(s) }
        for scheme in [ColorScheme.dark, .light] {
            let t = scheme == .dark ? "dark" : "light"
            let bg: Color? = scheme == .dark ? .black : nil
            // §1b: the tile with no ring (the Weekly bar spans the card), beside a 5h tile.
            r.save("ccrm121-tile-no5h-\(t)", AccountTile(weekly: try #require(chatgpt.weekly), five: nil, accent: accent(chatgpt, scheme),
                                                         open: .constant(false)),
                   width: 360, height: 170, scheme: scheme, background: bg)
            r.save("ccrm121-tile-5h-\(t)", AccountTile(weekly: try #require(teams.weekly), five: try #require(teams.session),
                                                       accent: accent(teams, scheme), open: .constant(false)),
                   width: 360, height: 190, scheme: scheme, background: bg)
            // §1c: the Summary — ChatGPT's row closes up; a list of no-5h rows only is flush.
            r.save("ccrm121-summary-mixed-\(t)", SummaryList(entries: all, nowMs: now.ms).environment(\.menusAsLabels, true),
                   width: 360, height: 400, scheme: scheme, background: bg)
            r.save("ccrm121-summary-flush-\(t)", SummaryList(entries: flush, nowMs: now.ms).environment(\.menusAsLabels, true),
                   width: 360, height: 280, scheme: scheme, background: bg)
            // §1c: the Summary snapshot rows.
            let palette = Palette.current(scheme)
            let card = SummarySnapshotView(entries: all, title: "All accounts", orderName: "your order", asOfMs: now.ms - 120_000,
                                           nowMs: now.ms, layers: MapLayers())
            let renderer = ImageRenderer(content: card.environment(\.palette, palette).environment(\.colorScheme, scheme))
            renderer.scale = 3
            let image = renderer.uiImage
            #expect(image != nil)
            if let dir = ProcessInfo.processInfo.environment["SHOT_DIR"], let png = image?.pngData() {
                try? png.write(to: URL(fileURLWithPath: dir).appendingPathComponent("ccrm121-snapshot-\(t).png"))
            }
            // §1d: the Overview T3 tile (Large, one account) and the Medium's Mini rows.
            r.save("ccrm121-ov-large-no5h-\(t)", OverviewFace(entry: FaceEntry(date: now, faces: [chatgpt], key: nil), familyOverride: .systemLarge),
                   width: 346, height: 346, scheme: scheme)
            r.save("ccrm121-ov-large-regular-\(t)", OverviewFace(entry: FaceEntry(date: now, faces: [teams, chatgpt], key: nil),
                                                                 familyOverride: .systemLarge),
                   width: 346, height: 346, scheme: scheme)
            r.save("ccrm121-ov-medium-mixed-\(t)", OverviewFace(entry: FaceEntry(date: now, faces: [teams, chatgpt], key: nil),
                                                                familyOverride: .systemMedium),
                   width: 346, height: 157, scheme: scheme)
            r.save("ccrm121-ov-medium-three-\(t)", OverviewFace(entry: FaceEntry(date: now, faces: [teams, personal, chatgpt], key: nil),
                                                                familyOverride: .systemMedium),
                   width: 346, height: 157, scheme: scheme)
            // §1d: the Live Activity's two rows.
            r.save("ccrm121-la-two-\(t)", LockPanel(state: .init(rows: [.init(teams), .init(chatgpt)], ended: nil)),
                   width: 393, height: 160, scheme: scheme, background: scheme == .dark ? Color(hex: 0x1C1C1E) : nil)
        }
    }
}
