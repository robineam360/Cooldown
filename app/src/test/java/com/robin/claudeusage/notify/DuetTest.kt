package com.robin.claudeusage.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins the CCRM-62 (Duet Notification) numbers — since CCRM-105 (Duet Stack) the stacked layout's
 * width budget, state words and drop order, since CCRM-122 (Third Account) the one-ring chrome
 * (wireframe 2026-11-29 §2b) and the three-header height and its large-font yield order (§2c).
 * The status-bar ring's account picker is gone: it always shows First (Robin, 2026-11-29).
 *
 * Plain JUnit, no Robolectric: [Duet] is deliberately free of Android types.
 */
class DuetTest {

    // --- CCRM-105 (Duet Stack): the width budget, wireframe §1 -------------------------

    @Test
    fun `CCRM-122 the chrome is 98 dp - First's ring box, the gap and the figure slot`() {
        // §2b: 48 (ring 36 at its left edge, 12 to the rows; the ring's 48 x 52 tap target) + 8 + 42. Was 136.
        assertEquals(48f, Duet.RING_BOX_DP)
        assertEquals(98f, Duet.CHROME_DP)
        assertEquals(98f, Duet.chromeDp(firstHasRing = true))
        // CCRM-121 (No 5h Hidden): a First with no 5h has no box at all: 8 + 42.
        assertEquals(50f, Duet.chromeDp(firstHasRing = false))
    }

    @Test
    fun `CCRM-122 the bars gain 38 dp at each width §2b draws`() {
        assertEquals(122f, Duet.barDp(Duet.contentDp(360))) // 220 - 98; was 84
        assertEquals(173f, Duet.barDp(Duet.contentDp(411))) // the Fold 7 cover, 271 - 98; was 135
        assertEquals(254f, Duet.barDp(Duet.contentDp(840))) // the Fold 7 inner, 352 - 98; was 216
        // First with no 5h (- 50): the page's 170 / 221 / 302.
        assertEquals(170f, Duet.barDp(220f, firstHasRing = false))
        assertEquals(221f, Duet.barDp(271f, firstHasRing = false))
        assertEquals(302f, Duet.barDp(352f, firstHasRing = false))
        // The floor: the bar never under 40, so the layout floor is 138 (90 with no ring).
        assertEquals(40f, Duet.barDp(138f))
        assertEquals(40f, Duet.barDp(120f))
        assertEquals(40f, Duet.barDp(90f, firstHasRing = false))
    }

    @Test
    fun `CCRM-121 a ringless row's figure says Weekly to TalkBack`() {
        // Inventory row 5: "No 5-hour window on this plan" is gone with the slot; the row reads "ChatGPT, Weekly, 31 percent".
        assertEquals("Weekly, 31 percent", Duet.rowFigureDescription(hasRing = false, pctText = "31%", dash = false))
        assertEquals("Weekly, +19 percent", Duet.rowFigureDescription(hasRing = false, pctText = "+19%", dash = false))
        assertEquals("Weekly, no reading", Duet.rowFigureDescription(hasRing = false, pctText = "—", dash = true))
        // A row with a ring is unchanged: its ring says "5-hour window, …", the figure reads as printed.
        assertNull(Duet.rowFigureDescription(hasRing = true, pctText = "52%", dash = false))
    }

    @Test
    fun `the nominal content width follows the screen class`() {
        // Keyed on the smallest width (a phone in landscape stays a phone); a phone's shade takes
        // about 140 dp around the view (measured on AOSP at 360 and 420 dp, One UI's cover at 411).
        assertEquals(220f, Duet.contentDp(360))
        assertEquals(271f, Duet.contentDp(411)) // the Fold 7 cover: the v1.8 pass measured 272
        assertEquals(280f, Duet.contentDp(420))
        assertEquals(352f, Duet.contentDp(600))
        assertEquals(352f, Duet.contentDp(840)) // the Fold 7 inner, a tablet
        assertEquals(160f, Duet.contentDp(300))
        assertEquals(138f, Duet.contentDp(270)) // never under the 98 + 40 floor (CCRM-122 (Third Account))
    }

