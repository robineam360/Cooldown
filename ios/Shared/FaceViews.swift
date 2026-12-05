import CooldownCore
import SwiftUI
import WidgetKit

/// CCRM-94 (iOS App): the faces of the widgets, lock-screen widgets and Live Activity (wireframe rev B §4–§6). They
/// live in Shared, not in the extension, so the app's tests can render every state to an image and compare it with
/// the wireframe; the extension wraps them in its widget configurations.
///
/// CCRM-103 (Hybrid Notification), the shape grammar (`design/2026-11-02-shape-grammar.html` rev D §6): the 5h is
/// always a hollow ring on the left, the Weekly always a bar on the right; no "5h" word; figures monospaced with the
/// small "%"; bars end per Appearance › Usage end mark. A plan with no 5h shows no ring on the small faces, the Live
/// Activity and the lock screen (B1), a greyed ring with a cross on the Overview's tiles (rev C).

struct FaceEntry: TimelineEntry {
    let date: Date
    let faces: [Face]
    let key: String?
    var window: WindowChoice = .fiveHour
    /// CCRM-123 (Widget Group Filter): the Overview's Accounts choice; every other widget is All.
    var group: SummaryFilter = .all
    var face: Face? { faces.first { $0.account.key == key } ?? faces.first }
}

/// Sample faces for the widget gallery, matching the wireframe's.
enum Demo {
    static var faces: [Face] {
        let now = Date.now
        func face(_ key: String, _ label: String, _ p: Provider, _ pct: Double, _ pace: Double, _ minutes: Double) -> Face {
            var f = Face(account: Account(key: key, label: label, provider: p), pct: pct, pace: pace,
                         reset: now.addingTimeInterval(minutes * 60), runOut: nil, weeklyPct: 18, weeklyPace: 43,
                         weeklyReset: now.addingTimeInterval(4 * 86_400), fetchedAt: now, status: .fresh)
            f.attachContent(sessionWindow: UsageWindow(percent: pct, resetsAtMs: now.addingTimeInterval(minutes * 60).ms, serverSeverity: nil),
                            weeklyWindow: UsageWindow(percent: 18, resetsAtMs: now.addingTimeInterval(4 * 86_400).ms, serverSeverity: nil),
                            history: [], nowMs: now.ms)
            return f
        }
        return [face("teams", "Teams", .claude, 46, 46, 95), face("product", "Product", .claude, 26, 68, 95),
                face("personal", "Personal", .chatgpt, 12, 30, 95)]
    }
}

/// The bottom line every face uses, in priority order (wireframe rev B §4).
struct FaceFootnote: View {
    let face: Face
    var weekly = false
    /// Bars' tight form: "Limit · Sun 9:30 PM" ("resets" dropped to fit, rev B).
    var limitShort = false
    /// CCRM-104: Bars small prints the Weekly's pace line here; the Number face keeps "Resets …" (not in the wireframe).
    var paceLine = false
    @Environment(\.palette) private var p

    var body: some View {
        Group {
            switch face.status {
            case .signIn: Text("Sign in again").foregroundStyle(p.orange)
            case .plan: Text(face.account.provider == .claude ? "No usage on the Free plan" : "No usage on this plan").foregroundStyle(p.sub)
            case .stale: Text("as of \(face.fetchedAt.map(shortClock) ?? "—")").foregroundStyle(p.orange)
            case .noData: Text("Open Cooldown to check").foregroundStyle(p.sub)
            case .aging where !weekly: Text("as of \(face.fetchedAt.map(shortClock) ?? "—")").foregroundStyle(p.sub)
            default:
                if weekly {
                    Text(face.weeklyReset.map { "Resets \(CardContent.dayClock($0.ms, Date.now.ms, Display.use24h, .current))" } ?? "")
                        .foregroundStyle(p.sub)
                } else if face.atLimit || face.leadSpent, let reset = face.reset {
                    Text("Limit · \(limitShort ? "" : "resets ")\(face.resetClock(reset))").foregroundStyle(p.red)
                } else if paceLine, face.leadsWeekly, let line = face.session?.line {
                    // CCRM-104 (Pace Line Parity): Bars small — "6d 23h behind · 9:30 PM"; the weekday drops, then the clock.
                    FitLine(variants: line.variants(rest: p.sub, ink: p.ink, scheme: colorSchemeFor(p)))
                } else if let runOut = face.runOut {
                    Text("~ runs out \(shortClock(runOut))").foregroundStyle(p.sub)
                } else {
                    Text(face.reset.map { "Resets \(face.resetClock($0))" } ?? "No window running").foregroundStyle(p.sub)
                }
            }
        }
        .lineLimit(1).minimumScaleFactor(0.8)
    }
}

struct FaceLabel: View {
    let face: Face
    var suffix: String? = "5h"
    var size: CGFloat = 14
    @Environment(\.palette) private var p
    var body: some View {
        HStack(spacing: 6) {
            ProviderMark(provider: face.account.provider, size: size + 1)
            // CCBG-71 (iPad Number Title Clip): "ChatGPT · Weekly" when it fits, else the name alone (shrunk to fit at
            // most 85%) rather than "ChatGPT · We…" — the face's figure and bar already say which window.
            ViewThatFits(in: .horizontal) {
                Text(suffix.map { "\(face.account.label) · \($0)" } ?? face.account.label).lineLimit(1).fixedSize()
                Text(face.account.label).lineLimit(1).minimumScaleFactor(0.85)
            }
        }
        .font(.system(size: size)).foregroundStyle(p.txt)
    }
}

struct NoAccountView: View {
    @Environment(\.palette) private var p
    var body: some View {
        VStack(spacing: 8) {
            HStack(spacing: 6) { ProviderMark(provider: .claude, size: 22); ProviderMark(provider: .chatgpt, size: 22) }
            Text("Add an account in Cooldown").font(.system(size: 13)).foregroundStyle(p.txt).multilineTextAlignment(.center)
        }
    }
}

/// Every widget's frame: the card colour, the palette, and the tap target.
struct WidgetFrame<Content: View>: View {
    let key: String?
    /// A tap target other than the account's (CCRM-123: the empty group face opens Settings › Accounts).
    var url: URL? = nil
    /// CCRM-123 (Widget Group Filter): a filtered Overview's group glyph, drawn in the background so it sits in the
    /// system margin whatever its size on this device.
    var mark: AccountTag? = nil
    @ViewBuilder var content: Content
    @Environment(\.colorScheme) private var scheme
    var body: some View {
        let palette = Palette.current(scheme)
        content
            .environment(\.palette, palette)
            .containerBackground(for: .widget) {
                ZStack(alignment: .topLeading) {
                    palette.card
                    if let mark { GroupMark(tag: mark, colour: palette.sub) }
                }
            }
            .widgetURL(url ?? key.map(DeepLink.account))
    }
}

// MARK: - CCRM-123 (Widget Group Filter)

/// Wireframe `design/2026-11-29-beta-feedback-wireframes.html` §3c: which accounts an Overview shows for its group. The
/// filter narrows the accounts (your order kept) before the grid plan; a group no account carries is the empty face —
/// never a fall back to All (Q8); with no accounts at all it is the no-accounts face, as before.
enum OverviewGroup {
    enum Content: Equatable {
        case noAccounts
        case groupEmpty(AccountTag)
        case faces([Face])
    }

    static func content(_ faces: [Face], group: SummaryFilter) -> Content {
        guard !faces.isEmpty else { return .noAccounts }
        guard let tag = group.tag else { return .faces(faces) }
        let shown = faces.filter { $0.account.accountTag == tag }
        return shown.isEmpty ? .groupEmpty(tag) : .faces(shown)
    }

    /// The corner glyph (Q9): only on a filtered face that shows accounts — never on All, never on the empty face (which
    /// carries the glyph large in its message).
    static func mark(_ faces: [Face], group: SummaryFilter) -> AccountTag? {
        guard case .faces = content(faces, group: group) else { return nil }
        return group.tag
    }

    /// The tap target the frame sets: the empty group opens Settings › Accounts; otherwise each card's own Link.
    static func url(_ faces: [Face], group: SummaryFilter) -> URL? {
        guard case .groupEmpty = content(faces, group: group) else { return nil }
        return DeepLink.settingsAccounts
    }

