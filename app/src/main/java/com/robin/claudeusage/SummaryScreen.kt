package com.robin.claudeusage

import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import com.robin.claudeusage.ui.DragHandleIcon
import com.robin.claudeusage.data.TagMarks
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.robin.claudeusage.data.AccountRead
import com.robin.claudeusage.data.AccountTag
import com.robin.claudeusage.data.SummaryFilter
import com.robin.claudeusage.data.SummaryFilters
import com.robin.claudeusage.data.SummaryOrder
import com.robin.claudeusage.ui.SummaryFilterControl
import com.robin.claudeusage.ui.TagGlyph
import com.robin.claudeusage.data.HistoryPoint
import com.robin.claudeusage.data.Pace
import com.robin.claudeusage.data.Profile
import com.robin.claudeusage.data.Projection
import com.robin.claudeusage.data.SummaryRank
import com.robin.claudeusage.data.UsageData
import com.robin.claudeusage.data.UsageRepository
import com.robin.claudeusage.ui.AppPace
import com.robin.claudeusage.ui.Grammar
import com.robin.claudeusage.ui.GrammarRing
import com.robin.claudeusage.ui.GrammarRingBox
import com.robin.claudeusage.ui.grammarDigits
import com.robin.claudeusage.ui.grammarFigure
import com.robin.claudeusage.data.MapLayers
import com.robin.claudeusage.ui.PaceMapCard
import com.robin.claudeusage.ui.PaceMapEntry
import com.robin.claudeusage.ui.PaceMapGeometry
import com.robin.claudeusage.ui.PaceMapRules
import com.robin.claudeusage.ui.PaceText
import com.robin.claudeusage.ui.Palette
import com.robin.claudeusage.ui.Fmt
import com.robin.claudeusage.ui.ProviderMark
import com.robin.claudeusage.ui.SummaryRows
import com.robin.claudeusage.ui.appDark
import com.robin.claudeusage.ui.elapsedPercent
import com.robin.claudeusage.ui.hasTwoColumns
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * CCRM-98 (Summary Tab): the All tab — every account's week on one page, most room first,
 * then the Pace map (`design/2026-11-02-summary-tab.html` rev B: C1/C2 on the cover, S1–S3,
 * W1 two columns on the Fold's inner screen). Tapping a row opens that account's tab.
 */
@Composable
internal fun SummaryScreen(
    repo: UsageRepository,
    profiles: List<Profile>,
    mode: PaceText.Mode,
    use24h: Boolean,
    showOverPace: Boolean,
    tick: Int,
    onOpen: (Profile) -> Unit,
    /**
     * CCRM-124 (Tap to All): opened from the always-on notification — All is in force for this visit whatever the
     * remembered filter says, and the remembered value is not rewritten. A segment tapped during the visit is an
     * ordinary choice ([onVisitChoice] ends the visit and the choice is remembered as always).
     */
    allVisit: Boolean = false,
    onVisitChoice: () -> Unit = {},
) {
    val cache = remember { repo.cacheSettings() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val dark = appDark()
    // CCRM-110 (Account Tags): the filter in force — the remembered value when it names an enabled segment, else All.
    // The memory rule runs when the Summary comes on screen and whenever the tags change (BEHAVIOR-MOBILE §6).
    val tags = profiles.map { cache.tag(it) }
    var stored by remember { mutableStateOf(cache.summaryFilterStored()) }
    LaunchedEffect(tags) {
        cache.settleSummaryFilter(profiles)
        stored = cache.summaryFilterStored()
    }
    val filter = if (allVisit) SummaryFilter.ALL else SummaryFilters.inForce(stored, tags)
    val shown = profiles.filterIndexed { i, _ -> filter.matches(tags[i]) }
    var note by remember { mutableStateOf<SummaryFilter?>(null) }
    LaunchedEffect(note) {
        if (note != null) {
            delay(SummaryFilters.NOTE_MS)
            note = null
        }
    }
    // History files are read only when a fetch lands, not on every 5 s tick (Step 5 judge F4);
    // the tick still re-runs the time maths.
    val fetchedAts = shown.map { repo.snapshot(it).fetchedAt }
    val histories = remember(shown, fetchedAts) { shown.associateWith { repo.history().points(it) } }
    // Appearance › Summary order (Robin, 2026-11-02), also the header's sort menu (CCRM-110): keyed so a change
    // re-sorts at once.
    var order by remember { mutableStateOf(cache.summaryOrder()) }
    val rows = remember(shown, tick, histories, order) { summaryRows(repo, shown, histories) }
    // The one-line form follows the rows shown, not the accounts (CCRM-110).
    val compact = SummaryRows.compact(shown.size)
    // CCRM-109 (Quiet Accounts): only an account whose row prints 1% or more, with a reset clock, is plotted; the
    // foot line counts the rest. CCRM-111 (Map Layers): the three chips, remembered.
    val mapEntries = remember(rows, dark, use24h) {
        rows.mapNotNull { r ->
            if (!r.plotted) null else r.mapEntry(Palette.color(Palette.accentName(cache, r.profile), dark), use24h)
        }
    }
    val foot = remember(rows) { PaceMapRules.foot(rows.map { PaceMapRules.Account(it.used, it.clocked) }) }
    var layers by remember { mutableStateOf(cache.mapLayers()) }
    // One pin for both layouts, so a fold or unfold keeps it (judge F5).
    var pinned by rememberSaveable { mutableStateOf<String?>(null) }
    val openKey: (String) -> Unit = { key -> profiles.firstOrNull { it.key == key }?.let(onOpen) }
    val list: @Composable () -> Unit = {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SummaryHeader(
                    filter = filter,
                    tags = tags,
                    order = order,
                    onChoose = { f ->
                        cache.setSummaryFilter(f)
                        stored = f.key
                        note = null
                        onVisitChoice()
                    },
                    onDisabledTap = { note = it },
                    onOrder = { o ->
                        cache.setSummaryOrder(o)
                        order = o
                        // CCRM-122 (Third Account): the always-on notification follows the Summary order.
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                    },
                )
                note?.let {
                    Text(
                        SummaryFilters.disabledNote(it),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Spacer(Modifier.height(6.dp))
                // CCRM-115 (Row Tag Glyph): one decision for the whole list, measured on its tightest row.
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // CCRM-118 (Header Glyphs): the column exists while any row shown has a marked tag, then the fit rule.
                    val marks = cache.tagMarks()
                    val glyph = TagMarks.column(rows.map { cache.tag(it.profile) }, marks) &&
                        rowGlyphColumn(rows, repo, compact, mode, maxWidth.value)
                    Column(Modifier.fillMaxWidth()) {
                    rows.forEachIndexed { i, r ->
                        if (i > 0) HorizontalDivider()
                        val accent = Palette.color(Palette.accentName(cache, r.profile), dark)
                        val tag = cache.tag(r.profile)
                        if (compact) {
                            CompactSummaryRow(r, i + 1, accent, tag, glyph, marks[tag] != false, mode, use24h, showOverPace) { onOpen(r.profile) }
                        } else {
                            SummaryRow(
                                r, accent, r.name,
                                // API-CONTRACT §11's name, as Settings shows it.
                                repo.plan(r.profile)?.let { Fmt.planLabel(r.profile.provider, it, repo.tier(r.profile)) },
                                tag, glyph, marks[tag] != false, mode, use24h, showOverPace,
                            ) {
                                onOpen(r.profile)
                            }
                        }
                    }
                    }
                }
            }
        }
    }
    if (hasTwoColumns()) {
        // W1: the list on the left, a square map on the right.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) { list() }
            BoxWithConstraints(Modifier.weight(1f)) {
                MapCard(mapEntries, foot, layers, { layers = it; cache.setMapLayers(it) }, mode, maxWidth - 32.dp, pinned, { pinned = it }, openKey)
            }
        }
    } else {
        list()
        Spacer(Modifier.height(12.dp))
        MapCard(mapEntries, foot, layers, { layers = it; cache.setMapLayers(it) }, mode, 230.dp, pinned, { pinned = it }, openKey)
    }
    Spacer(Modifier.height(12.dp))
    SummaryStatus(repo, profiles, tick)
}

