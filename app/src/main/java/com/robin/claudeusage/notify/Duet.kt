package com.robin.claudeusage.notify

import com.robin.claudeusage.data.UsageCache
import kotlin.math.max
import kotlin.math.min

/**
 * The pure decisions behind CCRM-62 (Duet Notification) — the always-on notification
 * carrying two accounts — in the stacked layout of CCRM-105 (Duet Stack).
 *
 * Everything that can be decided without a `Context`, a `Canvas` or a `SharedPreferences`
 * lives here so it is testable without Robolectric (`DuetTest`). Nothing in this file
 * touches Android: the `UsageCache.RING_*` / [Conditions.MAX_STRIPS] references are
 * `const val`s, inlined at compile time, and [TextFit] is plain Kotlin.
 *
 * The numbers are the approved ones from `design/2026-11-10-v20-feedback-wireframes.html` §1
 * (rev B). They are not adjustable knobs — each one falls out of the width or height
 * arithmetic drawn there, and the notes below say which.
 */
object Duet {

    // --- the collapsed width budget (wireframe 2026-11-29 §2b) ---------------------------

    /** First's 5h ring at the left — the only ring collapsed since CCRM-122 (Third Account). */
    const val RING_DP = 36f
    /**
     * The ring's box: the ring at its left edge and 12 dp to its right, the row's full height — the ring's 48 × 52 dp
     * tap target (CCRM-124 (Tap to All), §4a). It is what sets the ring-to-row gap at 12 dp.
     */
    const val RING_BOX_DP = 48f
    /** From the rows to the figure slot. */
    const val COLUMN_GAP_DP = 8f
    /** The figure's fixed slot at each row's right: "+19%" is 2.25 em × 18 = 40.5 dp. */
    const val FIGURE_SLOT_DP = 42f

    /** 48 + 8 + 42: everything but the bar (§2b). The ring box and the figure slot never shrink. */
    const val CHROME_DP = RING_BOX_DP + COLUMN_GAP_DP + FIGURE_SLOT_DP

    /** The bar's minimum, as the halves' was: the layout floor is 98 + 40 = 138 dp. */
    const val BAR_MIN_DP = 40f

    // The name line, 15 dp tall over the bar: mark 14, 4, name 12 sp, state word 11 sp at the right.
    const val MARK_DP = 14f
    const val MARK_GAP_DP = 4f
    /** The 6 dp condition dot and its 5 dp margin, after the name. */
    const val DOT_DP = 11f
    /** The state word's start padding. */
    const val WORD_GAP_DP = 6f
    /** The name ellipsizes down to this, and only then does the state word drop its tail. */
    const val NAME_FLOOR_DP = 24f

    const val NAME_SP = 12f
    const val WORD_SP = 11f
    const val FIGURE_SP = 18f

    /**
     * Wireframe §1 (Robin, 2026-11-10: "cap the collapsed text"): a fixed 42 dp slot and a 52 dp
     * height cannot follow the font scale, so the collapsed Duet's text is capped in dp — as the
     * ring's bore figure already is. A stated exception to foundations §2 ("true sp") for this one
     * view; the expanded view scales as before.
     */
    const val FIGURE_CAP_DP = 18f
    const val NAME_CAP_DP = 13.5f
    const val WORD_CAP_DP = 12f

    /** [sp] at [fontScale], in dp, never above [capDp]. */
    fun cappedDp(sp: Float, fontScale: Float, capDp: Float): Float = min(sp * fontScale, capDp)

    /**
     * The collapsed content width the layout is drawn for. A RemoteViews never learns it, so it
     * is a nominal per screen class, keyed on the smallest width so a phone turned sideways stays
     * a phone. From 600 dp up, the Fold 7 inner shade's ≈352 dp (wireframe §1's table). Below
     * that, the screen less [PHONE_SHADE_CHROME_DP]: the shade's margins, the card's padding,
     * the app icon's column and the expand button. Measured 2026-11-11 (Step A2): the AOSP shade
     * gave 280 dp at 420 dp and 220 at 360; the Fold 7 cover's One UI shade gave 272 at 411 (the
     * v1.8 pass). Only the bar bitmap's nominal width and the state word's tail depend on it.
     */
    fun contentDp(smallestScreenWidthDp: Int): Float = when {
        smallestScreenWidthDp >= 600 -> 352f
        else -> (smallestScreenWidthDp.toFloat() - PHONE_SHADE_CHROME_DP).coerceAtLeast(CHROME_DP + BAR_MIN_DP)
    }

