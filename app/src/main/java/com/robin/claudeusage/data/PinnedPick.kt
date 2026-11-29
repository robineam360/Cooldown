package com.robin.claudeusage.data

/**
 * CCRM-122 (Third Account), rev C (`design/2026-11-29-beta-feedback-wireframes.html` §2a, §2a′, §2a″): which accounts
 * the always-on notification shows. No pickers: a group (All · Personal · Work, its own stored key `pinnedGroup`), the
 * Summary order (the one shared setting, `summaryOrder`) and a count (`pinnedCount`, 1 · 2 · 3). First, Second and
 * Third are ranks: the top of the group's accounts as the All tab ranks them. Pure, so `PinnedPickTest` pins it.
 */
object PinnedPick {

    /** The most the count can ask for: three header blocks under the expanded view's cap. */
    const val MAX_COUNT = 3

    /** The collapsed view's row cap: two rows, First's 5h ring only (§2b). */
    const val MAX_COLLAPSED = 2

    /** The "Show accounts" block, and with it any choice, exists with two or more signed-in accounts (§2a's gate). */
    fun blockShown(accountCount: Int): Boolean = accountCount >= 2

    /** `pinnedGroup` read: all / personal / work; absent or unknown reads as All (§2a, Q12). */
    fun group(stored: String?): SummaryFilter = SummaryFilter.parse(stored) ?: SummaryFilter.ALL

    /**
     * `pinnedCount` read (§2a, Q14): a stored 1 · 2 · 3 wins; with none written, an existing install reads 2 where a
     * Second is stored and still exists ([secondResolves]), otherwise 1 — so a fresh install (nothing stored) starts on 1.
     */
    fun count(stored: Int?, secondResolves: Boolean): Int =
        stored?.coerceIn(1, MAX_COUNT) ?: if (secondResolves) 2 else 1

    /** True when the chosen group has no accounts, so the notification is the "No Work accounts" message (§2a″). */
    fun groupEmpty(group: SummaryFilter, tags: List<AccountTag>): Boolean = !SummaryFilters.enabled(group, tags)

    /**
     * The rule (§2a′): take the group's accounts ([accounts], in your order, each with its tag), rank them exactly as
     * the All tab ranks that filter — the filter narrows first, then [SummaryRank.ordered] ranks — and take the first
     * [count]. Returns the keys in rank order: empty for an empty group.
     */
    fun pick(
        accounts: List<Pair<SummaryRank.Entry, AccountTag>>,
        group: SummaryFilter,
        order: SummaryOrder,
        count: Int,
    ): List<String> {
        val inGroup = accounts.filter { group.matches(it.second) }.map { it.first }
        return SummaryRank.ordered(inGroup, order).take(count.coerceIn(1, MAX_COUNT)).map { it.entry.key }
    }

    /**
     * What the notification is this build, from the signed-in accounts: with fewer than two there is no choice and the
     * single layout shows the one account ([single] true); otherwise the [pick], or [empty] for a group with none.
     */
    data class Shown(val keys: List<String>, val empty: Boolean) {
        /** One account shown — How many 1, a group of one, or a single signed-in account: today's single layout. */
        val single: Boolean get() = keys.size == 1
        /** The collapsed view's rows: min(shown, 2). */
        val collapsed: List<String> get() = keys.take(MAX_COLLAPSED)
        /** The expanded view's header blocks: min(shown, 3). */
        val expanded: List<String> get() = keys.take(MAX_COUNT)
    }

    fun shown(
        accounts: List<Pair<SummaryRank.Entry, AccountTag>>,
        group: SummaryFilter,
        order: SummaryOrder,
        count: Int,
    ): Shown {
        if (!blockShown(accounts.size)) return Shown(accounts.take(1).map { it.first.key }, empty = false)
        if (groupEmpty(group, accounts.map { it.second })) return Shown(emptyList(), empty = true)
        return Shown(pick(accounts, group, order, count), empty = false)
    }

    /** The empty-group notification's title: "No Work accounts" (§2a″). */
    fun emptyTitle(group: SummaryFilter): String = "No ${group.label} accounts"

    /** The 3 s note under the chips when an empty group is tapped (§2a). */
    fun disabledNote(group: SummaryFilter): String = "No ${group.label} accounts yet. Tag one in Accounts."

    /** The line under the chips while the stored group is empty (§2a″). */
    fun emptyLine(group: SummaryFilter): String {
        val others = SummaryFilter.entries.filter { it != group }.joinToString(" or ") { it.label }
        return "No ${group.label} accounts, so the notification has nothing to show. Tag one in Accounts, or choose $others."
    }

    /** The order line (§2a): "In Summary order: most used", worded as the Summary's header words it. */
    fun orderLine(order: SummaryOrder): String = "In Summary order: ${order.header}"

    /** The count's caption (§2a). */
    const val COUNT_CAPTION = "Up to this many, from the top of the order. The third shows when the notification is expanded."
}
