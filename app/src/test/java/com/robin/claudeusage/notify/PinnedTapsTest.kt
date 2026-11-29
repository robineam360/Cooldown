package com.robin.claudeusage.notify

import com.robin.claudeusage.data.PinnedPick
import com.robin.claudeusage.notify.PinnedTaps.Target
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * CCRM-124 (Tap to All), wireframe 2026-11-29 §4a as decided 2026-11-29: which PendingIntent each view of the always-on
 * notification gets. Every tap opens Cooldown ("Tapping a number opens" is gone).
 */
class PinnedTapsTest {

    @Test
    fun `one account shown - the whole content opens that account`() {
        val plan = PinnedTaps.plan(PinnedPick.Shown(listOf("teams"), empty = false))
        assertEquals(Target.Account("teams"), plan.content)
        assertEquals(emptyList<Target>(), plan.rows)
        assertEquals(emptyList<Target>(), plan.rings)
        assertNull(plan.action)
    }

    @Test
    fun `two accounts - anywhere opens All, each ring its own account`() {
        val plan = PinnedTaps.plan(PinnedPick.Shown(listOf("gemini", "teams"), empty = false))
        assertEquals(Target.All, plan.content)
        assertEquals(listOf(Target.All, Target.All), plan.rows)
        assertEquals(listOf(Target.Account("gemini"), Target.Account("teams")), plan.rings)
        assertNull(plan.action)
    }

    @Test
    fun `three accounts - the third header's ring opens the third account`() {
        val plan = PinnedTaps.plan(PinnedPick.Shown(listOf("teams", "personal", "chatgpt"), empty = false))
        assertEquals(Target.All, plan.content)
        assertEquals(List(3) { Target.All }, plan.rows)
        assertEquals(
            listOf(Target.Account("teams"), Target.Account("personal"), Target.Account("chatgpt")),
            plan.rings,
        )
    }

    @Test
    fun `a reorder moves each ring's account with it - nothing resolves First at tap time`() {
        val before = PinnedTaps.plan(PinnedPick.Shown(listOf("gemini", "teams"), empty = false))
        val after = PinnedTaps.plan(PinnedPick.Shown(listOf("teams", "gemini"), empty = false))
        assertEquals(Target.Account("gemini"), before.rings[0])
        assertEquals(Target.Account("teams"), after.rings[0])
    }

    @Test
    fun `a ring intent's identity carries its account, so a reorder never reuses another account's intent`() {
        // PendingIntent identity = request code + Intent.filterEquals (data included, extras not).
        fun identities(keys: List<String>) = PinnedTaps.plan(PinnedPick.Shown(keys, empty = false)).rings
            .mapIndexed { rank, t -> PinnedTaps.requestCode(t, rank) to PinnedTaps.dataUri(t) }
        val before = identities(listOf("gemini", "teams"))
        val after = identities(listOf("teams", "gemini"))
        // Two accounts' ring intents differ.
        assertNotEquals(before[0], before[1])
        assertNotEquals(before[0].second, before[1].second)
        // Rank 0 keeps its stable code across the reorder, but the identity follows the account drawn there.
        assertEquals(before[0].first, after[0].first)
        assertNotEquals(before[0], after[0])
        assertEquals("cooldown://account/gemini", before[0].second)
        assertEquals("cooldown://account/teams", after[0].second)
        // Each account keeps its own Uri wherever it ranks.
        assertEquals(before[0].second, after[1].second)
        assertEquals(before[1].second, after[0].second)
        // Non-account targets carry no data.
        assertNull(PinnedTaps.dataUri(Target.All))
        assertNull(PinnedTaps.dataUri(Target.GroupSetting))
    }

    @Test
    fun `empty group - the body keeps its target and Choose group opens the setting`() {
        val plan = PinnedTaps.plan(PinnedPick.Shown(emptyList(), empty = true))
        assertEquals(Target.All, plan.content)
        assertEquals(Target.GroupSetting, plan.action)
        assertEquals("Choose group", PinnedTaps.CHOOSE_GROUP)
    }

    @Test
    fun `each rank has its own request code, clear of Refresh's and of each other`() {
        val refresh = PinnedNotification.NOTIF_ID
        val codes = listOf(
            PinnedTaps.requestCode(Target.Account("a"), 0),
            PinnedTaps.requestCode(Target.Account("b"), 1),
            PinnedTaps.requestCode(Target.Account("c"), 2),
            PinnedTaps.requestCode(Target.All),
            PinnedTaps.requestCode(Target.GroupSetting),
        )
        assertEquals(codes.size, codes.toSet().size)
        for (c in codes) assertNotEquals(refresh, c)
        // The single layout's account and First's ring share rank 0's code: the same purpose, the same account slot.
        assertEquals(refresh + 10, PinnedTaps.requestCode(Target.Account("x")))
    }
}