    /// SF Symbols `person` / `briefcase`, the tag glyph CCRM-110 (Account Tags) uses in the app.
    static func symbol(_ tag: AccountTag) -> String {
        switch tag {
        case .personal: "person"
        case .work: "briefcase"
        }
    }

    /// The glyph's centre, from the widget's top and leading edges (§3c: 11 pt).
    static let markInset: CGFloat = 11
    static let markSize: CGFloat = 10
}

/// §3c: the tag glyph, 10 pt in `sub`, centred 11 pt from the widget's top and leading edges. Hidden from VoiceOver; the
/// face says "Work accounts".
struct GroupMark: View {
    let tag: AccountTag
    let colour: Color
    var body: some View {
        Image(systemName: OverviewGroup.symbol(tag)).font(.system(size: OverviewGroup.markSize))
            .foregroundStyle(colour)
            .frame(width: OverviewGroup.markInset * 2, height: OverviewGroup.markInset * 2)
            .accessibilityHidden(true)
    }
}

/// §3c: a group with no accounts — the glyph 22 pt over "No Work accounts" (13 pt semibold) and "Tag one in Cooldown"
/// (13 pt, `sub`), centred, as the no-accounts face. The frame's tap opens Settings › Accounts.
struct GroupEmptyView: View {
    let tag: AccountTag
    @Environment(\.palette) private var p
    var body: some View {
        VStack(spacing: 4) {
            Image(systemName: OverviewGroup.symbol(tag)).font(.system(size: 22)).foregroundStyle(p.sub)
                .accessibilityHidden(true)
            Text("No \(tag.label) accounts").font(.system(size: 13, weight: .semibold)).foregroundStyle(p.txt)
            Text("Tag one in Cooldown").font(.system(size: 13)).foregroundStyle(p.sub)
        }
        .multilineTextAlignment(.center)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .combine)
    }
}

// MARK: - The grammar's pieces

/// The grammar's ink (the ring's own): the figure on the mark, and the Pace colour end mark inside the on-pace band.
func faceInk(_ scheme: ColorScheme) -> Color { scheme == .dark ? Color(hex: 0xECECEC) : Color(hex: 0x1F1F1F) }

/// CCRM-103: a 7-day bar. Round (E0) is today's capsule (`UsageBar`); Line (E1) and Pace colour (E2b) end the fill
/// square at the usage with a 1.5 pt line 1.5 pt past each edge over a 1 pt gap in the surface colour, coloured per
/// `UsageEndMark.role` (the fill's colour; or green / red / ink by the pace side). Widgets draw no dashed room.
struct FaceBar: View {
    let pct: Double?
    let pace: Double?
    let accent: Color
    var height: CGFloat = 8
    var dimmed = false
    /// The surface under the bar, for the end mark's gap; nil = the palette's card.
    var surface: Color?
    var endMark: UsageEndMark = Display.usageEndMark
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        if endMark == .round {
            UsageBar(pct: pct, pace: pace, accent: accent, height: height, dimmed: dimmed)
        } else {
            squared
        }
    }

    private var squared: some View {
        let ext = max(3, height * 0.45)
        return GeometryReader { geo in
            let w = geo.size.width
            let value = min(max(pct ?? 0, 0), 100)
            let fill = pct == nil || value == 0 ? 0 : max(w * value / 100, height / 2)
            let colour = p.severity(pct, accent: accent)
            // "Show red past the pace mark" off keeps the tick but not the red (Android's switch).
            let over = Display.redPastPace && (pace.map { (pct ?? 0) < 100 && (pct ?? 0) > $0 + 3 } ?? false)
            ZStack(alignment: .leading) {
                ZStack(alignment: .leading) {
                    Rectangle().fill(accent.opacity(0.26))
                    if fill > 0 { Rectangle().fill(colour).frame(width: fill) }
                    if fill > 0, over, let pace {
                        let pw = w * pace / 100
                        Rectangle().fill(p.red).frame(width: max(fill - pw, 0)).offset(x: pw)
                    }
                }
                .clipShape(Capsule())
                if fill > 0, let role = endMark.role(usedPct: pct, elapsedPct: pace) {
                    let x = min(max(fill, 0.75), w - 0.75)
                    Rectangle().fill(surface ?? p.card).frame(width: 3.5, height: height + 5).offset(x: x - 1.75)
                    Rectangle().fill(roleColour(role, fill: colour)).frame(width: 1.5, height: height + 3).offset(x: x - 0.75)
                }
                if let pace, pct != nil {
                    RoundedRectangle(cornerRadius: 1.5).fill(p.tick)
                        .frame(width: 3, height: height + 2 * ext)
                        .offset(x: min(w - 3, max(0, w * pace / 100 - 1.5)))
                }
            }
            .frame(height: height)
            .frame(maxHeight: .infinity)
        }
        .frame(height: height + 2 * ext)
        .opacity(dimmed ? 0.45 : 1)
        .accessibilityHidden(true)
    }

    private func roleColour(_ role: UsageEndMark.Role, fill: Color) -> Color {
        switch role {
        case .fill: fill
        case .ink: faceInk(scheme)
        case .under: Display.vsUnder(scheme)
        case .over: Display.vsOver(scheme)
        }
    }
}

/// CCRM-103: a figure in the grammar — SF Pro with monospaced digits and the small "%", the Usage display's number
/// (Vs pace unsigned, green under the mark and red over it). `used` keeps the Used figure in the inherited colour: the
/// lock screen, which iOS tints (Q "Vs pace on the lock screen").
struct FaceFigure: View {
    let pct: Double?
    let pace: Double?
    let accent: Color
    let size: CGFloat
    var weight: Font.Weight = .bold
    var blank = false
    var dimmed = false
    var used = false
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        Display.grammarFigure(text, size: size, weight: weight)
            .foregroundStyle(colour)
            .lineLimit(1).minimumScaleFactor(0.7)
    }

    private var text: String {
        if blank { return "—" }
        if used { return pct.map { "\(Int($0))%" } ?? "—" }
        return Display.number(pct, pace: pace)
    }

    private var colour: AnyShapeStyle {
        if used { return AnyShapeStyle(HierarchicalShapeStyle.primary) }
        if blank || dimmed || pct == nil { return AnyShapeStyle(p.sub) }
        return AnyShapeStyle(Display.figureColour(pct, pace: pace, ink: p.ink, usage: p.severity(pct, accent: accent), scheme))
    }
}

/// CCRM-103: the 5h ring on a face — `GrammarRing` with the figure the surface asks for. Where the page sets the
/// figure's size (the Number hero 24 pt, the Strip 22, the lock-screen circular 19, the Mini row and the Island 11) the
/// figure is drawn here at that size, fitted to the bore as the ring fits its own.
struct FaceRing: View {
    enum Figure: Equatable {
        /// The Usage display's figure: "34%", "66%" (Left), "19%" green (Vs pace).
        case number
        /// The same without the "%": the Mini row and the compact Island.
        case digits
        /// Always the Used figure: the lock screen.
        case used
        case usedDigits
        case text(String)
        /// The bare ring: the 5h line's glyph, the minimal Island, the inline lock screen's image.
        case none
    }