/** One account as the All tab reads it — the ranked entry plus what its row draws. */
internal data class SummaryRowModel(
    val profile: Profile,
    val name: String,
    val data: UsageData?,
    val elapsed: Double?,
    val group: SummaryRank.Group,
    val samples: List<Pair<Long, Double>>,
) {
    val weekly get() = data?.weekly
    val used get() = data?.weekly?.percent

    /** The week has a reset clock (an x on the map). */
    val clocked get() = weekly?.resetsAt != null && elapsed != null

    /** CCRM-109 (Quiet Accounts): on the map — a reading whose row prints 1% or more, with a reset clock. */
    val plotted get() = PaceMapRules.isPlotted(used, clocked)

    /**
     * The account's dot: a [plotted] account only. [use24h] words the callout's reset and forecast (CCRM-111 (Map
     * Layers)); the pace line and its forms are the row's own.
     */
    fun mapEntry(color: Color, use24h: Boolean, now: java.time.Instant = java.time.Instant.now()): PaceMapEntry? {
        val u = used ?: return null
        val gone = elapsed ?: return null
        val reset = weekly?.resetsAt?.toEpochMilli() ?: return null
        val trail = PaceMapGeometry.trail(samples, reset, Projection.WEEKLY_MS, gone, u)
        val estimate = Projection.forecast(samples, reset, u, Projection.WEEKLY_MS, now.toEpochMilli())
        val spent = Pace.isSpent(u)
        val held = group == SummaryRank.Group.HELD
        val pace = if (held) null else SummaryRows.paceLine(weekly, use24h, now)
        return PaceMapEntry(
            key = profile.key, name = name, color = color, gonePct = gone, usedPct = u, spent = spent, trail = trail,
            estimate = estimate, resetMs = reset, paceLine = pace,
            plainLine = if (pace != null) null
            else if (held) SummaryRows.heldWords(data?.session, weekly, use24h)
            else SummaryRows.words(weekly, elapsed, use24h, now),
            plainRed = spent,
            forecast = PaceMapRules.forecast(estimate, u, reset, now.toEpochMilli(), use24h),
            runsOut = PaceMapRules.runsOut(estimate, u, reset),
        )
    }
}

