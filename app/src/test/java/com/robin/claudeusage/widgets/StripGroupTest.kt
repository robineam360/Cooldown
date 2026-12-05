package com.robin.claudeusage.widgets

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.robin.claudeusage.R
import com.robin.claudeusage.data.AccountTag
import com.robin.claudeusage.data.SummaryFilter
import com.robin.claudeusage.widgets.WidgetFixtures.CHATGPT
import com.robin.claudeusage.widgets.WidgetFixtures.PRODUCT
import com.robin.claudeusage.widgets.WidgetFixtures.RESEARCH
import com.robin.claudeusage.widgets.WidgetFixtures.TEAMS
import com.robin.claudeusage.widgets.WidgetFixtures.pro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * CCRM-123 (Widget Group Filter), wireframe 2026-11-29 §3a–§3b: the Strip's group — the stored key and its default,
 * the filter (CCRM-110 (Account Tags) membership, registry order, then the Strip's four and "+N"), the emptied group's
 * message (Q8, no fall back to All) and the corner glyph only on a filtered Strip (Q9).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "420dpi")
class StripGroupTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    // Teams and Product are Work; Pro, ChatGPT and Research Personal.
    private val accounts = listOf(
        pro(), TEAMS.copy(tag = AccountTag.WORK), PRODUCT.copy(tag = AccountTag.WORK), CHATGPT, RESEARCH,
    )

    private fun strip(list: List<AccountInput>, group: SummaryFilter, dark: Boolean = true) =
        FaceStates.of(WidgetFixtures.input(Face.STRIP, list, null, dark = dark).copy(group = group))

    private fun inflate(bucket: Bucket, state: FaceState): View =
        WidgetFace.render(context, bucket.face, bucket, state).apply(context, FrameLayout(context))

    private fun shown(v: View): Boolean {
        var p: View? = v
        while (p != null) {
            if (p.visibility != View.VISIBLE) return false
            p = p.parent as? View
        }
        return true
    }

    private fun texts(root: View): List<String> = buildList {
        fun walk(v: View) {
            if (!shown(v)) return
            if (v is TextView) v.text?.toString()?.takeIf { it.isNotEmpty() }?.let { add(it) }
            if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
        walk(root)
    }

    // ---- the stored key ---------------------------------------------------------------

    @Test
    fun theGroupKey_absentReadsAll_soPlacedStripsAreUnchanged() {
        val prefs = WidgetPrefs(context)
        prefs.save(11, null, FaceWindow.SESSION, FaceBackground.SOLID)
        val raw = context.getSharedPreferences(WidgetPrefs.FILE, Context.MODE_PRIVATE)
        assertFalse(raw.contains("w11.group"))
        assertEquals(SummaryFilter.ALL, prefs.read(11).group)
        assertEquals(SummaryFilter.ALL, prefs.read(999).group)
    }

    @Test
    fun theGroupKey_isStoredPerWidget_andUnknownReadsAll() {
        val prefs = WidgetPrefs(context)
        prefs.save(12, null, FaceWindow.SESSION, FaceBackground.SOLID, group = SummaryFilter.WORK)
        prefs.save(13, null, FaceWindow.SESSION, FaceBackground.SOLID, group = SummaryFilter.PERSONAL)
        val raw = context.getSharedPreferences(WidgetPrefs.FILE, Context.MODE_PRIVATE)
        assertEquals("work", raw.getString("w12.group", null))
        assertEquals(SummaryFilter.WORK, prefs.read(12).group)
        assertEquals(SummaryFilter.PERSONAL, prefs.read(13).group)
        raw.edit().putString("w12.group", "family").commit()
        assertEquals(SummaryFilter.ALL, prefs.read(12).group)
    }

    @Test
    fun theGroupKey_movesWithTheIdAndIsPruned() {
        val prefs = WidgetPrefs(context)
        prefs.save(21, null, FaceWindow.SESSION, FaceBackground.SOLID, group = SummaryFilter.WORK)
        prefs.remap(intArrayOf(21), intArrayOf(22))
        assertEquals(SummaryFilter.WORK, prefs.read(22).group)
        assertEquals(SummaryFilter.ALL, prefs.read(21).group)
        prefs.delete(intArrayOf(22))
        val raw = context.getSharedPreferences(WidgetPrefs.FILE, Context.MODE_PRIVATE)
        assertFalse(raw.contains("w22.group"))
    }

    // ---- the filter -------------------------------------------------------------------

    @Test
    fun all_isTodaysStrip() {
        val s = strip(accounts, SummaryFilter.ALL)
        assertEquals(listOf("pro", "teams", "product", "chatgpt"), s.cells.map { it.key })
        assertEquals(1, s.overflow)
        assertNull(s.groupGlyph)
    }

    @Test
    fun aGroup_keepsOnlyItsAccounts_inRegistryOrder() {
        val work = strip(accounts, SummaryFilter.WORK)
        assertEquals(listOf("teams", "product"), work.cells.map { it.key })
        assertEquals(0, work.overflow)
        val personal = strip(accounts, SummaryFilter.PERSONAL)
        assertEquals(listOf("pro", "chatgpt", "research"), personal.cells.map { it.key })
    }

    @Test
    fun theFilterNarrowsBeforeTheFourAndThePlusN() {
        val many = (1..6).map { pro().copy(key = "w$it", label = "W$it", tag = AccountTag.WORK) } + pro()
        val s = strip(many, SummaryFilter.WORK)
        assertEquals(listOf("w1", "w2", "w3", "w4"), s.cells.map { it.key })
        assertEquals(2, s.overflow)
    }

    @Test
    fun anEmptiedGroup_isTheMessage_neverAll() {
        val s = strip(listOf(pro(), CHATGPT), SummaryFilter.WORK)
        assertEquals(FaceMessage.GROUP_EMPTY, s.message)
        assertTrue(s.cells.isEmpty())
        assertEquals(SummaryFilter.WORK, s.group)
        assertEquals("No Work accounts · tag one in Cooldown", WidgetFace.messageText(FaceMessage.GROUP_EMPTY, Bucket.STRIP_4X1, group = SummaryFilter.WORK).toString())
    }

    @Test
    fun noAccountsAtAll_staysSignIn() {
        assertEquals(FaceMessage.SIGN_IN, strip(emptyList(), SummaryFilter.WORK).message)
    }

    @Test
    fun theGroupIsStripOnly() {
        val ring = FaceStates.of(WidgetFixtures.input(Face.RING, accounts, "pro").copy(group = SummaryFilter.WORK))
        assertEquals("pro", ring.cells.single().key)
        assertNull(ring.groupGlyph)
    }

    @Test
    fun theConfigChips_dimAGroupWithNoAccounts() {
        val personalOnly = listOf(AccountTag.PERSONAL, AccountTag.PERSONAL)
        assertTrue(groupChipEnabled(SummaryFilter.ALL, personalOnly))
        assertTrue(groupChipEnabled(SummaryFilter.PERSONAL, personalOnly))
        assertFalse(groupChipEnabled(SummaryFilter.WORK, personalOnly))
        assertTrue(groupChipEnabled(SummaryFilter.ALL, emptyList()))
    }

    // ---- the face ---------------------------------------------------------------------

    @Test
    fun theGlyph_showsOnlyWhenFiltered() {
        for (bucket in Bucket.of(Face.STRIP)) for (dark in listOf(true, false)) {
            val all = inflate(bucket, strip(accounts, SummaryFilter.ALL, dark))
            assertFalse("$bucket All", shown(all.findViewById(R.id.strip_group_glyph)))
            assertFalse("$bucket All stamp glyph", shown(all.findViewById(R.id.strip_stamp_glyph)))
            val work = inflate(bucket, strip(accounts, SummaryFilter.WORK, dark))
            assertTrue("$bucket Work", shown(work.findViewById(R.id.strip_group_glyph)))
            assertTrue("$bucket Work reads its group", work.contentDescription.startsWith("Work accounts; Teams"))
        }
    }

    /** CCBG-110 (Glyph In The Corner): 16 dp from the top and start edge (clear of One UI's corner), 10 dp, in every Strip bucket. */
    @Test
    fun theGlyph_sitsSixteenDpFromTheCorner_inEveryBucket() {
        val d = context.resources.displayMetrics.density
        for (bucket in Bucket.of(Face.STRIP)) {
            val glyph = inflate(bucket, strip(accounts, SummaryFilter.WORK)).findViewById<View>(R.id.strip_group_glyph)
            val lp = glyph.layoutParams as FrameLayout.LayoutParams
            assertEquals("$bucket top", (16 * d).toInt(), lp.topMargin)
            assertEquals("$bucket start", (16 * d).toInt(), lp.marginStart)
            assertEquals("$bucket size", (10 * d).toInt(), lp.width)
            assertEquals("$bucket gravity", android.view.Gravity.TOP or android.view.Gravity.START, lp.gravity)
        }
    }

    /** CCBG-110: four cells and "+N" at the narrowest 4×1 (250 dp) — the first cell's ring is moved off the glyph. */
    @Test
    fun theDenseStrip_nudgesTheFirstCellClearOfTheGlyph() {
        val d = context.resources.displayMetrics.density
        val frame = Frame(Bucket.STRIP_4X1, 250f, 84f)
        val shift = WidgetFace.stripGlyphShift(frame, 4, true, 20f)
        assertTrue("dense row needs a nudge", shift > 0f)
        // Rebuild the ring's left edge with the shift: it must clear glyph end (26) + 4 dp.
        val g = WidgetFace.ring(frame, 5)!!
        val pitch = WidgetFace.stripPitch(frame, 4, true)
        val rowW = pitch * 4 + 6f + 20f
        val ringLeft = frame.padXDp + (frame.innerWidthDp - rowW) / 2f + shift + (pitch - shift / 4f - g.diameter) / 2f
        assertEquals(30f, ringLeft, 0.01f)
        // A roomy row (two cells) and an unfiltered one need none.
        assertEquals(0f, WidgetFace.stripGlyphShift(Bucket.STRIP_4X1.frame, 2, false, 0f), 0f)
        // The face: first cell carries the margin, only on a filtered Strip.
        val many = (1..6).map { pro().copy(key = "w$it", label = "W$it", tag = AccountTag.WORK) }
        val work = WidgetFace.render(context, Face.STRIP, frame, strip(many, SummaryFilter.WORK)).apply(context, FrameLayout(context))
        val cell0 = work.findViewById<View>(R.id.strip_cell0).layoutParams as ViewGroup.MarginLayoutParams
        // (the face measures the real "+N" text; the 20 dp above is an estimate, so allow a few dp)
        assertTrue("margin ${cell0.marginStart}px vs $shift dp", cell0.marginStart > 0 && kotlin.math.abs(shift * d - cell0.marginStart) <= 6f * d)
        val all = WidgetFace.render(context, Face.STRIP, frame, strip(many, SummaryFilter.ALL)).apply(context, FrameLayout(context))
        assertEquals(0, (all.findViewById<View>(R.id.strip_cell0).layoutParams as ViewGroup.MarginLayoutParams).marginStart)
    }

    /** CCBG-83 (Duet Reapply Residue) class: a host re-applies onto the existing hierarchy, so All must hide Work's glyphs. */
    @Test
    fun reapplyingAllOverWork_orOverTheEmptiedGroup_leavesNoResidue() {
        val emptied = strip(listOf(pro(), CHATGPT), SummaryFilter.WORK)
        for (bucket in Bucket.of(Face.STRIP)) {
            val view = inflate(bucket, strip(accounts, SummaryFilter.WORK))
            assertTrue("$bucket Work glyph", shown(view.findViewById(R.id.strip_group_glyph)))
            WidgetFace.render(context, bucket.face, bucket, strip(accounts, SummaryFilter.ALL)).reapply(context, view)
            assertFalse("$bucket group glyph", shown(view.findViewById(R.id.strip_group_glyph)))
            assertFalse("$bucket stamp glyph", shown(view.findViewById(R.id.strip_stamp_glyph)))
            assertEquals(View.GONE, view.findViewById<View>(R.id.strip_group_glyph).visibility)
            assertEquals(View.GONE, view.findViewById<View>(R.id.strip_stamp_glyph).visibility)

            val gone = inflate(bucket, emptied)
            WidgetFace.render(context, bucket.face, bucket, strip(accounts, SummaryFilter.ALL)).reapply(context, gone)
            assertFalse("$bucket empty row", shown(gone.findViewById(R.id.strip_empty_row)))
            assertFalse("$bucket empty col", shown(gone.findViewById(R.id.strip_empty_col)))
            assertFalse("$bucket empty glyph", shown(gone.findViewById(R.id.strip_empty_glyph)))
            assertFalse("$bucket empty glyph2", shown(gone.findViewById(R.id.strip_empty_glyph2)))
            assertTrue("$bucket strip back", shown(gone.findViewById(R.id.strip_col)))
        }
    }

    /** CCBG-120 (Stale Strip Glyph): a message state re-applied onto a filled group Strip must hide the corner glyph and stamp row. */
    @Test
    fun reapplyingAMessageOverAFilledGroupStrip_hidesTheCornerGlyphAndStamp() {
        val emptied = strip(listOf(pro(), CHATGPT), SummaryFilter.WORK)
        val unavailable = strip(accounts, SummaryFilter.WORK).copy(message = FaceMessage.UNAVAILABLE)
        for (bucket in Bucket.of(Face.STRIP)) for (message in listOf(emptied, unavailable)) {
            val view = inflate(bucket, strip(accounts, SummaryFilter.WORK))
            assertTrue("$bucket filled glyph", shown(view.findViewById(R.id.strip_group_glyph)))
            WidgetFace.render(context, bucket.face, bucket, message).reapply(context, view)
            assertEquals("$bucket ${message.message} glyph", View.GONE, view.findViewById<View>(R.id.strip_group_glyph).visibility)
            assertEquals("$bucket ${message.message} stamp row", View.GONE, view.findViewById<View>(R.id.strip_stamp_row).visibility)
            // And back: the fill path must set both again, exactly as a freshly inflated filled Strip has them.
            val filled = strip(accounts, SummaryFilter.WORK)
            val fresh = inflate(bucket, filled)
            WidgetFace.render(context, bucket.face, bucket, filled).reapply(context, view)
            assertTrue("$bucket refilled glyph", shown(view.findViewById(R.id.strip_group_glyph)))
            assertEquals("$bucket refilled stamp row", fresh.findViewById<View>(R.id.strip_stamp_row).visibility,
                view.findViewById<View>(R.id.strip_stamp_row).visibility)
        }
    }

    @Test
    fun the4x2Stamp_leadsWithTheGroup() {
        val all = texts(inflate(Bucket.STRIP_4X2, strip(accounts, SummaryFilter.ALL)))
        assertEquals("as of 6:26 PM", all.last())
        val work = inflate(Bucket.STRIP_4X2, strip(accounts, SummaryFilter.WORK))
        assertEquals("Work · as of 6:26 PM", texts(work).last())
        assertTrue(shown(work.findViewById(R.id.strip_stamp_glyph)))
        // 4×1 has no stamp, so no stamp row.
        val one = inflate(Bucket.STRIP_4X1, strip(accounts, SummaryFilter.WORK))
        assertFalse(shown(one.findViewById(R.id.strip_stamp_row)))
    }

    @Test
    fun theEmptiedGroupFace_4x1OneLine_4x2TwoLines() {
        val empty = strip(listOf(pro(), CHATGPT), SummaryFilter.WORK)
        val one = inflate(Bucket.STRIP_4X1, empty)
        assertEquals(listOf("No Work accounts · tag one in Cooldown"), texts(one))
        assertTrue(shown(one.findViewById(R.id.strip_empty_glyph)))
        assertFalse(shown(one.findViewById(R.id.strip_col)))
        assertFalse(shown(one.findViewById(R.id.w_msg)))
        val two = inflate(Bucket.STRIP_4X2, empty)
        assertEquals(listOf("No Work accounts", "tag one in Cooldown"), texts(two))
        assertTrue(shown(two.findViewById(R.id.strip_empty_glyph2)))
        assertEquals("No Work accounts tag one in Cooldown", two.contentDescription)
    }
}