    let five: Face.FiveHour
    let accent: Color
    var figure: Figure = .number
    /// CCRM-102 (Spent Week Gate): the week is spent.
    var greyed = false
    /// Sign-in needed, or no reading: the grey ring with "—".
    var blank = false
    var dimmed = false
    var figureSize: CGFloat?
    var surface: Color?
    var mono: Color?
    /// A fixed band, as a fraction of the ring's size (the lock circular: the page's `wring`, 5 of 64).
    var bandRatio: CGFloat?
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let state: GrammarRing.State = greyed || blank || five.pct == nil ? .grey : .normal
        GeometryReader { geo in
            GrammarRing(pct: blank ? nil : five.pct, pace: five.pace, accent: accent,
                        figure: figureSize == nil ? text : nil, figureColour: vsColour, state: state,
                        surface: surface ?? p.card, mono: mono,
                        bandOverride: bandRatio.map { $0 * min(geo.size.width, geo.size.height) })
        }
            .overlay {
                if let size = figureSize, let text {
                    GeometryReader { geo in
                        let s = min(geo.size.width, geo.size.height)
                        Display.grammarFigure(text, size: size, weight: loud(state) && vsColour == nil ? .heavy : .bold)
                            .foregroundStyle(ownColour(state))
                            .lineLimit(1).minimumScaleFactor(0.5)
                            .frame(width: max(1, 2 * (0.39 * s - (bandRatio.map { $0 * s } ?? GrammarRing.band(s)) / 2 - 1.5) * 0.92))
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                    }
                    .accessibilityHidden(true)
                }
            }
            .opacity(dimmed ? 0.45 : 1)
    }

    private var pct: Double? { blank ? nil : five.pct }

    private var text: String? {
        let usage = Display.ringNumber(pct, pace: five.pace)
        switch figure {
        case .none: return nil
        case .text(let t): return t
        case .number: return pct == nil ? "—" : usage
        case .digits: return pct == nil ? "—" : String(usage.hasSuffix("%") ? usage.dropLast() : Substring(usage))
        case .used: return pct.map { "\(Int($0))%" } ?? "—"
        case .usedDigits: return pct.map { "\(Int($0))" } ?? "—"
        }
    }

    /// Vs pace: green under the mark, red over it; nil (the ring's own ink or loud step) on it, on a fallback, or
    /// where the figure is always the Used one.
    private var vsColour: Color? {
        guard figure == .number || figure == .digits, Display.mode == .vsPace, !greyed, pct != nil else { return nil }
        switch PaceText.vsPaceTone(usedPct: pct, elapsedPct: five.pace) {
        case .under: return Display.vsUnder(scheme)
        case .over: return Display.vsOver(scheme)
        case .on, .usage: return nil
        }
    }

    private func loud(_ state: GrammarRing.State) -> Bool { state == .normal && (pct ?? 0) > 90 }

    /// `GrammarRing`'s figure colour, for the figure drawn here.
    private func ownColour(_ state: GrammarRing.State) -> Color {
        let ink = mono ?? faceInk(scheme)
        if state == .grey { return ink.opacity(pct == nil ? 0.5 : 0.45) }
        if let vsColour { return mono ?? vsColour }
        return loud(state) ? (mono ?? p.severity(pct, accent: accent)) : ink
    }
}

/// CCRM-103 rev D §6: the model limit's row on Bars (iBars: 12 pt, label 38, 5 pt bar, figure 28) and Strip (iStrip:
/// 13 pt, label 44, 6 pt bar, figure 36) — the label, the bar with its end mark, the figure in the Usage display.
struct FaceModelRow: View {
    let limit: Face.ModelLimit
    let accent: Color
    let fontSize: CGFloat
    let labelWidth: CGFloat
    let barHeight: CGFloat
    let figureWidth: CGFloat
    var spacing: CGFloat = 6
    var dimmed = false
    @Environment(\.palette) private var p

    var body: some View {
        HStack(spacing: spacing) {
            Text(limit.name).font(.system(size: fontSize)).foregroundStyle(p.txt)
                .lineLimit(1).minimumScaleFactor(0.8).frame(width: labelWidth, alignment: .leading)
            FaceBar(pct: limit.pct, pace: limit.pace, accent: accent, height: barHeight, dimmed: dimmed)
            FaceFigure(pct: limit.pct, pace: limit.pace, accent: accent, size: fontSize, dimmed: dimmed)
                .frame(width: figureWidth, alignment: .trailing)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(limit.name) \(limit.pct.map { "\(Int($0))%" } ?? "no reading")")
    }
}

// MARK: - Number (small)

/// Window 5h: the ring hero (84 pt, the figure 24 pt), the label without "· 5h" (rev D §6 iNum5). Window Weekly:
/// unchanged, the Weekly figure and its bar (iNumW). A plan with no 5h reads Weekly either way (B1).
struct NumberFace: View {
    let entry: FaceEntry
    @Environment(\.palette) private var p
    var body: some View {
        if let face = entry.face?.leading {
            // A weekly-only plan is already led by Weekly (`leading` moved it into the main slot), so .weekly reads
            // the main slot there; only a 5h-led face reads its second slot.
            let weekly = entry.window == .weekly && !face.leadsWeekly
            if !weekly && !face.leadsWeekly, let five = face.fiveHour {
                hero(face, five)
            } else {
                weeklyFace(face, weekly: weekly)
            }
        } else {
            NoAccountView()
        }
    }

    private func hero(_ face: Face, _ five: Face.FiveHour) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            FaceLabel(face: face, suffix: nil)
            Spacer(minLength: 4)
            FaceRing(five: five, accent: face.account.accent(colorSchemeFor(p)), greyed: face.weekGated,
                     blank: face.status == .signIn || face.status == .plan, dimmed: face.isDimmed, figureSize: 24)
                .frame(maxWidth: 84, maxHeight: 84)
                .frame(maxWidth: .infinity)
            Spacer(minLength: 4)
            heroLine(face).font(.system(size: 12.5))
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    /// "Resets in 2h 20m · 5:10 PM" (Clock first: "Resets at 5:10 PM · in 2h 20m"), or what replaces it; "Weekly
    /// spent" at full opacity while the week is spent (CCRM-102).
    @ViewBuilder private func heroLine(_ face: Face) -> some View {
        if face.weekGated {
            Text(CardContent.weekSpentStamp).foregroundStyle(p.ink).lineLimit(1)
        } else if face.status == .fresh, !face.atLimit, face.runOut == nil, let reset = face.reset {
            let left = Fmt.compactDuration(ms: max(reset.ms - Date.now.ms, 0))
            let lines = CardContent.numberFooterVariants(left: left, clock: shortClock(reset), clockFirst: Display.clockFirst)
            FitLine(variants: lines.map { Text($0).foregroundStyle(p.sub) })
                .accessibilityLabel(lines[0])   // VoiceOver reads the whole line even where it draws the lead alone
        } else {
            FaceFootnote(face: face)
        }
    }

