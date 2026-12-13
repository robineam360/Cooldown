import CoreGraphics
import Foundation

/// CCRM-116 (Inner Panes), wireframe design/2026-11-12-iphone-duo-inner-screen.html §2: the one rule for every page that
/// has two panes (the main page's Usage | Pace, History's 5-hour | 7-day, the empty state's two groups). No pt
/// breakpoints: a regular-width window gets two panes; wider than tall they sit side by side, taller than wide they
/// stack. Flat, the content area is split evenly with a 16 pt gap; half open, the system's division region (the fold)
/// is the gap, so no pane crosses it. Pure, so a test can pin it.
public enum PaneGeometry {
    /// The gap between the panes when nothing is folded.
    public static let gap = 16.0
    /// A pane never shrinks below this along the split axis for the fold to be honoured; a fold that would leave less
    /// (a region far off centre, or one outside the area) falls back to the even split.
    public static let minimumPane = 120.0

    public enum Axis: Sendable, Equatable { case sideBySide, stacked }

    public struct Split: Sendable, Equatable {
        public let axis: Axis
        public let first: CGRect
        public let second: CGRect
        /// True when the divider follows a fold (half open), false for the even split.
        public let onFold: Bool
    }

    /// Side by side when wider than tall, else stacked (a square area stacks, as a portrait one does).
    public static func axis(for size: CGSize) -> Axis { size.width > size.height ? .sideBySide : .stacked }

    /// The two panes' frames inside an area of `size` (its own coordinates). `fold` is the division region in the same
    /// coordinates, margins included, or nil when flat.
    ///
    /// CCBG-124 (Portrait Pane Gap), wireframe design/2026-12-12-ipad-fit-list-wireframe.html rev B: `firstContent` is the
    /// first pane's measured content height. Stacked and flat, the first pane is as tall as its content, never under
    /// `minimumPane` and never past today's half (`min(max(content, 120), half)`); the second starts a gap below and runs
    /// to the foot. A usable fold, the side-by-side axis or nil content give the even split as before.
    public static func split(size: CGSize, fold: CGRect? = nil, firstContent: Double? = nil) -> Split {
        let axis = axis(for: size)
        let length = axis == .sideBySide ? size.width : size.height
        if let fold {
            let (lo, hi) = axis == .sideBySide ? (fold.minX, fold.maxX) : (fold.minY, fold.maxY)
            // The band must run across the split axis (a vertical band for side by side) and leave both panes usable.
            let across = axis == .sideBySide ? fold.height >= fold.width : fold.width >= fold.height
            if across, lo >= minimumPane, length - hi >= minimumPane, hi > lo {
                return make(axis: axis, size: size, firstLength: lo, secondStart: hi, onFold: true)
            }
        }
        let half = max(0, (length - gap) / 2)
        if axis == .stacked, let firstContent {
            let first = min(max(firstContent, minimumPane), half)
            return make(axis: axis, size: size, firstLength: first, secondStart: first + gap, onFold: false)
        }
        return make(axis: axis, size: size, firstLength: half, secondStart: half + gap, onFold: false)
    }

    /// One pane alone (History for a plan with no 5-hour window): half open, the first pane's frame, so it never crosses
    /// the fold; flat, a pane of the even split's size centred in the area.
    public static func single(size: CGSize, fold: CGRect? = nil) -> CGRect {
        let s = split(size: size, fold: fold)
        if s.onFold { return s.first }
        switch s.axis {
        case .sideBySide:
            return CGRect(x: (size.width - s.first.width) / 2, y: 0, width: s.first.width, height: size.height)
        case .stacked:
            return CGRect(x: 0, y: (size.height - s.first.height) / 2, width: size.width, height: s.first.height)
        }
    }

    private static func make(axis: Axis, size: CGSize, firstLength: Double, secondStart: Double, onFold: Bool) -> Split {
        switch axis {
        case .sideBySide:
            return Split(axis: axis,
                         first: CGRect(x: 0, y: 0, width: firstLength, height: size.height),
                         second: CGRect(x: secondStart, y: 0, width: max(0, size.width - secondStart), height: size.height),
                         onFold: onFold)
        case .stacked:
            return Split(axis: axis,
                         first: CGRect(x: 0, y: 0, width: size.width, height: firstLength),
                         second: CGRect(x: 0, y: secondStart, width: size.width, height: max(0, size.height - secondStart)),
                         onFold: onFold)
        }
    }
}

/// CCBG-124 (Portrait Pane Gap), rev B: how the app turns measures into the `firstContent` it hands `PaneGeometry.split`.
/// Pure, so the build check's cases (pixel steps, the width key, the held hint, the first-frame fallback) are pinned.
public enum PaneFit {
    /// A length in whole device pixels (the unit two heights are compared in, so a 1 px step at 3× — 0.33 pt — counts).
    public static func pixels(_ length: Double, scale: Double) -> Int { Int((length * max(scale, 1)).rounded()) }

    /// Rounded up to the next device pixel.
    public static func roundUp(_ length: Double, scale: Double) -> Double {
        let s = max(scale, 1)
        return (length * s).rounded(.up) / s
    }

    /// Same length on screen: equal in device pixels.
    public static func same(_ a: Double, _ b: Double, scale: Double) -> Bool { pixels(a, scale: scale) == pixels(b, scale: scale) }

    /// The content the rule sizes to: the marked content's measure without the filter's hint ("the pane is sized
    /// without it"), rounded up to a device pixel.
    public static func content(measured: Double, hint: Double, scale: Double) -> Double {
        roundUp(max(0, measured - max(0, hint)), scale: scale)
    }

    /// The content as the layout pass measures it (the pane's ideal height, unsnapped), the hint taken out, snapped to the
    /// nearest device pixel as SwiftUI snaps the laid-out content the marker later reports — so the first frame and the
    /// later measure agree (CCBG-124 build check, concern 1: 258.2 unsnapped is laid out, and reported, as 258.0 at 2×).
    public static func idealContent(_ ideal: Double, hint: Double, scale: Double) -> Double {
        let s = max(scale, 1)
        return (max(0, ideal - max(0, hint)) * s).rounded() / s
    }

    /// The content height the layout uses for a pane `paneWidth` wide. A measure is used only when it was taken at this
    /// pane width (compared in device pixels); while the hint is held the frozen measure is kept whatever the width;
    /// otherwise (no measure yet, or another width) the first frame measures in the layout pass (`ideal`, the pane's
    /// scroll content as laid out at this width), the hint taken out.
    public static func layoutContent(measureWidth: Double?, measureHeight: Double, paneWidth: Double, held: Bool,
                                     hint: Double, scale: Double, ideal: () -> Double) -> Double {
        if let measureWidth {
            if held || same(measureWidth, paneWidth, scale: scale) { return measureHeight }
        }
        return idealContent(ideal(), hint: hint, scale: scale)
    }

    /// Whether a new measure moves the divider with the 0.2 s glide: only a change of at least one device pixel, at the
    /// same pane width, in a pose that is already fitted. A first measure, a new width or a pose just entered is applied
    /// at once.
    public static func glides(oldWidth: Double?, oldHeight: Double, newWidth: Double, newHeight: Double,
                              fitted: Bool, scale: Double) -> Bool {
        guard fitted, let oldWidth, same(oldWidth, newWidth, scale: scale) else { return false }
        return !same(oldHeight, newHeight, scale: scale)
    }
}
