# Surface spec: the always-on notification, the status-bar ring, the reset pings (Android)

Covers the pinned always-on notification (single account and the Duet, collapsed and expanded), its
status-bar ring glyph, the condition strips, and the reset-ping notifications. Describes **v2.0 as
built**; the approving wireframe for each part is linked in that part's Sources. Code is the truth:
where an approved wireframe and the code disagree, the code is documented and a "Differs from" line says
so. **When you change a surface, update this file in the same commit.**

Not covered: reset-ping *rules* (modes, thresholds) live in [BEHAVIOR-MOBILE.md](../BEHAVIOR-MOBILE.md)
section 2 and the condition rules in its section 3; they are linked, not repeated. Widgets, the app and
shared foundations are in the sibling files of this folder.

Paths below are relative to `app/src/main/`; Kotlin lives under `java/com/robin/claudeusage/`.

## 0. What exists today (read first)

| Thing a designer might expect | Today |
|---|---|
| Notification styles Gauge / Number tile / Progress bar / Huge number | **Only "Huge number" exists.** The other three were removed by CCRM-61 (Settings Diet) on 2026-09-09; there is no "Notification style" setting. Everything below is the Huge number style, which is the only one built from custom RemoteViews and the only one that can carry two accounts. |
| Status-bar glyph choice Ring / Pie / Battery / Number | **Ring only** (no setting). Drawn by the rails gauge, NEEDLE pace mark. |
| Quick Settings tile (CCRM-11 (Tile Reset Time)) | **Does not ship.** Removed by CCRM-61 (Settings Diet); no tile service or manifest entry exists. Section 6 keeps the facts that came out of it. |
| Standalone usage, pace, sign-in, stale and update notifications | **Do not exist.** Every one is a strip inside the pinned panel (section 5). The only standalone notification is the reset ping (section 7). |

Settings that drive this surface (Settings, "Always-on notification" section, plus Appearance):