    private func weeklyFace(_ face: Face, weekly: Bool) -> some View {
        let pct = weekly ? face.weeklyPct : face.pct
        let pace = weekly ? face.weeklyPace : face.pace
        let accent = face.account.accent(colorSchemeFor(p))
        let blank = face.status == .signIn || face.status == .plan
        let size: CGFloat = (pct ?? 0) >= 100 ? 40 : 46
        return VStack(alignment: .leading, spacing: 0) {
            FaceLabel(face: face, suffix: "Weekly")
            Spacer(minLength: 6)
            FaceFigure(pct: pct, pace: pace, accent: accent, size: size, blank: blank, dimmed: face.isDimmed)
            Spacer(minLength: 6)
            FaceBar(pct: face.status == .signIn ? nil : pct, pace: pace, accent: accent, height: 8, dimmed: face.isDimmed)
            FaceFootnote(face: face, weekly: weekly).font(.system(size: 12.5)).padding(.top, 8)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

// MARK: - Countdown (small)

/// To the 5h reset: the 40 pt ring and "Resets" lead, the count, "at 5:10 PM", the account at the foot (rev D §6 iCd).
/// A Weekly countdown (a plan with no 5h) keeps today's face, with no ring.
struct CountdownFace: View {
    let entry: FaceEntry
    @Environment(\.palette) private var p
    var body: some View {
        if let face = entry.face?.leading {
            if !face.leadsWeekly, face.status != .signIn, let reset = face.reset, let five = face.fiveHour {
                ringed(face, five, reset)
            } else {
                today(face)
            }
        } else {
            NoAccountView()
        }
    }

    private func ringed(_ face: Face, _ five: Face.FiveHour, _ reset: Date) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 10) {
                FaceRing(five: five, accent: face.account.accent(colorSchemeFor(p)), greyed: face.weekGated,
                         blank: face.status == .plan, dimmed: face.isDimmed)
                    .frame(width: 40, height: 40)
                Text("Resets").font(.system(size: 13)).foregroundStyle(p.sub)
            }
            Text(timerInterval: Date.now...max(reset, .now), countsDown: true)
                .font(.system(size: 35, weight: .bold)).monospacedDigit()
                .foregroundStyle(p.ink).lineLimit(1).minimumScaleFactor(0.6)
                .opacity(face.weekGated ? 0.45 : 1)
                .padding(.top, 10)
            Group {
                if face.weekGated {
                    Text(CardContent.weekSpentStamp).foregroundStyle(p.ink)
                } else {
                    Text(face.atLimit ? "Limit · opens \(face.resetClock(reset))" : "at \(face.resetClock(reset))")
                        .foregroundStyle(face.atLimit ? p.red : p.sub)
                }
            }
            .font(.system(size: 13.5)).lineLimit(1).padding(.top, 2)
            Spacer(minLength: 0)
            FaceLabel(face: face, suffix: nil, size: 13)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func today(_ face: Face) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("\(face.windowLabel) reset").font(.system(size: 14)).foregroundStyle(p.txt)
            if let reset = face.reset, face.status != .signIn {
                // A week doesn't fit a ticking H:MM:SS; Weekly counts down in days and hours.
                Group {
                    if face.leadsWeekly { Text(Fmt.compactDuration(ms: max(reset.ms - Date.now.ms, 0))) }
                    else { Text(timerInterval: Date.now...max(reset, .now), countsDown: true) }
                }
                    .font(.system(size: 35, weight: .bold)).monospacedDigit()
                    .foregroundStyle(p.ink).lineLimit(1).minimumScaleFactor(0.6)
                    .padding(.top, 8)
                Text(face.atLimit ? "Limit · opens \(face.resetClock(reset))" : "at \(face.resetClock(reset))")
                    .font(.system(size: 13.5)).foregroundStyle(face.atLimit ? p.red : p.sub)
            } else {
                Text("—:—").font(.system(size: 35, weight: .bold)).foregroundStyle(p.sub).padding(.top, 8)
                FaceFootnote(face: face).font(.system(size: 13.5))
            }
            Spacer(minLength: 0)
            FaceLabel(face: face, suffix: nil, size: 13)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

// MARK: - Bars (small)

/// Rev D §6 iBars: "Teams · Weekly", the 5h ring (50 pt) left of the Weekly figure (28 pt) and its 8 pt bar, the Weekly
/// reset under them. A plan with no 5h: the Weekly figure and bar take the width (B1). On the iPhone SE the reset line
/// goes and its day joins the header (rev C).
struct BarsFace: View {
    let entry: FaceEntry
    @Environment(\.palette) private var p

    var body: some View {
        if let face = entry.face?.grammar {
            ViewThatFits(in: .vertical) {
                layout(face, footnote: true)
                layout(face, footnote: false)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        } else {
            NoAccountView()
        }
    }

    private func layout(_ face: Face, footnote: Bool) -> some View {
        let accent = face.account.accent(colorSchemeFor(p))
        let blank = face.status == .signIn || face.status == .plan
        let weekPct = face.leadsWeekly ? face.pct : nil
        let day = face.leadsWeekly ? face.reset.map { " · \(CardContent.weekday($0.ms, .current))" } : nil
        return VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 6) {
                ProviderMark(provider: face.account.provider, size: 15)
                // CCBG-71's rule, as FaceLabel: the full title, else without the day, else the name alone.
                ViewThatFits(in: .horizontal) {
                    Text("\(face.account.label) · Weekly" + (footnote ? "" : day ?? "")).lineLimit(1).fixedSize()
                    Text("\(face.account.label) · Weekly").lineLimit(1).fixedSize()
                    Text(face.account.label).lineLimit(1).minimumScaleFactor(0.85)
                }
            }
            .font(.system(size: 14)).foregroundStyle(p.txt)
            HStack(spacing: 10) {
                if let five = face.fiveHour {
                    FaceRing(five: five, accent: accent, greyed: face.fiveGreyed, blank: blank, dimmed: face.isDimmed)
                        .frame(width: 50, height: 50)
                }
                VStack(alignment: .leading, spacing: 0) {
                    FaceFigure(pct: weekPct, pace: face.pace, accent: accent, size: 28, blank: blank, dimmed: face.isDimmed)
                    FaceBar(pct: blank ? nil : weekPct, pace: face.pace, accent: accent, height: 8, dimmed: face.isDimmed)
                        .padding(.top, 5)
                }
            }
            .padding(.top, 8)
            if footnote {
                FaceFootnote(face: face, limitShort: true, paceLine: true).font(.system(size: 11.5)).padding(.top, 6)
            }
            // The first model limit (Fable, Argon …) as a 5 pt bar; none when the plan reports none or it is hidden.
            if !blank, let limit = face.modelLimit {
                FaceModelRow(limit: limit, accent: accent, fontSize: 12, labelWidth: 38, barHeight: 5, figureWidth: 28,
                             dimmed: face.isDimmed)
                    .padding(.top, 6)
            }
        }
    }
}

// MARK: - Strip (medium)

/// Rev D §6 iStrip: the 5h ring (84 pt, the figure 22 pt) left; the right is the Weekly — "Teams · Weekly" with its
/// figure (30 pt), the bar, and the band · allowance · reset line. A plan with no 5h: the Weekly takes the width (B1).
struct StripFace: View {
    let entry: FaceEntry
    @Environment(\.palette) private var p
    var body: some View {
        if let face = entry.face?.grammar {
            let accent = face.account.accent(colorSchemeFor(p))
            let blank = face.status == .signIn || face.status == .plan
            let weekPct = face.leadsWeekly ? face.pct : nil
            HStack(alignment: .center, spacing: 14) {
                if let five = face.fiveHour {
                    FaceRing(five: five, accent: accent, greyed: face.fiveGreyed, blank: blank, dimmed: face.isDimmed, figureSize: 22)
                        .frame(width: 84, height: 84)
                }
                VStack(alignment: .leading, spacing: 0) {
                    HStack(alignment: .firstTextBaseline, spacing: 6) {
                        FaceLabel(face: face, suffix: "Weekly", size: 15).layoutPriority(1)
                        Spacer(minLength: 4)
                        FaceFigure(pct: weekPct, pace: face.pace, accent: accent, size: 30, blank: blank, dimmed: face.isDimmed)
                            .fixedSize()
                    }
                    FaceBar(pct: blank ? nil : weekPct, pace: face.pace, accent: accent, height: 8, dimmed: face.isDimmed)
                        .padding(.top, 6)
                    FaceWeeklyLine(face: face).font(.system(size: 12.5)).padding(.top, 6)
                    if !blank, let limit = face.modelLimit {
                        FaceModelRow(limit: limit, accent: accent, fontSize: 13, labelWidth: 44, barHeight: 6,
                                     figureWidth: 36, spacing: 8, dimmed: face.isDimmed)
                            .padding(.top, 10)
                    }
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        } else {
            NoAccountView()
        }
    }
}

/// The Weekly's line on a grammar face: the pace line "6d 23h behind · Sun 9:30 PM", "Out until Sun 9:30 PM", or the
/// state that replaces it.
struct FaceWeeklyLine: View {
    let face: Face
    var asOf = false
    @Environment(\.palette) private var p

    @ViewBuilder var body: some View {
        switch face.status {
        case .signIn: Text("Sign in again").foregroundStyle(p.orange).lineLimit(1)
        case .plan: Text("No usage on this plan").foregroundStyle(p.sub).lineLimit(1)
        case .noData: Text("Open Cooldown to check").foregroundStyle(p.sub).lineLimit(1)
        case .stale where asOf:
            Text("as of \(face.fetchedAt.map(shortClock) ?? "—")").foregroundStyle(p.orange).lineLimit(1)
        default:
            if face.leadsWeekly, let c = face.session {
                // CCRM-104 (Pace Line Parity): the pace line, with the one drop order (weekday, clock, then 0.8 scale).
                if let line = c.line {
                    PaceLineView(line: line)
                } else {
                    Text(CardContent.compactLine(c)).foregroundStyle(c.paceLineAlarm ? p.red : p.txt).lineLimit(1).truncationMode(.tail)
                }
            } else {
                Text("Weekly not started").foregroundStyle(p.sub).lineLimit(1)
            }
        }
    }
}

// MARK: - Overview (Medium to Extra Large)

/// Rev C (2026-10-24): every account as a card, drawn in one of five tiers by the room each card gets. CCRM-103 rev D
/// §6: the Full, Chart-narrow and Regular tiers are the account tile (the 5h ring left, the Weekly right, the lines
/// under it; Full and Chart-narrow add the Weekly's chart); Compact is ring 46 beside the Weekly; Mini one row with a
/// ring 30.
struct OverviewFace: View {
    let entry: FaceEntry
    /// Tests render outside a widget, where the family can't be set.
    var familyOverride: WidgetFamily?
    @Environment(\.widgetFamily) private var envFamily
    private var family: WidgetFamily { familyOverride ?? envFamily }
    @Environment(\.palette) private var p

    var body: some View {
        // CCRM-123 (Widget Group Filter): the group narrows the accounts first; the grid plan runs on what is left.
        switch OverviewGroup.content(entry.faces, group: entry.group) {
        case .noAccounts:
            NoAccountView()
        case .groupEmpty(let tag):
            GroupEmptyView(tag: tag)
        case .faces(let faces):
            Group {
                if family == .systemMedium, faces.count == 1 {
                    StripFace(entry: FaceEntry(date: entry.date, faces: faces, key: nil))
                } else {
                    GeometryReader { geo in grid(faces, geo.size) }
                }
            }
            .modifier(GroupLabel(tag: entry.group.tag))
        }
    }

    /// VoiceOver opens a filtered face with "Work accounts"; All is read as before.
    private struct GroupLabel: ViewModifier {
        let tag: AccountTag?
        func body(content: Content) -> some View {
            if let tag {
                content.accessibilityElement(children: .contain).accessibilityLabel("\(tag.label) accounts")
            } else {
                content
            }
        }
    }

    private func grid(_ faces: [Face], _ size: CGSize) -> some View {
        let plan = Self.plan(count: faces.count, family: family)
        let shown = Array(faces.prefix(plan.cap))
        let more = faces.count - shown.count
        let footer: CGFloat = more > 0 ? 20 : 0
        // One tile carries both windows, so one account in an Extra Large is one tile, at most 420 pt wide.
        let cards = shown.map(\.grammar)
        let cols = family == .systemExtraLarge && faces.count == 1 ? 1 : plan.cols
        let rows = Int((Double(cards.count) / Double(cols)).rounded(.up))
        let gap: CGFloat = cols == 1 && (cards.count > 4 || size.height < 200) ? 6 : 12
        let colGap: CGFloat = 16
        let cellW = min((size.width - colGap * CGFloat(cols - 1)) / CGFloat(cols), cols == 1 && family == .systemExtraLarge ? 420 : .infinity)
        let cellH = (size.height - footer - gap * CGFloat(rows - 1)) / CGFloat(rows)
        let tier = AccountCard.Tier(width: cellW, height: cellH)
        return VStack(alignment: .leading, spacing: 0) {
            Grid(horizontalSpacing: colGap, verticalSpacing: gap) {
                ForEach(0..<rows, id: \.self) { r in
                    GridRow {
                        ForEach(0..<cols, id: \.self) { c in
                            let i = r * cols + c
                            if i < cards.count {
                                Link(destination: DeepLink.account(cards[i].account.key)) {
                                    AccountCard(face: cards[i], tier: tier, width: cellW)
                                        .frame(width: cellW, height: cellH, alignment: tier == .mini ? .leading : .topLeading)
                                }
                            } else {
                                Color.clear.frame(width: cellW, height: cellH)
                            }
                        }
                    }
                }
            }
            if more > 0 {
                Text("+\(more) more · open Cooldown").font(.system(size: 12)).foregroundStyle(p.sub).padding(.top, 6)
            }
        }
        .frame(width: size.width, height: size.height, alignment: .topLeading)
    }

    /// Columns and how many accounts fit, per family (rev C §2–§4).
    static func plan(count: Int, family: WidgetFamily) -> (cols: Int, cap: Int) {
        switch family {
        case .systemExtraLarge:
            switch count {
            case ...2: return (2, 2)
            case 3: return (3, 3)
            case 4: return (2, 4)
            default: return (3, 9)
            }
        case .systemMedium: return (1, count <= 3 ? 3 : 2)
        default: return (1, 6)
        }
    }
}

/// One account in the Overview, at the tier its cell allows. `face` is a grammar face (`Face.grammar`): the Weekly in
/// its main slot, the 5h (`fiveHour`) for the ring.
struct AccountCard: View {
    enum Tier: Int {
        case full = 1, chartNarrow, regular, compact, mini
        init(width: CGFloat, height: CGFloat) {
            if width >= 300 && height >= 260 { self = .full }
            else if width >= 180 && height >= 260 { self = .chartNarrow }
            else if width >= 180 && height >= 120 { self = .regular }
            else if height >= 66 { self = .compact }
            else { self = .mini }
        }
    }

    let face: Face
    let tier: Tier
    /// The cell's width: the tile's ring is 72 pt from 300 pt up, 64 under it.
    var width: CGFloat = 300
    @Environment(\.palette) private var p

    private var accent: Color { face.account.accent(colorSchemeFor(p)) }
    private var blank: Bool { face.status == .signIn || face.status == .plan || face.status == .noData }
    private var weekPct: Double? { face.leadsWeekly ? face.pct : nil }

    var body: some View {
        switch tier {
        case .full, .chartNarrow, .regular: tile
        case .compact: compact
        case .mini: mini
        }
    }

    private func ring(_ five: Face.FiveHour, figure: FaceRing.Figure = .number, figureSize: CGFloat? = nil) -> some View {
        FaceRing(five: five, accent: accent, figure: figure, greyed: face.fiveGreyed, blank: blank, dimmed: face.isDimmed,
                 figureSize: figureSize)
    }

    private func figure(_ size: CGFloat) -> some View {
        FaceFigure(pct: weekPct, pace: face.pace, accent: accent, size: size, blank: blank, dimmed: face.isDimmed).fixedSize()
    }

    private func bar(_ height: CGFloat) -> some View {
        FaceBar(pct: blank ? nil : weekPct, pace: face.pace, accent: accent, height: height, dimmed: face.isDimmed)
    }

    // MARK: Full, Chart-narrow, Regular — the tile

    /// Rev D §6 T3 (`itile`): ring S left (72 from 300 pt, else 64; a plan with no 5h has no ring and the title, figure
    /// and bar span the cell, CCRM-121 (No 5h Hidden) §1d), the Weekly's name, figure (0.25 S) and 8 pt bar right; under
    /// the tile the Weekly line, then the 5h line led by the ring glyph. Full and Chart-narrow add the Weekly's chart
    /// under it, as the app.
    private var tile: some View {
        let s: CGFloat = width >= 300 ? 72 : 64
        return VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .center, spacing: 14) {
                if let five = face.fiveHour { ring(five).frame(width: s, height: s) }
                VStack(alignment: .leading, spacing: 0) {
                    HStack(alignment: .firstTextBaseline, spacing: 6) {
                        ProviderMark(provider: face.account.provider, size: 16)
                        Text("\(face.account.label) · Weekly").font(.system(size: 15)).foregroundStyle(p.txt)
                            .lineLimit(1).layoutPriority(1)
                        Spacer(minLength: 4)
                        figure((0.25 * s).rounded())
                    }
                    bar(8).padding(.top, 6)
                    // The tile's model limit (itile's Fable row): 6 pt bar, as the app's tile.
                    if !blank, let limit = face.modelLimit {
                        FaceModelRow(limit: limit, accent: accent, fontSize: 13, labelWidth: 44, barHeight: 6, figureWidth: 32,
                                     dimmed: face.isDimmed)
                            .padding(.top, 8)
                    }
                }
            }
            FaceWeeklyLine(face: face).font(.system(size: 14.5, weight: .semibold)).padding(.top, 10)
            if let five = face.fiveHour, let line = fiveLine(five) {
                HStack(spacing: 4) {
                    FiveGlyph(pct: blank ? nil : five.pct, pace: five.pace, accent: accent, greyed: face.fiveGreyed)
                        .frame(width: 12, height: 12)
                    line.lineLimit(1)
                }
                .font(.system(size: 14.5)).padding(.top, 2)
            }
            if tier != .regular {
                TrendChart(model: blank ? Self.emptyChart : (face.session?.chart ?? Self.emptyChart), accent: accent,
                           dimmed: face.isDimmed || blank, linesOnly: tier == .chartNarrow)
                    .frame(minHeight: 60, maxHeight: 170)
                    .padding(.top, 8)
            }
            if tier == .regular { Spacer(minLength: 0) }
            if face.status == .aging || face.status == .stale {
                Text("as of \(face.fetchedAt.map { CardContent.dayClock($0.ms, Date.now.ms, Display.use24h, .current) } ?? "—")")
                    .font(.system(size: 11)).foregroundStyle(face.status == .stale ? p.orange : p.sub).padding(.top, 4)
            }
        }
    }

    /// The 5h line after its glyph: "resets in 2h 20m · on track for ~69%" (orange while it binds or runs out, red at
    /// the limit); "Weekly spent" while the week is spent (CCRM-102).
    private func fiveLine(_ five: Face.FiveHour) -> Text? {
        if face.fiveGreyed { return Text(CardContent.weekSpentStamp).foregroundStyle(p.ink) }
        guard !blank, let c = five.content else { return nil }
        let words = CardContent.compactLine(c)
        let tone = (c.pct ?? 0) >= 100 ? p.red : (face.companionLoud || c.paceLineAlarm) ? p.orange : p.sub
        return Text(words.prefix(1).lowercased() + words.dropFirst()).foregroundStyle(tone)
    }

    // MARK: Compact and Mini

    /// Rev D §6 t4: ring 46 beside the name and Weekly figure (20 pt), the 7 pt bar, the Weekly line. A plan with no
    /// 5h aligns flush left (B1).
    private var compact: some View {
        HStack(alignment: .center, spacing: 10) {
            if let five = face.fiveHour { ring(five).frame(width: 46, height: 46) }
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .firstTextBaseline, spacing: 6) {
                    ProviderMark(provider: face.account.provider, size: 14)
                    Text(face.account.label).font(.system(size: 14)).foregroundStyle(p.txt).lineLimit(1).layoutPriority(1)
                    Spacer(minLength: 4)
                    figure(20)
                }
                bar(7).padding(.top, 5)
                FaceWeeklyLine(face: face, asOf: true).font(.system(size: 12)).padding(.top, 5)
            }
        }
        .frame(maxHeight: .infinity)
    }

