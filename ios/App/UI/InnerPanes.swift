import CooldownCore
import OSLog
import SwiftUI
import UIKit

// CCRM-116 (Inner Panes), wireframe design/2026-11-12-iphone-duo-inner-screen.html (approved by Robin 2026-11-12): on a
// regular-width window every page is two panes. The rule itself is `PaneGeometry` (CooldownCore, unit-tested); this
// file draws it. The same view tree in every pose: a fold or a turn only moves the panes' frames, so nothing inside them
// is recreated or reset (§4).

enum PaneLog {
    static let log = Logger(subsystem: "com.robin.cooldown", category: "panes")
}

/// Two panes in the area this view is given. Wider than tall they sit side by side, taller than wide they stack; flat
/// the split is even (16 pt gap), half open the system's division region is the gap (iOS 27.1 `reservedRegions`).
/// Each pane gets exactly its frame; what scrolls is up to the pane.
///
/// CCBG-124 (Portrait Pane Gap), design/2026-12-12-ipad-fit-list-wireframe.html rev B: with `fitsFirst`, stacked and flat,
/// the first pane is as tall as its scroll content (marked `paneContent`, the filter's hint left out), capped at today's
/// half. The rules are `PaneFit` (CooldownCore, unit-tested). A measure is keyed by the pane (scroll view) width the
/// content was laid out at; where none exists for this width (launch, a turn) `PaneLayout` measures the pane in the
/// layout pass, so the first frame is already fitted. Entering a fitted pose or coming back from the background
/// revalidates the measure without motion; after that a change of a device pixel or more glides in 0.2 s, and while the
/// hint shows the height stays frozen, through a cache miss too.
struct PaneSplit<First: View, Second: View>: View {
    /// nil second pane: the first pane alone, never across the fold (`PaneGeometry.single`).
    var hasSecond = true
    /// CCBG-124: fit the first pane to its content (the All tab and the account page only).
    var fitsFirst = false
    /// CCBG-124: names the page in the `panes` log (two fitting splits can be alive at once, one per tab).
    var name = ""
    @ViewBuilder let first: First
    @ViewBuilder let second: Second
    @Environment(\.displayScale) private var scale
    @Environment(\.scenePhase) private var phase
    /// What the layout sizes the first pane to: the content (hint out, rounded up to a device pixel) and the pane width
    /// it was laid out at.
    @State private var fit: PaneMeasure?
    /// The latest report that was not held, in any pose: what entering a fitted pose revalidates against.
    @State private var latest: PaneMeasure?
    /// From the latest report: the hint is showing (the height is frozen), and its height.
    @State private var held = false
    @State private var hint: CGFloat = 0
    /// The pose is stacked and flat with two fitting panes.
    @State private var fitted = false

    var body: some View {
        GeometryReader { proxy in
            let fold = Self.fold(proxy)
            let fits = fitsFirst && hasSecond
            let fittedNow = fits && fold == nil && PaneGeometry.axis(for: proxy.size) == .stacked
            PaneLayout(fold: fold, hasSecond: hasSecond, fits: fits, scale: scale,
                       fitWidth: fit?.width, fitHeight: fit?.height ?? 0, held: held, hint: hint, name: name) {
                first
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
                second
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
                    .opacity(hasSecond ? 1 : 0)
                    .allowsHitTesting(hasSecond)
                    .accessibilityHidden(!hasSecond)
            }
            .frame(width: proxy.size.width, height: proxy.size.height, alignment: .topLeading)
            .onPreferenceChange(PaneReportKey.self) { reported in
                guard fitsFirst, let reported, let width = reported.width, let height = reported.height else { return }
                held = reported.held
                hint = reported.hint
                guard !reported.held else {
                    PaneLog.log.notice("panes \(name, privacy: .public) held at \(fit?.height ?? -1, privacy: .public) (report \(height, privacy: .public) hint \(reported.hint, privacy: .public))")
                    return
                }
                let next = PaneMeasure(width: width, height: PaneFit.content(measured: height, hint: reported.hint, scale: scale))
                PaneLog.log.notice("panes \(name, privacy: .public) measured content \(next.height, privacy: .public) at pane width \(width, privacy: .public) (report \(height, privacy: .public) hint \(reported.hint, privacy: .public))")
                latest = next
                apply(next)
            }
            .onChange(of: fittedNow, initial: true) { _, now in
                fitted = now
                if now { revalidate("entered") }
            }
            .onChange(of: phase) { _, now in
                if now == .active, fitted { revalidate("active") }
            }
            .onChange(of: fold, initial: true) { _, region in
                // The wireframe assumed a 32 pt band; the build measures it (open question in §2).
                if let region { PaneLog.log.notice("division region \(region.debugDescription, privacy: .public) in \(proxy.size.debugDescription, privacy: .public)") }
            }
        }
    }

