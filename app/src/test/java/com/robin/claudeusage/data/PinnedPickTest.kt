package com.robin.claudeusage.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CCRM-122 (Third Account), rev C (`design/2026-11-29-beta-feedback-wireframes.html` §2a′): which accounts the always-on
 * notification shows — group × Summary order × How many, ranked by the Summary's own code. The four accounts are the
 * page's sample at 2:00 PM (Pace: ChatGPT −30, Personal −26, Gemini +10, Teams +25 in the page's words; Weekly resets
 * Teams Sun, ChatGPT Wed, Gemini Thu, Personal Fri), in your order Teams, Personal, ChatGPT, Gemini.
 */
class PinnedPickTest {

    private val day = 86_400_000L

    private fun entry(key: String, used: Double, elapsed: Double, resetDays: Int) = SummaryRank.Entry(
        key = key, usedPct = used, elapsedPct = elapsed, msUntilReset = resetDays * day,
        sessionBinding = false, sessionMsUntilReset = null,
    )

    // Pace by the core formula: Teams +40, Gemini +22, Personal −40, ChatGPT −57 — the page's order.
    private val sample = listOf(
        entry("teams", 52.0, 20.0, 1) to AccountTag.WORK,
        entry("personal", 50.0, 70.0, 6) to AccountTag.PERSONAL,
        entry("chatgpt", 31.0, 70.0, 4) to AccountTag.PERSONAL,
        entry("gemini", 61.0, 50.0, 5) to AccountTag.WORK,
    )

    private fun pick(group: SummaryFilter, order: SummaryOrder, count: Int = 3) =
        PinnedPick.pick(sample, group, order, count)

    @Test
    fun `All, every order, How many 3 - the page's table`() {
        assertEquals(listOf("teams", "personal", "chatgpt"), pick(SummaryFilter.ALL, SummaryOrder.YOURS))
        assertEquals(listOf("chatgpt", "personal", "gemini"), pick(SummaryFilter.ALL, SummaryOrder.MOST_ROOM))
        assertEquals(listOf("teams", "chatgpt", "gemini"), pick(SummaryFilter.ALL, SummaryOrder.RESETS_SOONEST))
        assertEquals(listOf("gemini", "teams", "personal"), pick(SummaryFilter.ALL, SummaryOrder.MOST_USED))
    }

    @Test
    fun `Work and Personal narrow first, then the order ranks`() {
        assertEquals(listOf("teams", "gemini"), pick(SummaryFilter.WORK, SummaryOrder.YOURS))
        assertEquals(listOf("teams", "gemini"), pick(SummaryFilter.WORK, SummaryOrder.RESETS_SOONEST))
        assertEquals(listOf("gemini", "teams"), pick(SummaryFilter.WORK, SummaryOrder.MOST_ROOM))
        assertEquals(listOf("gemini", "teams"), pick(SummaryFilter.WORK, SummaryOrder.MOST_USED))
        assertEquals(listOf("personal", "chatgpt"), pick(SummaryFilter.PERSONAL, SummaryOrder.YOURS))
        assertEquals(listOf("personal", "chatgpt"), pick(SummaryFilter.PERSONAL, SummaryOrder.MOST_USED))
        assertEquals(listOf("chatgpt", "personal"), pick(SummaryFilter.PERSONAL, SummaryOrder.MOST_ROOM))
        assertEquals(listOf("chatgpt", "personal"), pick(SummaryFilter.PERSONAL, SummaryOrder.RESETS_SOONEST))
    }

    @Test
    fun `the rows are always the Summary's top rows under the same filter and order`() {
        for (group in SummaryFilter.entries) for (order in SummaryOrder.entries) {
            val inGroup = sample.filter { group.matches(it.second) }.map { it.first }
            val summary = SummaryRank.ordered(inGroup, order).map { it.entry.key }
            for (count in 1..3) assertEquals("$group $order $count", summary.take(count), pick(group, order, count))
        }
    }

    @Test
    fun `How many caps both views - collapsed two, expanded three`() {
        val three = PinnedPick.shown(sample, SummaryFilter.ALL, SummaryOrder.YOURS, 3)
        assertEquals(listOf("teams", "personal"), three.collapsed)
        assertEquals(listOf("teams", "personal", "chatgpt"), three.expanded)
        assertFalse(three.single)
        val two = PinnedPick.shown(sample, SummaryFilter.ALL, SummaryOrder.YOURS, 2)
        assertEquals(listOf("teams", "personal"), two.collapsed)
        assertEquals(listOf("teams", "personal"), two.expanded)
        // "Up to": a group of two with How many 3 shows two, the Duet with two headers.
        val work = PinnedPick.shown(sample, SummaryFilter.WORK, SummaryOrder.YOURS, 3)
        assertEquals(listOf("teams", "gemini"), work.expanded)
    }

    @Test
    fun `How many 1, or a group of one, is the single layout on First`() {
        val one = PinnedPick.shown(sample, SummaryFilter.ALL, SummaryOrder.MOST_ROOM, 1)
        assertTrue(one.single)
        assertEquals(listOf("chatgpt"), one.keys)
        val groupOfOne = PinnedPick.shown(sample.take(3), SummaryFilter.WORK, SummaryOrder.YOURS, 3)
        assertTrue(groupOfOne.single)
        assertEquals(listOf("teams"), groupOfOne.keys)
    }

