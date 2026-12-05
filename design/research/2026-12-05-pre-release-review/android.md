# Pre-release review: Android changes since v2.0

2026-12-05. Scope: `git diff 37bc83f..HEAD -- app/` (v2.0 → this branch, head `8c5b39b`). The batch is CCRM-121 (No 5h
Hidden), CCRM-122 (Third Account), CCRM-123 (Widget Group Filter), CCRM-124 (Tap to All), CCBG-110 (Glyph In The
Corner), CCBG-111 (Header Bars Drift), CCBG-112 (Ring Box Squeeze) and CCBG-113 (Tap Stack). I read the code; I did
not run it on a device. `./gradlew -q testGithubDebugUnitTest testPlayDebugUnitTest` passed (both flavors, no output).

No High or Medium finding. Nothing found crashes on the upgrade from v2.0 (versionCode 27), and no stored choice
changes meaning beyond what rev C decided.

## Findings

| # | Severity | Where | Input or state | Wrong result | Fix idea |
|---|---|---|---|---|---|
| 1 | Low | `widgets/WidgetFace.kt:1170-1188` (message path), `:1933` (only place the glyph is set) | A Strip filtered to Work shows its accounts, so the 10 dp corner glyph is visible. Then the group empties (its last Work account is retagged or removed) or the face turns Unavailable. The launcher re-applies the new RemoteViews onto the existing view, because the layout id is the same. | The message path returns early and never hides `strip_group_glyph`. The briefcase stays in the top-start corner over "No Work accounts · tag one in Cooldown", which draws its own glyph too. A freshly inflated face (after a launcher restart, say) has no corner glyph, so the same state looks two ways. Confirmed in code; not seen on a device. | In the reset block at `:1170`, set `strip_group_glyph` (and `strip_stamp_row`) GONE for the Strip before the message branch. |
| 2 | Low | `MainActivity.kt:174`, `:193`, `:265` | The user taps the notification, a reset ping or a widget while the app is open (`onNewIntent`, so `nav.seq` ≥ 1). Then the activity is recreated: a system dark-mode switch, a font-scale change or a locale change. | `onCreate` rebuilds `Nav` with seq 0, so `key(sampleRepo != null, nav.seq)` differs from the saved one. Every `rememberSaveable` under `AppBody` is then dropped: the screen, the Settings tab, `allVisit` and the selected account tab. The app jumps back to the launch target. Which intent `onCreate` sees after `setIntent` is not confirmed (Android may hand back the original launch intent). | Save `nav.seq` in `onSaveInstanceState` and restore it in `onCreate`, so the key survives recreation. |
| 3 | Low, not confirmed | `notify/PinnedNotification.kt:205-212` | Every notification build. That includes builds on the main thread: a Settings chip, a tag change or a Summary order change (`Surfaces.refresh` → `update`), and `PinnedService.onStartCommand` before `startForeground`. | Each build now builds a `UsageRepository`, which decrypts one credential per account (`configuredProfiles`), and it reads every signed-in account's history file to rank them. v2.0 read history only for the one or two shown accounts. On a cold boot the store open may also hit its 200 ms retry. Not measured. The risk grows with the account count and history size, and so does the room left in the FGS start window. | Read history only for accounts with a session (as `half()` already does), and do the ranking off the main thread, or cache the signed-in set. |
| 4 | Low | `notify/PinnedNotification.kt:206`, `SettingsScreen.kt:491`, `data/PinnedPick.kt:82-85` | The Work group's only account is signed out (Clear), not removed. | The notification and its Settings block count signed-in accounts only. So the notification says "No Work accounts", and Settings says "…Tag one in Accounts, or choose All or Personal", while Accounts still lists a Work account. That advice is wrong: the account needs a sign-in, not a tag. A Work-filtered Strip counts registered accounts, so it still shows that account (with its sign-in state) while the notification says there are none. | Let the empty line say "Sign in to your Work account" when a tagged account exists but none is signed in. Or decide on one membership rule for both surfaces. |

## Tests

- No test covers finding 1. `StripGroupCaptureTest` draws fresh faces only, and nothing re-applies a message state onto
  a filled Strip.
- No test covers recreation after `onNewIntent` (finding 2). `NavRequestTest` checks the intent mapping only.
- `PinnedPickTest` pins the batch's main rule well: filter, then rank, then take How many; empty group; the gate of
  two signed-in accounts. The glue in `PinnedNotification.shown()` has no test. That glue is which accounts go in
  (signed-in only), the fallback to the registry's first account, and the key → profile mapping. A Robolectric build
  of the three-account, one-account and empty-group notifications would catch a missing view id at build time. I checked
  the ids by hand (below).
- `PinnedTapsTest` checks request codes against each other and against Refresh only. Safety against the reset pings'
  codes (`kind + slot * 100`) and the widgets' codes (`id * 8 + 6/7`) rests on the data URIs (below). The tests do
  not cover it. I found no test that asserts the wrong thing.