    @Test
    fun `on the old 84 dp bar both tails drop and the names keep room`() {
        val bar = 84f // a 360 dp phone before CCRM-122; the rung's arithmetic is the bar's, not the screen's
        assertFalse(Duet.keepsTail(bar, 0, "Work", "Held · 3:40 PM", 1f))
        assertFalse(Duet.keepsTail(bar, 0, "Atlas", "Out · Fri", 1f))
        assertTrue(Duet.nameRoomDp(bar, 0, "Held", 1f) >= Duet.NAME_FLOOR_DP)
        assertTrue(Duet.nameRoomDp(bar, 0, "Out", 1f) >= Duet.NAME_FLOOR_DP)
    }

    @Test
    fun `CCRM-122 a 360 dp phone's 122 dp bar keeps both tails - rung 3 moved 38 dp narrower`() {
        val bar = Duet.barDp(Duet.contentDp(360))
        assertEquals(122f, bar)
        assertTrue(Duet.keepsTail(bar, 0, "Personal Max 20x", "Held · 3:40 PM", 1f))
        assertTrue(Duet.keepsTail(bar, 0, "Atlas", "Out · Thu", 1f))
        assertTrue(Duet.nameRoomDp(bar, 0, "Held · 3:40 PM", 1f) >= Duet.NAME_FLOOR_DP)
    }

    @Test
    fun `the figure slot holds a signed 18 sp figure`() {
        // "+19%" = 2.25 em; at 18 dp that is 40.5 dp, inside the 42 dp slot.
        val plus19 = TextFit.em("+19") + 0.58 * TextFit.em("%") // "%" at 58%
        assertTrue(TextFit.widthDp(plus19, Duet.FIGURE_SP, 1f) <= Duet.FIGURE_SLOT_DP)
    }

    // --- the state word -----------------------------------------------------------

    @Test
    fun `the state word follows the wireframe's precedence`() {
        // Sign in › No reading › Stale › Out · Thu › Held · 3:40 PM › Not started.
        assertEquals(Duet.Word.SIGN_IN, Duet.word(true, true, true, true, true, true))
        assertEquals(Duet.Word.NO_READING, Duet.word(false, true, true, true, true, true))
        assertEquals(Duet.Word.STALE, Duet.word(false, false, true, true, true, true))
        assertEquals(Duet.Word.OUT, Duet.word(false, false, false, true, true, true))
        assertEquals(Duet.Word.HELD, Duet.word(false, false, false, false, true, true))
        assertEquals(Duet.Word.NOT_STARTED, Duet.word(false, false, false, false, false, true))
        assertNull(Duet.word(false, false, false, false, false, false))
    }

    @Test
    fun `only Held and Out carry a tail`() {
        assertEquals("Held · 3:40 PM" to "Held", Duet.wordText(Duet.Word.HELD, "3:40 PM"))
        assertEquals("Out · Thu" to "Out", Duet.wordText(Duet.Word.OUT, "Thu"))
        assertEquals("Held" to "Held", Duet.wordText(Duet.Word.HELD, null))
        assertEquals("Sign in" to "Sign in", Duet.wordText(Duet.Word.SIGN_IN, "x"))
        assertEquals("No reading" to "No reading", Duet.wordText(Duet.Word.NO_READING, null))
        assertEquals("Stale" to "Stale", Duet.wordText(Duet.Word.STALE, null))
        assertEquals("Not started" to "Not started", Duet.wordText(Duet.Word.NOT_STARTED, null))
    }

    // --- the narrow drop order: bar, then the name to 24 dp, then the word's tail ----

    @Test
    fun `at the cover the name keeps 42 dp beside Held 3_40 PM`() {
        // Wireframe table, 272 dp: "name room 118 dp; 42 dp beside 'Held · 3:40 PM'".
        assertEquals(118f, Duet.nameRoomDp(136f, 0, null, 1f), 0.01f)
        // 42 dp in the wireframe's arithmetic; the line is padded 4% past the word's estimate (judge A2 F4).
        assertEquals(39f, Duet.nameRoomDp(136f, 0, "Held · 3:40 PM", 1f), 1f)
        assertTrue(Duet.keepsTail(136f, 0, "Personal Max 20x", "Held · 3:40 PM", 1f))
    }

