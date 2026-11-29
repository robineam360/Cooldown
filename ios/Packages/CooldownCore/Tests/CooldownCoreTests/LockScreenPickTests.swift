import Testing
@testable import CooldownCore

/// CCRM-122 (Third Account), wireframe rev C §2a′ / §2d / §2e: the Live Activity's accounts — group × Summary order ×
/// count, the empty group, one account, the defaults — and the compact rows' arithmetic.
@Suite("CCRM-122 Lock Screen pick")
struct LockScreenPickTests {
    /// §2a′'s sample at 2:00 PM, in your order: Teams (Work), Personal, ChatGPT (Personal), Gemini (Work). Pace: ChatGPT
    /// furthest under, then Personal, Gemini over, Teams furthest over. Weekly resets: Teams Sun, ChatGPT Wed, Gemini
    /// Thu, Personal Fri. Used: Gemini 61, Teams 52, Personal 50, ChatGPT 31.
    static let day: Int64 = 86_400_000
    static func c(_ key: String, _ tag: AccountTag, used: Double?, elapsed: Double?, resetDays: Int64?) -> LockScreenPick.Candidate {
        .init(tag: tag, entry: .init(key: key, usedPct: used, elapsedPct: elapsed, msUntilReset: resetDays.map { $0 * day },
                                     sessionBinding: false, sessionMsUntilReset: nil))
    }
    static let sample: [LockScreenPick.Candidate] = [
        c("Teams", .work, used: 52, elapsed: 20, resetDays: 1),
        c("Personal", .personal, used: 50, elapsed: 70, resetDays: 6),
        c("ChatGPT", .personal, used: 31, elapsed: 80, resetDays: 4),
        c("Gemini", .work, used: 61, elapsed: 50, resetDays: 5),
    ]

    func shown(_ group: SummaryFilter, _ order: SummaryOrder, _ count: Int, _ list: [LockScreenPick.Candidate] = sample) -> [String] {
        guard case .shown(let keys) = LockScreenPick.pick(list, group: group, order: order, count: count) else { return ["<empty>"] }
        return keys
    }