## Checked and found sound

- **Upgrade from v2.0.** `pinnedGroup` is absent, so it reads All. `pinnedCount` is absent, so it reads 2 where v2.0's
  Second is stored, still exists and is not First, else 1. Reading writes nothing (`PinnedMigrationTest`). The v2.0
  keys `pinnedProfile`, `pinnedSecondProfile`, `statusRingShows` and `pinnedTapTarget` stay stored. Only the Second
  key is read again, so an odd stored value cannot crash anything. Account removal no longer rewrites them. Under
  rev C, a v2.0 user whose First pick was not the top of the order now sees the top of the Summary order (Q14). A
  "Status-bar icon shows: Second / Whichever is higher" user now sees First's glyph. A "That service's app" user now
  opens Cooldown. All three are decided, not defects. An install that already picked a usage-based Summary order in
  v2.0 now has its notification rows and status-bar glyph follow that order on every poll. That is also decided
  (§2a).
- **Widget prefs.** `w<id>.group` absent or unknown reads All, so every v2.0 Strip draws as before. `GROUP` is in
  `NAMES`, so id moves and deletes carry it. Only the Strip writes it, and the other faces ignore it.
- **Account counts.** With 0 signed in, the notification falls back to the registry's first account as the single
  layout. With 1, the single layout ignores the stored group (kept, not rewritten). With 2 or 3, the Duet. With 4 or
  more, the top 3 expanded and the top 2 collapsed. An empty group appears only with 2 or more signed in, which is
  where its chips are visible. `Conditions.panelFor` with an empty shown list never indexes `shown[0]`. Removal,
  tag change, group change, count change and order change all redraw through `Surfaces.refresh`.
- **Plans with no 5h (CCRM-121).** The collapsed ring box is set to GONE both ways, and `Duet.barDp` takes its room.
  The expanded header drops its ring box and resets the label bound. The tile, the Summary row and the snapshot keep
  the ring for an account with no reading yet. The Reset pings row, the Headline sheet groups and the Countdown
  config's Window row all hide only on a reading without a session.
- **RemoteViews ids.** Every id in `FIRST_IDS`, `SECOND_IDS` and `THIRD_IDS` that the expanded fill uses exists in
  `notif_duet_expanded.xml`. The collapsed fill touches only ids present in `notif_duet.xml`: Second's ring ids are
  behind `ids === FIRST_IDS`, and Third is never filled collapsed. `panel_root` and `panel_strip_1` come in through
  `notif_panel_duet.xml`. `empty_glyph` and `empty_title` are in `notif_group_empty.xml`, which the expanded layout
  includes. `widget_strip_sl.xml` and `widget_strip_sd.xml` differ from `widget_strip.xml` only in their style lines,
  and every new strip id is in all three. The third header, the sub lines, the ring time lines, the strip empty views,
  the stamp row and the fill path's group glyph are all set both ways.
- **PendingIntents.** All are `FLAG_IMMUTABLE | FLAG_UPDATE_CURRENT`. The codes are 9100 (the Refresh broadcast),
  9110–9112 per rank each with `cooldown://account/<key>`, 9130 for All and 9140 for Choose group. The data URI keeps
  each account's intent distinct when the order changes. Widget open and configure intents carry their own
  `uri(id, …)`, so a shared code number never rewrites another intent. A reset ping's intent (no data) could share
  identity with 9130 or 9140 only at account slot 91. Refresh now polls every account.
- **Taps (CCBG-113).** `singleTop` with `CLEAR_TOP | SINGLE_TOP` sends taps to `onNewIntent`. A Strip tap names no
  target, so the app stays as it was. The Refresh shortcut is guarded against replay on recreation. Choose group opens
  Settings on Alerts, where the Always-on card is first in both one- and two-column layouts. The emptied Strip opens
  Settings › Accounts. MainActivity has no deep-link filter, so `singleTop` cannot swallow a sign-in callback.
- **Flavors.** The batch touches no file under `src/github` or `src/play`. Both flavors compile and pass their unit
  tests. Dropping the three provider `<package>` queries leaves the browser query, which sign-in uses, in place.

## Could not check without a device

- Whether the launcher re-applies onto the old view (finding 1), and how the stray glyph looks.
- What `getIntent()` returns after recreation once `setIntent` has run (finding 2).
- Main-thread time of a notification build with three or more accounts, and on a cold boot (finding 3).
- The binder size of a three-header notification at high density. The expanded view now carries 3 rings and 3 bars
  of 340 dp, on top of the collapsed view's bitmaps. I did not measure it against the 1 MB transaction limit.
- Whether `Duet.yieldFor`'s height estimate matches the real shade at large font scales, and the real hit area of
  the ring boxes on One UI.
- Whether the launcher adds `CLEAR_TASK` to the app shortcuts, which would bypass `onNewIntent` for them.