    /// A new measure: glides only when it moves the divider by a device pixel or more at the same pane width in a pose
    /// that is already fitted (`PaneFit.glides`); a first measure, a new width or a pose just entered lands at once.
    private func apply(_ next: PaneMeasure) {
        if let old = fit, PaneFit.same(old.width, next.width, scale: scale), PaneFit.same(old.height, next.height, scale: scale) { return }
        if PaneFit.glides(oldWidth: fit.map { Double($0.width) }, oldHeight: Double(fit?.height ?? 0), newWidth: next.width, newHeight: next.height,
                          fitted: fitted, scale: scale) {
            withAnimation(.easeInOut(duration: 0.2)) { fit = next }
        } else {
            Self.still { fit = next }
        }
    }

    /// Entering a fitted pose (a turn, an unfold) or coming back to the foreground: the measure in use becomes the latest
    /// one, without motion. While the hint is held the frozen height stays.
    private func revalidate(_ why: String) {
        PaneLog.log.notice("panes \(name, privacy: .public) revalidate (\(why, privacy: .public)) fit \(fit?.height ?? -1, privacy: .public) latest \(latest?.height ?? -1, privacy: .public) held \(held, privacy: .public)")
        guard !held, let latest, fit != latest else { return }
        Self.still { fit = latest }
    }

    private static func still(_ change: () -> Void) {
        var t = Transaction()
        t.disablesAnimations = true
        withTransaction(t, change)
    }

    /// The fold, when the system reports an active division region crossing this area.
    static func fold(_ proxy: GeometryProxy) -> CGRect? {
        // CCBG-103 (CI Red): the API is in the iOS 27.1 SDK (Swift 6.4, Xcode 27); CI's Xcode 26 builds without it.
        // The guard tests the compiler, not the SDK: it needs Xcode 27.1 or later, never 27.0.
        #if compiler(>=6.4)
        if #available(iOS 27.1, *) {
            return proxy.reservedRegions(kind: .division).first(where: \.isActive)?.frame
        }
        #endif
        return nil
    }
}

/// CCBG-124 (Portrait Pane Gap): the first pane's content as the layout uses it, with the pane width it was laid out at.
struct PaneMeasure: Equatable, Sendable {
    var width: CGFloat
    var height: CGFloat
}

/// CCBG-124: what the markers inside the first pane report. `paneContent` gives the whole content's height and the pane
/// (scroll view) width it was laid out at; `paneHint` gives the filter hint's height, merged into the same report so
/// the two always come from one layout pass.
struct PaneReport: Equatable, Sendable {
    var width: CGFloat?
    var height: CGFloat?
    /// The filter's 3 s hint is showing: the pane keeps the height it had (rev B "The filter's 3 s hint").
    var held = false
    var hint: CGFloat = 0
}

struct PaneReportKey: PreferenceKey {
    static let defaultValue: PaneReport? = nil
    static func reduce(value: inout PaneReport?, nextValue: () -> PaneReport?) {
        guard let next = nextValue() else { return }
        guard var merged = value else { value = next; return }
        if let w = next.width { merged.width = w }
        if let h = next.height { merged.height = h }
        merged.held = merged.held || next.held
        merged.hint += next.hint
        value = merged
    }
}