    @Test
    fun `on a 114 dp bar the long name is at its floor, so Held drops its tail and Out keeps it`() {
        val bar = 114f // 250 dp of content under the old 136 dp chrome (212 under 98)
        assertEquals(bar, Duet.barDp(212f))
        assertFalse(Duet.keepsTail(bar, 0, "Personal Max 20x", "Held · 3:40 PM", 1f))
        assertTrue(Duet.keepsTail(bar, 0, "Atlas", "Out · Thu", 1f))
    }

    @Test
    fun `on a 90 dp bar both words drop their tails`() {
        val bar = 90f // 226 dp of content under the old chrome, 188 under 98
        assertFalse(Duet.keepsTail(bar, 0, "Personal Max 20x", "Held · 3:40 PM", 1f))
        assertFalse(Duet.keepsTail(bar, 0, "Atlas", "Out · Thu", 1f))
    }

    @Test
    fun `a name shorter than the floor needs only its own width`() {
        // "Al" is about 14 dp at 12 dp: the tail stays while the name itself still fits.
        val bar = 90f
        assertTrue(Duet.keepsTail(bar, 0, "Al", "Out · Thu", 1f))
    }

    @Test
    fun `the room the decision assumes is the room the padded line leaves`() {
        // Judge A2 F4: keepsTail and fillRow's end padding use one width for the word.
        val word = "Held · 3:40 PM"
        assertEquals(136f - 18f - Duet.wordPadDp(word, 1f), Duet.nameRoomDp(136f, 0, word, 1f), 0.001f)
        assertEquals(0f, Duet.wordPadDp(null, 1f))
    }

    @Test
    fun `a dot takes its 11 dp from the name, not from the word`() {
        assertEquals(Duet.nameRoomDp(136f, 0, "Held", 1f) - 11f, Duet.nameRoomDp(136f, 1, "Held", 1f), 0.01f)
    }

    // --- large fonts: the collapsed text is capped in dp ----------------------------

    @Test
    fun `the collapsed text follows the font scale up to its caps`() {
        assertEquals(12f, Duet.cappedDp(Duet.NAME_SP, 1f, Duet.NAME_CAP_DP))
        assertEquals(13.5f, Duet.cappedDp(Duet.NAME_SP, 1.3f, Duet.NAME_CAP_DP))
        assertEquals(13.5f, Duet.cappedDp(Duet.NAME_SP, 2f, Duet.NAME_CAP_DP))
        assertEquals(12f, Duet.cappedDp(Duet.WORD_SP, 2f, Duet.WORD_CAP_DP))
        assertEquals(18f, Duet.cappedDp(Duet.FIGURE_SP, 2f, Duet.FIGURE_CAP_DP))
        assertEquals(15.3f, Duet.cappedDp(Duet.FIGURE_SP, 0.85f, Duet.FIGURE_CAP_DP), 0.001f)
    }

    @Test
    fun `at font scale 2 the capped word still leaves the name room at the cover`() {
        // "Held · 3:40 PM" at the 12 dp cap is about 76 dp, padded 4%: 136 − 18 − 85 ≈ 33 dp of name.
        assertTrue(Duet.keepsTail(136f, 0, "Personal", "Held · 3:40 PM", 2f))
        assertTrue(Duet.nameRoomDp(136f, 0, "Held · 3:40 PM", 2f) in 31f..35f)
    }

    // --- the strip cap: ~120 dp of panel left under two header blocks -----------------

    @Test
    fun `the strip cap falls from three to one once more than one account shows`() {
        assertEquals(3, Duet.maxStrips(false))
        // CCBG-26 (Panel Scaling): one one-line strip is what ~120 dp holds beside the
        // two Weekly rows; anything more folds into the "+ n more" tail.
        assertEquals(1, Duet.maxStrips(true))
        // The single-account cap must stay the CCRM-44 (One Surface) constant itself,
        // not a copy of it that can drift.
        assertEquals(Conditions.MAX_STRIPS, Duet.maxStrips(false))
    }

    // --- CCRM-114 (Narrow Duet): rungs 4 and 5, addendum §N1 (variant C) ------------------------

