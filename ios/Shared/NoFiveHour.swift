import CooldownCore
import Foundation

/// CCRM-121 (No 5h Hidden), wireframe `design/2026-11-29-beta-feedback-wireframes.html` §1 (rev C): where the plan has no
/// 5-hour window the 5h shape is absent — no ring, no cross, no empty slot, no greyed 5h-only control — and the neighbours
/// close up. "No 5h" is the plan's known fact, never a missing reading: the current reading's windows when it has any,
/// else the last reading's (`AccountState.hasFiveHour`). An account never read (capability unknown) keeps its ring with
/// "—" and its 5h controls; a known no-5h account with no reading now stays without them.
enum NoFiveHour {
    enum Capability: Equatable, Sendable { case has, none, unknown }

    /// The plan's 5h capability: the current reading decides when it carries a window, the last known one otherwise
    /// (a reading with neither window — credits only — says nothing about the plan).
    static func capability(_ usage: UsageData?, _ state: AccountState?) -> Capability {
        if let usage, usage.session != nil || usage.weekly != nil { return usage.session != nil ? .has : .none }
        switch state?.hasFiveHour {
        case true?: return .has
        case false?: return .none
        case nil: return .unknown
        }
    }

    /// Whether the account's 5h shapes are drawn — its ring on every surface, its Headline control and its "5h"
    /// reset-alert row: everywhere but on a plan known to have no 5h.
    static func shows(_ capability: Capability) -> Bool { capability != .none }

    /// `shows` from the reading and the stored state.
    static func planHasFive(_ usage: UsageData?, _ state: AccountState?) -> Bool { shows(capability(usage, state)) }
}