extension View {
    /// CCBG-124: marks the first pane's whole scroll content (foot padding included) as what a fitting `PaneSplit`
    /// sizes the pane to; `held` freezes the height (the filter's hint).
    func paneContent(held: Bool = false) -> some View {
        background {
            GeometryReader { g in
                Color.clear.preference(key: PaneReportKey.self,
                                       value: PaneReport(width: g.bounds(of: .scrollView)?.width ?? g.size.width,
                                                         height: g.size.height, held: held))
            }
        }
    }

    /// CCBG-124: marks the filter's hint (its whole footprint in the card): the pane is sized without it.
    func paneHint() -> some View {
        background {
            GeometryReader { g in
                Color.clear.preference(key: PaneReportKey.self, value: PaneReport(hint: g.size.height))
            }
        }
    }
}

/// CCBG-124 (Portrait Pane Gap): places `PaneSplit`'s two panes on `PaneGeometry.split`. With `fits`, the first pane's
/// content height comes from `PaneFit.layoutContent`: the reported measure (`fitHeight`, animatable, so a change glides)
/// when it was taken at this pane width or while held, else the pane measured here, in the layout pass (its scroll
/// content's height at this width, hint out), so the first frame is never the half split.
struct PaneLayout: Layout {
    var fold: CGRect?
    var hasSecond: Bool
    var fits: Bool
    var scale: CGFloat
    var fitWidth: CGFloat?
    var fitHeight: CGFloat
    var held: Bool
    var hint: CGFloat
    var name = ""

    var animatableData: CGFloat {
        get { fitHeight }
        set { fitHeight = newValue }
    }

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        proposal.replacingUnspecifiedDimensions()
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        guard subviews.count == 2 else { return }
        let size = bounds.size
        var content: Double?
        if fits, PaneGeometry.axis(for: size) == .stacked {
            var ideal: Double?
            content = PaneFit.layoutContent(measureWidth: fitWidth.map { Double($0) }, measureHeight: fitHeight,
                                            paneWidth: size.width, held: held, hint: hint, scale: scale) {
                let h = Double(subviews[0].sizeThatFits(ProposedViewSize(width: size.width, height: nil)).height)
                ideal = h
                return h
            }
            if let ideal {
                PaneLog.log.notice("panes \(name, privacy: .public) first frame \(size.debugDescription, privacy: .public) ideal \(ideal, privacy: .public) hint \(hint, privacy: .public) content \(content ?? -1, privacy: .public) (measure at \(fitWidth ?? -1, privacy: .public) held \(held, privacy: .public))")
            }
        }
        let split = PaneGeometry.split(size: size, fold: fold, firstContent: content)
        let one = hasSecond ? split.first : PaneGeometry.single(size: size, fold: fold)
        if fits {
            PaneLog.log.debug("panes \(size.debugDescription, privacy: .public) content \(content ?? -1, privacy: .public) first \(one.debugDescription, privacy: .public) second \(split.second.debugDescription, privacy: .public)")
        }
        for (view, frame) in [(subviews[0], one), (subviews[1], split.second)] {
            view.place(at: CGPoint(x: bounds.minX + frame.minX, y: bounds.minY + frame.minY), anchor: .topLeading,
                       proposal: ProposedViewSize(width: frame.width, height: frame.height))
        }
    }
}

/// Whether this window draws two panes: regular width (§2 — no pt thresholds). The cover screen, an iPhone and a narrow
/// Split View are compact and keep the phone page.
struct PanesActiveKey: EnvironmentKey { static let defaultValue = false }
extension EnvironmentValues {
    var panesActive: Bool {
        get { self[PanesActiveKey.self] }
        set { self[PanesActiveKey.self] = newValue }
    }
}