| Setting (exact label) | Values | Effect |
|---|---|---|
| "Always-on usage notification" | on / off | Off removes the notification and its status-bar ring; subtitle: "Silent and ongoing, with a status-bar icon. Nothing else posts on its own except the reset pings below." |
| "Show accounts" | chips "All" · "Personal" · "Work" (the tags led by their 13 dp outlined glyph); default All | CCRM-122 (Third Account), rev C §2a: which group the notification shows, its own stored key `pinnedGroup` (all / personal / work; absent = All), never the Summary's `summaryFilter`. A group with no accounts is dimmed (38%); a tap selects nothing and shows "No Work accounts yet. Tag one in Accounts." for 3 s (bodySmall, muted); TalkBack "Work, dimmed". A stored group that empties shows chosen and dimmed over "No Work accounts, so the notification has nothing to show. Tag one in Accounts, or choose All or Personal." The block (this row, the order line and "How many") exists with two or more signed-in accounts and the switch on. |
| The order line (read-only) | "In Summary order: <your order · most room first · resets soonest · most used> · Change" | bodySmall, muted; "Change" (accent, a 48 dp high target) opens Settings › Appearance at Summary order. The one Summary order setting (`summaryOrder`) also orders the notification; changing it (here, in Appearance, or in the All tab's sort menu) rebuilds the notification at once. |
| "How many" | chips "1" · "2" · "3" | `pinnedCount`. Up to that many accounts from the top of the order; caption "Up to this many, from the top of the order. The third shows when the notification is expanded." Absent reads 2 where v2.0's Second is still stored and still exists, else 1 (a fresh install: 1); written only when a chip is tapped. |
| Removed (CCRM-122, CCRM-124 (Tap to All)) | | The First / Second pickers, "Status-bar icon shows" (it always shows First) and "Tapping a number opens" (every tap opens Cooldown; the manifest `<queries>` for the three provider apps went with it). The stored `pinnedProfile` / `pinnedSecondProfile` stay, unwritten (Second is read only for "How many"'s default); `statusRingShows` and `pinnedTapTarget` are never read again. |
| Appearance: "Usage display" | "Used" / "Left" | Flips every digit readout (section 1.4). Bars and the ring keep drawing the spend. |
| Appearance: "Reset time" | "Countdown" / "Clock time" | Which form leads in a reset line (section 1.4). |
| Appearance: "Show red past the pace mark" | on / off | Gates the red slice past the pace mark on bars and ring; the pace mark itself always draws. |
| Appearance: "Time format", "Theme color" | | 12/24 h in reset lines; accent colour ("Per provider" by default, so two accounts differ by colour as well as by mark). |

The sample mode (CCRM-113 (Sample Port)) never reaches the notification, the status-bar icon or the reset pings: they read
the real accounts and settings (or show nothing), and the sample's settings never redraw them (`Surfaces.refresh` refuses a
sample cache). Only the debug synthetic series is touched: it pauses while the sample is open and resumes on Exit.

**Which accounts show (CCRM-122 (Third Account), rev C §2a′).** No picks: take the signed-in accounts in the chosen
group, rank them exactly as the All tab ranks that filter (`SummaryRank.entry` and `SummaryRank.ordered`, the Summary's
own code), take the first How many (`PinnedPick`). First, Second and Third are those ranks, recomputed on every build —
a refresh, a change of group, count, order or tag, an account added or removed — and drawn in the new order in the same
silent update (no animation, no alert, no hold-off; ties fall to your order). The group applies only while the group
chips are shown — two or more signed-in accounts; there the filter applies first and the layout follows from what is
left: one account shown (How many 1, or a group of one) → section 1; two → section 2's Duet with two headers; three →
the Duet collapsed (First and Second, First's ring only) and three headers expanded; an empty group → 2.7. With one
signed-in account the stored group is ignored (kept, never rewritten) and that account is section 1's single layout,
so a stored Work over one Personal account shows the Personal account, and an empty group only happens where "Choose
group" reaches visible chips.

## 1. The pinned notification, one account shown

### 1.1 Delivery facts

| Fact | Value | Source |
|---|---|---|
| Channel | id `pinned_usage_v2`, name "Pinned usage", importance LOW (silent, no heads-up, keeps the status-bar icon) | `notify/PinnedNotification.kt:76` |
| Flags | ongoing, only-alert-once, no timestamp, category status; kept alive by a foreground service (CCRM-67 (Pin Service)) so it stays pinned near the top | `notify/PinnedNotification.kt`, `notify/PinnedService.kt` |
| Style | DecoratedCustomViewStyle: the system draws icon, app name and chrome; the app owns only the content strip | `notify/PinnedNotification.kt:312` |
| Action button | one, "Refresh" (refreshes every account) | `notify/PinnedNotification.kt:229` |
| App-name accent | the severity colour of the shown figure (Duet: of the ring's account) | `notify/PinnedNotification.kt:226` |
| Redraw | every poll and every relevant Settings change, via the one refresh seam; each update builds new RemoteViews. On a SystemUI re-apply of the same RemoteViews, the word colour, the stale alpha and the label's maxWidth are not reset — filed as CCBG-83 (Duet Reapply Residue), Low | `notify/Surfaces.kt` |
| Plain-string fallback (lock screen, TalkBack, skins ignoring custom views) | title = "<Label> · Weekly" (always, since CCRM-103 (Hybrid Notification)); text = the collapsed line, prefixed "Synthetic data · " while the synthetic series is on | `notify/PinnedNotification.kt` |

Text colours come from the platform's own notification text appearances, never from the app theme, so
the same layouts read correctly on a light or dark shade. Only the figure takes a usage colour.

### 1.2 Anatomy, collapsed (`res/layout/notif_big_number.xml`)

**CCRM-103 (Hybrid Notification), shape grammar rev D §3 (`design/2026-11-02-shape-grammar.html`, frozen
2026-11-02): H4.** The 5h is always the hollow ring on the left, the Weekly always the bar and the figure on
the right; the shapes never swap, whatever the Headline. One row, 2 dp padding top and bottom, content
height about 53 dp (19 dp label line, 13 dp bar plus 3 dp margin, 16 dp sub plus 4 dp margin); the 44 dp
ring sits inside it, so the collapsed height is unchanged (Δ 0 against v2.0). Left column takes the
remaining width; the figure block trails.

| Element | Size | Colour / style | Rule |
|---|---|---|---|
| 5h ring (left of the column) | 44 dp, 14 dp gap right, vertically centred | `ui/ShapeGrammar.kt` `GrammarRing.paint` bitmap (band 0.10 S, track, fill in the account accent with its severity step, dashed room to the pace tick, red slice past it, the Usage end mark, the tick) | **gone for a plan with no 5h (B1: today's row exactly)**; shown with no reading yet (hairline ring, "—") |
| Ring figure (in the bore) | 0.29 × 44 ≈ 12.8 dp before fitting (0.24 for four characters), shrunk until it clears the band by 1.5 dp; sized in dp, so font scale cannot push it into the band | bold, tabular lining digits, its "%" at 58%; ink (`#ECECEC` dark / `#1F1F1F` light); the ladder colour above 90 **or while the 5h binds**; Vs pace green / red / ink; 50% ink with no reading; 45% ink when greyed | the 5h in the Usage display ("34%", "66%" Left, "19%" Vs pace — **unsigned**, the tone carries the side; CCRM-104 (Pace Line Parity) D1); **no "5h" label** anywhere; TalkBack hears "5-hour window, 34 percent" |
| Provider mark (left of label) | 14 dp square, 4 dp gap right | tinted with the account accent | the Claude / ChatGPT mark of the account's provider |
| Label (title) | 13 sp, platform notification Title style, 1 line, ellipsis | platform title colour | "<Account label> · Weekly", whatever leads; the name alone when the label's bold width at 13 sp does not fit the column less the mark's 18 dp (CCRM-114 (Narrow Duet) N1-Q7) |
| Synthetic dot | 7 dp circle, 5 dp margin left, after the label, at the end of the row | violet `#B388FF` | visible only while the synthetic series is on; contentDescription "Synthetic data" |
| Bar (full width of the left column) | ImageView 13 dp high, 3 dp margin top, bitmap stretched to fit | see 1.6 | the Weekly's usage with its pace tick and the Usage end mark |
| Sub line | 12 sp, platform Info style, 1 line, ellipsis, 4 dp margin top | platform info colour | the highest-priority strip behind a "●" or, quiet, the line in 1.4; the pace line's form is picked for the column derived from the screen (1.4 "Fitting the lines"; CCRM-104 (Pace Line Parity) D10, CCBG-80 (Fixed Pace Columns), `notify/TextFit.kt`), never wider than 142 dp (the Fold 7 cover's measured 147 dp less a margin, CCBG-78 (Collapsed Pace Line Clip)), at 12 sp, or 10 sp when even its floor would not fit |
| Figure | 32 sp bold, letter-spacing −0.02, tabular lining digits, "%" at 58%, no font padding, 14 dp margin left of the left column | severity colour (1.4); in Vs pace **signed** (D1) and coloured (`#9CCC65` / `#2E7D32` under the mark, `#FF5252` / `#C62828` over, ink on it, the severity colour when it falls back to usage) | the Weekly: "52%", in Vs pace "+19%" / "−12%" (U+2212) / "0%", or "—" |
| Caption | 10 sp, letter-spacing 0.08, under the figure, centred on it | platform info colour | "LEFT" in Left mode only; none in Used and Vs pace (the "UNDER PACE" / "OVER PACE" / "ON PACE" caption went with D2: the sign is the cue) |

Layout order: [ring] then [mark] [label ........ synth dot] / [bar] / [sub] in the column; [figure] /
[caption] on the right, vertically centred.

```text
 ╭──╮  [mark] Teams · Weekly                   −13%
 │34│  [==========|---------------------]
 ╰──╯  22h 3m ahead · Sun
```

The AOSP shade on the fold7inner emulator clips this card's third text row vertically
(`design/research/2026-11-v20-build/A1/06-cover-dark-notification-collapsed.png`); One UI showed the row whole
(CCBG-78's pass). Unverified on hardware until RUNBOOK Step 3 (device pass).

### 1.3 Anatomy, expanded (`res/layout/notif_big_number_expanded.xml`)

2 dp padding top, 4 dp bottom. Same header as collapsed, with these differences, then the panel.

| Element | Difference from collapsed | Rule |
|---|---|---|
| 5h ring | the 44 dp ring with the **5h's time left under it**: sized in **11 dp** (not sp; CCRM-114 (Narrow Duet) N1-Q6, single and Duet), 13 dp line, 3 dp gap, tabular digits, platform info colour ("in 2h 20m"); ring plus line 60 dp, centred on the header | the time line is gone without a reset clock, and while the week is spent (the 5h cannot be used); no ring for a plan with no 5h (B1) |
| Label | 14 sp | same text; the name alone when its bold width at 14 sp does not fit the column less the mark's 18 dp (N1-Q7) |
| Bar | 13 dp high, 4 dp margin top | same drawing |
| Sub line | always the line in 1.4, **never a strip** | the strips live in the panel below |
| Line 2 (`sub2`) | 12 sp, 2 dp margin, gone when empty | CCRM-104 (Pace Line Parity) D4: the pace-mark caption, permanently (no hover on a notification); the 5h projection under a takeover. Picked for the expanded column (1.4, C1-3) |
| Figure | **44 sp** bold | the height is generous, so the figure grows; signed in Vs pace like the collapsed one (D1) |
| Synthetic marker | none in the row | the whole view sits under the full-width band instead (1.7) |
| Panel (`notif_panel_single.xml` included under the header) | 10 dp margin top | section 3: **no 5h row any more** (the ring and its time line replace it, −43 dp) and no Weekly row (the header is the Weekly) |

Android caps an expanded custom view at about 256 dp; the single layout is not height-priced the way the
Duet is: the panel simply shows what its rules in section 3 allow (strips displace model caps, never the
Weekly row).

### 1.4 What each text line says (single account)

**v2.0 (CCRM-96 (Weekly First), CCRM-97 (Pace Number), CCRM-100 (Vs Pace Display); built on the v2.0
branch, `design/2026-11-02-weekly-first-pace.html` §2–4, copy calls in BEHAVIOR-MOBILE §5).** The headline
window is the account's **Headline** (BEHAVIOR-MOBILE §5): Weekly by default; 5-hour; Auto = 5h while core §6.2's
`sessionBinding` holds. An account with no 5h always leads with Weekly. Lines (`notify/LeadLines.kt`):

**CCRM-103 (Hybrid Notification), rev D §3:** the label, the bar and the figure are always the Weekly and the ring
always the 5h; the Headline now decides only **whose words the sub line carries**. "Auto takeover" (Auto while the
5h binds, or Headline 5-hour) never swaps a shape: the ring turns loud (its ladder colour, the red slice, its figure
in that colour) and the sub line takes the 5h's words; the trailing figure stays the Weekly. The status-bar icon (4)
follows its own Status-bar icon choice, not the Headline.

| Lead | Collapsed line | Expanded line 1 / line 2 | Ring |
|---|---|---|---|
| Weekly | the pace line, "22h 3m ahead · resets Sun 9:32 PM" in the form the column holds (CCRM-108 (Reset Named); its "ahead" / "behind" span tinted red / green and semi-bold; "On the mark · resets Sun 9:32 PM" untinted); the band words and "≈11%/day" are gone (CCRM-104 (Pace Line Parity) D3). The ring replaced v2.0's "· 5h 34%" companion; the line carries the reset, so a plan with no 5h (B1) has no extra "· resets Sun" | the same pace line (the expanded column) / the pace-mark caption "39% pace mark · 13 over" (D4; Left "61% pace mark · 13 to spare"; Vs pace "52% used · 39% pace mark") | quiet: ink figure; **while the 5h binds** (Q1) the arc and the figure take the ladder colour, the red slice shows |
| Weekly, spent | "Out until Sun 9:30 PM · in 3d 4h"; the second clause drops whole when it does not fit (CCRM-114 (Narrow Duet)) | same / none | **greyed** (CCRM-102 (Spent Week Gate)): the track alone at 22%, the figure ("34%") at 45% ink, no time line |
| Takeover (5-hour, or Auto while the 5h binds) | the 5h's reset line, "Back at 3:40 PM · in 50m" while it binds | the 5h's reset line / "Projected to hit 100% at 3:25 PM" when core §3 projects a hit (as v2.0) | loud, as above |
| Weekly not started (Q6) | "Weekly not started" | same / none | as its 5h reads ("—" and the hairline without a reading) |
| No reading yet (Q7), single and Duet | "No reading yet" | same / none | hairline ring, "—" |

Model-cap rows follow in the panel only while the account's "Show model limits" is on (CCRM-99). The figure follows
Used / Left / Vs pace; in Vs pace it is **signed** ("+19%", "−12%", "0%") and coloured, with no caption under it
(CCRM-104 (Pace Line Parity) D1, D2; "LEFT" stays in Left mode), the ring's figure stays unsigned, and panel row
figures are signed, coloured distances too.

**Fitting the lines (CCRM-104 D10, C1-3, C1-4; CCBG-80 (Fixed Pace Columns), CCRM-114 (Narrow Duet) F2;
`notify/TextFit.kt`).** A RemoteViews cannot measure text and never learns its real width, so the form is chosen from a
column derived from the screen's smallest width (sw): content = `Duet.contentDp(sw)` (sw − 140 below 600 dp, 352 from
600; 2.1), expanded content + 24 (CCBG-91 (One UI Expanded Column): AOSP gives back +39, One UI 8 only +24 to +27, so the smaller holds on both); column = content − (ring box + 14) − 14 − the figure's width, where the ring box is 44
collapsed and, expanded, the wider of 44 and its time line, none with no 5h; the figure's width is its em (bold, "%" at
58%, × 1.04) × its size in dp **as the system converts it** (`TypedValue.applyDimension`: Android 14 scales large text
non-linearly). The line is fitted to column × 0.965, and never wider than the fixed columns it replaced until RUNBOOK
Step 3 (device pass) measures the Fold 7 — collapsed 142 (CCBG-78 (Collapsed Pace Line Clip): the wireframe's 328 dp
skin gave 184, but the Fold 7 cover's collapsed sub line measured about 147 dp, so 147 less about 3.5% for the
estimate's error), expanded single 141 (the cover measured 156), Duet expanded header 186 (159 before CCRM-105 (Duet
Stack)). Beside "−13%" (`TextFitTest` pins the table):

| Column, dp, font 1.0 / 1.3 / 2.0 | 360 | 411 | 420 | 750 |
|---|---|---|---|---|
| Single, collapsed (32 sp) | 83 / 83 / 67 | 134 / 134 / 118 | 143 / 143 / 127 | 215 / 215 / 199 |
| Single, expanded (44 sp) | 77 / 77 / 64 | 128 / 128 / 115 | 137 / 137 / 124 | 209 / 209 / 196 |
| Duet, expanded (24 sp) | 118 / 113 / 94 | 169 / 164 / 145 | 178 / 173 / 154 | 250 / 245 / 226 |

On a 360 dp phone the Duet header beside "−13%" ends on its span ("23h 59m ahead"; beside "−1%" on its weekday) where the
fixed 186 dp column cut it ("Sun 6:…"); the single row's collapsed line is at its floor (10 sp at 1.0, cut at 1.3 and up).
**Measured on the Fold 7 (RUNBOOK Step 3, 2026-11-12, One UI 8):** expanded Duet header column 183 dp on the 411 dp cover,
134 at 360 dp (display size forced), 265 on the inner shade; expanded content 295 at 411 and 247 at 360 (collapsed + 24 / + 27);
collapsed Duet half 181 / 133 / 262 dp, its bar 131 / 83 / 212; the collapsed single sub line 146 dp at 411 and 99 at 360;
One UI does not clip the collapsed Duet's second row at 360 or 411. With + 40 the 360 dp header was cut mid-clock
("2h 4m ahead · Fri 12:30 …") and the single title read "Claude · Wee…": CCBG-91.

The string's width is an estimate: the wireframe's per-character em classes (digit .56, narrow lowercase i l t r f j
.30, m w .86, other lowercase .54, W M O .80, other capitals .62, space .25, "·" .29, ":" .23, sign .58, small "%"
.46; the tinted span +3%) × text size in sp × the system font scale. Pace line forms, longest first
(`PaceText.paceLineForms`, CCRM-108 (Reset Named)): a reset on another day "· resets Wed 12:30 PM" → "· Wed 12:30 PM"
→ "· Wed" → the duration and its word alone (the floor, never cut); later the same day "· resets 11:00 PM" → "· 11:00
PM" → the floor. Caption forms (`PaceText.captionForms`): the full caption, then its distance clause alone ("13 over",
"13 to spare", "On the mark"; Vs pace "52% used"). If even the floor does not fit, the line steps down to 10 sp, then
ellipsizes. At 12 sp "23h 59m ahead · Wed 12:30 PM" is 169 dp, the clock without its weekday (a form before CCRM-108)
144, the floor 85; at font scale 2.0 the 141 dp column takes the floor at 10 sp. At the 142 / 141 dp columns the forms
printed at 12 sp follow the §4 B table of `design/2026-11-10-v20-feedback-wireframes.html` (`TextFitTest` pins it): a
reset days away ends on its weekday, "6d 23h behind · Wed", "23h 59m ahead · Wed"; later today the bare clock, "5h
45m behind · 8:15 AM"; on the mark "On the mark · Sat 8:00 AM" (1.3×: "· Sat"). At 1.3× and 2.0× the floor, at 2.0×
stepped to 10 sp where it does not fit 12. The emulator's cover-like shade printed "21h 49m ahead · Sun" collapsed and
expanded (`design/research/2026-11-v20-build/A1/` captures 06, 07). Held, spent, signed-out, no-reading and
Weekly-not-started lines are unchanged. Before CCRM-103: the panel's
first row was the companion — the 5h under a Weekly lead, the Weekly under a 5h lead — and a 5h lead swapped the
label and the figure to the 5h.