    /**
     * One cell of the addendum's grids — collapsed content [w] dp at font [s] — with what its own `decide()` prints
     * (generated from the page's script, `design/2026-11-11-v20-narrow-duet-and-row-glyph-wireframes.html`): the word
     * shown (null: gone), whether it sits in the figure's slot, the "Stale" dot, and the name's room in dp. The page drew
     * them under the 136 dp chrome, so a cell's bar is [w] − 136; CCRM-122 (Third Account) §2b re-keys every rung on the
     * bar, so the same bar prints the same row at content [w] − 38 under the 98 dp chrome.
     */
    private data class Cell(
        val w: Int, val s: Float, val name: String, val word: Duet.Word, val full: String, val short: String,
        val dash: Boolean, val shown: String?, val slot: Boolean, val dot: Boolean, val room: Int,
    )

    private val narrowCells = listOf(
        Cell(226, 1f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 80), // P Sign in · No reading
        Cell(226, 1f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 62), // P Sign in · No reading
        Cell(220, 1f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 74), // P Sign in · No reading
        Cell(220, 1f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 56), // P Sign in · No reading
        Cell(200, 1f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 54), // P Sign in · No reading
        Cell(200, 1f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 36), // P Sign in · No reading
        Cell(176, 1f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 30), // P Sign in · No reading
        Cell(176, 1f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 22), // P Sign in · No reading
        Cell(226, 1f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 62), // P No reading · Not started
        Cell(226, 1f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 61), // P No reading · Not started
        Cell(220, 1f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 56), // P No reading · Not started
        Cell(220, 1f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 55), // P No reading · Not started
        Cell(200, 1f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 36), // P No reading · Not started
        Cell(200, 1f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 35), // P No reading · Not started
        Cell(176, 1f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 22), // P No reading · Not started
        Cell(176, 1f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 22), // P No reading · Not started
        Cell(226, 1f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 80), // P Sign in · Not started
        Cell(226, 1f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 61), // P Sign in · Not started
        Cell(220, 1f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 74), // P Sign in · Not started
        Cell(220, 1f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 55), // P Sign in · Not started
        Cell(200, 1f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 54), // P Sign in · Not started
        Cell(200, 1f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 35), // P Sign in · Not started
        Cell(176, 1f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 30), // P Sign in · Not started
        Cell(176, 1f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 22), // P Sign in · Not started
        Cell(226, 1f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 43), // S Held · spent
        Cell(226, 1f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, "Out", false, false, 47), // S Held · spent
        Cell(220, 1f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 37), // S Held · spent
        Cell(220, 1f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, "Out", false, false, 41), // S Held · spent
        Cell(200, 1f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 46), // S Held · spent
        Cell(200, 1f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, null, false, false, 46), // S Held · spent
        Cell(176, 1f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 22), // S Held · spent
        Cell(176, 1f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, null, false, false, 22), // S Held · spent
        Cell(226, 1f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 61), // S No 5h · not started
        Cell(220, 1f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 55), // S No 5h · not started
        Cell(200, 1f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 35), // S No 5h · not started
        Cell(176, 1f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 22), // S No 5h · not started
        Cell(226, 1f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 80), // S Sign in · no reading
        Cell(226, 1f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 62), // S Sign in · no reading
        Cell(220, 1f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 74), // S Sign in · no reading
        Cell(220, 1f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 56), // S Sign in · no reading
        Cell(200, 1f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 54), // S Sign in · no reading
        Cell(200, 1f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 36), // S Sign in · no reading
        Cell(176, 1f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 30), // S Sign in · no reading
        Cell(176, 1f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 22), // S Sign in · no reading
        Cell(226, 1f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, "Stale", false, false, 39), // S Stale · 91%
        Cell(220, 1f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, "Stale", false, false, 33), // S Stale · 91%
        Cell(200, 1f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, null, false, true, 35), // S Stale · 91%
        Cell(176, 1f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, null, false, false, 22), // S Stale · 91%
        Cell(226, 1f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 43), // S Long name · spent
        Cell(220, 1f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 37), // S Long name · spent
        Cell(200, 1f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 46), // S Long name · spent
        Cell(176, 1f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 22), // S Long name · spent
        Cell(226, 2f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 77), // P Sign in · No reading
        Cell(226, 2f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 57), // P Sign in · No reading
        Cell(220, 2f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 71), // P Sign in · No reading
        Cell(220, 2f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 51), // P Sign in · No reading
        Cell(200, 2f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 51), // P Sign in · No reading
        Cell(200, 2f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 46), // P Sign in · No reading
        Cell(176, 2f, "Teams", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 27), // P Sign in · No reading
        Cell(176, 2f, "Personal Max 20x", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 22), // P Sign in · No reading
        Cell(226, 2f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 57), // P No reading · Not started
        Cell(226, 2f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 56), // P No reading · Not started
        Cell(220, 2f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 51), // P No reading · Not started
        Cell(220, 2f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 50), // P No reading · Not started
        Cell(200, 2f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 46), // P No reading · Not started
        Cell(200, 2f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 46), // P No reading · Not started
        Cell(176, 2f, "Teams", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 22), // P No reading · Not started
        Cell(176, 2f, "Personal Max 20x", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 22), // P No reading · Not started
        Cell(226, 2f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 77), // P Sign in · Not started
        Cell(226, 2f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 56), // P Sign in · Not started
        Cell(220, 2f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 71), // P Sign in · Not started
        Cell(220, 2f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 50), // P Sign in · Not started
        Cell(200, 2f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 51), // P Sign in · Not started
        Cell(200, 2f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 46), // P Sign in · Not started
        Cell(176, 2f, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 27), // P Sign in · Not started
        Cell(176, 2f, "Teams", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 22), // P Sign in · Not started
        Cell(226, 2f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 41), // S Held · spent
        Cell(226, 2f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, "Out", false, false, 45), // S Held · spent
        Cell(220, 2f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 35), // S Held · spent
        Cell(220, 2f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, "Out", false, false, 39), // S Held · spent
        Cell(200, 2f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 46), // S Held · spent
        Cell(200, 2f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, null, false, false, 46), // S Held · spent
        Cell(176, 2f, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 22), // S Held · spent
        Cell(176, 2f, "Atlas", Duet.Word.OUT, "Out · Thu", "Out", false, null, false, false, 22), // S Held · spent
        Cell(226, 2f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 56), // S No 5h · not started
        Cell(220, 2f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 50), // S No 5h · not started
        Cell(200, 2f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, "Not started", true, false, 30), // S No 5h · not started
        Cell(176, 2f, "Side", Duet.Word.NOT_STARTED, "Not started", "Not started", true, null, false, false, 22), // S No 5h · not started
        Cell(226, 2f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 77), // S Sign in · no reading
        Cell(226, 2f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 57), // S Sign in · no reading
        Cell(220, 2f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 71), // S Sign in · no reading
        Cell(220, 2f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 51), // S Sign in · no reading
        Cell(200, 2f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 51), // S Sign in · no reading
        Cell(200, 2f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 46), // S Sign in · no reading
        Cell(176, 2f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 27), // S Sign in · no reading
        Cell(176, 2f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, null, false, false, 22), // S Sign in · no reading
        Cell(226, 2f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, "Stale", false, false, 37), // S Stale · 91%
        Cell(220, 2f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, null, false, true, 55), // S Stale · 91%
        Cell(200, 2f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, null, false, true, 35), // S Stale · 91%
        Cell(176, 2f, "Studio", Duet.Word.STALE, "Stale", "Stale", false, null, false, false, 22), // S Stale · 91%
        Cell(226, 2f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 41), // S Long name · spent
        Cell(220, 2f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, "Held", false, false, 35), // S Long name · spent
        Cell(200, 2f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 46), // S Long name · spent
        Cell(176, 2f, "Personal Max 20x", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, null, false, false, 22), // S Long name · spent
        Cell(272, 1f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", false, false, 76), // vc2 272
        Cell(272, 1f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", false, false, 58), // vc2 272
        Cell(253, 1f, "Product", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, "Sign in", true, false, 107), // vc2 253
        Cell(253, 1f, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 89), // vc2 253
        Cell(220, 1f, "Personal", Duet.Word.NO_READING, "No reading", "No reading", true, "No reading", true, false, 56), // vc2 220
    )

    @Test
    fun `every cell the addendum draws prints what the page prints - re-pinned on the bar`() {
        assertEquals(109, narrowCells.size)
        for (c in narrowCells) {
            val bar = maxOf(Duet.BAR_MIN_DP, c.w - 136f) // the page's bar
            assertEquals(bar, Duet.barDp(c.w - 38f)) // the same bar under the 98 dp chrome
            val fit = Duet.rowFit(bar, 0, c.name, c.word, c.full, c.short, c.dash, c.s)
            val at = "${c.w} dp, font ${c.s}, ${c.name} / ${c.full}"
            assertEquals(at, c.shown, fit.word)
            assertEquals(at, c.slot, fit.inSlot)
            assertEquals(at, c.dot, fit.staleDot)
            assertEquals(at, c.room, Math.round(fit.nameRoomDp))
        }
    }

    @Test
    fun `CCRM-122 the slot rule keys on the bar - under 218 dp of content with a ring, so a 360 dp phone no longer fires it`() {
        assertEquals(120f, Duet.NARROW_BAR_DP) // 256 - 136: the old content threshold, as a bar
        assertEquals(50f, Duet.SLOT_RUN_DP)
        fun slot(content: Float, ring: Boolean = true) =
            Duet.rowFit(Duet.barDp(content, ring), 0, "Design", Duet.Word.NO_READING, "No reading", "No reading", true, 1f).inSlot
        assertTrue(slot(217f)) // bar 119
        assertFalse(slot(218f)) // bar 120
        assertFalse(slot(Duet.contentDp(360))) // 220: rung 4 moved off the 360 dp phone (§2b)
        assertFalse(slot(Duet.contentDp(411))) // the Fold 7 cover
        assertTrue(slot(169f, ring = false)) // no ring: chrome 50, so under 170
        assertFalse(slot(170f, ring = false))
        // A row with a figure never gives it up, at any width.
        assertFalse(Duet.rowFit(40f, 0, "Work", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, 1f).inSlot)
    }

    @Test
    fun `Sign in never goes - the name gives instead`() {
        for (bar in listOf(90f, 84f, 64f, 40f)) for (s in listOf(1f, 2f)) {
            val fit = Duet.rowFit(bar, 0, "Personal Max 20x", Duet.Word.SIGN_IN, "Sign in", "Sign in", true, s)
            assertEquals("Sign in", fit.word)
        }
    }

    @Test
    fun `a word that still has its tail keeps the 24 dp floor - it drops the tail before it can go`() {
        // 124 dp of bar (a 400 dp phone): "Held · 3:40 PM" leaves the name 27 dp, under rung 5's 32 but over rung 2's
        // 24, so it keeps its tail rather than vanishing whole (the page's text: rung 5 is for a bare word).
        val fit = Duet.rowFit(124f, 0, "Personal", Duet.Word.HELD, "Held · 3:40 PM", "Held", false, 1f)
        assertEquals("Held · 3:40 PM", fit.word)
    }

    @Test
    fun `a row with no word is untouched`() {
        val fit = Duet.rowFit(84f, 0, "Teams", null, null, null, false, 1f)
        assertNull(fit.word)
        assertFalse(fit.inSlot)
        assertFalse(fit.staleDot)
    }

    @Test
    fun `a Stale that goes shares the row's one dot view - no extra room when it already shows (judge F3)`() {
        // 200 dp, First row with the update dot showing: the stale word goes and recolours that dot; the name keeps the
        // room it had beside one dot, not one less.
        val alone = Duet.rowFit(64f, 0, "Studio", Duet.Word.STALE, "Stale", "Stale", false, 1f)
        assertTrue(alone.staleDot)
        assertEquals(35, Math.round(alone.nameRoomDp))
        val shared = Duet.rowFit(64f, 1, "Studio", Duet.Word.STALE, "Stale", "Stale", false, 1f, dotShown = true)
        assertNull(shared.word)
        assertTrue(shared.staleDot)
        assertEquals(35, Math.round(shared.nameRoomDp))
    }

    // --- CCRM-122 (Third Account): the expanded height and the large-font yield order (§2c) -------------------

    private fun at(scale: Float) = TextFit.SpToDp { it * scale }
    private val rings3 = listOf(true, true, true)

    @Test
    fun `the budget table at font scale 1_0`() {
        val one = at(1f)
        assertEquals(60f, Duet.headerDp(hasRing = true, subShown = true, spDp = one))
        assertEquals(58f, Duet.headerDp(hasRing = false, subShown = true, spDp = one))
        // Two accounts, as shipped: 184 with a strip, 136 without, 155 under the synthetic band.
        val two = listOf(true, true)
        assertEquals(184f, Duet.yieldFor(two, Duet.PanelKind.STRIP, one).heightDp, 0.01f)
        assertEquals(136f, Duet.yieldFor(two, Duet.PanelKind.NONE, one).heightDp, 0.01f)
        assertEquals(155f, Duet.yieldFor(two, Duet.PanelKind.SYNTHETIC, one).heightDp, 0.01f)
        // Three: 236 with a strip, 198 without, 217 synthetic; ChatGPT third with no 5h: 196 (the page's sum).
        assertEquals(236f, Duet.yieldFor(rings3, Duet.PanelKind.STRIP, one).heightDp, 0.01f)
        assertEquals(198f, Duet.yieldFor(rings3, Duet.PanelKind.NONE, one).heightDp, 0.01f)
        assertEquals(217f, Duet.yieldFor(rings3, Duet.PanelKind.SYNTHETIC, one).heightDp, 0.01f)
        assertEquals(196f, Duet.yieldFor(listOf(true, true, false), Duet.PanelKind.NONE, one).heightDp, 0.01f)
        // Today's gaps kept with three would leave no margin: 254 of 256.
        val subs = listOf(true, true, true)
        assertEquals(254f, Duet.expandedDp(rings3, subs, Duet.PanelKind.STRIP, Duet.GAPS_TWO, one), 0.01f)
    }

    @Test
    fun `the gaps - 10, 10, 8 for two, 6, 8, 0 for three, 4, 4, 0 at the last rung`() {
        assertEquals(Duet.Gaps(10f, 10f, 8f), Duet.yieldFor(listOf(true, true), Duet.PanelKind.STRIP, at(1f)).gaps)
        assertEquals(Duet.Gaps(6f, 8f, 0f), Duet.yieldFor(rings3, Duet.PanelKind.STRIP, at(1f)).gaps)
        assertEquals(Duet.Gaps(4f, 4f, 0f), Duet.GAPS_MIN)
    }

    @Test
    fun `the yield order - Third's sub line, then Second's, then First's, then the gaps`() {
        fun y(s: Float) = Duet.yieldFor(rings3, Duet.PanelKind.STRIP, at(s))
        // The page's rungs: everything to about 1.21, rung 1 to about 1.27, rung 2 to about 1.41, rung 3 to about 2.1.
        assertEquals(0, y(1.0f).rung)
        assertEquals(0, y(1.2f).rung)
        assertEquals(listOf(true, true, true), y(1.2f).subShown)
        assertEquals(1, y(1.25f).rung)
        assertEquals(listOf(true, true, false), y(1.25f).subShown)
        // CCBG-112 (Ring Box Squeeze): a yielded header also drops its 16 dp time line (44 dp ring box, not 60), so each
        // rung saves more and the boundaries moved later: 1.3x needs only Third's, 1.5x Second's too.
        assertEquals(1, y(1.3f).rung) // 1.3x with a strip: Third's sub and time line gone, about 242 of 256
        assertEquals(listOf(true, true, false), y(1.3f).subShown)
        assertEquals(242f, y(1.3f).heightDp, 1f)
        assertEquals(2, y(1.5f).rung)
        assertEquals(listOf(true, false, false), y(1.5f).subShown)
        assertEquals(3, y(2.0f).rung) // Android's largest: all three sub lines gone, about 245 of 256
        assertEquals(listOf(false, false, false), y(2.0f).subShown)
        assertEquals(245f, y(2.0f).heightDp, 1f)
        assertEquals(Duet.GAPS_THREE, y(2.0f).gaps)
        // Rung 4 only past 2.1x on this arithmetic; it gives 8 dp more and keeps the strip.
        assertEquals(4, y(2.3f).rung)
        assertEquals(Duet.GAPS_MIN, y(2.3f).gaps)
    }

    @Test
    fun `the strip never drops and two accounts never yield`() {
        // No strip: nothing yields to about 1.6x (224 at 1.3x).
        assertEquals(0, Duet.yieldFor(rings3, Duet.PanelKind.NONE, at(1.3f)).rung)
        assertEquals(224f, Duet.yieldFor(rings3, Duet.PanelKind.NONE, at(1.3f)).heightDp, 1f)
        // The synthetic band: to about 1.4x (243 at 1.3x).
        assertEquals(0, Duet.yieldFor(rings3, Duet.PanelKind.SYNTHETIC, at(1.3f)).rung)
        assertEquals(243f, Duet.yieldFor(rings3, Duet.PanelKind.SYNTHETIC, at(1.3f)).heightDp, 1f)
        // Two accounts at 2.0x: as shipped, nothing yields whatever the estimate says.
        val two = Duet.yieldFor(listOf(true, true), Duet.PanelKind.STRIP, at(2f))
        assertEquals(0, two.rung)
        assertEquals(listOf(true, true), two.subShown)
    }

    @Test
    fun `CCBG-112 - a ring time line yields with its sub line, Third's first, and the ring is never clipped`() {
        for (scale in listOf(1.0f, 1.3f, 2.0f)) for (panel in listOf(Duet.PanelKind.STRIP, Duet.PanelKind.NONE)) {
            val sp = at(scale)
            val y = Duet.yieldFor(rings3, panel, sp)
            // Time lines go with their subs, in the same order (Third's, Second's, First's).
            assertEquals(y.subShown, y.timeShown)
            // Never Third's sub kept while Second's is gone, or Second's while First's is gone.
            for (i in 0 until 2) assertTrue(!y.subShown[i + 1] || y.subShown[i])
            // A ringed header is never shorter than its ring (44 dp), nor than the box with its time line while it shows.
            for (i in 0 until 3) {
                val h = Duet.headerDp(true, y.subShown[i], sp)
                assertTrue(h >= 44f)
                if (y.timeShown[i]) assertTrue(h >= 60f)
            }
            // The strip is kept: it is in the height the yield settled on.
            if (panel == Duet.PanelKind.STRIP) assertEquals(Duet.expandedDp(rings3, y.subShown, panel, y.gaps, sp), y.heightDp, 0.01f)
        }
        // At 2.0 with a strip every sub and time line has yielded, and the ring-only header is still 44 dp or taller.
        val big = Duet.yieldFor(rings3, Duet.PanelKind.STRIP, at(2f))
        assertEquals(listOf(false, false, false), big.timeShown)
        assertTrue(Duet.headerDp(true, false, at(2f)) >= 44f)
        assertEquals(44f, Duet.headerDp(true, false, at(0.5f)), 0.01f)
        assertEquals(60f, Duet.headerDp(true, true, at(1f)), 0.01f)
    }

    @Test
    fun `CCBG-112 - a yielded time line is restored on the next render, and the view is set both ways`() {
        // The yield is stateless: the render after 2.0x at 1.0x shows every time line again...
        assertEquals(listOf(false, false, false), Duet.yieldFor(rings3, Duet.PanelKind.STRIP, at(2f)).timeShown)
        assertEquals(listOf(true, true, true), Duet.yieldFor(rings3, Duet.PanelKind.STRIP, at(1f)).timeShown)
        // ...and fillRing sets the time line's visibility both ways (RemoteViews keeps what a reapply does not undo).
        val src = java.io.File("src/main/java/com/robin/claudeusage/notify/PinnedNotification.kt").readText()
        assertTrue(src.contains("val showTime = r.timeLeft != null && timeShown"))
        assertTrue(src.contains("setViewVisibility(ids.time, if (showTime) android.view.View.VISIBLE else android.view.View.GONE)"))
        assertTrue(src.contains("timeShown = subShown"))
    }

    @Test
    fun `the estimate takes every text size through the given sp conversion`() {
        // PinnedNotification passes the system's own conversion (non-linear above 1.0 on Android 14+). A conversion
        // that makes 1.3x text come out at 1.22x linear's size yields one rung earlier: Third's sub line only.
        val shrunk = TextFit.SpToDp { it * 1.22f }
        val y = Duet.yieldFor(rings3, Duet.PanelKind.STRIP, shrunk)
        assertEquals(1, y.rung)
        assertEquals(235f, y.heightDp, 1f)
    }
}