/// A pane whose one flexible element (a chart, the Pace map) takes the height left once the rest is laid out: `content`
/// is called with that height, clamped to `minimum` and to `cap(width)`. The rest's height is measured, never guessed;
/// spare room stays empty below (§3a "Plot height follows the pane"). Scrolls only if even the minimum does not fit.
struct PaneFill<Content: View>: View {
    var minimum: CGFloat = 160
    var cap: (CGFloat) -> CGFloat = { _ in .infinity }
    @ViewBuilder let content: (CGFloat) -> Content
    /// Everything but the flexible element; seeded with a typical card's chrome and corrected after the first pass.
    @State private var overhead: CGFloat = 120

    var body: some View {
        GeometryReader { proxy in
            let h = max(minimum, min(proxy.size.height - overhead, cap(proxy.size.width)))
            ScrollView {
                content(h)
                    .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { total in
                        let next = max(0, total - h)
                        if abs(next - overhead) > 0.5 { overhead = next }
                    }
            }
            .scrollBounceBehavior(.basedOnSize)
        }
    }
}

// MARK: - Scroll position across a fold (§4)

let trackedScrollSpace = "trackedScroll"

enum TrackedRow {
    static func scrollID(_ key: String) -> String { "row.\(key)" }
}

/// Each Summary row reports where it sits in its scroll view, so the page can remember the first visible row's id.
struct RowFrameKey: PreferenceKey {
    static let defaultValue: [String: CGRect] = [:]
    static func reduce(value: inout [String: CGRect], nextValue: () -> [String: CGRect]) {
        value.merge(nextValue()) { $1 }
    }
}

extension View {
    /// Marks a row whose position survives a fold (its id is also its `.id` for `ScrollViewReader`).
    /// The scroll id is namespaced (`row.<key>`): a bare account key would also match other views keyed by the account
    /// in the same scroll view (the Pace map's dots), and `scrollTo` would land on the map.
    func trackedRow(_ id: String) -> some View {
        self.id(TrackedRow.scrollID(id)).background {
            GeometryReader { g in
                Color.clear.preference(key: RowFrameKey.self, value: [id: g.frame(in: .named(trackedScrollSpace))])
            }
        }
    }
}

/// A vertical scroll view that stores, per tab, the id of its first visible tracked row (not a pt offset) in the model,
/// and scrolls back to it when it appears — so the phone page and the Usage pane hand the position to each other on a
/// fold. Scrolled past every row (to the map), it stores nothing, and the other side starts at its top.
///
/// Only a scroll the user makes is stored: a pane too short to bring the row to its top (the tall inner screen's Usage
/// pane scrolls by ~57 pt) must not overwrite the row the other side will look for. A fold animates the window, and the
/// system may re-apply an old offset after the first scroll, so for up to `restoreWindow` seconds the view scrolls the
/// row back to the top whenever it sees it elsewhere.
struct TrackedScroll<Content: View>: View {
    let tab: String
    @ViewBuilder let content: Content
    @Environment(AppModel.self) private var model
    @State private var restoreUntil = Date.distantPast
    @State private var userScrolled = false
    @State private var viewport: CGFloat = 0
    /// Where the row sits once scrolled to the top (the scroll view's top inset), and when it may be nudged again.
    @State private var settledTop: CGFloat?
    @State private var nextNudge = Date.distantPast
    /// Restored once per view: a fold builds a new page (the phone page ↔ the panes); a tab switch or a pop from
    /// History keeps this one, which keeps its own offset.
    @State private var restored = false
    /// The content sits at its top: nothing is stored then, so coming back never hides the title.
    @State private var atTop = true

    static var restoreWindow: TimeInterval { 2 }