/** Reads every account, ranks them by [SummaryRank], and returns them in display order. */
internal fun summaryRows(
    repo: UsageRepository,
    profiles: List<Profile>,
    histories: Map<Profile, List<HistoryPoint>>,
): List<SummaryRowModel> {
    val now = System.currentTimeMillis()
    val cache = repo.cacheSettings()
    val read = profiles.associate { p ->
        val data = repo.snapshot(p).data
        val history: List<HistoryPoint> = histories[p].orEmpty()
        val elapsed = elapsedPercent(data?.weekly, Projection.WEEKLY_MS)
        // The one construction the notification ranks by too (CCRM-122 (Third Account)).
        val entry = SummaryRank.entry(p.key, data, history, now)
        val samples = data?.weekly?.resetsAt?.let {
            Projection.weeklySamples(history, it.toEpochMilli(), Projection.WEEKLY_MS)
        } ?: emptyList()
        p.key to Triple(p, entry, Pair(data, Pair(elapsed, samples)))
    }
    return SummaryRank.ordered(read.values.map { it.second }, cache.summaryOrder()).map { ranked ->
        val (p, _, rest) = read.getValue(ranked.entry.key)
        SummaryRowModel(p, cache.profileLabel(p), rest.first, rest.second.first, ranked.group, rest.second.second)
    }
}

/**
 * CCRM-110 (Account Tags), wireframe rev B §6 as amended: "Weekly", the All · Personal · Work control beside it, and
 * the sort menu at the right. CCRM-118 (Header Glyphs): the control is "All", person N, briefcase N, and the sort
 * button is always the current order's glyph and ▾ (one width for every order); from font scale 1.5 the control wraps
 * under the title across the whole width.
 */
@Composable
private fun SummaryHeader(
    filter: SummaryFilter,
    tags: List<AccountTag>,
    order: SummaryOrder,
    onChoose: (SummaryFilter) -> Unit,
    onDisabledTap: (SummaryFilter) -> Unit,
    onOrder: (SummaryOrder) -> Unit,
) {
    val wrap = LocalDensity.current.fontScale >= 1.5f
    Box(Modifier.fillMaxWidth()) {
        val control: @Composable (Modifier, Boolean) -> Unit = { m, fill ->
            SummaryFilterControl(
                current = filter,
                enabled = { SummaryFilters.enabled(it, tags) },
                count = { f -> tags.count { f.matches(it) } },
                onChoose = onChoose,
                onDisabledTap = onDisabledTap,
                modifier = m,
                fill = fill,
            )
        }
        if (wrap) {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Weekly", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.weight(1f))
                    SortMenu(order, onOrder)
                }
                Spacer(Modifier.height(8.dp))
                control(Modifier.fillMaxWidth(), true)
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Weekly", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.width(10.dp))
                control(Modifier, false)
                Spacer(Modifier.weight(1f))
                SortMenu(order, onOrder)
            }
        }
    }
}