Figure text: Used mode, the percentage truncated ("99.7" shows "99%"); Left mode, the remainder floored
("99.7 used" shows "0%"), never negative. No reading shows "—". The warning ladder and fills always key
on the *used* percentage, whatever the figure says.

| State | Figure | Bar | Sub line (collapsed) | Sub line (expanded) |
|---|---|---|---|---|
| Takeover (5-hour, not binding), countdown leads | "52%" (the Weekly) in severity colour | fill, pace tick, red tail if above pace | "Resets in 2h 10m · 6:40 PM" | same |
| Takeover, clock leads | same | same | "Resets at 6:40 PM · in 2h 10m" | same |
| 5h reset under 5 minutes | same | same | "Resets soon · 6:40 PM" (countdown form) | same |
| Weekly not started: no reset instant, or no Weekly reading | "—" | bare track, no tick | "Weekly not started" | "Weekly not started" |
| Takeover with a 5h that has no reset instant | the Weekly figure | the Weekly bar | "Not started yet" | "Not started yet" |
| No reading yet (nothing ever fetched) | "—" | bare track, no tick | "No reading yet" | "No reading yet" |
| Sign-in broken (re-auth needed) | the **last cached** figure (the single layout keeps showing it) | last cached | the red strip: "●  Sign-in stopped working" (dot in fixed red) | reset line; the strip is in the panel |
| Stale (polls running, none succeeded for 6 h) or a Free-plan fault | figure (and the ring's figure) at **50% alpha** | bar (and the ring) at **45% alpha** | strip: "●  Stale — nothing since 6:00 AM" | reset line; strip in the panel |
| Above pace (used > even pace + 3 points) | unchanged (colour is ladder only) | red slice from the tick to the fill edge, if "Show red past the pace mark" is on | normal | normal |
| 81 to 90% | `#FDD663` (dark shade) / `#F9A825` (light) | fill the same | normal | normal |
| 91 to 99% | `#FFA726` / `#F57C00` | same | normal | normal |
| Spent, 100% | `#FF5252` / `#C62828`; "100%" (Used) or "0%" + "LEFT" (Left) | full fill in the same red | normal | normal |
| Left mode with a reading | remainder + "LEFT" caption | still draws the spend | normal | normal |
| Synthetic series on | as above | as above | collapsed row gets the violet dot; plain-string text prefixed "Synthetic data · " | whole view under the band (1.7) |

Pace verdict thresholds: the dead zone is 3 points (`PACE_DEAD_ZONE`, `ui/Palette.kt:21`), strict
greater-than, identical to the in-app chart and sentence. Elapsed percent comes from the window's reset
instant and a 5h or 7-day length; no reset instant means no tick and no red.

Time strings: "6:40 PM" or "18:40" per "Time format"; the Weekly reset line adds the weekday ("Tue 9:00 AM").
Relative forms: "in 2h 10m", "in 4d 3h", "in 12m", "soon", "any moment".

### 1.5 Tap targets

| Surface | Target | Rule |
|---|---|---|
| Anywhere on the single notification | one content intent | opens Cooldown on that account's page (CCRM-124 (Tap to All): "Tapping a number opens" is gone; no tap opens a provider's app) |
| "Refresh" button | refresh broadcast | refreshes all accounts |
| The Duet | section 2.5 | |

