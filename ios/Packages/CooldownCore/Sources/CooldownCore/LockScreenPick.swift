import Foundation

/// CCRM-122 (Third Account), `design/2026-11-29-beta-feedback-wireframes.html` rev C §2a′ and §2e: which accounts the iOS
/// Live Activity shows. The picks are gone; Settings › Lock Screen keeps a group (All · Personal · Work), the Summary
/// order (Appearance › Summary order, shared with the All tab) and a count (1 · 2 · 3). The rule is the Summary's own:
/// the group narrows the accounts first, then `SummaryRank.ordered` ranks them exactly as the All tab does, then the
/// first `count` are taken — so the rows are always the top rows of the Summary under the same filter and order.
public enum LockScreenPick {

    /// One account, in your order: its tag and the Summary's ranking entry (built the way the Summary builds it).
    public struct Candidate: Sendable, Equatable {
        public let tag: AccountTag
        public let entry: SummaryRank.Entry
        /// Whether it can be drawn as a row: a window running or a sign-in to fix. Applied before the count is taken, so
        /// an ineligible account never takes a slot an eligible one could fill.
        public let eligible: Bool
        public init(tag: AccountTag, entry: SummaryRank.Entry, eligible: Bool = true) {
            self.tag = tag
            self.entry = entry
            self.eligible = eligible
        }
        public var key: String { entry.key }
    }

    public enum Outcome: Sendable, Equatable {
        /// The keys to show, in rank order (at most `count`); empty with no accounts at all, or when none of the group's
        /// accounts is eligible (the activity ends, and starts again once one is).
        case shown([String])
        /// The stored group has no accounts: no Live Activity (none starts, a running one ends); the choice is kept.
        case groupEmpty(AccountTag)
    }

    /// The counts Settings offers.
    public static let counts = [1, 2, 3]

    /// The group, read from `liveActivityGroup`: absent or unknown reads as All. Never written at update.
    public static func group(stored: String?) -> SummaryFilter { SummaryFilter(remembered: stored) }

    /// The count, read from `liveActivityCount`; absent (never chosen) falls back by install (ROADMAP, "Decisions for
    /// the build", iOS; wireframe rev C §2e): a fresh install 1; an existing install 1 only if exactly one account was
    /// picked in v2.0 (`liveActivityKeys`, read only for this), else 2 — an install that never picked showed two rows.
    /// Old picks are not carried.
    public static func count(stored: Int?, legacyKeys: [String]?, existingInstall: Bool) -> Int {
        if let stored, counts.contains(stored) { return stored }
        guard existingInstall else { return 1 }
        return legacyKeys?.count == 1 ? 1 : 2
    }

    /// Several rows exist with two or more accounts (the Summary's gate). `pick` applies it to the group's own count, so one
    /// account in the group is the single panel and none in a named group ends the activity.
    public static func gated(accountCount: Int) -> Bool { SummaryRank.tabShown(accountCount: accountCount) }

    /// Whether a group's segment is dimmed: a tag no account carries. All never is.
    public static func isEmpty(_ group: SummaryFilter, tags: [AccountTag]) -> Bool {
        guard let tag = group.tag else { return false }
        return !tags.contains(tag)
    }

    /// The rule. `candidates` are in your order (the signed-in accounts). The group applies only while Settings shows the
    /// group controls — two or more accounts (`gated`); with one account the stored group is ignored, not rewritten, and
    /// that account is today's single panel. Otherwise the group filters first (an empty group ends the activity); the
    /// layout follows the filtered count — one account in the group is the single panel; then the ineligible are dropped
    /// from the ranking before the first `count` are taken.
    public static func pick(_ candidates: [Candidate], group stored: SummaryFilter, order: SummaryOrder, count: Int) -> Outcome {
        let group = gated(accountCount: candidates.count) ? stored : .all
        let inGroup = candidates.filter { group.tag == nil || $0.tag == group.tag }
        if inGroup.isEmpty, let tag = group.tag { return .groupEmpty(tag) }
        let n = gated(accountCount: inGroup.count) ? max(1, min(count, counts.last ?? 3)) : 1
        let eligible = Set(inGroup.filter(\.eligible).map(\.key))
        return .shown(SummaryRank.ordered(inGroup.map(\.entry), order).map(\.entry.key).filter(eligible.contains).prefix(n).map { $0 })
    }

    /// §2d's three compact rows, in points: 12 + 34 + 10 + 34 + 10 + 34 + 12 = 146 of iOS's 160 pt cap. Each ring is 32 pt
    /// padded 6 on every side, a 44 × 44 pt target; the row pitch is 34 + 10 = 44, so the targets meet edge to edge.
    public enum Compact {
        public static let cap: Double = 160
        public static let padding: Double = 12
        public static let row: Double = 34
        public static let gap: Double = 10
        public static let ring: Double = 32
        public static let ringPad: Double = 6
        public static let figureColumn: Double = 62
        public static var target: Double { ring + 2 * ringPad }
        public static var pitch: Double { row + gap }
        public static func height(rows: Int) -> Double {
            guard rows > 0 else { return 0 }
            return 2 * padding + Double(rows) * row + Double(rows - 1) * gap
        }
    }
}