    /** What a phone's shade takes around a collapsed custom view (see [contentDp]). */
    const val PHONE_SHADE_CHROME_DP = 140f

    /**
     * The bar's length at [contentDp]: whatever the chrome leaves, never under [BAR_MIN_DP].
     * Both rows' bars share it, so they share one left edge and one length. It is also the
     * nominal width the bar bitmap is drawn at, so `fitXY` stretches it by a few percent at most.
     */
    fun barDp(contentDp: Float, firstHasRing: Boolean = true): Float = max(BAR_MIN_DP, contentDp - chromeDp(firstHasRing))

    /**
     * CCRM-122 (Third Account), §2b: only First's ring stands collapsed, in its 48 dp box → [CHROME_DP] (98). CCRM-121
     * (No 5h Hidden): a First whose plan has no 5h has no box at all, and the bars take the room → 8 + 42 = 50.
     */
    fun chromeDp(firstHasRing: Boolean): Float =
        (if (firstHasRing) RING_BOX_DP else 0f) + COLUMN_GAP_DP + FIGURE_SLOT_DP

    /**
     * CCRM-121 (No 5h Hidden), inventory row 5: the slot that said "No 5-hour window on this
     * plan" is gone, so a ringless row's figure says which window it is — TalkBack reads the row
     * "ChatGPT, Weekly, 31 percent". A row with a ring keeps the plain figure (null: no override).
     */
    fun rowFigureDescription(hasRing: Boolean, pctText: String, dash: Boolean): String? = when {
        hasRing -> null
        dash -> "Weekly, no reading"
        else -> "Weekly, " + pctText.replace("%", " percent")
    }

    // --- the state word ------------------------------------------------------------------

    /**
     * The word a row carries at its right, in precedence order (wireframe §1): the first that
     * applies wins; the other row is unaffected.
     */
    enum class Word { SIGN_IN, NO_READING, STALE, OUT, HELD, NOT_STARTED }

    fun word(
        signIn: Boolean,
        noReading: Boolean,
        stale: Boolean,
        weekSpent: Boolean,
        held: Boolean,
        notStarted: Boolean,
    ): Word? = when {
        signIn -> Word.SIGN_IN
        noReading -> Word.NO_READING
        stale -> Word.STALE
        weekSpent -> Word.OUT
        held -> Word.HELD
        notStarted -> Word.NOT_STARTED
        else -> null
    }

    /**
     * A row's word in full and with its tail dropped: "Held · 3:40 PM" / "Held", "Out · Thu" /
     * "Out"; the others have no tail. [clock] is the 5h's reset for [Word.HELD] and the Weekly's
     * reset (its weekday, or the bare clock later today) for [Word.OUT]; null leaves the word bare.
     */
    fun wordText(word: Word, clock: String?): Pair<String, String> {
        val head = when (word) {
            Word.SIGN_IN -> "Sign in"
            Word.NO_READING -> "No reading"
            Word.STALE -> "Stale"
            Word.OUT -> "Out"
            Word.HELD -> "Held"
            Word.NOT_STARTED -> "Not started"
        }
        val tailed = (word == Word.OUT || word == Word.HELD) && clock != null
        return (if (tailed) "$head · $clock" else head) to head
    }

    /** The state word's width with its 6 dp gap, in dp; 0 for none. */
    fun wordDp(word: String?, fontScale: Float): Float =
        if (word == null) 0f
        else WORD_GAP_DP + TextFit.widthDp(TextFit.em(word), 1f, cappedDp(WORD_SP, fontScale, WORD_CAP_DP))