/** CCRM-118: the sort button's glyph per order — drag handle, ring 20 %, timer, ring 85 %. */
@Composable
private fun SortGlyph(order: SummaryOrder, tint: Color, size: androidx.compose.ui.unit.Dp) {
    when (order) {
        SummaryOrder.YOURS -> DragHandleIcon(tint, Modifier.size(size))
        else -> Icon(
            painterResource(
                when (order) {
                    SummaryOrder.MOST_ROOM -> R.drawable.ic_sort_room
                    SummaryOrder.RESETS_SOONEST -> R.drawable.ic_sort_resets
                    else -> R.drawable.ic_sort_used
                },
            ),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size),
        )
    }
}

/**
 * The sort button: the current order's glyph (16 dp) and ▾; the four orders in the menu, each with its glyph and a check
 * on the current one; the same setting as Appearance › Summary order. TalkBack: "Sort order: <order>".
 */
@Composable
private fun SortMenu(order: SummaryOrder, onOrder: (SummaryOrder) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(8.dp)
    Box {
        Row(
            Modifier
                .heightIn(min = 28.dp)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                .clickable { open = true }
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .semantics { contentDescription = "Sort order: ${order.header}" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SortGlyph(order, ink, 16.dp)
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ink, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (value in SummaryOrder.entries) {
                DropdownMenuItem(
                    text = { Text(value.label) },
                    leadingIcon = { SortGlyph(value, ink, 20.dp) },
                    trailingIcon = if (value == order) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(20.dp)) }
                    } else null,
                    onClick = { open = false; onOrder(value) },
                    modifier = Modifier.semantics { selected = value == order },
                )
            }
        }
    }
}

/**
 * CCRM-115 (Row Tag Glyph): whether the list draws its glyph column. One answer for every row shown, measured on the
 * tightest — never row by row (BEHAVIOR-MOBILE §6; the pure rule is [SummaryRows.fullKeepsGlyph] and
 * [SummaryRows.oneLineKeepsGlyph]). [listDp] is the width inside the card's padding.
 */
@Composable
private fun rowGlyphColumn(rows: List<SummaryRowModel>, repo: UsageRepository, compact: Boolean, mode: PaceText.Mode, listDp: Float): Boolean {
    if (compact) return SummaryRows.oneLineKeepsGlyph(listDp)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val plans = rows.map { r -> repo.plan(r.profile)?.let { Fmt.planLabel(r.profile.provider, it, repo.tier(r.profile)) } }
    return remember(rows, plans, mode, listDp, density) {
        with(density) {
            fun wide(text: androidx.compose.ui.text.AnnotatedString, style: TextStyle) = measurer.measure(text, style).size.width.toDp().value
            val figureStyle = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold).grammarDigits()
            val measures = rows.mapIndexed { i, r ->
                val (figure, word) = AppPace.figureSigned(r.used, r.elapsed, mode)
                val figureText = buildAnnotatedString {
                    append(grammarFigure(figure))
                    if (word == "left") append(" left")
                }
                SummaryRows.FullMeasure(
                    nameDp = wide(androidx.compose.ui.text.AnnotatedString(r.name), TextStyle(fontSize = 15.sp)),
                    pillDp = plans[i]?.let { wide(androidx.compose.ui.text.AnnotatedString(it), TextStyle(fontSize = 11.sp)) + 10f },
                    figureDp = wide(figureText, figureStyle),
                )
            }
            SummaryRows.fullKeepsGlyph(listDp - SummaryRows.FULL_RING_COLUMN_DP, measures, 15.sp.toDp().value / 15f)
        }
    }
}