    @Test
    fun `the group applies only while its chips are shown - two or more signed-in accounts`() {
        // One signed-in account (Personal), Work stored: the group is ignored — that account, today's single layout.
        val stored = SummaryFilter.WORK
        val personalOnly = PinnedPick.shown(sample.subList(1, 2), stored, SummaryOrder.MOST_USED, 3)
        assertFalse(personalOnly.empty)
        assertTrue(personalOnly.single)
        assertEquals(listOf("personal"), personalOnly.keys)
        // Two accounts, none Work, Work stored: the chips are shown, so the group applies — the empty-group message.
        val twoPersonal = listOf(sample[1], sample[2])
        val emptyGroup = PinnedPick.shown(twoPersonal, stored, SummaryOrder.YOURS, 3)
        assertTrue(emptyGroup.empty)
        assertEquals(emptyList<String>(), emptyGroup.keys)
        // The stored value survives the one-account spell: the same stored Work applies again once a Work account joins.
        val workJoins = twoPersonal + sample[0]
        assertEquals(listOf("teams"), PinnedPick.shown(workJoins, stored, SummaryOrder.YOURS, 3).keys)
        // Two accounts (Work + Personal), the Work one removed: one left, so the stored Work is ignored again.
        val twoAccounts = listOf(sample[0], sample[1])
        assertEquals(listOf("teams"), PinnedPick.shown(twoAccounts, SummaryFilter.WORK, SummaryOrder.YOURS, 3).keys)
        val afterRemoval = PinnedPick.shown(twoAccounts.drop(1), SummaryFilter.WORK, SummaryOrder.YOURS, 3)
        assertFalse(afterRemoval.empty)
        assertEquals(listOf("personal"), afterRemoval.keys)
        // Two Work accounts, one removed: the one left is the single layout.
        val twoWork = listOf(sample[0], sample[3])
        assertEquals(listOf("teams", "gemini"), PinnedPick.shown(twoWork, SummaryFilter.WORK, SummaryOrder.YOURS, 3).keys)
        val oneLeft = PinnedPick.shown(twoWork.drop(1), SummaryFilter.WORK, SummaryOrder.YOURS, 3)
        assertTrue(oneLeft.single)
        assertEquals(listOf("gemini"), oneLeft.keys)
        // One account that matches the group: the single layout on it.
        val workAlone = PinnedPick.shown(sample.subList(0, 1), SummaryFilter.WORK, SummaryOrder.YOURS, 3)
        assertTrue(workAlone.single)
        assertFalse(workAlone.empty)
        assertEquals(listOf("teams"), workAlone.keys)
        // All over one account is always that account.
        assertEquals(listOf("personal"), PinnedPick.shown(sample.subList(1, 2), SummaryFilter.ALL, SummaryOrder.YOURS, 3).keys)
        assertFalse(PinnedPick.blockShown(1))
        assertTrue(PinnedPick.blockShown(2))
    }

    @Test
    fun `an empty group is the message, not a fall back to All`() {
        val allPersonal = sample.map { it.first to AccountTag.PERSONAL }
        val empty = PinnedPick.shown(allPersonal, SummaryFilter.WORK, SummaryOrder.YOURS, 2)
        assertTrue(empty.empty)
        assertEquals(emptyList<String>(), empty.keys)
        assertTrue(PinnedPick.groupEmpty(SummaryFilter.WORK, allPersonal.map { it.second }))
        assertFalse(PinnedPick.groupEmpty(SummaryFilter.ALL, emptyList()))
        assertEquals("No Work accounts", PinnedPick.emptyTitle(SummaryFilter.WORK))
        assertEquals(
            "No Work accounts, so the notification has nothing to show. Tag one in Accounts, or choose All or Personal.",
            PinnedPick.emptyLine(SummaryFilter.WORK),
        )
        assertEquals("No Personal accounts yet. Tag one in Accounts.", PinnedPick.disabledNote(SummaryFilter.PERSONAL))
    }

    @Test
    fun `migration defaults - the count from what v2_0 had, the group All`() {
        // Fresh install: nothing stored, no Second → 1.
        assertEquals(1, PinnedPick.count(stored = null, secondResolves = false))
        // Existing install with a Second set (and it still exists) → 2, today's Duet.
        assertEquals(2, PinnedPick.count(stored = null, secondResolves = true))
        // A tapped chip always wins, and a stray value is clamped.
        assertEquals(3, PinnedPick.count(stored = 3, secondResolves = false))
        assertEquals(1, PinnedPick.count(stored = 1, secondResolves = true))
        assertEquals(3, PinnedPick.count(stored = 9, secondResolves = false))
        assertEquals(1, PinnedPick.count(stored = 0, secondResolves = true))
        // pinnedGroup: absent or unknown reads All.
        assertEquals(SummaryFilter.ALL, PinnedPick.group(null))
        assertEquals(SummaryFilter.ALL, PinnedPick.group("none"))
        assertEquals(SummaryFilter.WORK, PinnedPick.group("work"))
    }

    @Test
    fun `the order line words the order as the Summary's header does`() {
        assertEquals("In Summary order: most used", PinnedPick.orderLine(SummaryOrder.MOST_USED))
        assertEquals("In Summary order: your order", PinnedPick.orderLine(SummaryOrder.YOURS))
    }
}