    /**
     * How far the name line's end is padded so the name ellipsizes before the word: the word's
     * estimated width plus 4%, since [TextFit]'s estimate ran about 2% narrow on the Fold 7.
     */
    fun wordPadDp(word: String?, fontScale: Float): Float = if (word == null) 0f else wordDp(word, fontScale) * 1.04f

    /**
     * The name's room on its line: the bar's length less the mark, its gap, the dots and the word
     * as the line is padded for it ([wordPadDp]), so the decision and the layout agree.
     */
    fun nameRoomDp(barDp: Float, dots: Int, word: String?, fontScale: Float): Float =
        barDp - MARK_DP - MARK_GAP_DP - dots * DOT_DP - wordPadDp(word, fontScale)

    /**
     * The narrow drop order (wireframe §1, Astra C1-4): the bar absorbs first (the layout's
     * weight), then the name ellipsizes to its 24 dp floor, and only then does the state word
     * drop its tail. True keeps [full]; the layout ellipsizes the name against what is left.
     */
    fun keepsTail(barDp: Float, dots: Int, name: String, full: String, fontScale: Float): Boolean {
        val nameDp = TextFit.widthDp(TextFit.em(name, bold = true), 1f, cappedDp(NAME_SP, fontScale, NAME_CAP_DP))
        return nameRoomDp(barDp, dots, full, fontScale) >= min(NAME_FLOOR_DP, nameDp)
    }

    // --- CCRM-114 (Narrow Duet): rungs 4 and 5 (addendum §N1, Robin's variant C) ---------------

    /**
     * Under this bar a row with no figure gives its slot to the word (rung 4). It was "under 256 dp of content" with the
     * 136 dp chrome; CCRM-122 (Third Account) §2b keys every rung on the bar, so the same bar fires it: under 218 dp of
     * content with First's ring box (chrome 98), under 170 with none (50). A 360 dp phone (220) no longer fires it.
     */
    const val NARROW_BAR_DP = 120f
    /** How much further the name line runs over the gap and the empty figure slot: 8 + 42. */
    const val SLOT_RUN_DP = COLUMN_GAP_DP + FIGURE_SLOT_DP
    /** Rung 5's floor: about "Pers…" at 12 sp, what a 360 dp phone already prints beside "Held" (N1-Q3). */
    const val NAME_FLOOR_BARE_DP = 32f

    /**
     * One collapsed row's text after the drop order: [word] as printed (null: none), whether it sits in the figure's
     * slot ([inSlot]: the figure view goes, the bar's end is padded [SLOT_RUN_DP] so it keeps its length), and whether
     * a word that went leaves "Stale"'s 6 dp fault-red dot ([staleDot]); [nameRoomDp] is what the name is left.
     */
    data class RowFit(val word: String?, val inSlot: Boolean, val staleDot: Boolean, val nameRoomDp: Float)

