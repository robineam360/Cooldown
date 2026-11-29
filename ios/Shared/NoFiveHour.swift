import CooldownCore
import Foundation

/// CCRM-121 (No 5h Hidden), wireframe `design/2026-11-29-beta-feedback-wireframes.html` §1 (rev C): where the plan has no
/// 5-hour window the 5h shape is absent — no ring, no cross, no empty slot, no greyed 5h-only control — and the neighbours
/// close up. "No 5h" is the plan's fact (a reading with no 5-hour window), never a missing reading: an account with no
/// reading yet keeps its ring with "—" and its 5h controls.
enum NoFiveHour {
    /// Whether the account's 5h ring, its Headline control and its "5h" reset-alert row are drawn: the reading has a 5h
    /// window, or there is no reading yet to say otherwise.
    static func planHasFive(_ usage: UsageData?) -> Bool { usage == nil || usage?.session != nil }

    /// Whether a Summary row (48 pt) or a Summary snapshot row (32 pt) draws its ring: always for an unread row (the track
    /// and "—"), else only where the plan has a 5h.
    static func rowShowsRing(group: SummaryRank.Group, hasSession: Bool) -> Bool { group == .noReading || hasSession }
}