### 1.6 The bar bitmap

Drawn by `ui/BarRenderer.kt` to a bitmap; RemoteViews cannot host a tick, so there is no drawable bar.

| Part | Rule |
|---|---|
| Nominal width | 340 dp for single bars and panel rows; a Duet collapsed row's bar `Duet.barDp(Duet.contentDp(smallestWidth))` (2.1); the ImageView stretches it (`fitXY`), so a few percent of residual stretch is expected |
| End (CCRM-103 (Hybrid Notification), rev D §1e) | Appearance › Usage end mark: round (as before), or a square fill end with the short end-mark line over a 1 dp gap cleared to the shade (`BarRenderer.draw(endMark, surfaceArgb = null)`); the ring takes the same mark |
| Bar height in the bitmap | 8 dp, full pill (radius = height / 2) |
| Bitmap height | 8 dp plus 0.3 x height overhang above and below (about 12.8 dp), so the tick is never clipped; side padding is half a tick width |
| Track | the fill colour at 25% alpha, full width |
| Fill | severity-ladder colour; minimum visual width = bar height, so 1% still reads as started; no reading = bare track, never a fake 0% |
| Red segment | `#FF5252` dark / `#C62828` light, from the pace tick to the fill edge, clipped to the fill's rounded shape so the boundary is a straight vertical edge; no minimum width |
| Pace tick | width max(2 px, 0.31 x bar height), about 2.5 dp; full bitmap height; ink `#F2F2F4` at 60% (dark) or `#1D1D1F` at 48% (light); drawn last |
| Tick honesty | no percent or no reset clock = no tick |
| Severity colour | the account accent until used exceeds 80; above 80 yellow, above 90 orange, 100 red (hexes in 1.4) |

Arithmetic worth knowing before redrawing: ImageView heights in the layouts are 13 dp (single bars, Duet
expanded bars and Duet panel rows), 10 dp (single panel rows) and 8 dp (Duet collapsed). The bitmap is
about 12.8 dp tall, so 13 dp shows it 1:1 while 10 dp and 8 dp scale it down vertically (to about 0.78 and
0.63) under `fitXY`. Whether that compression is wanted is not recorded in the approved wireframes.

### 1.7 Synthetic-data marker (verification mode)

| Where | Marker | Spec |
|---|---|---|
| Expanded views (single and Duet) | full-width band above the whole view | text "SYNTHETIC DATA", 9.5 sp bold white, letter-spacing 0.06, centred, 2 dp padding top and bottom, 2 dp margin below, background `#7C4DFF`, radius 4 dp |
| Collapsed single | violet dot after the label | 7 dp, `#B388FF` |
| Collapsed Duet | violet dot after First's label | 6 dp, `#B388FF`; app-global so First only |
| Surfaces that ignore custom views | text prefix | "Synthetic data · " |

## 2. The Duet (two or three accounts shown)

Two accounts stacked in one collapsed block, two stacked header blocks expanded: CCRM-105 (Duet Stack), wireframe
`design/2026-11-10-v20-feedback-wireframes.html` rev B §1, and CCRM-114 (Narrow Duet), §N1 variant C of
`design/2026-11-11-v20-narrow-duet-and-row-glyph-wireframes.html`. Captures: `design/research/2026-11-v20-build/A2/`
and `A6/`. CCRM-122 (Third Account), `design/2026-11-29-beta-feedback-wireframes.html` rev C §2b/§2c: one ring
collapsed (First's), a third header expanded. Shown whenever two or three accounts are shown (the rule above section 1).

**CCRM-103 (Hybrid Notification), rev D §3 D1–D4:** each account is the Weekly (name, bar, figure) with its 5h as
a ring; the Headline picks only the expanded sub's words, per account (1.4). Collapsed rows have no sub line; a state
word speaks for the row instead (2.4). An expanded header's sub is the pace line ("22h 3m ahead · resets Sun 9:32 PM",
CCRM-104 (Pace Line Parity), CCRM-108 (Reset Named); in the form the derived Duet column holds, 1.4) under a Weekly lead,
the 5h's reset line in a takeover. **The panel has no bar rows any more** — the companion rows left with the grammar
(each 5h is its ring with its time left, each Weekly its header) — so it carries only the condition strip. An account
with no 5h has **no collapsed ring and no slot** (CCRM-121 (No 5h Hidden), 2026-11-29 §1a: the rows close up and both
bars take the room), and its expanded header has no ring (B1). The status-bar icon is always First's (2.6).

### 2.1 Width and height budget

| Quantity | Value | Arithmetic |
|---|---|---|
| Collapsed chrome, left to right | First's 5h ring box 48 (the ring 36 at its left edge, 12 dp to the rows; the ring's tap target) · two stacked rows · 8 · each row's figure in a fixed 42 dp slot: **98 dp of chrome**; **50** when First has no 5h | CCRM-122 (Third Account) §2b (was 136 with two rings): the bars gain 38 dp and take the rest, never under 40; the floor is 138 dp of content (90 with no ring). Both bars share one left edge and one length. Bars by `Duet.barDp`: 122 at 360 dp (220 of content), 173 at the Fold 7 cover (271), 254 at the inner (352); 170 / 221 / 302 with no ring |
| Collapsed content width | `Duet.contentDp(smallestWidth)`: below 600 dp the screen less **140 dp** of shade chrome; from 600 up 352 | measured on the emulator's AOSP shade: 280 dp of content at 420, 220 at 360; One UI's Fold 7 cover gave 272 at 411 |
| Collapsed bar | the bitmap's nominal width is `Duet.barDp(Duet.contentDp(smallestWidth), firstHasRing)` | measured before CCRM-122 (fold7inner AVD, AOSP, 136 dp chrome): cover-like 420 dp → content 280, bar 144; inner 750 dp → content 402, bar 265; 360 dp → content 220, bar 84. The 98 dp chrome is not yet measured on a device |
| Collapsed content height | 52 dp, unchanged | 1 + 24 + 2 + 24 + 1; collapsed custom views get about 48 to 64 dp depending on skin. The AOSP collapsed slot shows ≈46 dp at font 1.0, clipping the second bar; One UI gave 52, and RUNBOOK Step 3 saw no clip of the second row on the Fold 7 at 360 or 411 dp |
| Expanded content width | collapsed content + 24 | used by the derived columns (1.4); AOSP measured + 39, One UI 8 on the Fold 7 + 24 (411 dp) and + 27 (360 dp), RUNBOOK Step 3; CCBG-91 (One UI Expanded Column) |
| Expanded cap | about 256 dp | Android's limit on an expanded custom view |
| Expanded, two accounts (as shipped) | 2 + 60 + 10 + 60 + 10 + strip 30 + 8 + 4 = **184 of 256** with a strip; 136 without; 155 under the synthetic band | a header block is 58 dp (label 19, bar 13 + 4 margin, sub 16 + 4 margin, 2; the 24 sp figure fits inside), 60 dp with the 44 dp ring and its time line |
| Expanded, three accounts (CCRM-122 §2c) | 2 + 60 × 3 + 6 + 6 + 8 + strip 30 + 0 + 4 = **236 of 256** with a strip; 198 without; 217 synthetic; a no-5h header is 58 (2 dp less each) | gaps 6 between headers, 8 before the panel, 0 under the strip; today's 10 / 10 / 8 would leave 254, no margin |
| Panel pieces | one-line strip 30 dp (+ its margin); no bar rows | |

### 2.2 Anatomy, collapsed (`res/layout/notif_duet.xml`)