    var body: some View {
        ScrollViewReader { reader in
            ScrollView {
                content
            }
            .coordinateSpace(name: trackedScrollSpace)
            .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { viewport = $0 }
            .onScrollGeometryChange(for: Bool.self) { $0.contentOffset.y + $0.contentInsets.top <= 1 } action: { _, top in
                atTop = top
                if top, userScrolled, model.topRow[tab] != nil { model.topRow[tab] = nil }
            }
            .onScrollPhaseChange { _, phase in
                if phase == .interacting { userScrolled = true; restoreUntil = .distantPast }
            }
            .onPreferenceChange(RowFrameKey.self) { frames in
                if userScrolled {
                    let top = atTop ? nil : Self.firstVisible(frames, top: 0, viewport: viewport)
                    if model.topRow[tab] != top {
                        model.topRow[tab] = top
                        PaneLog.log.debug("top row \(tab, privacy: .public) = \(top ?? "none", privacy: .public)")
                    }
                    return
                }
                guard Date() < restoreUntil, let target = model.topRow[tab], let frame = frames[target] else { return }
                if settledTop == nil, nextNudge != .distantPast, Date() >= nextNudge {
                    // Where the row rests once the scroll has landed (a quarter second after it).
                    settledTop = frame.minY
                } else if Date() >= nextNudge, let settled = settledTop, abs(frame.minY - settled) > 40 {
                    // Pushed off by the fold animation: scroll back, at most every quarter second.
                    nextNudge = Date().addingTimeInterval(0.25)
                    reader.scrollTo(TrackedRow.scrollID(target), anchor: .top)
                }
            }
            .onAppear {
                // Test hook: `-topRow <key>` seeds the remembered row (captures of the restore without a fold).
                if let i = ProcessInfo.processInfo.arguments.firstIndex(of: "-topRow"), i + 1 < ProcessInfo.processInfo.arguments.count,
                   model.topRow[tab] == nil { model.topRow[tab] = ProcessInfo.processInfo.arguments[i + 1] }
                guard !restored else { return }
                restored = true
                userScrolled = false
                settledTop = nil
                nextNudge = .distantPast
                guard let target = model.topRow[tab] else { return }
                PaneLog.log.debug("restore \(tab, privacy: .public) to \(target, privacy: .public)")
                restoreUntil = Date().addingTimeInterval(Self.restoreWindow)
                Task { @MainActor in
                    // After the first layout pass: the rows must exist to be scrolled to.
                    try? await Task.sleep(nanoseconds: 60_000_000)
                    reader.scrollTo(TrackedRow.scrollID(target), anchor: .top)
                    nextNudge = Date().addingTimeInterval(0.25)
                }
            }
        }
    }

    /// The topmost row still at least half on screen, in content coordinates: the visible band starts at `top` (the
    /// content offset plus the top inset) and is `viewport` high; nil when no row is.
    nonisolated static func firstVisible(_ frames: [String: CGRect], top: CGFloat, viewport: CGFloat) -> String? {
        frames.filter { $0.value.midY >= top && $0.value.minY < top + viewport }
            .min { $0.value.minY < $1.value.minY }?.key
    }

}

// MARK: - CCBG-86 (Rail Marks Alike): the wide inner screen's rail icons (§9a, B + C)

/// CCRM-118 (Header Glyphs) §1, 13: the account's one icon, on every account tab, the History strip and the account
/// header: its provider mark in the account's accent at the box's top-left, with the person / briefcase as a badge at the
/// lower right on a knocked-out disc (cleared circle r 8, ink figure in a 12 box at 6.5 in from the corner). `marked`
/// false (Appearance › Tag marks) draws the whole mark, same size and place, nothing cleared. Drawn in original rendering,
/// per look, so the system does not tint it.
@MainActor
enum RailIcon {
    /// The icon box and the mark inside it: tab bar, rail, sidebar, More 25/21; History strip 24/20; header 26/22.
    struct Size: Hashable {
        let side: CGFloat, mark: CGFloat
        static let tab = Size(side: 25, mark: 21)
        static let strip = Size(side: 24, mark: 20)
        static let header = Size(side: 26, mark: 22)
    }
    /// The system's tab icon box.
    static let side: CGFloat = Size.tab.side
    /// Drawn once per look, so a redraw of the tabs hands the system the same image.
    private static var cache: [String: UIImage] = [:]