    /// Rev D §6 t5: one row — ring 30 with "34" (11 pt, no "%"; none for a plan with no 5h, whose mark leads and whose
    /// bar takes the room, CCRM-121 (No 5h Hidden) §1d), the mark, the name (58 pt), the Weekly's 5 pt bar and figure
    /// (12 pt).
    private var mini: some View {
        HStack(spacing: 8) {
            if let five = face.fiveHour { ring(five, figure: .digits, figureSize: 11).frame(width: 30, height: 30) }
            ProviderMark(provider: face.account.provider, size: 13)
            Text(face.account.label).font(.system(size: 13)).foregroundStyle(p.txt).lineLimit(1).frame(width: 58, alignment: .leading)
            bar(5)
            FaceFigure(pct: weekPct, pace: face.pace, accent: accent, size: 12, blank: blank, dimmed: face.isDimmed)
                .frame(width: 30, alignment: .trailing)
        }
        .frame(height: 42)
    }

    /// No reading: the chart still draws its guides and pace line, dimmed — never a blank hole.
    static let emptyChart = TrendChart.Model(samples: [], nowX: nil, projection: nil, over: false, startLabel: "", endLabel: "")
}

// MARK: - Lock screen

/// Lock screen (rev D §6). iOS tints these, so colour can't carry anything: every figure is the Used one, whatever the
/// Usage display (Q "Vs pace on the lock screen"). Circular: the 5h ring with digits only. Rectangular: ring 44 beside
/// the Weekly ("Teams" and its figure, the bar, "Weekly · Sun"). Inline: the ring glyph as an image, then
/// "34% · Teams Weekly 52%" ("34% · Weekly 52%" where that does not fit). A plan with no 5h: no ring (B1).
struct LockFace: View {
    let entry: FaceEntry
    var familyOverride: WidgetFamily?
    @Environment(\.widgetFamily) private var envFamily
    private var family: WidgetFamily { familyOverride ?? envFamily }

