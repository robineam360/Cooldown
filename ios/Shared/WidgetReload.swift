import Foundation

/// The widget kinds, as WidgetKit knows them (`AppIntentConfiguration(kind:)`).
enum WidgetKind {
    static let number = "Number"
    static let countdown = "Countdown"
    static let bars = "Bars"
    static let strip = "Strip"
    static let overview = "Overview"
    static let lock = "Lock"
    static let all = [number, countdown, bars, strip, overview, lock]
}

/// CCBG-115 (Reload-All Budget): which widget kinds a widget timeline's own fetch asks WidgetKit to reload. Apple's
/// "Keeping a widget up to date" lists the reloads that do not count against a widget's daily budget (the app in the
/// foreground, audio or navigation, Now Playing, an app intent, an animation, a locale or text-size change); a reload
/// the extension asks for is not among them, so each one costs every widget it reaches. The extension therefore asks
/// only when what the faces show really changed, and never for the kind whose timeline is running (it draws the new
/// reading itself). Other placed widgets of that kind find nothing due and draw the same snapshot on their next run.
enum WidgetReload {
    /// What a face shows, at the grain it is shown: percentages in half points (so a change that moves a truncated or a
    /// rounded figure is seen), clock times to the minute (reset times drift by seconds between readings), the status
    /// ("as of", stale, sign in again).
    struct Shown: Equatable {
        let key: String
        let label: String
        let pct: Int?
        let weeklyPct: Int?
        let modelPct: Int?
        let reset: Int64?
        let weeklyReset: Int64?
        let runOut: Int64?
        let status: Face.Status
        let hasSessionWindow: Bool
        let capability: NoFiveHour.Capability
    }

    static func shown(_ faces: [Face]) -> [Shown] {
        faces.map { f in
            Shown(key: f.account.key, label: f.account.label, pct: half(f.pct), weeklyPct: half(f.weeklyPct),
                  modelPct: half(f.modelLimit?.pct), reset: minute(f.reset), weeklyReset: minute(f.weeklyReset),
                  runOut: minute(f.runOut), status: f.status, hasSessionWindow: f.hasSessionWindow,
                  capability: f.fiveHourCapability)
        }
    }

    /// The kinds to reload after a widget fetch: none when nothing shown changed, else every kind but `running`.
    static func kinds(before: [Face], after: [Face], running: String) -> [String] {
        guard shown(before) != shown(after) else { return [] }
        return WidgetKind.all.filter { $0 != running }
    }

    private static func half(_ pct: Double?) -> Int? { pct.map { Int(($0 * 2).rounded(.down)) } }
    private static func minute(_ date: Date?) -> Int64? { date.map { Int64($0.timeIntervalSince1970 / 60) } }
}