    static func image(provider: Provider, accent: Color, tag: AccountTag, marked: Bool = true, scheme: ColorScheme, ink: Color,
                      size: Size = .tab) -> UIImage {
        let key = "\(provider.rawValue)|\(UIColor(accent).description)|\(tag.rawValue)|\(marked)|\(size.side)/\(size.mark)|\(scheme == .dark)|\(UIColor(ink).description)"
        if let hit = cache[key] { return hit }
        let made = draw(provider: provider, accent: accent, tag: tag, marked: marked, scheme: scheme, ink: ink, size: size)
        cache[key] = made
        return made
    }

    private static func draw(provider: Provider, accent: Color, tag: AccountTag, marked: Bool, scheme: ColorScheme, ink: Color,
                             size: Size) -> UIImage {
        let side = size.side
        let traits = UITraitCollection(userInterfaceStyle: scheme == .dark ? .dark : .light)
        let accentUI = UIColor(accent).resolvedColor(with: traits)
        let inkUI = UIColor(ink).resolvedColor(with: traits)
        let renderer = UIGraphicsImageRenderer(size: CGSize(width: side, height: side))
        let image = renderer.image { ctx in
            if let mark = UIImage(named: provider.markAsset)?.withTintColor(accentUI, renderingMode: .alwaysOriginal) {
                mark.draw(in: CGRect(x: 0, y: 0, width: size.mark, height: size.mark))
            }
            guard marked else { return }
            // The badge: a disc of r 6.5 centred 6.5 in from the lower-right corner, cleared 1.5 wider out of the mark, the
            // glyph in ink inside it.
            let centre = CGPoint(x: side - 6.5, y: side - 6.5)
            ctx.cgContext.setBlendMode(.clear)
            ctx.cgContext.fillEllipse(in: CGRect(x: centre.x - 8, y: centre.y - 8, width: 16, height: 16))
            ctx.cgContext.setBlendMode(.normal)
            let config = UIImage.SymbolConfiguration(pointSize: 9, weight: .semibold)
            if let glyph = UIImage(systemName: TagGlyph.symbol(tag) + ".fill", withConfiguration: config)?
                .withTintColor(inkUI, renderingMode: .alwaysOriginal) {
                let s = glyph.size
                glyph.draw(in: CGRect(x: centre.x - s.width / 2, y: centre.y - s.height / 2, width: s.width, height: s.height))
            }
        }
        return image.withRenderingMode(.alwaysOriginal)
    }
}

/// The icon as a view, for the header and the History strip (hidden from VoiceOver: the name carries "Teams, Work account").
struct AccountIcon: View {
    let account: Account
    var size: RailIcon.Size = .strip
    /// The badge figure's ink; nil = the palette's ink. History's strip passes `sub` for an unselected tab (§7).
    var figure: Color? = nil
    @Environment(AppModel.self) private var model
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        // Read so a Tag marks change in Settings redraws the icon at once.
        let _ = model.displayStamp
        Image(uiImage: RailIcon.image(provider: account.provider, accent: account.accent(scheme), tag: account.accountTag,
                                      marked: Prefs.tagMarks.shows(account.accountTag), scheme: scheme, ink: figure ?? p.ink, size: size))
            .frame(width: size.side, height: size.side)
            .accessibilityHidden(true)
    }
}

/// CCRM-116 (Inner Panes) §3b: taller than wide, the page title sits in the top bar's free leading side, as text — not in
/// a glass button capsule.
struct BarTitle<Title: View>: ToolbarContent {
    @ViewBuilder let title: Title
    var body: some ToolbarContent {
        if #available(iOS 26.0, *) {
            ToolbarItem(placement: .topBarLeading) { title }.sharedBackgroundVisibility(.hidden)
        } else {
            ToolbarItem(placement: .topBarLeading) { title }
        }
    }
}