    var body: some View {
        if let base = entry.face {
            let face = base.grammar
            switch family {
            case .accessoryCircular: circular(face)
            case .accessoryRectangular: rectangular(face)
            default: inline(face)
            }
        } else {
            Text(family == .accessoryInline ? "Cooldown: add an account" : "Add an account")
        }
    }

    @ViewBuilder private func circular(_ face: Face) -> some View {
        if let five = face.fiveHour {
            ZStack {
                AccessoryWidgetBackground()
                FaceRing(five: five, accent: .white, figure: (five.pct ?? 0) >= 100 && face.status != .signIn ? .text("MAX") : .usedDigits,
                         greyed: face.fiveGreyed, blank: face.status == .signIn, figureSize: 19, surface: .clear, mono: .white,
                         bandRatio: 5.0 / 64.0)
                    .padding(4)
            }
        } else {
            // A plan with no 5h (Robin, 2026-11-02): no ring — the Weekly as Android's no-5h status-bar glyph, the small
            // Weekly bar with its pace tick (the red cross when full), the Used figure above it. No "W".
            ZStack {
                AccessoryWidgetBackground()
                VStack(spacing: 2) {
                    Display.grammarFigure(face.status == .signIn ? "—" : face.leadSpent ? "MAX" : used(face.pct, face), size: 17)
                        .foregroundStyle(.white)
                        .lineLimit(1).minimumScaleFactor(0.6)
                    WeeklyBarGlyph(pct: face.status == .signIn ? nil : face.pct, pace: face.pace, accent: .white, mono: .white)
                        .frame(width: 40, height: 28)
                }
                .padding(.horizontal, 6)
            }
            .accessibilityElement()
            .accessibilityLabel(face.status == .signIn ? "Weekly, no reading" : "Weekly, \(face.pct.map { "\(Int($0)) percent" } ?? "no reading")")
        }
    }

    private func rectangular(_ face: Face) -> some View {
        HStack(spacing: 8) {
            if let five = face.fiveHour {
                FaceRing(five: five, accent: .white, figure: .used, greyed: face.fiveGreyed, blank: face.status == .signIn,
                         surface: .clear, mono: .white)
                    .frame(width: 44, height: 44)
            }
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: 4) {
                    ProviderMark(provider: face.account.provider, size: 13, color: .white)
                    Text(face.account.label).font(.system(size: 13, weight: .semibold)).lineLimit(1).minimumScaleFactor(0.8)
                    Spacer(minLength: 2)
                    FaceFigure(pct: face.leadsWeekly ? face.pct : nil, pace: nil, accent: .white, size: 17,
                                  blank: face.status == .signIn, used: true)
                        .fixedSize()
                }
                FaceBar(pct: face.status == .signIn || !face.leadsWeekly ? nil : face.pct, pace: face.pace, accent: .white,
                           height: 6, surface: .clear)
                    .padding(.top, 5).padding(.bottom, 4)
                rectLine(face).font(.system(size: 12)).opacity(0.88).lineLimit(1)
            }
        }
    }

    private func rectLine(_ face: Face) -> Text {
        if face.status == .signIn { return Text("Sign in again") }
        guard face.leadsWeekly, let reset = face.reset else { return Text("Weekly not started") }
        if face.leadSpent { return Text("Limit · resets \(face.resetClock(reset))") }
        return Text("Weekly · \(CardContent.weekday(reset.ms, .current))")
    }

    @ViewBuilder private func inline(_ face: Face) -> some View {
        let week = used(face.leadsWeekly ? face.pct : nil, face)
        if let five = face.fiveHour {
            let fig = used(five.pct, face)
            let long = "\(fig) · \(face.account.label) Weekly \(week)", short = "\(fig) · Weekly \(week)"
            ViewThatFits {
                if let glyph = glyph(five, greyed: face.fiveGreyed) {
                    Label { Text(long) } icon: { glyph }
                    Label { Text(short) } icon: { glyph }
                }
                Text(short)
            }
        } else {
            Text("\(face.account.label) Weekly \(week)")
        }
    }

    private func used(_ pct: Double?, _ face: Face) -> String {
        face.status == .signIn ? "—" : pct.map { "\(Int($0))%" } ?? "—"
    }

    /// The ring glyph as an image: the inline slot takes one image and one line of text.
    @MainActor private func glyph(_ five: Face.FiveHour, greyed: Bool) -> Image? {
        let renderer = ImageRenderer(content: FiveGlyph(pct: five.pct, pace: five.pace, accent: .white, greyed: greyed, mono: .white)
            .frame(width: 16, height: 16)
            .environment(\.colorScheme, .dark))
        renderer.scale = 3
        return renderer.uiImage.map { Image(uiImage: $0).renderingMode(.template) }
    }
}