    /**
     * The narrow drop order, one order everywhere (addendum §N1):
     * 1. the bar absorbs (the layout's weight);
     * 2. the name ellipsizes to [NAME_FLOOR_DP] beside a word with a tail;
     * 3. the word drops its tail ([keepsTail]);
     * 4. under a [NARROW_BAR_DP] bar a row with no figure ([dash]) gives its "—" to the word, which sits right-aligned
     *    in the figure's slot, the name line [SLOT_RUN_DP] longer (variant C);
     * 5. a bare word that still leaves the name under [NAME_FLOOR_BARE_DP] (or under the name's own width, if less)
     *    goes — its row still says it (ring, red figure, "—", track) and the expanded view says it in full; "Stale"
     *    leaves its fault-red dot while the name keeps that floor beside it; "Sign in" never goes, the name gives.
     * Rung 5 is read as the page's text says, for a *bare* word: a word still carrying its tail has the 24 dp floor of
     * rung 2, and loses its tail (3) before it can go (5).
     */
    fun rowFit(
        barDp: Float,
        dots: Int,
        name: String,
        word: Word?,
        full: String?,
        short: String?,
        dash: Boolean,
        fontScale: Float,
        /**
         * The row's one condition dot view is already showing (the update strip on First, a Free-plan fault): a "Stale"
         * that goes recolours it fault red (the row's own fault wins, as in the expanded header) and costs no more room.
         */
        dotShown: Boolean = false,
    ): RowFit {
        if (word == null || full == null) return RowFit(null, inSlot = false, staleDot = false, nameRoomDp(barDp, dots, null, fontScale))
        val bare = short ?: full
        val nameDp = TextFit.widthDp(TextFit.em(name, bold = true), 1f, cappedDp(NAME_SP, fontScale, NAME_CAP_DP))
        fun room(w: String?, run: Float, extraDots: Int = 0) = nameRoomDp(barDp + run, dots + extraDots, w, fontScale)
        val shown = if (keepsTail(barDp, dots, name, full, fontScale)) full else bare
        val inSlot = dash && barDp < NARROW_BAR_DP
        val run = if (inSlot) SLOT_RUN_DP else 0f
        val floor = min(NAME_FLOOR_BARE_DP, nameDp)
        if (shown == bare && word != Word.SIGN_IN && room(shown, run) < floor) {
            val extra = if (dotShown) 0 else 1
            val dot = word == Word.STALE && room(null, 0f, extraDots = extra) >= floor
            return RowFit(null, inSlot = false, staleDot = dot, room(null, 0f, extraDots = if (dot) extra else 0))
        }
        return RowFit(shown, inSlot, staleDot = false, room(shown, run))
    }

    /**
     * How many condition strips the expanded panel may draw.
     *
     * Android caps the expanded custom view; two Duet header blocks and their gaps spend
     * 136 dp of it, leaving ~120 dp for the panel. The two Weekly rows the panel exists
     * for take 78 of that as native rows (CCBG-26 (Panel Scaling)), which leaves room for
     * exactly **one** one-line strip (38 dp). So the CCRM-44 (One Surface) cap of
     * [Conditions.MAX_STRIPS] falls to 1 whenever a Second account is set; the rest fold
     * into a "+ n more" tail on that one line.
     */
    fun maxStrips(hasSecond: Boolean): Int = if (hasSecond) 1 else Conditions.MAX_STRIPS


    // --- CCRM-122 (Third Account): the expanded view's height and the large-font yield order (§2c) ---------------

    /** Android's expanded custom-view cap, "about 256 dp" (the Fold 7 gave about 272). */
    const val EXPANDED_CAP_DP = 256f
    const val EXPANDED_TOP_DP = 2f
    const val EXPANDED_BOTTOM_DP = 4f
    /** A header with a 5h: the 44 dp ring, 3, its 13 dp time line — fixed dp, not sp. */
    const val RING_HEADER_DP = 60f
    /** CCBG-112 (Ring Box Squeeze): the ring box's minimum height, the ring alone (its time line yielded). */
    const val RING_BOX_MIN_DP = 44f
    /** The synthetic band (rev E §9c) that replaces the strip under the synthetic series. */
    const val SYNTHETIC_BAND_DP = 19f

    /** The expanded gaps: between headers, before the panel, under the strip. */
    data class Gaps(val between: Float, val beforePanel: Float, val afterStrip: Float)

    /** Two accounts, as shipped: 10 / 10 / 8. */
    val GAPS_TWO = Gaps(10f, 10f, 8f)
    /** Three accounts: 6 / 8 / 0 (236 of 256 with a strip at font scale 1.0). */
    val GAPS_THREE = Gaps(6f, 8f, 0f)
    /** Three accounts, rung 4: everything at its minimum, 4 / 4 / 0. */
    val GAPS_MIN = Gaps(4f, 4f, 0f)

    /** What the panel under the headers carries: nothing, the one-line strip, or (synthetic) the band instead. */
    enum class PanelKind { NONE, STRIP, SYNTHETIC }