@Composable
private fun MapCard(
    entries: List<PaceMapEntry>,
    foot: PaceMapRules.Foot,
    layers: MapLayers,
    onLayers: (MapLayers) -> Unit,
    mode: PaceText.Mode,
    plotHeight: androidx.compose.ui.unit.Dp,
    pinned: String?,
    onPin: (String?) -> Unit,
    onOpen: (String) -> Unit,
) {
    PaceMapCard(entries, foot, layers, onLayers, mode, plotHeight, pinned, onPin, onOpen, Modifier.fillMaxWidth())
}

/**
 * The full row (C1), with CCRM-103 (Hybrid Notification)'s ring (shape grammar rev D S1,
 * `srow()`): a 48 dp 5h ring on the left spanning the row — absent on a plan with no 5h, the
 * row closing up (CCRM-121 (No 5h Hidden)), greyed on a spent week — then mark · name · plan pill · figure; the Weekly
 * bar with its neutral pace tick; the V1 caption; the words (no pace pip since 2026-11-02 —
 * Robin: the bar above already shows where the usage stands against the mark). Tapping the
 * figure swaps line 3 for the pace-mark readout for 3 s (P8). Spent and unread rows draw
 * line 1, the bar and the words at half strength.
 */
@Composable
private fun SummaryRow(
    r: SummaryRowModel,
    accent: Color,
    name: String,
    plan: String?,
    tag: AccountTag,
    glyph: Boolean,
    /** CCRM-118: this row's tag has its mark on; while the column exists, off leaves a blank slot of the glyph's width. */
    marked: Boolean,
    mode: PaceText.Mode,
    use24h: Boolean,
    showOverPace: Boolean,
    onClick: () -> Unit,
) {
    val dark = appDark()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val dim = if (SummaryRows.dimmed(r.group)) 0.5f else 1f
    val used = r.used
    val session = r.data?.session
    val sessionElapsed = elapsedPercent(session, Projection.SESSION_MS)
    // An unread account has no data to say it lacks a 5h: its ring is the bare track and "—".
    val ringState = if (r.data == null) GrammarRing.State.NORMAL else tileRingState(r.weekly)
    val ringFigure = AppPace.figure(session?.percent, sessionElapsed, mode).first
    val ringTone = PaceText.vsPaceTone(session?.percent, sessionElapsed)
    val ringFigureColor = if (mode == PaceText.Mode.VS_PACE && ringTone != PaceText.VsTone.USAGE &&
        ringState == GrammarRing.State.NORMAL
    ) Grammar.vsColor(ringTone, dark, Grammar.ink(dark), Grammar.ink(dark)) else null
    // CCRM-104 (Pace Line Parity) D5: a press on the figure underlines its caption for 3 s.
    var pressed by remember(r.profile) { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            delay(TAP_READOUT_MS)
            pressed = false
        }
    }
    val tapLabel = PaceText.caption(mode, r.used, r.elapsed)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = 9.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // CCRM-121 (No 5h Hidden): a plan with no 5h has no ring and no slot; the row closes up.
        if (showsFiveHourRing(r.data != null, session)) {
            GrammarRingBox(
                size = 48.dp,
                pct = session?.percent,
                elapsed = sessionElapsed,
                accent = accent,
                figure = ringFigure,
                description = ringDescription(ringFigure, mode, ringTone),
                state = ringState,
                figureColor = ringFigureColor,
                showOverPace = showOverPace,
            )
            Spacer(Modifier.width(12.dp))
        }
        Box(Modifier.weight(1f)) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.alpha(dim), verticalAlignment = Alignment.CenterVertically) {
                // CCBG-60 (Summary Line Clip): mark, name and pill share every dp the figure
                // leaves; the name gives way first, and the pill stays beside it.
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    // CCRM-115 (Row Tag Glyph): a person or briefcase, 14 dp and 4 dp, before the provider mark.
                    if (glyph) {
                        if (marked) TagGlyph(tag, SummaryRows.GLYPH_FULL_DP.dp, muted) else Spacer(Modifier.width(SummaryRows.GLYPH_FULL_DP.dp))
                        Spacer(Modifier.width(SummaryRows.GLYPH_GAP_DP.dp))
                    }
                    ProviderMark(r.profile.provider, size = 18.dp, tint = accent)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        name,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            // TalkBack reads the tag on the name, whether or not the glyph is drawn.
                            .semantics { contentDescription = SummaryRows.nameDescription(name, tag) },
                    )
                    plan?.let {
                        Spacer(Modifier.width(7.dp))
                        Text(
                            it,
                            fontSize = 11.sp,
                            color = muted,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.width(7.dp))
                // The figure in the grammar's type (rev D §1c), Vs pace signed in its colour
                // (CCRM-104 D1); Left keeps its word, as today. "—" unread.
                val (figure, word) = AppPace.figureSigned(used, r.elapsed, mode)
                Text(
                    buildAnnotatedString {
                        append(grammarFigure(figure))
                        if (word == "left") append(" left")
                    },
                    style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold).grammarDigits(),
                    maxLines = 1,
                    color = grammarFigureColor(used, r.elapsed, mode, accent),
                    // TalkBack reads the caption as the figure's click action (the tap target below
                    // carries no semantics of its own).
                    modifier = Modifier.semantics {
                        if (tapLabel != null) onClick(label = tapLabel) { pressed = true; true }
                    },
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.alpha(dim)) {
                UsageBarLine(
                    percent = used,
                    fillColor = if (used == null) muted else Palette.barColor(used, accent, dark),
                    height = 10.dp,
                    elapsedPercent = r.elapsed.takeIf { used != null },
                    showOverPace = showOverPace,
                    dashedRoom = true,
                )
            }
            PaceCaption(mode, used, r.elapsed, underline = pressed)
            Row(Modifier.padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                val full = if (r.group == SummaryRank.Group.HELD) SummaryRows.heldWords(session, r.weekly, use24h)
                else SummaryRows.words(r.weekly, r.elapsed, use24h)
                val pace = if (r.group == SummaryRank.Group.HELD) null else SummaryRows.paceLine(r.weekly, use24h)
                if (pace != null && pace.forms.isNotEmpty()) {
                    // CCRM-104 D3: the pace line, its forms measured on the row's real width.
                    PaceLineText(
                        pace, 13.sp, MaterialTheme.colorScheme.onSurface, FontWeight.Normal,
                        modifier = Modifier.weight(1f).alpha(dim),
                    )
                } else {
                    // CCBG-60 (Summary Line Clip): the held line's "resets <day>" goes first under
                    // the measured width; keyed on the width, so a fold or unfold measures again.
                    BoxWithConstraints(Modifier.weight(1f)) {
                        var short by remember(full, maxWidth) { mutableStateOf(false) }
                        Text(
                            if (short) SummaryRows.withoutReset(full) else full,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { if (!short && it.hasVisualOverflow && SummaryRows.withoutReset(full) != full) short = true },
                            modifier = Modifier.alpha(dim),
                        )
                    }
                }
            }
        }
        // CCBG-56 (Summary Readout Tap): the figure's own target, 80 × 48 dp over the figure
        // and the bar's end, consumes the tap (CCRM-104 D5: the caption underlines; nothing when
        // there is no caption) so the row's tap — open the account — never takes it. A plain gesture, no
        // ripple and no node of its own for TalkBack (the figure carries the action). Only
        // while there is a readout (Fable F7): a spent, unread or unclocked row's figure opens
        // the account like the rest of the row, rather than being a dead zone.
        val currentTap by rememberUpdatedState(tapLabel)
        if (tapLabel != null) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 80.dp, height = 48.dp)
                    .pointerInput(Unit) { detectTapGestures { if (currentTap != null) pressed = true } },
            )
        }
        }
    }
}