/// The accent follows the widget's own appearance; the palette tells us which one it is.
func colorSchemeFor(_ p: Palette) -> ColorScheme { p.bg == Palette.dark.bg ? .dark : .light }

// MARK: - Live Activity

/// The lock-screen panel: one row, two rows, three compact rows (CCRM-122 (Third Account) §2d), or the final frame at a
/// reset. Rev D §6 laRow: the 5h ring (48 pt alone,
/// 36 pt in the Duet) left, the Weekly stack — "Teams · Weekly", its bar, its lines — and the Weekly figure (44 / 36
/// pt) right; the thin 5h line is gone. A plan with no 5h has no ring and no slot: its label and bar start at the
/// leading edge (CCRM-121 (No 5h Hidden) §1d).
struct LockPanel: View {
    let state: CooldownActivityAttributes.ContentState
    @Environment(\.palette) private var p

    var body: some View {
        Group {
            if let ended = state.ended {
                HStack(spacing: 12) {
                    ProviderMark(provider: Provider(rawValue: ended.provider) ?? .claude, size: 26)
                    VStack(alignment: .leading, spacing: 2) {
                        Text("\(ended.label) · \(ended.windowName) reset").font(.system(size: 16, weight: .semibold))
                        Text("Usage is back at 0%. The last window peaked at \(ended.peak)%.").font(.system(size: 13.5)).foregroundStyle(p.txt)
                    }
                }
            } else if state.rows.count == 1, let row = state.rows.first {
                laRow(row, ring: 48, big: 44, single: true)
            } else if state.rows.count >= 3 {
                // CCRM-122 (Third Account) §2d: three compact rows, 12 + 34 + 10 + 34 + 10 + 34 + 12 = 146 of 160 pt.
                VStack(spacing: C.gap) { ForEach(state.rows, id: \.key) { CompactLockRow(row: $0) } }
            } else {
                VStack(spacing: 10) { ForEach(state.rows, id: \.key) { laRow($0, ring: 36, big: 36, single: false) } }
            }
        }
        .foregroundStyle(p.ink)
        .padding(.horizontal, 16).padding(.vertical, C.padding)
    }

    private typealias C = LockScreenPick.Compact

    /// CCRM-124 (Tap to All) §4b: where a tap anywhere but a ring lands — on the panel and on the Island, compact and
    /// expanded. One shown account keeps today's behaviour: the whole activity opens that account. Two or more: All.
    static func bodyURL(_ rows: [CooldownActivityAttributes.Row]) -> URL? {
        ringLinks(rows) ? DeepLink.summary : rows.first.map { DeepLink.account($0.key) }
    }

    /// Whether the rings are Links of their own (each to its account): only with two or more shown. With one there is no
    /// second target — the ring opens the account like the rest of the activity.
    static func ringLinks(_ rows: [CooldownActivityAttributes.Row]) -> Bool { rows.count >= 2 }

    private func laRow(_ row: CooldownActivityAttributes.Row, ring: CGFloat, big: CGFloat, single: Bool) -> some View {
        HStack(spacing: 12) {
            if let five = row.five {
                let drawn = FaceRing(five: five, accent: row.accent, greyed: row.isWeekGated, blank: row.signIn, dimmed: row.asOf != nil,
                                     surface: p.card)
                    .frame(width: ring, height: ring)
                if single {
                    drawn
                } else {
                    // CCRM-124 §4b: two rows — a Link on each ring, 44 × 52 pt (ring 36 padded 4 each side, the row's
                    // height); the target's padding is taken back so the layout does not move.
                    Link(destination: DeepLink.account(row.key)) {
                        drawn.padding(.horizontal, 4).padding(.vertical, 8).contentShape(Rectangle())
                    }
                    .padding(.horizontal, -4).padding(.vertical, -8)
                    .accessibilityLabel("Open \(row.label)")
                }
            }
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: 5) {
                    ProviderMark(provider: row.providerValue, size: 15)
                    Text("\(row.label) · Weekly").font(.system(size: 15, weight: .semibold)).lineLimit(1)
                }
                FaceBar(pct: row.signIn ? nil : row.weekPct, pace: row.weekPace, accent: row.accent, height: 8,
                           dimmed: row.asOf != nil, surface: p.card)
                    .padding(.top, 6)
                ForEach(Array(PanelLines.lines(row, single: single, p).enumerated()), id: \.offset) { i, line in
                    line.font(.system(size: single ? 12.5 : 12)).padding(.top, i == 0 ? 6 : 2)
                }
            }
            FaceFigure(pct: row.weekPct, pace: row.weekPace, accent: row.accent, size: big, weight: .semibold,
                          blank: row.signIn, dimmed: row.asOf != nil)
                .fixedSize()
        }
    }
}

/// CCRM-122 (Third Account) §2d, one of three compact rows (34 pt): ring 32 (band 0.10, its digits alone at 11 pt, as the
/// Island's compact ring) · 10 · one line — mark 13, name 14 pt semibold, then the row's words at 12 pt — over the 7 pt
/// Weekly bar with its pace tick · 10 · the Weekly figure 28 pt semibold, right-aligned in a fixed 62 pt column so the three
/// bars share one length. The name keeps a 64 pt floor; the words step down their forms first, then the name
/// ellipsizes; state words never drop. CCRM-124 (Tap to All) §4b: the ring is a `Link` to its account, a 44 × 44 pt
/// target (ring 32 padded 6 on every side, the padding taken back so the row stays 34). A row with no 5h has no ring and
/// no Link (CCRM-121 (No 5h Hidden)): its band belongs to the panel's All target.
struct CompactLockRow: View {
    let row: CooldownActivityAttributes.Row
    @Environment(\.palette) private var p
    private typealias C = LockScreenPick.Compact

    var body: some View {
        HStack(spacing: 10) {
            if let five = row.five {
                Link(destination: DeepLink.account(row.key)) {
                    FaceRing(five: five, accent: row.accent, figure: .digits, greyed: row.isWeekGated, blank: row.signIn,
                             dimmed: row.asOf != nil, figureSize: 11, surface: p.card, bandRatio: 0.10)
                        .frame(width: C.ring, height: C.ring)
                        .padding(C.ringPad)
                        .contentShape(Rectangle())
                }
                .padding(-C.ringPad)
                .accessibilityLabel("Open \(row.label)")
            }
            VStack(alignment: .leading, spacing: 0) {
                nameLine.frame(height: 17)
                FaceBar(pct: row.signIn ? nil : row.weekPct, pace: row.weekPace, accent: row.accent, height: 7,
                        dimmed: row.asOf != nil, surface: p.card)
                    .padding(.top, 5)
            }
            FaceFigure(pct: row.weekPct, pace: row.weekPace, accent: row.accent, size: 28, weight: .semibold,
                       blank: row.signIn, dimmed: row.asOf != nil)
                .frame(width: C.figureColumn, height: C.row, alignment: .trailing)
        }
        .frame(height: C.row)
    }

    /// The name whole with each form of the words, widest first; then the name ellipsized (64 pt floor) with the floor.
    private var nameLine: some View {
        let words = PanelLines.compactWords(row, p)
        let last = words.count - 1
        return ViewThatFits(in: .horizontal) {
            line(words[0], whole: true)
            line(words[min(1, last)], whole: true)
            line(words[min(2, last)], whole: true)
            line(words[min(3, last)], whole: true)
            line(words[last], whole: false)
        }
    }

    private func line(_ words: Text, whole: Bool) -> some View {
        HStack(spacing: 4) {
            ProviderMark(provider: row.providerValue, size: 13)
            Text(row.label).font(.system(size: 14, weight: .semibold)).lineLimit(1)
                .fixedSize(horizontal: whole, vertical: false)
                .frame(minWidth: whole ? nil : 64, alignment: .leading)
            words.font(.system(size: 12)).lineLimit(1).fixedSize(horizontal: true, vertical: false)
                .padding(.leading, 4)
                .layoutPriority(1)
            Spacer(minLength: 0)
        }
    }
}