    /**
     * The large-font yield (§2c, Astra 4): which sub lines stay ([subShown], in rank order) and which gaps apply.
     * [rung] 0 is everything; 1 drops Third's sub line, 2 Second's too, 3 First's too, 4 the gaps to their minimum.
     */
    data class Yield(val rung: Int, val subShown: List<Boolean>, val gaps: Gaps, val heightDp: Float) {
        /** CCBG-112 (Ring Box Squeeze): a header's ring time line yields with its sub line, in the same order. */
        val timeShown: List<Boolean> get() = subShown
    }

    /** The label line: 19 dp at 14 sp (font scale 1.0). */
    internal fun labelLineDp(spDp: TextFit.SpToDp): Float = spDp.dp(TextFit.EXPANDED_TITLE_SP) * 19f / TextFit.EXPANDED_TITLE_SP
    /** The sub line with its 4 dp margin: 16 dp of text at 12 sp. */
    internal fun subLineDp(spDp: TextFit.SpToDp): Float = 4f + spDp.dp(SUB_SP) * 16f / SUB_SP
    /** The one-line strip: 12 dp of padding, 18 dp of text at 12 sp. */
    internal fun stripDp(spDp: TextFit.SpToDp): Float = 12f + spDp.dp(SUB_SP) * 18f / SUB_SP

    private const val SUB_SP = 12f

    /**
     * One header block's height: its text column — label line, 4 + 13 dp bar, 2 dp, the sub line if it shows — or the
     * ring and its time line (60 dp) where the account has a 5h, whichever is taller. 58 dp with no ring at 1.0.
     */
    internal fun headerDp(hasRing: Boolean, subShown: Boolean, spDp: TextFit.SpToDp): Float {
        val column = labelLineDp(spDp) + 4f + 13f + 2f + (if (subShown) subLineDp(spDp) else 0f)
        // CCBG-112 (Ring Box Squeeze): the ring box is the 44 dp ring plus, while the time line shows (it yields with the
        // sub line), 3 + 13 dp; a ringed header is never shorter than it.
        val ringBox = if (subShown) RING_HEADER_DP else RING_BOX_MIN_DP
        return max(if (hasRing) ringBox else 0f, column)
    }

    /** The expanded view's estimated height (a RemoteViews cannot be measured, as [rowFit] cannot measure widths). */
    internal fun expandedDp(rings: List<Boolean>, subShown: List<Boolean>, panel: PanelKind, gaps: Gaps, spDp: TextFit.SpToDp): Float {
        val headers = rings.indices.sumOf { headerDp(rings[it], subShown[it], spDp).toDouble() }.toFloat()
        val between = gaps.between * (rings.size - 1).coerceAtLeast(0)
        val panelDp = when (panel) {
            PanelKind.NONE -> 0f
            PanelKind.STRIP -> gaps.beforePanel + stripDp(spDp) + gaps.afterStrip
            PanelKind.SYNTHETIC -> SYNTHETIC_BAND_DP
        }
        return EXPANDED_TOP_DP + headers + between + panelDp + EXPANDED_BOTTOM_DP
    }

    /**
     * §2c: the yield order. Two accounts (or one) are as shipped and nothing yields. Three: when the estimate passes
     * [EXPANDED_CAP_DP], Third's sub line goes, then Second's, then First's, then the gaps go to their minimum — each
     * only when the one before was not enough. The strip never drops; no text is capped.
     */
    internal fun yieldFor(rings: List<Boolean>, panel: PanelKind, spDp: TextFit.SpToDp): Yield {
        val n = rings.size
        if (n < 3) {
            val all = List(n) { true }
            return Yield(0, all, GAPS_TWO, expandedDp(rings, all, panel, GAPS_TWO, spDp))
        }
        var last: Yield? = null
        for (rung in 0..4) {
            val subs = List(n) { i -> rung < n - i } // rung 1 drops index 2, rung 2 index 1, rung 3 index 0
            val gaps = if (rung == 4) GAPS_MIN else GAPS_THREE
            val y = Yield(rung, subs, gaps, expandedDp(rings, subs, panel, gaps, spDp))
            if (y.heightDp <= EXPANDED_CAP_DP) return y
            last = y
        }
        return last!!
    }
}