First's 5h ring at the left in its 48 dp box, then two stacked rows, First over Second, each 24 dp: a name line, 1 dp, the 8 dp
Weekly bar; 2 dp between the rows, 1 dp padding top and bottom. **Collapsed text is sized in dp and capped:** figure
18 dp, name 13.5 dp, word 12 dp (`Duet.*_CAP_DP`; the stated exception to foundations §2).

| Element | Size | Colour / style | Rule |
|---|---|---|---|
| 5h ring | **First's only**, 36 dp at the left edge of a 48 × 52 dp box (12 dp to the rows; the box is the ring's tap target) | as 1.2 (the figure in the bore at its dp size; dashed room kept at 28 dp and up) | CCRM-122 (Third Account) §2b: Second's ring is one expand away; while Second's 5h binds its row still says so ("Held · 3:40 PM"). The figure unsigned, Vs pace by its tone; TalkBack "5-hour window, 34 percent. Open Teams". **A First whose plan has no 5h has no ring and no box** (CCRM-121 (No 5h Hidden)): chrome 98 → 50, the bars take the rest (`Duet.chromeDp`). TalkBack on a ringless row: "ChatGPT, Weekly, 31 percent" (the figure carries "Weekly, …"). The ring's own states are First's only |
| Provider mark | 14 dp, 4 dp gap | account accent | |
| Name | 12 sp (capped 13.5 dp), platform Title style, no font padding, 1 line, ellipsis | platform title colour | the account label only; **no window name** collapsed |
| Condition dot | 6 dp, 5 dp margin left, after the name | fixed red (`#B3402A` light / `#E0705A` dark) for an account fault; the First account's accent for the app-global update strip | only for conditions with no state word: the Free-plan fault, and the update strip on First (and Stale's dot at rung 5 below). The dot is a pointer to the strip in the expanded panel, not a message. The expiry warning does not raise it |
| Synthetic dot | 6 dp, after First's name | `#B388FF` | synthetic series on |
| State word | 11 sp (capped 12 dp), right-aligned, 6 dp before it | per 2.4 | 2.4. TalkBack: the word view's description is always the full form ("Held · 3:40 PM" while "Held" prints); with no word printed the name reads "<name>, <word>" ("Design, No reading") |
| Bar | 8 dp high ImageView (see 1.6 note), weight 1, 1 dp under the name line | account accent, ladder above 80 | the Weekly with its tick and red slice; both rows' bars share one left edge and one length |
| Figure | 18 sp bold (capped 18 dp), tabular lining digits, "%" at 58%, right-aligned in its 42 dp slot, 8 dp after the bar, no caption | Used: severity colour; Vs pace signed and coloured (1.2) | the Weekly: Used "52%", Left the remainder (no caption), Vs pace "+19%" / "−12%" / "0%", or "—" |

**Drop order** (one order everywhere; `Duet.rowFit`):

1. The bar absorbs (weight).
2. The name ellipsizes to its 24 dp floor.
3. The word drops its tail, "Held · 3:40 PM" → "Held", "Out · Thu" → "Out" (`Duet.keepsTail`, against the nominal
   bar). The name line's end is padded by the word's estimated width + 4% (`Duet.wordPadDp`), so the name ellipsizes
   before the word, never under it; the tail decision counts the same padded width. Every rung keys on the bar
   (CCRM-122 (Third Account) §2b moved each 38 dp narrower with the 98 dp chrome): a 136 dp bar leaves the name about
   39 dp beside "Held · 3:40 PM"; on a 114 dp bar Held drops its tail; on 90 both drop. A 360 dp phone's 122 dp bar
   (220 of content) now keeps both tails.