    @Test("§2a′'s table: group × order, How many 3 (All) and 2 (the groups of two)")
    func table() {
        #expect(shown(.all, .yours, 3) == ["Teams", "Personal", "ChatGPT"])
        #expect(shown(.all, .room, 3) == ["ChatGPT", "Personal", "Gemini"])
        #expect(shown(.all, .resets, 3) == ["Teams", "ChatGPT", "Gemini"])
        #expect(shown(.all, .used, 3) == ["Gemini", "Teams", "Personal"])
        for order in [SummaryOrder.yours, .resets] { #expect(shown(.work, order, 3) == ["Teams", "Gemini"], "\(order)") }
        for order in [SummaryOrder.room, .used] { #expect(shown(.work, order, 3) == ["Gemini", "Teams"], "\(order)") }
        for order in [SummaryOrder.yours, .used] { #expect(shown(.personal, order, 3) == ["Personal", "ChatGPT"], "\(order)") }
        for order in [SummaryOrder.room, .resets] { #expect(shown(.personal, order, 3) == ["ChatGPT", "Personal"], "\(order)") }
    }

    @Test("the count takes the top of the order; a smaller group shows what it has")
    func counts() {
        for order in SummaryOrder.allCases {
            let all = shown(.all, order, 3)
            #expect(shown(.all, order, 1) == Array(all.prefix(1)))
            #expect(shown(.all, order, 2) == Array(all.prefix(2)))
            #expect(shown(.work, order, 1).count == 1 && shown(.work, order, 2).count == 2 && shown(.work, order, 3).count == 2)
        }
    }

    @Test("the rows are the Summary's own ranking — the same call the All tab makes on the filtered entries")
    func sameAsSummary() {
        for group in SummaryFilter.allCases {
            for order in SummaryOrder.allCases {
                let entries = Self.sample.filter { group.tag == nil || $0.tag == group.tag }.map(\.entry)
                #expect(shown(group, order, 3) == Array(SummaryRank.ordered(entries, order).prefix(3).map(\.entry.key)))
            }
        }
    }

    @Test("a usage-based order re-ranks on the next update: Teams passes Gemini under most used")
    func reorder() {
        var later = Self.sample
        later[0] = Self.c("Teams", .work, used: 63, elapsed: 20, resetDays: 1)
        #expect(shown(.all, .used, 2) == ["Gemini", "Teams"])
        #expect(shown(.all, .used, 2, later) == ["Teams", "Gemini"])
    }

    @Test("an empty group: no rows, the tag named; the stored choice is not rewritten (it is an input)")
    func emptyGroup() {
        let personalOnly = Self.sample.filter { $0.tag == .personal }
        #expect(LockScreenPick.pick(personalOnly, group: .work, order: .yours, count: 2) == .groupEmpty(.work))
        #expect(LockScreenPick.isEmpty(.work, tags: personalOnly.map(\.tag)))
        #expect(!LockScreenPick.isEmpty(.all, tags: []))
        #expect(!LockScreenPick.isEmpty(.personal, tags: personalOnly.map(\.tag)))
    }

    @Test("one account: the group controls are hidden, so the stored group is ignored — that account is the single panel")
    func oneAccount() {
        let personal = [Self.sample[1]]
        for n in LockScreenPick.counts {
            for group in SummaryFilter.allCases {
                #expect(LockScreenPick.pick(personal, group: group, order: .used, count: n) == .shown(["Personal"]), "\(group) + one Personal")
            }
        }
        // A group of one among several accounts: the single panel, whatever the count.
        let oneWork = [Self.sample[0], Self.sample[1]]
        #expect(LockScreenPick.pick(oneWork, group: .work, order: .yours, count: 3) == .shown(["Teams"]))
        #expect(LockScreenPick.pick([], group: .work, order: .yours, count: 3) == .shown([]))
        #expect(LockScreenPick.pick([], group: .all, order: .yours, count: 3) == .shown([]))
        #expect(!LockScreenPick.gated(accountCount: 1) && LockScreenPick.gated(accountCount: 2))
    }

    @Test("the group applies from two accounts: none Work with Work stored → groupEmpty; the stored value survives one account")
    func groupNeedsTwo() {
        let stored = "work"
        let twoPersonal = [Self.sample[1], Self.sample[2]]
        #expect(LockScreenPick.pick(twoPersonal, group: LockScreenPick.group(stored: stored), order: .yours, count: 2) == .groupEmpty(.work))
        // Down to one account: ignored, not rewritten — the stored text is untouched and still reads as Work.
        #expect(LockScreenPick.pick([Self.sample[1]], group: LockScreenPick.group(stored: stored), order: .yours, count: 2) == .shown(["Personal"]))
        #expect(stored == "work" && LockScreenPick.group(stored: stored) == .work)
        // A second account returns: the kept Work applies again.
        let backToTwo = [Self.sample[1], Self.sample[0]]
        #expect(LockScreenPick.pick(backToTwo, group: LockScreenPick.group(stored: stored), order: .yours, count: 2) == .shown(["Teams"]))
    }

    @Test("eligibility before the count: an ineligible top account never takes the slot; none eligible → no rows")
    func eligibility() {
        func e(_ list: [LockScreenPick.Candidate], ineligible: Set<String>) -> [LockScreenPick.Candidate] {
            list.map { .init(tag: $0.tag, entry: $0.entry, eligible: !ineligible.contains($0.key)) }
        }
        // Most used ranks Gemini first; with Gemini ineligible the one slot goes to Teams, not to nobody.
        #expect(LockScreenPick.pick(e(Self.sample, ineligible: ["Gemini"]), group: .all, order: .used, count: 1) == .shown(["Teams"]))
        #expect(LockScreenPick.pick(e(Self.sample, ineligible: ["Gemini"]), group: .all, order: .used, count: 3)
                == .shown(["Teams", "Personal", "ChatGPT"]))
        #expect(LockScreenPick.pick(e(Self.sample, ineligible: ["Teams"]), group: .work, order: .yours, count: 1) == .shown(["Gemini"]))
        // None eligible: the group still has accounts, so not groupEmpty — no rows; one eligible again → its row.
        let none = e(Self.sample, ineligible: Set(Self.sample.map(\.key)))
        #expect(LockScreenPick.pick(none, group: .work, order: .yours, count: 2) == .shown([]))
        #expect(LockScreenPick.pick(none, group: .all, order: .yours, count: 3) == .shown([]))
        let back = e(Self.sample, ineligible: ["Teams", "Personal", "ChatGPT"])
        #expect(LockScreenPick.pick(back, group: .all, order: .yours, count: 3) == .shown(["Gemini"]))
    }

    @Test("defaults: group absent or unknown → All; a chosen count wins; fresh install 1; existing 1 only from exactly one pick, else 2")
    func defaults() {
        #expect(LockScreenPick.group(stored: nil) == .all)
        #expect(LockScreenPick.group(stored: "family") == .all)
        #expect(LockScreenPick.group(stored: "work") == .work)
        #expect(LockScreenPick.count(stored: nil, legacyKeys: nil, existingInstall: false) == 1, "fresh install")
        #expect(LockScreenPick.count(stored: nil, legacyKeys: nil, existingInstall: true) == 2, "never picked: showed two rows")
        #expect(LockScreenPick.count(stored: nil, legacyKeys: [], existingInstall: true) == 2)
        #expect(LockScreenPick.count(stored: nil, legacyKeys: ["teams"], existingInstall: true) == 1, "exactly one picked")
        #expect(LockScreenPick.count(stored: nil, legacyKeys: ["teams", "personal"], existingInstall: true) == 2, "two picked")
        #expect(LockScreenPick.count(stored: 3, legacyKeys: ["teams"], existingInstall: true) == 3, "a chosen count wins")
        #expect(LockScreenPick.count(stored: 7, legacyKeys: ["a", "b"], existingInstall: true) == 2, "an unknown stored value falls back")
        #expect(LockScreenPick.count(stored: 7, legacyKeys: nil, existingInstall: false) == 1)
    }

    @Test("§2d: three compact rows are 146 of 160 pt; each ring target 44 × 44 pt at a 44 pt pitch")
    func arithmetic() {
        typealias C = LockScreenPick.Compact
        #expect(C.height(rows: 3) == 146)
        #expect(C.height(rows: 3) <= C.cap && C.cap - C.height(rows: 3) == 14)
        #expect(C.target == 44 && C.pitch == 44, "targets meet edge to edge, no overlap")
        // The first and last targets reach 5 pt into the 12 pt padding, 7 pt clear of the panel's edge.
        #expect((C.target - C.row) / 2 == 5 && C.padding - (C.target - C.row) / 2 == 7)
    }
}