/** S2, from six accounts: rank · name · bar · word · figure on one line. */
@Composable
private fun CompactSummaryRow(
    r: SummaryRowModel,
    rank: Int,
    accent: Color,
    tag: AccountTag,
    glyph: Boolean,
    /** CCRM-118: this row's tag has its mark on; while the column exists, off leaves a blank slot of the glyph's width. */
    marked: Boolean,
    mode: PaceText.Mode,
    use24h: Boolean,
    showOverPace: Boolean,
    onClick: () -> Unit,
) {
    val dark = appDark()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val used = r.used
    val word = SummaryRows.compactWord(r.group, r.weekly, r.elapsed, r.data?.session, use24h)
    val spanTone = SummaryRows.compactTone(r.group, r.weekly, use24h)
    val onInk = MaterialTheme.colorScheme.onSurface
    // CCRM-104 D5: no caption on a one-line row, so a press swaps the word slot for it for 3 s.
    val caption = PaceText.caption(mode, used, r.elapsed)
    var pressed by remember(r.profile) { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            delay(TAP_READOUT_MS)
            pressed = false
        }
    }
    val wordColor = if (spanTone != null) Grammar.vsColor(spanTone, dark, onInk, onInk) else when (r.group) {
        SummaryRank.Group.HELD -> Palette.barColor(r.data?.session?.percent, accent, dark)
        SummaryRank.Group.ELIGIBLE -> MaterialTheme.colorScheme.onSurface
        else -> muted
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp)
            .alpha(if (SummaryRows.dimmed(r.group)) 0.5f else 1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        RankBadge(rank, accent)
        // CCRM-115: the glyph (12 dp, then 4 dp) sits between the rank disc and the name; as one group with the name
        // it costs the bar 16 dp and the row's gaps stay 7 dp.
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (glyph) {
                if (marked) {
                    TagGlyph(tag, SummaryRows.GLYPH_ONE_LINE_DP.dp, MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Spacer(Modifier.width(SummaryRows.GLYPH_ONE_LINE_DP.dp))
                }
                Spacer(Modifier.width(SummaryRows.GLYPH_GAP_DP.dp))
            }
            Text(
                r.name,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .width(64.dp)
                    .semantics { contentDescription = SummaryRows.nameDescription(r.name, tag) },
            )
        }
        Box(Modifier.weight(1f)) {
            UsageBarLine(
                percent = used,
                fillColor = if (used == null) muted else Palette.barColor(used, accent, dark),
                height = 8.dp,
                elapsedPercent = r.elapsed.takeIf { used != null },
                showOverPace = showOverPace,
            )
        }
        val forms = PaceText.captionForms(mode, used, r.elapsed)
        if (pressed && caption != null) {
            val measurer = rememberTextMeasurer()
            val slot = with(LocalDensity.current) { 90.dp.roundToPx() }
            val shown = PaceText.fitText(forms) {
                measurer.measure(it, TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)).size.width <= slot
            } ?: caption
            SwapText(shown, 12.5.sp, Modifier.width(90.dp))
        } else {
            // Judge F2: the duration and its word are never cut (core §6.3) — step to 10 sp before any ellipsis.
            val wordMeasurer = rememberTextMeasurer()
            val wordSlot = with(LocalDensity.current) { 90.dp.roundToPx() }
            val wordWeight = if (spanTone != null) FontWeight.SemiBold else null
            val wordSize = if (spanTone != null &&
                wordMeasurer.measure(word, TextStyle(fontSize = 12.5.sp, fontWeight = wordWeight)).size.width > wordSlot
            ) 10.sp else 12.5.sp
            Text(
                word,
                fontSize = wordSize,
                fontWeight = wordWeight,
                color = wordColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(90.dp),
            )
        }
        val (figure, _) = AppPace.figureSigned(used, r.elapsed, mode)
        Text(
            grammarFigure(figure),
            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold).grammarDigits(),
            textAlign = TextAlign.End,
            color = grammarFigureColor(used, r.elapsed, mode, accent),
            maxLines = 1,
            modifier = Modifier
                .width(40.dp)
                .clickable(enabled = caption != null, onClickLabel = caption) { pressed = true },
        )
    }
}

@Composable
private fun RankBadge(rank: Int, accent: Color) {
    Box(
        Modifier
            .size(17.dp)
            .clip(CircleShape)
            .background(accent),
        contentAlignment = Alignment.Center,
    ) {
        Text("$rank", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF121212))
    }
}

/** "Checked 1m ago ⟳" under the map: the stalest account's check; tapping refreshes all. */
@Composable
private fun SummaryStatus(repo: UsageRepository, profiles: List<Profile>, tick: Int) {
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    val snaps = remember(profiles, tick, refreshing) { profiles.map { repo.snapshot(it) } }
    StatusLine(
        fetchedAt = snaps.minOfOrNull { it.fetchedAt } ?: 0L,
        lastAttemptAt = snaps.maxOfOrNull { it.lastAttemptAt } ?: 0L,
        lastOk = snaps.all { it.lastStatus == "OK" },
        refreshing = refreshing,
        now = remember(tick) { System.currentTimeMillis() },
        sample = repo.isSample,
    ) {
        scope.launch {
            refreshing = true
            for (p in profiles) repo.refreshNow(p, manual = true)
            refreshing = false
        }
    }
}