4. Under a **120 dp** bar (`Duet.NARROW_BAR_DP`: under 218 dp of collapsed content with First's ring box, under 170
   with none; it was "under 256 dp of content" with the old chrome, so a 360 dp phone's 220 no longer fires it) a row
   with no figure ("Sign in", "No reading", "Not started", and a Stale row with no reading) gives its "—" to the state
   word: the figure view goes, the name line runs 50 dp further (over the 8 dp gap and the 42 dp slot) and the word sits
   right-aligned where the figure would be; the bar's end is padded 50 dp, so it keeps its length and left edge. Both
   rows share the bar, so both behave alike.
5. A bare word that still leaves the name under **32 dp** (or under the name's own width, if less) goes — "Held",
   "Out", "No reading", "Not started"; "Stale" leaves the 6 dp fault-red dot while the name keeps that floor beside it;
   "Sign in" never goes, the name gives. A word still carrying its tail keeps rung 2's 24 dp floor and loses its tail
   before it can go.

The addendum's cells (`DuetTest`) are re-pinned on the bar: a cell drawn at content *w* under the old chrome prints the
same row at *w* − 38 now. Rung 5 fires on a bar of about 64 dp and under, and at font 2.0; the 40 dp floor stays one
letter of name (N1-Q5 (a)).

### 2.3 Anatomy, expanded (`res/layout/notif_duet_expanded.xml`)

Two or three header blocks (First, Second, Third by rank), 2 dp padding top and 4 dp bottom, then the compact panel.
Two: 10 dp between headers, 10 before the panel, 8 under the strip (as shipped). Three (CCRM-122 (Third Account) §2c):
6 / 8 / 0. The third header is the same block, expanded only; it never shows collapsed.

**Large fonts: no text cap, a yield order** (§2c, Astra 4; CCBG-112 (Ring Box Squeeze) 2026-11-29). With three headers,
when the estimated height passes the 256 dp cap, pieces yield in this order, each only when the one before was not
enough: (1) Third's sub line **and its ring time line** go; (2) Second's; (3) First's; (4) the gaps go to 4 / 4 / 0. A
ring's time line (`duet_ring_time_*`) yields with its header's sub line, never alone. The condition strip never drops and
keeps its full height; every header keeps its ring, label, bar and figure. A ringed header is **never shorter than its
ring**: the ring box is 44 dp tall at least (`minHeight`) and 60 dp while its time line shows, so a header that lost its
sub and time line stands at 44 dp (the ring) or at its label and bar, whichever is taller. A RemoteViews cannot be
measured, so `Duet.yieldFor` estimates from constants, each text size through the system's own sp conversion: label line
19 s, sub line 4 + 16 s, strip 12 + 18 s, the rest fixed dp. On that arithmetic everything fits to about 1.21×, rung 1 to
about 1.43×, rung 2 to about 1.72×, rung 3 to about 2.15× (245 dp at 2.0×); no strip, nothing yields to about 1.6×; under
the synthetic band to about 1.4×. Two accounts never yield. Every toggled view is set both ways on each render (a yielded
time line returns when the font shrinks). **Required device check, not yet done:** One UI at its largest font size and
largest display size, each alone and both together, three accounts with a strip, Fold 7 cover and inner (CCBG-112's
case: the first header's ring whole, no clipped time line).

| Element | Size | Rule |
|---|---|---|
| 5h ring (D4) | 44 dp with the 5h's time left under it (11 dp), as the single header (1.3), 14 dp to the column (4 dp of it inside the ring box); that header is 60 dp | gone for an account with no 5h (B1: "Personal's header is today's"). **One ring column width for every ringed header in a render** (CCBG-111 (Header Bars Drift)): the larger of the 44 dp ring and the widest time line the format prints ("in 4h 59m" at 11 dp, about 48.6 dp, `TextFit.ringColumnDp`), never a header's own time line ("in 18m" vs "in 1h 42m"), so all ringed bars start at one x; a no-5h header has no ring and stays flush left (CCRM-121). The time line is centred under the ring; a spacer at that width holds the box, which still wraps a wider line, so nothing clips. The ring box — the wider of the ring and its time line plus 4 dp, the header's full height, at least 48 × 60 dp — is the ring's tap target (2.5) |
| Mark | 14 dp, 4 dp gap | |
| Label | 14 sp, max width 200 dp, ellipsis | "<Account label> · Weekly"; the name alone when its bold width at 14 sp does not fit the column less the mark's 18 dp (CCRM-114 (Narrow Duet) N1-Q7) |
| Condition dot | 6 dp, 5 dp margin left | as before CCRM-105: any fault, and the update strip on First |
| Bar | 13 dp high, 4 dp margin top, full width | the Weekly, drawn at 340 dp nominal |
| Sub | 12 sp, 4 dp margin top; gone whole when the large-font yield takes it (above) | 1.4's words for that account (the pace line, "22h 3m ahead · resets Sun 9:32 PM", fitted to the derived Duet column of 1.4 and set at 12 sp or 10; or the 5h's reset line in a takeover), or "No reading yet". At the 186 dp cap "23h 59m ahead · Wed 12:30 PM" / "5h 45m behind · resets 8:15 AM" print in full at font 1.0. Measured column (AOSP): 194 dp at 420, 315–328 at 750, 133 at 360; at font 2.0 ≈121 (420) and 61 (360); unverified on the Fold 7 until RUNBOOK Step 3 (device pass) |
| Figure | **24 sp** bold (36 before CCRM-105 (Duet Stack)), tabular lining digits, "%" at 58%, 14 dp margin left | severity colour; Vs pace signed and coloured |
| Caption | 10 sp, letter-spacing 0.08 | "LEFT" only, under the figure (no Vs pace caption since CCRM-104 D2) |

### 2.4 States (per account; the other row or header is unaffected)

The collapsed state word, by precedence: **Sign in** (fault red) › **No reading** › **Stale** (fault red) › **Out ·
Thu** (red; the weekday, or the bare clock when the reset is later today) › **Held · 3:40 PM** (the 5h's ladder colour;
the 5h's reset clock, with its weekday when that falls after midnight: "Held · Thu 1:40 AM") › **Not started**; the rest
in the info colour. It shortens and drops by 2.2's drop order.

| State | Collapsed | Expanded |
|---|---|---|
| Quiet | ring, name, bar, figure | ring with its time left, "Teams · Weekly", the pace words, figure |
| 5h binding (D2) | the ring carries the loud state (ladder colour, red slice, figure in that colour); the Weekly figure is unchanged | same; a takeover's sub is the 5h's words |
| Week spent | grey ring (CCRM-102 (Spent Week Gate)), its figure at 45% ink; "100%" (Left "0%") and the full bar in red, no tick (stale or not) | same, no time line |
| Sign in, No reading, Not started | the word; figure "—", a bare track, **no tick**; the ring hairline with "—" | figure "—", a bare track, no tick (1.4); sub "No reading yet" and, for a broken sign-in, the red strip. A broken sign-in is stricter here than on the single layout: no cached figure is shown |
| Stale | "Stale"; that row's figure 50%, bar and ring 45% | same; the other header stays crisp |
| Free-plan fault | red dot | red strip; the row is **not** dimmed (dimming keys on stale only on the Duet) |
| No 5h window (B1) | no ring and no slot; the rows close up (CCRM-121 (No 5h Hidden)) | no ring: today's header |
| Update strip present | accent dot on **First** only | strip in the panel |
| 100% | red figure and full red bar | "100%" or "0%" + "LEFT" |
| Left mode | remainder figures, no caption | remainder figures with "LEFT" captions |
| Synthetic series on | violet dot after First's name | band over the whole view; **no strip at all** (it would cost 19 dp of a 120 dp panel); rows keep their dots |

Plain-string fallback title: "<First label> 42% · <Second label> 63%" in rank order (the third is not in it); text:
the collapsed line. The app-name accent in the shade is First's.

### 2.5 Tap targets (CCRM-124 (Tap to All), §4a)

Every tap opens Cooldown. Each build posts the views and their tap targets together, every ring's PendingIntent carrying
its own account (`PinnedTaps`, request code per rank, the account's `cooldown://account/<key>` as the Intent's data so the
PendingIntent's identity follows the account across a reorder), so a ring opens the account drawn on it when it is tapped —
never "First as of now".

| Region | Target | Hit size |
|---|---|---|
| Collapsed: First's ring | First's account in Cooldown | 48 × 52 dp (the ring box) |
| Collapsed: First's row, Second's row, edges | the All tab, **All selected for that visit** | the rest of the content |
| Expanded: each header's ring with its time line | that account in Cooldown | at least 48 × 60 dp (58 high without the time line) |
| Expanded: header text, bar, figure, the gaps, the strip | the All tab, All selected | the rest |
| "Refresh" | refreshes every account | system button |

The All view (`MainActivity` extra `summaryAll`): the Summary opens with All in force whatever the remembered filter
says, and `summaryFilter` is not rewritten; All stays until the user leaves the All tab or the app, and a segment tapped
during the visit is an ordinary, remembered choice. With fewer than two signed-in accounts (no Summary) the app opens on
the account. An account with no 5h has no ring, so its row or header opens All, one tap from its tab. TalkBack: each
ring reads "5-hour window, 34 percent. Open Teams".

### 2.6 Status-bar ring

Always First's — the top of the group in the Summary order in force (Robin, 2026-11-29: "just show the first account …
as that's how desktop apps work"). The glyph's colour is First's own accent below 80, so the hue says whose number it
is, and the app-name accent in the shade is the same account's. Under a usage-based order (most room first, resets
soonest, most used) First can change during the day; the colour change is the tell — no sound, heads-up or badge. Under
"most used" a spent week ranks first, so the grey ring stays until it resets.

### 2.7 A group with no accounts (CCRM-122 (Third Account), §2a″)

The chosen group (Personal or Work) has no signed-in account left, with two or more signed-in accounts (with one, the
group is ignored: section 1). The notification stays (it is the foreground
service's) and is the message, collapsed and expanded alike: one 52 dp block (`notif_group_empty.xml`), the tag's glyph
18 dp (muted), 10 dp, "No Work accounts" (13 sp semibold). Expanded, the fault strips follow under it (the strips are
not narrowed by the group). The body keeps the multi-account target (the All tab); a labelled **"Choose group"** action
beside "Refresh" opens Settings › Alerts (the Always-on notification card, where the Work chip shows chosen and dimmed
over its line). Status-bar icon: the hairline ring with no band, uncoloured; no app-name accent. Plain strings: the
title "No Work accounts", no text. The stored group is kept, so the notification returns by itself once the group has
an account again. (The page's sub line "Tap to choose what shows" is not drawn: the body tap no longer opens the
setting, the action does.)

## 3. The expanded panel (native rows, CCBG-26 (Panel Scaling))

The panel is native views, never a bitmap, so it can only be cut, never shrunk. Two twin layouts with the
same view ids: `notif_panel_single.xml` and `notif_panel_duet.xml`. Slots: 3 strips, 1 overflow line,
4 bar rows; unused slots are hidden. The whole panel is hidden when it has no rows, strips or overflow.

| Element | Single | Duet (compact) |
|---|---|---|
| Panel top margin | 10 dp | 10 dp |
| Strip | tinted rounded block: title 13.5 sp bold + detail 12 sp up to 2 lines; padding 9 dp sides, 7 dp top and bottom; 12 dp margin below | one line: the condition's short text, 13 sp bold; padding 9 / 6; 8 dp margin below; detail hidden |
| Strip tint | the strip's hue at 13% alpha (0x21), corner radius 8 dp, 6 dp dot, 7 dp gap | same |
| Strip hue | fault: fixed red `#B3402A` light / `#E0705A` dark; warning (expiry, update): the account accent | same |
| Strip cap | **3** | **1**, the remainder folded as a "+N more" tail on that line (12 sp) |
| Overflow line | "+ 2 more — open the app for the rest" (12 sp, own row, 12 dp below) | none (tail instead) |
| Bar row line | 18 dp: label 13.5 sp, value 16 sp bold right | 18 dp: label 13.5 sp, reset text 13.5 sp muted (gives way first, ellipsis), value 13.5 sp bold |
| Bar row bar | 10 dp ImageView, 7 dp margin top | 13 dp ImageView, 4 dp margin top |
| Bar row reset text | below the bar, 12 sp, 3 dp margin; hidden when empty (model caps) | inline on the label line |
| Row spacing | first row 0 dp, then 14 dp | first row 0 dp, then 8 dp |
| Row budget | 4 minus the number of strips (at least 1); model caps only | none: no bar rows on the Duet panel (no model caps ever) |
| Pace on rows | measured over 7 days (all rows are 7-day surfaces) | same |

Rows (CCRM-103 (Hybrid Notification): the 5h and Weekly rows are gone — the 5h is the header's ring with its time
left, the Weekly is the header):

| Row | Label | Value | Reset text |
|---|---|---|---|
| Model cap, single only, while "Show model limits" is on | "<Model name>" (e.g. "Opus 4.6") | "22%", tabular, "%" at 58%; in Vs pace green under the mark, red over | none |

Rows exist only when the account has data. In Left mode the value is the remainder; the bar still draws
the spend, with the Usage end mark.

Differs from the Duet approved in settings-diet-wireframe.html section 2 and its original strip cap of
two: CCBG-26 (Panel Scaling), approved 2026-09-10, cut the Duet to one one-line strip and removed model
caps; the code and `notif_duet_expanded.xml` comment line "falls to two" is stale, `Duet.maxStrips` is 1.

## 4. Status-bar ring and rails gauge (CCRM-83 (Ring Renderer), NEEDLE mark)

The notification's small icon. One window (the headline 5h one, or Weekly when that is the headline), one
account, no numbers. Drawn by `ui/RingRenderer.kt` (NEEDLE) via `ui/UsageIcon.kt`; the widgets and share
card share the same renderer with a different mark (TICK, specified in their own files).

**Shape grammar (CCRM-103 (Hybrid Notification), rev D §4, §4b; supersedes v2.0's Headline-driven gauge):** the
Headline no longer picks the status-bar window. `data/StatusIcon.kt StatusIconRule` picks one of four glyphs per
account (`spec/mobile/fixtures/status-icon/`), drawn by `UsageIcon.drawGlyph` in the same 24 dp box:

| Glyph | When | Drawing |
|---|---|---|
| 5h ring | Status-bar icon "5h ring" (the default), the 5h not full, the week not spent | this section's NEEDLE ring, unchanged, on the 5h |
| Red cross | the drawn window full (truncated 100): the 5h under "5h ring"; the Weekly, or a full 5h, under "Weekly bar" | a red cross alone, arms 7 units, stroke 3.4, round caps, no circle |
| Greyed ring | "5h ring" while the Weekly is spent (core §6.1); outranks the cross | hairline 30% ink, the 5h's arc at 40% ink, no needle |
| Weekly bar (N3) | "Weekly bar" chosen, or a plan with no 5h | a 21 × 10-unit capsule at y 7: track 16% ink, fill in the severity colour (min 9%), red past the tick, a 1.2-unit 50% outline, the tick 1.8 units at 95% ink in a 4.2-unit cleared halo |

The choice is per account, in its ⋮ › Headline… sheet, group "Status-bar icon" between Headline and Model limits:
"5h ring" · "Weekly bar", each with its 16 dp glyph; caption "Either turns to a red cross while you are out.", or
for a plan with no 5h the group greyed at 45% on "Weekly bar" with "This plan has no 5-hour window, so the status
bar always shows the Weekly bar." With more than one account shown the icon is always First's (2.6).

### 4.1 Real size

| Fact | Value |
|---|---|
| Bitmap | 24 dp square |
| Slot | the status bar fits it into a **about 15 dp slot, by width**: it lands at about **14 dp, 37 px on a Fold 7**. Every number below was chosen against that rasterised size |
| Shape | **square is optimal**: a wide bitmap keeps its aspect at the same width (48 x 24 dp renders about 14.9 x 7.6 dp), so side-by-side layouts do not port |
| Colour | **survives in the status bar** (sampled back exactly); is flattened to one tint where a surface monochromes the icon |

### 4.2 Geometry (units: 24ths of the 24 dp box; Ø of the gauge = 22.4)

| Element | Size | Ratio of Ø | Colour / alpha |
|---|---|---|---|
| Extent hairline (full circle at band-centre radius 9.2) | 1.493 wide | 1/15 | neutral ink at 50% |
| Usage band | 4.0 wide, centre radius 9.2, from 12 o'clock clockwise | 0.179 | severity colour (4.3) |
| Red slice | same band, from the needle angle to the fill tip | | `#FF5252` dark / `#C62828` light |
| Hub dot | radius 1.344 at the centre | 0.12 diameter | neutral ink at 85% |
| Needle | 1.792 wide, from hub to rim radius 11.2, round ends | 0.08 | neutral ink at 85% |
| Needle cleared halo | 4.48 wide, starts 0.7 beyond the hub; erased to real transparency, so a gap shows even where the icon is flattened | 0.2 | cleared |
| Spent cross | arms +/-4.2 from centre, 2.0 wide, round ends | | neutral ink at 90% |

Draw order (the contract): **extent, usage, red slice, hub, needle, spent cross**.

### 4.3 Colour and honesty rules

| Rule | Detail |
|---|---|
| Fill colour | `Palette.barColor` of the used percent over the account accent: **the account's own accent up to and including 80%**, yellow above 80, orange above 90, red at 100 (same value as the figure, so glyph and number cannot disagree). On a Duet the accent is what says whose |
| Neutral ink | white (dark system theme) or `#111112` (light) at the alphas above; **time has no severity**, so the hairline, hub, needle and cross never take a ladder hue. Keyed to the system theme, not the app's |
| Red slice | from the needle to the fill tip when used exceeds elapsed by more than 3 points and "Show red past the pace mark" is on. It wins over the severity fill, nothing suppresses it above 80. With a red slice the fill's end is butt-capped so the flat red tip reads flat; otherwise round-capped |
| Minimum fill | any non-zero reading draws at least 9% of the ring (about 32 degrees) so 1% still reads as started |
| No reading | the hairline alone, never a fake 0% |
| Needle and hub | draw only with a reading, a reset clock **and** usage above 0; "no reading", "no usage" and "no clock" all render as the hairline alone |
| Spent cross | at a truncated 100% an x sits in the hollow, nothing else changes |
| Used / Left | the ring always draws the spend; Left mode changes nothing on it |
| Weekly flag | none: the old weekly hub dot was removed by CCRM-62 (Duet Notification) |

Differs from rails-gauge-wireframe.html: that table lists a "12 o'clock post at 100%", a "weekly flag dot"
and a hub that exists only as a fallback; the shipped glyph has the spent cross instead of the post, no
weekly dot, and the hub always drawn with the needle. Differs from status-bar-gauge-wireframe.html (twin
rings, CCRM-48 (Status-Bar Gauge)): superseded, the glyph is one ring.

## 5. Condition strips and their cap (CCBG-12 (Status Icon Swap), CCRM-44 (One Surface))

States, not notifications: derived live at draw time, cleared on their own, nothing persisted, nothing to
dismiss. They exist because a second notification makes Android swap the live meter for the launcher
icon. Rules of when each is true are in BEHAVIOR-MOBILE.md section 3; this section is the copy and layout.

| Condition | Hue | Collapsed / Duet one-line text ("short") | Strip title | Strip detail |
|---|---|---|---|---|
| Sign-in stopped working | red | "Sign-in stopped working" | same | "The saved sign-in failed and couldn't renew. Open the app and re-sign in." |
| Free plan, no usage reported (CCBG-27 (Free Plan 403)); takes the slot stale would fill | red | "No usage on the Free plan" | "Usage isn't available on the Free plan" | "<Provider> only reports usage for Pro, Max and Team. Upgrade the plan, or remove this account." |
| Stale (no success for 6 h) | red | "Stale — nothing since 6:00 AM" | "Usage data is stale" | "Nothing fetched since Thu 7:46 PM (12m ago). Last error: <re-auth needed / rate limited / can't reach <vendor> / server error / unrecognised response / app error>" |
| Sign-in expiring (within 3 days, known expiry only) | accent | "Sign-in expires in 2d 3h 4m" | same | "Valid until Aug 13, 8:30 PM. Paste a fresh token when convenient." |
| Update available (GitHub build only; the Play build never has one) | accent | "Update available — v1.10" | same | "You have v1.9. Tap to open the app; nothing installs by itself." |

Order and cap: faults first (per account: sign-in, then plan-or-stale), then expiry warnings, then update
last (first into the overflow). Shown accounts go first (First, Second, Third, then every other account in
registry order), so a shown account is never crowded out of its own panel. Cap 3 single, 1 Duet; the
remainder becomes the overflow line (single) or the "+N more" tail (Duet).

Account prefix: in the single layout the shown account's strips are bare and every other account's strip
is prefixed "<Label>: " (for example "Product: Sign-in stopped working"). **With a Duet every strip is
prefixed**, including the shown accounts', and so is every strip under the empty-group message (2.7).

Where a strip appears: always in the expanded panel; the collapsed single row gives its sub line to the
highest-priority strip as "●  <short>" with the dot in the strip's hue (the reset line stays in the
expanded header); the Duet shows no strip collapsed, only the per-row state word or dot (2.2, 2.4).

Single-layout stale dimming: figure 50% and bar 45% when the shown account is stale or on a Free-plan
fault. Duet: per row, stale only.

## 6. Quick Settings tile (not shipped), and where the facts went

No tile exists in v1.9 (see section 0). What the project learned from it still constrains the status-bar
ring: a Quick Settings tile flattens its icon to one tint, so colour (the account identity and severity)
cannot be carried there, which is why the tile was removed instead of kept as a second glyph. Anything
that flattens the ring keeps its marks readable because the needle and its halo are cleared to
transparency, leaving a gap even on a single tint. The pre-removal pinned notification and tile also
fell back to the Weekly window as headline when there was no 5h window; that rule lives on in section 1.4.

## 7. Reset-ping notifications (CCRM-61 (Settings Diet): the only standalone notification)

Rules (modes Off / If busy / Always, per account and per window, the 80% threshold, firing even with the
pin on) are in [BEHAVIOR-MOBILE.md](../BEHAVIOR-MOBILE.md) section 2. Layout and copy only:

| Element | Value |
|---|---|
| Channel | id `reset_alerts`, name "Window resets", importance DEFAULT (audible, unlike the pin) |
| Small icon | `ic_stat_bars` (static bars glyph; not the live ring) |
| Title | "<Account label>: 5h reset" or "<Account label>: Weekly reset" |
| Body, live next window | "Usage is back at 3%. Next reset in 4h 12m." (percentage truncated; relative phrase like the pin's) |
| Body, idle account (window ended, next not started) | "Usage is back at 0%." with no next-reset clause |
| Style | BigTextStyle (the body wraps, expanded shows it whole); no action buttons |
| Tap | opens the app on that account's page; auto-cancels |
| Lifetime | until the fresh window resets in turn, minimum 1 hour |
| Identity | one per account per window: ids 4 (5h) and 5 (Weekly) plus 100 x account slot, so a new ping replaces the previous one for that account and window |

## 8. Wireframe versus code, index

| Wireframe | Differs |
|---|---|
| settings-diet-wireframe.html section 2, collapsed option 1 | wireframe: one top line (mark, label clamped about 72 dp, bar, 30 sp figure on one row, content about 40 dp). Code: two stacked rows (2.2, CCRM-105 (Duet Stack)); before it, rev G two-line halves, label 12 sp on its own line, ceiling 138 dp, content about 52 dp (design/2026-09-26-v18-gate-fixes.html, CCBG-39 (Inner Duet Squeeze)) |
| settings-diet-wireframe.html section 2, single row | wireframe: "ChatGPT · 5-hour window", "7-day" row. Code: "<Label> · 5h" and "Weekly" (CCBG-45 (Single Panel Wording)) |
| settings-diet-wireframe.html section 2, Duet strips | wireframe: two-line strips, cap 2. Code: one-line, cap 1 (CCBG-26 (Panel Scaling)) |
| 2026-11-02-shape-grammar.html rev D §3 D3 | the bare 14 dp ring for a Duet half under 150 dp is retired with the halves by CCRM-105 (Duet Stack), with the halves' arithmetic (`labelClampDp`, `halfRing`, `halfDp`, `figureSp`); before that every shade measured (the cover, the Fold 7 inner at ~180 dp halves) took the 36 dp ring (CCBG-64 (Inner Duet Ring), Robin's call) |
| 2026-11-02-shape-grammar.html rev D §3 N2 | the page draws line 2 as "Resets Sun 9:30 pm · in 4d 6h"; the code kept v2.0's distance line until CCRM-104 (Pace Line Parity) D4 made line 2 the pace-mark caption ("39% pace mark · 13 over"), permanently |
| 2026-11-02-shape-grammar.html rev D §3 D4 | the page's expanded Duet panel shows a model-cap row ("Teams · Fable"); the code keeps the Duet panel free of model caps (CCBG-26 (Panel Scaling)) |
| rails-gauge-wireframe.html | see section 4.3 |
| status-bar-gauge-wireframe.html | superseded twin-ring design; see 4.3 |
| notification-grouping-wireframe.html, fold-all-alerts-wireframe.html, notification-one-surface-wireframe.html | history of the strip mechanism; the strip set shrank (sign-in, stale/plan, expiry, update only) after CCRM-61 (Settings Diet), and strip type sizes are now 13.5 / 12 sp (single), 13 sp (Duet) |

## 9. Sources

| Part | Code | Approving wireframe / tracker |
|---|---|---|
| The 5h ring, figures, end mark (CCRM-103 (Hybrid Notification)) | `ui/ShapeGrammar.kt` (`GrammarRing`, `Grammar`), `notify/LeadLines.kt`, `notify/Duet.kt` | design/2026-11-02-shape-grammar.html rev D §3, §7, §7b (frozen 2026-11-02) |
| Pinned notification, both layouts | `notify/PinnedNotification.kt`, `res/layout/notif_big_number.xml`, `notif_big_number_expanded.xml`, `notif_duet.xml`, `notif_duet_expanded.xml`, `notif_panel_single.xml`, `notif_panel_duet.xml`, `notif_synthetic_wrap.xml`, drawables `notif_condition_dot`, `notif_strip_bg`, `notif_synth_dot`, `notif_synthetic_band` | design/settings-diet-wireframe.html (CCRM-62 (Duet Notification)), design/2026-09-26-v18-gate-fixes.html, design/duet-panel-fit-wireframe.html (CCBG-26 (Panel Scaling)) |
| Duet maths | `notify/Duet.kt`, `notify/TextFit.kt` | design/2026-11-10-v20-feedback-wireframes.html rev B §1 (CCRM-105 (Duet Stack)), design/2026-11-11-v20-narrow-duet-and-row-glyph-wireframes.html §N1 variant C (CCRM-114 (Narrow Duet)) |
| Which accounts, taps, the empty group (CCRM-122 (Third Account), CCRM-124 (Tap to All)) | `data/PinnedPick.kt`, `data/SummaryRank.kt` (`entry`, `ordered`), `notify/PinnedTaps.kt`, `notify/Duet.kt` (`yieldFor`), `res/layout/notif_group_empty.xml`, `notif_group_empty_expanded.xml`, `MainActivity` (`summaryAll`, `settings` extras) | design/2026-11-29-beta-feedback-wireframes.html rev C §2a, §2a′, §2a″, §2b, §2c, §4a (approved 2026-11-29), with ROADMAP's "Decisions for the build" (the empty group's "Choose group" action; "Tapping a number opens" removed) |
| Conditions | `notify/Conditions.kt`, `channel/UpdateChannel.kt`, `github/.../Channel.kt` | design/notification-one-surface-wireframe.html, design/fold-all-alerts-wireframe.html |
| Bars | `ui/BarRenderer.kt`, `ui/BarGeometry.kt`, `ui/Palette.kt` | design/bar-pace-marks-wireframe.html (CCRM-43 (Bar Pace Marks)) |
| Ring glyph | `ui/RingRenderer.kt`, `ui/RingGeometry.kt`, `ui/UsageIcon.kt` | design/rails-gauge-wireframe.html (CCRM-51 (Rails Gauge)), design/status-bar-glyph-legibility-wireframe.html (CCRM-49 (Glyph Legibility)), design/spent-ring-wireframe.html |
| Used or Left, Reset display | `ui/Palette.kt` (`Fmt`) | design/display-tokens-wireframe.html (CCRM-22 (Used or Left), CCRM-23 (Reset Display)) |
| Reset pings | `alerts/Alerts.kt`, `alerts/ResetRollover.kt` | BEHAVIOR-MOBILE.md section 2 |
| Settings rows | `SettingsScreen.kt` | design/settings-diet-wireframe.html |

**Expanded Duet header** (CCBG-61 (Duet Line Clip), superseded by CCRM-104 (Pace Line Parity) D10 and CCBG-80 (Fixed
Pace Columns)): every header's line is the pace line in the form its derived column holds (1.4) — the ring box counts
only for a header that has the 44 dp ring — so a header with the ring and one without take the same rule.