/// The Weekly's lines in the Live Activity (CCRM-104 (Pace Line Parity)). One account: the pace line "6d 23h behind · Sun
/// 9:30 PM" over the 5h's line led by its ring glyph ("◔ resets in 2h 20m · on track for ~69%"); the Duet: the pace line
/// alone. States replace them: sign in, "as of", spent, reset, not started.
enum PanelLines {
    private static func text(_ t: Text) -> AnyView { AnyView(t.lineLimit(1)) }

    static func lines(_ row: CooldownActivityAttributes.Row, single: Bool, _ p: Palette) -> [AnyView] {
        if row.signIn { return [text(Text(single ? "Sign-in stopped working · open Cooldown" : "Sign in again").foregroundStyle(p.orange))] }
        if let asOf = row.asOf { return [text(Text("as of \(shortClock(asOf))").foregroundStyle(p.orange))] }
        guard row.leadsWeekly, let reset = row.reset else { return [text(Text("Weekly not started").foregroundStyle(p.sub))] }
        let clock = row.clock(reset)
        if row.hasReset { return [text(Text(single ? "Weekly reset at \(clock) · back at 0%" : "Weekly reset · 0%").foregroundStyle(p.txt))] }
        if row.isSpent { return [text(Text("Out until \(clock)").foregroundStyle(p.red))] }
        if let line = row.paceLine {
            let pace = AnyView(FitLine(variants: line.variants(rest: p.txt, ink: p.ink, scheme: colorSchemeFor(p))))
            return single ? [pace, fiveLine(row, p)].compactMap { $0 } : [pace]
        }
        if single {
            return [row.weeklyLine.map { text(Text($0).foregroundStyle(p.txt)) }, text(Text("Resets \(clock)").foregroundStyle(p.txt))].compactMap { $0 }
        }
        return [text(Text(row.weeklyWords.map { "\($0) · \(clock)" } ?? "Resets \(clock)").foregroundStyle(p.txt))]
    }

    /// CCRM-122 (Third Account) §2d: a compact row's words, widest first — the pace line's forms ("22h 3m ahead · resets
    /// Sun 9:32 PM" → "· Sun 9:32 PM" → "· Sun" → the floor), or the one state that replaces them (never dropped).
    static func compactWords(_ row: CooldownActivityAttributes.Row, _ p: Palette) -> [Text] {
        if row.signIn { return [Text("Sign in again").foregroundStyle(p.orange)] }
        if let asOf = row.asOf { return [Text("as of \(shortClock(asOf))").foregroundStyle(p.orange)] }
        guard row.leadsWeekly, let reset = row.reset else { return [Text("Weekly not started").foregroundStyle(p.sub)] }
        let clock = row.clock(reset)
        if row.hasReset { return [Text("Weekly reset · 0%").foregroundStyle(p.txt)] }
        if row.isSpent { return [Text("Out until \(clock)").foregroundStyle(p.red)] }
        if let line = row.paceLine { return line.variants(rest: p.txt, ink: p.ink, scheme: colorSchemeFor(p)) }
        return [Text(row.weeklyWords.map { "\($0) · \(clock)" } ?? "Resets \(clock)").foregroundStyle(p.txt)]
    }

    /// "◔ resets in 2h 20m · on track for ~69%": the 5h's own line, led by a small ring glyph (orange while it binds).
    static func fiveLine(_ row: CooldownActivityAttributes.Row, _ p: Palette) -> AnyView? {
        guard let five = row.five, !row.isWeekGated, let reset = row.fiveReset, reset > .now else { return nil }
        let words = fiveVariants(countdown: "resets in \(Fmt.compactDuration(ms: reset.ms - Date.now.ms))", fold: row.fiveFold)
        let ink = (row.companionLoud ?? false) ? p.orange : p.sub
        return AnyView(HStack(spacing: 4) {
            FiveGlyph(pct: row.signIn ? nil : five.pct, pace: five.pace, accent: row.accent, greyed: false)
                .frame(width: 11, height: 11).accessibilityHidden(true)
            FitLine(variants: words.map { Text($0).foregroundStyle(ink) })
        })
    }

    /// CCBG-99 (Live Activity 5h Cut), approved by Robin 2026-11-12 (`design/2026-11-12-ios-step3-fix-wireframes.html`
    /// §4): the 5h line's drop order, widest first, never cut mid-phrase — whole; the fold short ("~64%", "out ~3:25 PM");
    /// then the countdown alone, or "runs out ~3:25 PM" alone, since the warning outranks the countdown.
    static func fiveVariants(countdown: String, fold: String?) -> [String] {
        guard let fold else { return [countdown] }
        let onTrack = "on track for "
        if fold.hasPrefix(onTrack) {
            return ["\(countdown) · \(fold)", "\(countdown) · \(fold.dropFirst(onTrack.count))", countdown]
        }
        let runsOut = "runs out "
        if fold.hasPrefix(runsOut) {
            return ["\(countdown) · \(fold)", "\(countdown) · out \(fold.dropFirst(runsOut.count))", fold]
        }
        return ["\(countdown) · \(fold)", countdown]
    }
}

/// The expanded Island (rev D §6 LA3): ring 48 left; "Teams · Weekly" (15 pt) with the Weekly figure (34 pt), the
/// 8 pt bar and "Resets Sun 9:30 PM · in 4d 6h" right.
struct IslandExpanded: View {
    let row: CooldownActivityAttributes.Row
    /// CCRM-124 (Tap to All) §4b: with two or more accounts shown the ring is a `Link` to the first account (the rest of
    /// the Island opens All); with one, the whole Island opens the account and the ring needs no Link of its own.
    /// Set from `LockPanel.ringLinks(rows)`.
    var ringLinks = false
    @Environment(\.palette) private var p

    var body: some View {
        HStack(spacing: 14) {
            if let five = row.five {
                let drawn = FaceRing(five: five, accent: row.accent, greyed: row.isWeekGated, blank: row.signIn, dimmed: row.asOf != nil,
                                     surface: .black)
                    .frame(width: 48, height: 48)
                if ringLinks {
                    Link(destination: DeepLink.account(row.key)) { drawn.contentShape(Rectangle()) }
                        .accessibilityLabel("Open \(row.label)")
                } else {
                    drawn
                }
            }
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .firstTextBaseline) {
                    HStack(spacing: 6) {
                        ProviderMark(provider: row.providerValue, size: 18)
                        Text("\(row.label) · Weekly").font(.system(size: 15, weight: .semibold)).lineLimit(1)
                    }
                    Spacer(minLength: 4)
                    FaceFigure(pct: row.weekPct, pace: row.weekPace, accent: row.accent, size: 34, weight: .semibold,
                                  blank: row.signIn, dimmed: row.asOf != nil)
                        .fixedSize()
                }
                FaceBar(pct: row.signIn ? nil : row.weekPct, pace: row.weekPace, accent: row.accent, height: 8,
                           dimmed: row.asOf != nil, surface: .black)
                IslandLine(row: row).font(.system(size: 13)).foregroundStyle(p.sub).padding(.top, 8)
            }
        }
        .foregroundStyle(p.ink)
    }
}

/// The Island's expanded line: the pace line "6d 23h behind · Sun 9:30 PM" (CCRM-104; "Out until …" while the week is
/// spent), or the state that replaces it.
struct IslandLine: View {
    let row: CooldownActivityAttributes.Row
    var body: some View {
        if row.leadsWeekly, let line = row.paceLine, !row.isSpent, !row.signIn, row.asOf == nil, !row.hasReset {
            // CCRM-104 (Pace Line Parity) D3: the pace line; the reset is inside it.
            PaceLineView(line: line)
        } else if row.leadsWeekly, let reset = row.reset, !row.signIn, row.asOf == nil, !row.hasReset {
            let left = Fmt.compactDuration(ms: max(reset.ms - Date.now.ms, 0))
            Text("\(row.isSpent ? "Out until" : "Resets") \(row.clock(reset)) · in \(left)").lineLimit(1)
        } else if let first = PanelLines.lines(row, single: true, .dark).first {
            first.lineLimit(1)
        }
    }
}
