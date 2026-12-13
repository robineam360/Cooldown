# Bugs

Tracked defects for Claude Cooldown. Each has a stable ID (`CCBG-N`) — use it in
commits. IDs never change or get reused; only status moves. Feature work lives in
[ROADMAP.md](ROADMAP.md) (`CCRM-N`).

**Status legend:** `Open` · `In progress` · `Fixed` · `Won't fix`
**Severity:** `High` (data loss / crash / wrong numbers) · `Medium` · `Low`

---

## Open

> **Critical — tester feedback, 2026-09-25 (Raja Jawahar, Slack DM, v1.7).** CCBG-31 to CCBG-34
> were logged from the 19:48 IST thread, which had three screenshots, and the 19:49 message on
> alert crashes. **Worked the same evening:** CCBG-31 to CCBG-34 are fixed and
> **shipped in v1.8 (2026-09-27)**.

> **v2.0 fold-in, 2026-11-12 (RUNBOOK Step 2).** CCBG-82 (Clock Case Mix) to CCBG-89 (Map Axis Clip): defects the lane Logs recorded (Lane I, Lane A's
> A3 and A6 judges) and the iPhone Duo simulator pass (`design/2026-11-11-iphone-duo-pass.html` §3, folded posture only,
> main @ 8916028). None is marked as blocking v2.0: Robin decides which block the release. **2026-11-12:** the unfolded pass
> (same report, "Unfolded" U1–U7) added CCBG-90 (Inner Portrait Stretch) and an "Unfolded" line to CCBG-84 to CCBG-88;
> not blocking either, Robin decides in RUNBOOK Step 3.

> **v2.0 device pass 2, 2026-11-12 (RUNBOOK Step 3, Fold 7 half).** Robin at the Fold 7: "v2.0 will be our first
> public beta and public release build. So we have to fix all our bugs and not keep it after v2.0." **Every open defect
> blocks v2.0** where it still applies to the current design, Android and iOS. Android ones are fixed in Step 3; iOS
> ones go to a separate iOS bug-fix session that also runs the iPad half (Robin's choice). CCBG-91 (One UI Expanded
> Column) to CCBG-96 (Picker Preview Truncation) were found on the Fold 7 (github release of main 3d4aed2), CCBG-97 (Map Foot Clip) in the recheck.

> **v2.0 beta feedback, 2026-11-19.** Sources swept: TestFlight feedback for EAM360 Cooldown (no screenshot feedback, no
> crash feedback), Slack messages to Robin from EAM360 colleagues since 2026-11-17, GitHub issues on robineam360/Cooldown
> (none), and this file. CCBG-106 (Mac Sheet Wait) is the only report so far.

> **Fold 7 device pass, 2026-11-29 (cover screen, One UI, release-signed build of main 49c2e26 installed over v2.0).**
> Passed: CCRM-121 (No 5h Hidden) in the Summary and the notification; CCRM-122 (Third Account): collapsed two rows with
> only #1's ring (ring box 48 dp, bars 169 dp as predicted), count 2 and 3 expanded, font 2.0 + display size 480 with the
> yield order and no clipping, Settings › Alerts card and its deep link; CCRM-124 (Tap to All): a ring opens its account,
> the body opens All with All selected; CCRM-123 (Widget Group Filter): the Strip config chips, Work filtering, and the
> glyph going away again on All on the real launcher. Not tested: the condition strip at large fonts (no account had a
> fault), the empty group and "Choose group" (no group was empty), the inner screen. Found CCBG-110 and CCBG-111.

> **Fold 7 inner screen, 2026-12-02 (release-signed build of main 129087a).** Passed: Settings › Alerts card in the
> two-column layout (group chips, Summary order line, How many), with no 5h reset row for ChatGPT (CCRM-121 (No 5h Hidden));
> the expanded notification with three accounts (Claude, ChatGPT without a ring, Gemini), nothing clipped; CCRM-124 (Tap
> to All): Claude's ring opens the Claude tab, the body opens All with All selected. Seen in passing: each notification
> tap adds a new copy of the screen on top of the open one (the tap intents carry no launch flags, as since CCRM-2).

> **Pre-release review, 2026-12-05 (before versionCode 28).** CCBG-120 (Stale Strip Glyph) to CCBG-123 (Signed-out Group
> Wording) come from the Android half of the review (`design/research/2026-12-05-pre-release-review/android.md` on
> `origin/claude/review-android`). Read from code; none seen on a device.

### CCBG-124 · Portrait Pane Gap — iPad portrait leaves a band of empty space between a short account list and the Pace map
- **Status:** **Fixed (build), device check pending** (found 2026-12-12 by Robin on his iPad, TestFlight 2.0 (3); wireframe
  `design/2026-12-12-ipad-fit-list-wireframe.html` rev B, approved 2026-12-13: Robin decided Q1 (cap at half) and Q2
  (the account chart fills), then delegated the rest to a Fable review and said proceed; Fable decided Q3 (accept the
  larger divider move on the Duo))
- **Fix (2026-12-13, iOS):** `PaneGeometry.split(size:fold:firstContent:)` — stacked, flat, with a content height: top =
  `min(max(content, 120), half)`, the lower pane from a 16 pt gap to the foot; a fold, side by side or no content give
  the old frames (`PaneGeometryTests` pinned to rev B §7's table). `PaneSplit` places the panes with `PaneLayout`, which
  asks the top pane's ideal height in the layout pass when no measure exists at this width (no half-split first
  frame); afterwards the content's measure (`paneContent`, foot padding included, rounded up to a pixel) moves the
  divider in 0.2 s ease-in-out, and the filter's 3 s hint holds it. Only the All tab and the account page fit; the
  account chart gained the map's ceiling (`PaneFill` cap 1.15 × inner width). Simulator captures
  `design/research/2026-12-13-ccbg124/` (iPad Pro 11″ and 13″): 3 rows 402.5, 6 rows 320, 10 rows 460, all as the
  wireframe. Still to check on a device: Robin's iPad at More Space, the Duo (flat, half open, a fold round trip),
  pull to refresh on a list that exactly fits, the hint, and the motion.
- **Build check (2026-12-13, iOS):** the other family's five concerns closed in `PaneFit` (CooldownCore, tested in
  `PaneGeometryTests`): the layout pass's ideal is snapped to the nearest pixel like the laid-out content (it measured
  258.2 against a reported 258.0 on the account page), the measure is keyed by the scroll view's width, entering a
  fitted pose or the foreground revalidates without motion, the hint is subtracted from every measure and a held
  height survives a cache miss, and heights compare in device pixels. `Step3PadTests.testCCBG124_panesLog` drives
  launch, a tab switch, a turn and the hint with 3, 6 and 10 rows; the `panes` log shows first frame = measure in each.
- **Severity:** Medium (the first iPad screen, and the iPad App Store screenshots)
- **Symptom:** on iPad portrait (and the iPhone Duo's inner screen, tall and flat) the All tab gives the Weekly list half the
  content area whatever it holds. With three accounts 133 pt (stock zoom; 230 pt on Robin's iPad at
  More Space) of empty black sits between "Checked just now" and the
  Pace map, which hugs the bottom. The account page has the same gap, larger.
- **Cause:** CCRM-116 (Inner Panes) splits a stacked, flat window evenly (`PaneGeometry.swift:42`); spare room stays at the
  foot of each pane by design (spec/mobile/surfaces/app.md "Inner panes").
- **Fix idea (Robin chose "fit the list to its rows", 2026-12-12):** the top pane takes its content's height, 120 pt up to
  today's half; the Pace map or chart takes the rest. Stacked and flat only. A visible change, so the wireframe is
  approved first.
- **Build check (Sol, 2 calls):** five concerns on f389b69; 430c3f9 closed (2) width key and (5) pixel steps; three stay
  open as device checks, not blocking: the first frame still uses the scroll view's ideal height (logs match the
  content in every case), a same-width return from the background may glide 0.2 s to a changed height, and a rotation
  during the 3 s filter hint on a cold cache.

### CCBG-123 · Signed-out Group Wording — the empty-group line says "No Work accounts" when the group's only account is signed out
- **Status:** **Open — wording with Robin** (found 2026-12-05 by the pre-release review)
- **Severity:** Low
- **Symptom:** when the Work group's only account is signed out (Clear), not removed, the notification and its Settings block
  count signed-in accounts only, so the notification says "No Work accounts" and Settings says "…Tag one in Accounts, or
  choose All or Personal", while Accounts still lists a Work account. The advice is wrong: the account needs a sign-in, not
  a tag. A Work-filtered Strip counts registered accounts, so it still shows that account while the notification says there
  are none. iOS counts a signed-out account as a member.
- **Cause:** `notify/PinnedNotification.kt:206`, `SettingsScreen.kt:491` and `data/PinnedPick.kt:82-85` use the signed-in set
  for membership; the Strip uses the registry.
- **Fix idea:** let the empty line say "Sign in to your Work account" when a tagged account exists but none is signed in,
  or decide on one membership rule for both surfaces (and iOS). New text, so a wireframe and Robin's approval first.

### CCBG-122 · Notification Build Cost — each always-on notification build now decrypts every account and reads every history
- **Status:** **Open — measure on the Fold 7 first** (found 2026-12-05 by the pre-release review; not confirmed)
- **Severity:** Low, not confirmed
- **Symptom:** unmeasured. Each build (`notify/PinnedNotification.kt:205-212`) builds a `UsageRepository`, which decrypts one
  credential per account, and reads every signed-in account's history file to rank them; v2.0 read history only for the one
  or two shown accounts. Builds on the main thread (a Settings chip, a tag change, a Summary order change via
  `Surfaces.refresh`, and `PinnedService.onStartCommand` before `startForeground`) pay it; on a cold boot the store open may
  also hit its 200 ms retry. The risk grows with the account count and history size.
- **To measure:** main-thread time of a notification build with three accounts, and on a cold boot, on the Fold 7.
- **Fix idea:** read history only for accounts with a session (as `half()` already does), do the ranking off the main
  thread, or cache the signed-in set.

### CCBG-121 · Recreation Reset — a recreation after a tap from outside drops the screen, tab and visit state
- **Status:** **Fixed, verified on the Fold 7 2026-12-08** (after a tap-style launch into Settings › Alerts, moved to Appearance, then switched light and dark mode: the activity was recreated and stayed on Appearance) (found 2026-12-05 by the pre-release review)
- **Severity:** Low
- **Symptom:** the user taps the notification, a reset ping or a widget while the app is open (`onNewIntent`, so
  `nav.seq` ≥ 1), then the activity is recreated (system dark mode, font scale, locale). The app jumps back to the launch
  target: the screen, the Settings tab, the All visit and the selected account tab are lost.
- **Cause:** `onCreate` rebuilt `Nav` with seq 0, so `key(sampleRepo != null, nav.seq)` differed from the saved one and every
  `rememberSaveable` under the app body was dropped.
- **Fix:** `MainActivity` saves `nav.seq` in `onSaveInstanceState` and restores it in `onCreate` (`NavRequest.restoredSeq`,
  unit-tested), so the key survives and the saved state comes back over the intent's target. The Refresh-now poll and the
  sample exit stay guarded by `savedInstanceState == null`, so a recreation replays no tap side effect. Not unit-testable:
  the Compose restore itself and what `getIntent()` returns after `setIntent`; both need the device check (rotate or
  switch dark mode after a notification tap while the app is open).

### CCBG-120 · Stale Strip Glyph — a group Strip that turns to a message keeps its corner glyph
- **Status:** **Fixed, device check pending** (found 2026-12-05 by the pre-release review)
- **Severity:** Low
- **Symptom:** a Strip filtered to Work shows its corner glyph; then the group empties or the face turns Unavailable, and
  the launcher re-applies the new RemoteViews onto the existing view. The briefcase stays over the message (which draws its
  own glyph too); a freshly inflated face has none, so the same state looks two ways.
- **Cause:** `widgets/WidgetFace.kt` message path returns early and never hid `strip_group_glyph` (set only in the fill path).
- **Fix:** the reset block before the message branch sets `strip_group_glyph` and `strip_stamp_row` GONE for the Strip (all
  three layout twins share the ids). Test: `StripGroupTest` re-applies an emptied group and an Unavailable face onto a filled
  Work Strip in every bucket and asserts both are GONE.

> **iOS pre-release review, 2026-12-05 (before TestFlight 2.0 (4)).** CCBG-114 (Glance Fetch Cut) to CCBG-119 (Forget
> Race) come from the independent review of the iOS changes since v2.0
> (`design/research/2026-12-05-pre-release-review/ios.md` on `claude/review-ios`, findings 1–9). All iOS only; all fixed
> on `claude/ios-prerelease`, none seen on a device yet.

### CCBG-119 · Forget Race — a widget fetch running while an account was removed wrote it back, token included
- **Status:** **Fixed, device check pending** (found 2026-12-05 by the pre-release review, finding 8; not confirmed on a device) · iOS app and widget extension, removing an account
- **Severity:** Low (needs a removal during a widget fetch; leaves a live refresh token and orphan files for a removed account)
- **Symptom (by reading):** an account removed in the app while the widget extension fetched it: the fetch finished
  afterwards and wrote state, snapshot and history for the removed key, and a renewal saved its Keychain item again —
  a live refresh token on the phone for an account the user removed. The orphan files were never read.
- **Cause:** `UsageRepository.forget` did not take the cross-process `FetchLock`, and a fetch never checked that its
  account still existed before saving.
- **Fix:** `forget` runs inside the lock (after any running fetch; cleared anyway if the lock cannot be had in time),
  `AppModel.remove` takes the account off the list before calling it, and the repository takes an `isKnown` check
  (`AccountsStore.lists`, the App Group's account list read afresh) that a fetch makes when it starts and again before
  it saves a state, a snapshot, history or a renewed token; a fetch for a removed account writes nothing (`superseded`).
  Tests: `ForgetRaceTests` (3, CooldownCore).
- **Build check (other family, 2026-12-05, on 1a245a4), three blocking points, closed:**
  1. *`forget` clears outside the lock when the wait times out.* The account is off the list before `forget` runs, and
     every write in `UsageRepository` that can follow an `await` is preceded by a fresh `stillKnown` with no suspension
     point between check and write: the start of `fetch` (`UsageRepository.swift:150`), the success path before the
     history sample (`:221`) and again before the snapshot, after the plan read (`:244`), the renewal before the
     Keychain save (`:318`) and `finish` before the state and snapshot status (`:374`). Re-read in full; the only call
     after an `await` with no check is `snapshots.clear` on the plan-refusal path (`:267`), a deletion. No code change
     was needed. Tests: `ForgetTimeoutTests` (CooldownCore) — `usageReplyAfterTimedOutClear` (a fetch holds the lock
     past a 100 ms `lockWaitMs`, `forget` times out and clears while the request is on the wire, the reply lands after;
     for a 200, a 429 and a 500 no credentials, state, snapshot or history are left) and `clearDuringPlanRead` (the
     timed-out clear lands after the history sample, during the plan read; nothing is left).
  2. *The same key re-added during the wait.* A new sign-in's key is `"<provider>-<8 hex of a fresh UUID>"`
     (`AppModel.newKey`, `ios/App/Model/AppModel.swift:371`, used at `:389`); "Sign in again" reuses a key only for an
     account still in the list (`:377`). So a removed key never comes back, and a late write or late clear for it cannot
     reach another account (a 32-bit collision with a key removed moments earlier is the only way, and it is
     negligible). Test: `PreReleaseFixTests.newKeyRule` (app target: shape, and 200 keys per provider all different).
  3. *Credentials deleted without checking that `accounts.json` kept the removal.* `Storage.writeAtomically` swallows a
     failed write by design, so `AppModel.remove` now calls `forget` only when the list on disk no longer holds the key
     (`AccountsStore.removalNotSaved`, `ios/Shared/Accounts.swift:56`, checked at `AppModel.swift:338`); if it still
     does, the list in memory goes back to the disk's and nothing is forgotten, so the list and the credentials stay
     consistent. Test: `PreReleaseFixTests.removalPersistedBeforeForget` (app target: a save that reached the disk, and
     one made to fail by a folder in the temp file's place). `AppModel.remove` itself is not driven by a test: the real
     model reads the App Group and the Keychain, and the demo model never saves.

### CCBG-118 · Lock Held At Suspend — the first fetch after a sign-in held the App Group lock with no background time
- **Status:** **Fixed, device check pending** for finding 5; findings 3 and 4 **left open** (below) (found 2026-12-05 by the pre-release review, findings 5, 3, 4; none seen on a device) · iOS app and widget extension, the cross-process fetch lock
- **Severity:** Low (needs a suspension in a short window; the cost is a 0xdead10cc kill and, at worst, a lost rotated token and "Sign in again")
- **Symptom (by reading):** a sign-in or "Sign in again" finishes and the user switches straight back to Safari while its
  first fetch runs. That fetch holds the `flock` in the App Group with no background-task assertion, and iOS kills an app
  suspended holding a lock in a shared container; if a renewal reply had not been saved yet, the rotated refresh token
  is lost.
- **Cause:** the two `repo.refresh` calls after a sign-in (`AppModel.addAccount`) bypassed the assertion wrapper that
  CCBG-109 (Widget Refresh Stall) put around `refresh(manual:)`.
- **Fix (finding 5):** both now run through `AppModel.fetchUnderAssertion`, the same wrapper as every other app fetch
  (begin the assertion, cancel the fetch and end it on expiry), and finish even if their caller is cancelled
  (CCBG-114 (Glance Fetch Cut)'s rule). No unit test: it is UIKit wiring, unchanged in behaviour apart from the
  assertion; the wrapper itself is CCBG-109's.
- **Left open — findings 3 and 4, a renewal still on the wire when the widget's timeline returns (3) or the app's
  background time runs out (4):** the small change the review offered, a token-request timeout shorter than the 5 s
  reserve, is not safe: `URLRequest.timeoutInterval` is an idle timeout, so it does not bound the request, and a client
  that gives up after the server has rotated the refresh token loses that token — the very loss it is meant to prevent.
  The real fixes (keep the timeline waiting until a renewal ends; start no renewal when `backgroundTimeRemaining` is
  short) change the widget's and the app's time budgets and need a design call, so they are not in this batch.

### CCBG-117 · Sheet Swap — a link from a widget replaced a sign-in sheet that was in progress
- **Status:** **Fixed, device check pending** (found 2026-12-05 by the pre-release review, finding 7) · iOS app, deep links over a sign-in sheet
- **Severity:** Low (the sign-in has to be started again)
- **Symptom:** with a sign-in sheet up (say Claude's paste-the-code sheet while the user is in Safari), coming back by
  tapping an Overview whose group is empty (`cooldown://settings/accounts`, CCRM-123 (Widget Group Filter)) swapped the
  sign-in sheet for Settings, losing the code being typed. An account or summary link in the same state changed the tab
  behind the sheet, unseen.
- **Cause:** `RootView` holds one `sheet` value and set it to `.settings` on any Settings request; `AppModel.open`
  changed the selection whatever was presented.
- **Fix:** while a sign-in sheet (Claude, ChatGPT or Gemini; `Sheet.isSignIn`) is up the sign-in sheet stays and the
  link is dropped: `AppModel.open` ignores every route while `signInShowing` (kept by `RootView` from its sheet), and
  the Settings request handler never replaces a sign-in sheet. Other sheets behave as before. Tests:
  `PreReleaseFixTests` (2, app target).
- **Known one-frame window (build check, 2026-12-05):** `signInShowing` is set by `RootView`'s `onChange(of: sheet?.id)`
  (`ios/App/UI/MainScreens.swift:162`), which runs after the update that set the sheet, so a link handled in that same
  pass would still go through `AppModel.open` (`AppModel.swift:32`). The Settings path is not affected (its handler
  reads `sheet` itself). One source of truth would mean moving `sheet` from `RootView`'s `@State` into the model, through
  every binding in four files; not small, so left. The window needs a link to arrive in the same pass as a tap that
  opens a sign-in sheet.

### CCBG-116 · False Reset Frame — the Live Activity said "5h reset" when nothing had reset
- **Status:** **Fixed, device check pending** (found 2026-12-05 by the pre-release review, finding 6) · iOS Live Activity, the final frame
- **Severity:** Low (a wrong message for 5 minutes, then the activity goes)
- **Symptom:** with the Live Activity running, switching its group to one whose accounts have no window running
  (CCRM-122 (Third Account)), or removing the account it shows with no other eligible, showed the final frame "Teams · 5h
  reset — Usage is back at 0%. The last window peaked at …%" for 5 minutes although nothing reset. On a plan with no 5h
  the frame still said "5h reset", against CCRM-121 (No 5h Hidden).
- **Cause:** `LiveActivities.sync` (`ios/App/Model/Surfaces.swift`) treated any empty row list as "every window has
  reset" and always named the 5h.
- **Fix (restores the approved design; the only new wording is "Weekly reset" in the existing frame):**
  `CooldownActivityAttributes.ended(after:)` gives the final frame only when a window the activity showed really reset
  (its reset time has passed), names that window ("5h" or "Weekly", the latest of several) and takes that window's last
  reading as the peak; otherwise the activity ends at once. `Ended` gains an optional `window`, so a frame written before
  it decodes and reads "5h". `spec/mobile/surfaces/widgets.md` (Live Activity, final frame) states the rule. Tests:
  `PreReleaseFixTests` (4, app target).

### CCBG-115 · Reload-All Budget — every widget fetch reloaded every placed widget, spending their daily budgets
- **Status:** **Fixed, device check pending** (found 2026-12-05 by the pre-release review, finding 2; not confirmed on a device) · iOS home-screen and lock-screen widgets
- **Severity:** Medium (with several widgets placed, each could get several extra reloads an hour; a spent budget stops the timelines late in the day, the stall CCBG-109 (Widget Refresh Stall) set out to fix)
- **Symptom (by reading):** each widget timeline that fetched successfully called `WidgetCenter.shared.reloadAllTimelines()`,
  so every placed widget, its own kind included, reloaded again, whether or not anything shown had changed.
- **Cause:** `WidgetFetch.refreshIfDue` (CCBG-109). Apple's [Keeping a widget up to date](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date)
  (read 2026-12-05) gives each placed widget its own budget, "typically … from 40 to 70 refreshes" a day for a widget
  the user often views, and lists the cases WidgetKit does not count: the containing app in the foreground, an active
  audio or navigation session, the Now Playing app, an app intent, an animation, a locale or Dynamic Type change. A
  reload requested from the widget extension is not among them, so it is not free.
- **Fix:** after a successful widget fetch the extension compares what the faces show before and after it
  (`WidgetReload` in `ios/Shared/WidgetReload.swift`: each account's figures in half points, its reset, Weekly reset and
  run-out times to the minute, its status and 5h capability) and, only when that changed, asks
  `reloadTimelines(ofKind:)` for every other kind — never the kind whose timeline is running, which draws the new
  reading itself. Other widgets of the running kind find nothing due on their next run and draw the same snapshot. The
  app's own reload-all after its fetches is unchanged (mostly run in the foreground, which does not count; the rare
  background refresh task's reload is left as it was).
  Tests: `PreReleaseFixTests` (2, app target). Device check: reload counts over a day with several widgets placed.
- **Global by choice (build check, 2026-12-05):** `WidgetReload.kinds` (`ios/Shared/WidgetReload.swift:48`) compares
  every account's face, so a change on one account reloads kinds that may not show it. Kept as is by choice: it already
  stops the reloads when nothing shown changed. Whether that is enough is read from the reload count on a device over a
  day.

### CCBG-114 · Glance Fetch Cut — opening the app and leaving within a second refreshes nothing
- **Status:** **Fixed, device check pending** (found 2026-12-05 by the pre-release review, finding 1; confirmed by reading) · iOS app, the opening fetch
- **Severity:** Medium (a quick glance at the app, or pulling down Control Center or Notification Center while it opens, no longer refreshes anything)
- **Symptom:** the app opens, starts its fetch, and the user leaves within about a second or pulls down Control Center or
  Notification Center. The request is cut off and writes nothing (`superseded`); the background-task assertion meant to
  let it finish is never used. In v2.0 the fetch finished.
- **Cause:** `MainScreens.swift` starts the opening fetch in `.task(id: phase)`, which SwiftUI cancels when the phase
  changes. Since CCBG-109 (Widget Refresh Stall) `AppModel.refresh` forwards its caller's cancellation to the fetch
  (`withTaskCancellationHandler`, then `SerialGate`), so the phase change reached the request.
- **Fix:** `AppModel.refresh(manual:followsCaller:)` waits for its fetch through CooldownCore's `FetchWait`: the opening
  fetch passes `followsCaller: false`, so cancelling the `.task` no longer reaches the fetch, which finishes under its
  background assertion as in v2.0. The assertion's expiry still cancels the fetch itself, and the `BGAppRefreshTask`
  path keeps following its caller (its expiry stops the fetch). Tests: `GlanceFetchTests` (3, CooldownCore — the app
  target is not unit-testable on the Mac, so the rule is tested there against the real repository): a refresh whose
  caller is cancelled still finishes and saves; a followed one stops and writes nothing; an unfollowed one still stops
  when the fetch itself is cancelled.

### CCBG-113 · Tap Stack — every notification, widget or shortcut tap stacks a new Cooldown screen
- **Status:** **Fixed, verified on the Fold 7 2026-12-08** (cover screen, release-signed build of main 29de893 over wireless adb: Robin's notification body and ring taps with the app open each left one MainActivity record, and Back went to the launcher; tap-style launches with `settings=accounts`, `settings=alwaysOn` and `summaryAll` opened Settings › Accounts, Settings › Alerts and All in the same record. Not checked: a tap during a sign-in, the share chooser, the empty group's "Choose group" (it would mean emptying one of Robin's groups)) (found 2026-12-02 on the Fold 7 inner screen; Robin 2026-12-02: fix) · Android, every tap into the app from outside: the always-on notification, reset pings, widgets, app shortcuts
- **Severity:** Low (the right screen shows; Back walks through stale copies, and one case drops the tap's target)
- **Symptom:** since CCRM-2 (Notification Tap Target) the tap intents carried no launch flags, MainActivity had the standard
  launch mode and no `onNewIntent`. (1) A tap whose intent differs from the task's root intent started a second
  MainActivity on top of the open one (`dumpsys activity activities`: Hist #0 and #1 after one tap); Back returned to
  the old screen and repeated taps kept stacking. (2) A tap whose intent equals the root intent (`filterEquals` ignores
  extras) only brought the task forward and its extras were dropped — e.g. the app opened plainly, then the
  notification body's `summaryAll` did nothing.
- **Fix:** MainActivity is `singleTop`, and every tap intent (`PinnedNotification.tapIntent`, the reset ping in
  `Alerts`, `WidgetHost.faceTap`'s open and Settings › Accounts intents, the CCRM-33 (App Shortcuts) entries incl.
  Refresh now) is built by `NavRequest.openApp` with `NEW_TASK | CLEAR_TOP | SINGLE_TOP`, so the tap reaches the open
  MainActivity through `onNewIntent`. The intent → request mapping is one pure function (`NavRequest.of`, unit-tested)
  shared with the cold launch; a tap that names a target re-keys the app body on a new request id, so it shows exactly
  what a cold launch shows (account tab, All with All selected for the visit, Settings › Alerts or › Accounts, open
  Settings/History giving way), leaves the sample and runs Refresh now as before; a tap that names none (the Strip)
  leaves the app as it was. One screen in the stack, so Back leaves the app. The widget config tap targets its own
  activity and is unchanged. Follow-up 2026-12-04 (the other family's build check): the launch-time
  "Refresh now" poll runs only on a fresh launch (`savedInstanceState == null`), since `setIntent` makes a recreation
  (dark mode, font scale) replay the last tap's intent.

### CCBG-112 · Ring Box Squeeze — at the largest font with a condition strip, the first header clips its ring
- **Status:** **Fixed** (64d8f7d; **verified on the Fold 7 cover screen 2026-12-02** at font 2.0 + display size 480, three accounts, Gemini Stale strip: both ring boxes hold their whole ring, the time lines yield, the strip stays; found 2026-11-29 on the Fold 7 recheck, cover screen, font scale 2.0 + display size 480, three accounts, Gemini's "Sign-in stopped working" strip showing; rule approved by Robin 2026-11-29: the rings' time lines yield with the sub lines, Third's first, and the ring box holds 44 dp at least — `Duet.yieldFor`/`headerDp`, `notif_duet_expanded.xml` `minHeight`, `notification.md` §2.3) · Android always-on notification, expanded
- **Severity:** Low (only at the largest font with a fault strip; the figures and the strip stay readable)
- **Symptom:** the yield order drops every sub line to keep the strip (as designed), and the ringed header then shrinks
  to its label + bar height (156 px ≈ 52 dp at 480 dpi). The 44 dp ring box no longer fits a ring plus its time line, so
  the ring's top is cut by about 12 px and "in 4h 21m" under it is cut off. A ringed header with no time line (Gemini,
  no reading) is fine. The strip itself is shortened to "Gemini: Sign-in s…" but stays.
- **Fix idea:** add one rung to the CCRM-122 (Third Account) yield order: the rings' time lines yield together with the
  sub lines (same order, Third's first), and a ringed header never gets shorter than its ring. A small change to the
  approved yield rule, recorded here for Robin's or a Fable call before building.

### CCBG-110 · Glyph In The Corner — One UI's rounded widget corner clips the Strip's group glyph
- **Status:** **Fixed** (found 2026-11-29 on the Fold 7 device pass; option A approved by Robin 2026-11-29, `design/2026-11-29-ccbg110-glyph-corner.html`: glyph 16 dp from the top and start edge, a dense row's first cell nudged clear; **verified on the Fold 7 cover screen 2026-11-29**: the briefcase sits whole inside One UI's corner, and goes away again on All) · Android Strip widget, One UI launcher
- **Severity:** Medium (on a filtered 4×1 Strip the glyph is the only sign of the group, and it shows as a sliver)
- **Symptom:** with Work chosen, the briefcase glyph at the top-start corner (10 dp in, CCRM-123 (Widget Group Filter) §3b)
  is mostly cut off by the launcher's corner radius (`semShapeRadius` ≈ 37 dp on the cover screen); only a fragment of
  its outline shows. The 4×2 stamp's glyph ("Work · as of …") is fine.
- **Fix idea:** inset the glyph by the corner (at least r·(1 − 1/√2) ≈ 11 dp plus its own size from each edge, or read
  the host's corner radius from the widget options where One UI gives it), or move it next to the first cell's name.
  A visible change of the approved layout, so a small wireframe delta first (CLAUDE.md §2).

### CCBG-111 · Header Bars Drift — expanded notification headers don't share one bar start
- **Status:** **Fixed** (found 2026-11-29 on the Fold 7 device pass; fixed 2026-11-29; **verified on the Fold 7 cover screen 2026-11-29**: Claude ("in 4h 21m") and Gemini (no time line) bars start at one x) · Android always-on notification, expanded, two or three accounts
- **Severity:** Low (cosmetic)
- **Fix:** every ringed header holds one ring column, `TextFit.ringColumnDp()` — the larger of the 44 dp ring and the widest time line ("in 4h 59m" at 11 dp, about 48.6 dp) — through a zero-height spacer in each ring box (`duet_ring_pad_*`, an `ImageView`: RemoteViews refuses a plain `View`); the pace-line column derives from the same width. `notification.md` §2.3 has the rule.
- **Symptom:** each header's ring column is as wide as its own time line, so Gemini's bar ("in 1h 42m" under its ring)
  starts about 4 dp right of Claude's ("in 18m"); a no-5h header (no ring) starts flush left by design.
- **Fix idea:** give every ring column one fixed width (the widest time line the format can produce, or a measured max
  across the shown headers) so the ringed headers' bars line up.

### CCBG-109 · Widget Refresh Stall — iOS home-screen widgets update only when the app is opened
- **Status:** **Fixed** (reported 2026-11-29 by Robin on the v2.0 beta, TestFlight 2.0 (3); fixed 2026-11-29, iOS only; **device check pending on Robin's iPhone**) · iOS home-screen and lock-screen widgets
- **Severity:** Medium (the widget shows stale numbers as if fresh until the app is opened)
- **Symptom:** the home-screen widgets keep the numbers from the last time the app ran; opening the app updates them.
- **Cause:** the widget timeline provider (`ios/Widget/Widgets.swift`) only re-read the App Group snapshot; nothing fetched while the app was closed except the app's `BGAppRefreshTask`, which iOS runs seldom or never for an app that is rarely opened. The 30-minute timeline reload redrew the same old reading. **The lock-screen faces are not fresher**: they use the same provider and the same snapshot, but they carry no "as of" footnote and no age line, so an old reading looks current there while the home-screen faces say how old it is.
- **Fix (no visible change):** each widget timeline now fetches the accounts that are due before it draws (`ios/Widget/WidgetFetch.swift`), with the app's own `UsageRepository`, the shared Keychain group (After First Unlock, already readable by the extension) and the App Group files. A cross-process `FetchLock` (a `flock` on `fetch.lock` in the App Group, CooldownCore `FetchLock.swift`) keeps one fetch at a time across the app and the extension, so two processes never renew one token family at once; inside the lock the fetch re-reads the state and the token, so a waiter sees the other's success (`tooSoon`) and the rotated refresh token. `WidgetRefresh.isDue` fetches an account only when its last attempt is at least the app's 180 s floor ago (spec mobile §1), never in a 429 backoff, never when it needs signing in again; WidgetKit's budget bounds the rest. After a successful widget fetch every widget kind reloads, so all faces agree. The app holds a background-task assertion while it fetches (iOS kills an app suspended holding a file lock in a shared container). The extension also gets the Gemini client secret, so it can renew Gemini tokens. The background app refresh task stays as it was. Tests: `WidgetRefreshTests` (8, CooldownCore).
- **Follow-up (2026-11-29, the Sol build check on bb6cc4b, three findings):** (1) *Deadline* — `WidgetRefresh.run` gives the whole widget fetch one 10 s deadline (`budgetMs`) and then cancels it with 2 s of grace (`graceMs`), so a timeline is built within about 12 s from the cached snapshot whatever the network does; `UsageRepository.refreshAll`/`refresh` take a `deadlineMs`: no account starts after it, the lock wait is cut to it, a renewal does not start within 5 s of it (`renewalReserveMs`). `SerialGate` now forwards the caller's cancellation to its work. A fetch cut off by cancellation or the deadline returns `superseded` and writes nothing, so the account stays due. A renewal already sent is shielded from cancellation (an unstructured task) and its Keychain write is synchronous right after the reply, inside the lock: it completes or never starts. (2) *Suspension* — the app's background-task assertion now has an expiration handler that cancels the fetch and ends the assertion once (`BackgroundAssertion`); a fetch cut off recovers on the next refresh (nothing written, lock released on close or, if the app is killed, by the kernel). (3) *Locked Keychain* — `CredentialStore.load` collapsed `errSecInteractionNotAllowed` (and any other read failure) to nil, which the fetch stored as `noCredentials`, and `WidgetRefresh.isDue` never retries that until the app runs. `CredentialStoring` gains `loadResult` (the existing `CredentialStore.loadResult`, which keeps `.denied`/`.failed` apart from `.absent`); a transient read now returns without writing anything, so the account stays due for the next timeline. Tests: 7 more in `WidgetRefreshTests` (deadline, no late start, cancelled mid-renewal saves the rotated token and recovers, cancelled before renewal, Keychain status mapping, transient Keychain read, absent still means signed out).
- **Verified:** CooldownCore tests; app + widget build for the simulator; on an iPhone 17 simulator (iOS 27.2) with the app never launched, placing a Number widget ran the extension's fetch (log `widget fetch: claude-simtest1:noCredentials` from the CooldownWidgets process, state file and `fetch.lock` written in the App Group). No signed-in account was available there, so a number changing on screen is the device check: leave the app closed for an hour or more and the home-screen widget's "as of" should clear without opening the app.

### CCBG-108 · Wedge Word Bounds — a Pace map corner word's placement checks only the horizontal plot edges
- **Status:** **Open** (found 2026-11-19 by the Sol cross-check of the v2.0 publish, attempt 3, on CCBG-105 (Corner Label Collision)'s fix) · Android and iOS (and the desktop core's copy)
- **Severity:** Low (no case seen; the words sit in the corners of a plot far taller than a line of text)
- **Symptom (by reading, not seen):** the placers for "ahead of pace" and "behind pace" check the plot's left and right edges and the diagonal, but not its top and bottom edges, so a tall label on a short plot could pass and spill over the plot.
- **Fix idea:** check both vertical edges in the shared rule (core §6.3) and add a short-plot, tall-label case to `printed.json` → `mapLabels.wedgeWords`.

### CCBG-107 · Gemini Bucket Prefix — the Argon cap vanished when Google renamed its bucket id
- **Status:** **Fixed** (found 2026-11-19 in the provider-terms research, `design/research/2026-11-19-mobile-apps-claude-antigravity.md` "Decisions and hand-over"; fixed 2026-11-19 for v2.0, Android and iOS)
- **Severity:** High (wrong numbers: a Pro account's own Argon limit silently disappeared from the 7-day card)
- **Symptom:** since Gemini 4 Neon launched, Google no longer sends `gemini-argon-wtu-weekly`, so the Argon model cap was gone with no error. Gemini 4 Carbon's own weekly limit (`gemini-carbon-wtu-weekly`, seen by T3 Code and cockpit-tools) was never read.
- **Cause:** `AntigravityUsageParser` on both platforms (`AntigravitySource.kt`, `Antigravity.swift`) matched five exact bucket ids; any renamed id fell into "unknown, ignored".
- **Fix:** classify by id prefix and the bucket's `window` field, as T3 Code does: `gemini-argon-*` → cap "Argon", `gemini-carbon-*` → cap "Carbon" (weekly buckets only), other `gemini-*` → session / weekly (the exact old ids still win), `3p-*` → the Claude + GPT pool. Spec first: BEHAVIOR-SPEC §1.1, API-CONTRACT §10.3, fixtures `prefix-ids.json` and `renamed-main.json` in `spec/core/fixtures/antigravity/` (both failed on both platforms before the fix).
- **Neon:** Gemini 4 Neon has no bucket of its own; it shares the Gemini 5h / weekly with Hydrogen and Flash, which the account already shows. A Carbon cap uses the approved model-cap row ("one row + bar per model cap, name from the server", `spec/mobile/surfaces/app.md` §2), so no new visible element.
- **Not verified live:** no current reply was captured (it carries the project id and email); the fixtures are reconstructed. Check the 7-day card on a Pro account after release.

### CCBG-106 · Mac Sheet Wait — on a Mac the Claude sign-in sheet stays on "Signing in…" after the account is added
- **Status:** **Not applicable (Mac only)** (reported 2026-11-18 by an EAM360 tester on Slack; triaged 2026-11-19) · iOS app run on an M5 Max Mac as "Designed for iPad" · TestFlight 2.0 (1) · Mac availability of the iOS app is being turned off, so no Mac user can reach it
- **Severity:** Low (Mac only; the account is added and its numbers show behind the sheet)
- **Symptom:** after Sign in on the Claude sheet, the dashboard behind it filled in ("Checked just now"), but the sheet stayed open with the button reading "Signing in…".
- **Cause:** `ClaudeSignInSheet` dismisses only when `completeClaudeSignIn` returns, and `AppModel.addAccount` awaits `ResetAlerts.requestPermission()` (the first-time notification prompt) after the first refresh. On iPhone and iPad that prompt is a system alert above the sheet. On a Mac it arrives in Notification Center, outside the app window, so the await waits until the user answers it there.
- **Checked on iPhone and iPad, 2026-11-19:** iPhone 17 Pro and iPad Pro 13-inch (M5) simulators, iOS 27.2, fresh install, the real `completeClaudeSignIn` → `addAccount` path fed a fake grant by a temporary debug patch (never committed). On both, the permission alert shows over the sheet while it reads "Signing in…"; tapping Allow closes the sheet at once and lands on the new account. Not reproducible on either.

### CCBG-105 · Corner Label Collision — a Pace map dot late in its week sits on the "behind pace" corner label
- **Status:** **Fixed** (found 2026-11-18 while capturing Play's foldable screenshots on the release build 2.0 (26); Robin 2026-11-19: "fix it first", before v2.0 ships; fixed 2026-11-19, Android and iOS; device-checked on the Fold 7 cover screen on the v2.0 release APK `944e1e8e`, where "behind pace" sits clear of Claude's 11% dot; shipped in v2.0) · Android, Fold 7 inner screen, portrait and landscape, Trails on or off · iOS had the same rule (words fixed at 97%/6%, dots never checked against them): its word sits a little lower, so at 9% the dot only grazes it (`before-ios/`), but a dot at about 4–8% late in its week covers it; fixed the same way
- **Severity:** Low (cosmetic; the value label "Claude 9%" stays readable)
- **Symptom:** with the Summary on All, the Claude account (9% used, day 6 of its week) is drawn over the plot's bottom-right "behind pace" label, which reads "b●ind pace". The ChatGPT "21%" label is also crossed by the dashed even-pace line. Shots: `release/play/screenshots-foldable/fold-01-inner-summary.png`, `fold-02-inner-landscape.png`.
- **Cause:** the wedge words were fixed text. Names already avoided them, but nothing kept a dot off them; a dot is data and cannot move (CCBG-79 (Leader Reads as Trail) dealt with leaders, not the corner words).
- **Fix:** the wedge words yield to a dot, as "even pace" already yields along the diagonal: a word a dot's 14 dp/pt hit box overlaps slides along its own line, away from its corner ("behind pace" leftwards, "ahead of pace" rightwards), in 4 dp/pt steps to the first free spot, never out of its wedge or the plot; with nothing free it is not drawn. The names and "even pace" then avoid it where it landed. Spec first: core §6.3, fixture `printed.json` → `mapLabels.wedgeWords` (from `spec/tools/gen_v20_fixtures.py`, the reported map as its first case); Android `MapLabels.wedgeWord` (`PaceMapV20Test`, `PaceMapCornerWordsTest`), iOS CooldownCore `MapLabels.wedgeWord` (`PaceMapV20Tests`) and the app's `PaceMapTests`; `spec/mobile/surfaces/app.md` §2.8. Before/after renders: `design/research/2026-11-ccbg105/`.
- **Not fixed here:** the dashed diagonal through "ChatGPT 21%". It is a different rule (the diagonal is a line, not a box, and names do not treat it as an obstacle); making it one would move names across the whole map and change the pinned `mapLabels.placement` fixture, so it stays as shipped. File it separately if wanted.

### CCBG-104 · Bundle Version Default — the iOS app and widget read "1.0 (1)" whatever project.yml says
- **Status:** **Fixed** (RUNBOOK Step 4, 2026-11-17, before the archive) · iOS · found by Step 4's judge (F1)
- **Severity:** High for the release (the upload would have spent build "1.0 (1)" under the wrong version; no user ever ran it)
- **Symptom:** neither target's `info.properties` in `ios/project.yml` named `CFBundleShortVersionString` or `CFBundleVersion`, so XcodeGen wrote its defaults "1.0" and "1" into the generated Info.plists; `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` never reached the bundle (Step 3's iPad log reads "Cooldown 1.0 (1)" while project.yml said 0.1). RELEASING.md §6 only checked that app and widget agree.
- **Fix:** both targets map `$(MARKETING_VERSION)` and `$(CURRENT_PROJECT_VERSION)`; RELEASING.md §6 now checks the exact values; Step 4 read 2.0 (1) from the archive's app and widget.

### CCBG-103 · CI Red — main's CI failed on lint and on the iOS app build from 2a62105 to cf87c55
- **Status:** **Fixed** (RUNBOOK Step 4, 2026-11-17, in the release commit; CI green on that sha is Step 4's gate) · Android and iOS · found by Step 4's own lint run, then CI's history: every `main` run from 2a62105 (2026-11-13) on failed
- **Severity:** Medium (no user-visible effect; it hid any other CI failure for eight commits and blocks the release gate)
- **Symptom:** (1) `lintGithubDebug` / `lintPlayDebug` stop on `UnusedBoxWithConstraintsScope` at `SummaryScreen.kt` `SummaryHeader` (CCRM-118 (Header Glyphs) left a `BoxWithConstraints` whose scope it no longer reads); (2) the `ios-app` job does not compile `ios/App/UI/InnerPanes.swift`: `GeometryProxy.reservedRegions` is iOS 27.1 SDK API (CCRM-116 (Inner Panes)), and the runner's newest Xcode is 26.6. Local builds use Xcode 27.2, so neither showed on the Mac.
- **Fix:** `Box` for the unused scope (same layout); the `reservedRegions` call inside `#if compiler(>=6.4)` (Swift 6.4 ships with Xcode 27), so CI's Xcode 26 builds it as "no fold reported", the case the code already handles. The release archive is built with Xcode 27.2 and keeps the fold.

### CCBG-102 · Number Footer Cut — the small Number widget's 5h footer is cut mid-clock
- **Status:** **Fixed in code** (RUNBOOK Step 3, iPad half, 2026-11-13; blocked v2.0 per Robin 2026-11-12) · iOS · option A, Robin 2026-11-13 (`design/2026-11-13-ipad-step3-number-footer.html`): `FitLine` over the whole line, then the part that leads, alone (`CardContent.numberFooterVariants`); `NumberFooterTests` · rechecked on the iPad Home Screen the same day
- **Severity:** Low
- **Symptom:** on Robin's iPad the small Number widget (5h window, 158 pt) read "Resets in 4h 25m · 10:41…": the second part cut mid-clock. Clock first cut the same way ("Resets at 10:41 PM · in 4…").
- **Cause:** `NumberFace.heroLine` (`ios/Shared/FaceViews.swift`) is one `Text` at 12.5 pt with `lineLimit(1)` and a 0.8 scale floor, no drop order; the same class as CCBG-99 (Live Activity 5h Cut).

### CCBG-101 · Filter Glyph Low Centre — the Summary filter's person / briefcase glyph and count sit about 1.5 dp above the bar's middle
- **Status:** **Fixed in code** (2026-11-13; rechecked on the Fold 7 cover the same day) · Android · **blocked v2.0** (Robin 2026-11-13, seen on the Fold 7) · restores CCRM-118 (Header Glyphs)'s approved layout (glyph and count centred in the 28 dp bar): the glyph and count row, and "All", move down 1.5 / 1 dp in `SummaryFilterControl` · **iOS: not checked** (the iPad session looks at its own filter)
- **Severity:** Low
- **Symptom:** the glyph and its count read slightly high in the segmented bar.
- **Where:** `AccountTags.kt` `SummaryFilterControl`.

### CCBG-100 · Picker Number Clip — the Number 4×1 widget-picker preview cuts its "Resets …" line in half
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-13; rechecked on the Fold 7 inner screen's One UI picker the same day) · Android · **blocked v2.0** (Robin 2026-11-12: every defect blocks) · found rechecking CCBG-96 (Picker Preview Truncation) · the preview's own padding 8 → 4 dp and its figure 32 → 28 sp, so the whole face (name, figure, bar, reset line, stamp) fits One UI's 4×1 slot; the placed widget is untouched (it draws through `WidgetFace.render`) · **iOS: not affected** (its previews are SwiftUI snapshots)
- **Severity:** Low
- **Symptom:** in the One UI picker the Number 4×1 preview drew "Resets Sat 9:10 PM · as of 6:29 PM" with its lower half clipped by the slot.
- **Where:** `widget_preview_number.xml`.

### CCBG-91 · One UI Expanded Column — a 360 dp One UI shade cuts the expanded header's pace line mid-clock
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12) · RUNBOOK Step 3, Fold 7 with its display size forced to 360 dp · `TextFitTest` pins One UI's measured columns · **iOS: not affected** (2026-11-12): no shade; iOS lines are fitted by `ViewThatFits`/`FitLine` on the real text, never a derived column (the Live Activity's own mid-phrase cut is CCBG-99 (Live Activity 5h Cut))
- **Severity:** Medium (the approved drop order is not followed; CCBG-80 (Fixed Pace Columns) on One UI)
- **Symptom:** expanded Duet "2h 4m ahead · Fri 12:30 …" and the expanded single title "Claude · Wee…" (N1-Q7 says
  "· Weekly" gives first). The Fold 7 at its own 411 dp is fine.
- **Cause:** `TextFit.EXPANDED_EXTRA_DP` assumed AOSP's + 40 dp of expanded content; One UI 8 gives + 24 (411 dp) to
  + 27 (360 dp), so the derived column was 153 dp where the shade has 134.
- **Fix:** + 24, which holds on both shades (AOSP drops a form slightly sooner, never cuts one).

### CCBG-92 · Summary Line Measure — Summary line 3 is cut mid-clock at 360 dp and at large text
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12) · RUNBOOK Step 3, Fold 7 cover at 360 dp and at font 2.0; also in A4's emulator capture `22b-summary-both-360dp-font2-light-reseed.png` · **iOS: not affected** (2026-11-12): `FitLine` measures the real text, and iOS surfaces use fixed point sizes (no Dynamic Type), so large text does not change them
- **Severity:** Medium (the approved drop order is not followed)
- **Symptom:** "13h 58m behind · resets Tue 5:37 …" at 360 dp; "8h 38m behind · …" at font 2.0, where the forms
  should drop to "· Tue 5:37 PM", "· Tue" or the span alone.
- **Cause:** `PaceLineText` measures each form with a bare `TextStyle(fontSize, fontWeight)`, while the `Text` draws with
  the theme's body style (letter spacing 0.5 sp), so every form measures narrower than it draws.
- **Fix:** measure with the style the `Text` uses.

### CCBG-93 · Summary Caption Clip — the Summary row's line 2 is cut through at large text
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12) · RUNBOOK Step 3, Fold 7 cover at font 2.0; also in A4's emulator captures · **iOS: not affected** (2026-11-12): fixed 10.5–13 pt text, no Dynamic Type
- **Severity:** Low (only at large text, but the line is unreadable there)
- **Symptom:** "95% used · 94% pace mark" shows only the top half of its glyphs; the row's line 3 overlaps it.
- **Fix:** the caption's line is at least 17 dp and grows with the text (no change at font 1.0); a caption wider than
  its bar takes its short form ("95% used", "13 over"), the forms the notification already uses (`PaceText.captionForms`).

### CCBG-94 · Snapshot Not Started — the Summary snapshot draws a not-started account as unread
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12) · RUNBOOK Step 3, Fold 7, All tab › Share snapshot · `SummarySnapshotTest` · **iOS: not affected** (2026-11-12): `SummarySnapshotView` reads the same `SummaryEntry` and `SummaryWords.line` as the Summary row, so a not-started account reads alike on both
- **Severity:** Low
- **Symptom:** Gemini (0%, no reset clock yet) is dimmed with "—" and "No reading" on the snapshot, while the Summary on
  screen shows "0%", an empty bar and "Not started yet".
- **Fix:** the snapshot follows the screen for a not-started row ("0%", bare track, "Not started yet"); Robin approved
  matching the Summary's wording 2026-11-12.

### CCBG-95 · Snapshot Label Overlap — the account share card's "~100%" sits on its "95%"
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; Fold 7 recheck by unit test only 2026-11-13: no account was near its projection, so the overlap could not be drawn on the device) · Android · **blocked v2.0** (Robin 2026-11-12) · no wireframe after all: the fix restores the in-app chart's approved rule (CCRM-74 (Chart Polish): the projection label yields to the now label), which the share card's `ChartBitmap` never had. Unlike the app, the card has no "At this pace" caption, so where the two meet the card keeps the hollow end marker without its number — put to Robin at the recheck · RUNBOOK Step 3, Fold 7, Claude › Share snapshot · **iOS: affected differently** (2026-11-12): no label-on-label overlap, but the trend chart's in-plot guide labels collide with the now figure and dot at a high late-week reading — filed and fixed as CCBG-98 (Chart End Labels)
- **Severity:** Low
- **Symptom:** in the share card's Weekly trend, the projection label "~100%" is drawn over the now-label "95%" at the
  plot's right end (unlike CCBG-7 (Chart Label Collision), this one is real at full resolution).

### CCBG-96 · Picker Preview Truncation — two widget picker previews truncate their labels
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12) · wireframe `design/2026-11-12-step3-fix-wireframes.html` §1, options A approved 2026-11-12: Countdown ring 1 : count 2, Number label "Pro" · RUNBOOK Step 3, Fold 7 cover, One UI widget picker · **iOS: not affected** (2026-11-12): Countdown "at 4:46 PM" and Number "Teams · Weekly" render whole at 158 pt in every display mode (`SurfaceRenderTests`)
- **Severity:** Low
- **Symptom:** the Countdown 2×1 preview reads "at 9:10…" and the Number 4×1 preview "Pro · W…". Placed widgets are
  unaffected. The picker has no 4×2 entry: every face picks at its target cells (Number and Strip 4×1), as specified.

### CCBG-97 · Map Foot Clip — the Pace map's foot note loses "week" at large text
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12) · found in the Step 3 recheck at font 2.0 · wireframe `design/2026-11-12-step3-fix-wireframes.html` §3, option A approved 2026-11-12 · **iOS: not affected** (2026-11-12): the iOS foot note (`PaceMap.swift`, 11 pt fixed) has no line limit, so it wraps rather than clips
- **Severity:** Low
- **Symptom:** at font 2.0 the foot line read "each account's own" beside "1 at 0%".
- **Fix:** the note wraps to a second line (`PaceMapFoot`, at most two lines); one line at font 1.0 as before.

### CCBG-82 · Clock Case Mix — iOS prints "pm" on older lines and "PM" on the pace line, side by side
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · `CardContent.clock` prints core's "AM/PM", so every iOS clock matches the pace line and Android; the surfaces spec drops its "pm" examples · iOS · found in RUNBOOK Step I1 (`design/research/2026-11-v20-build/I1/iphone17pro/teams-tile-light.png`); pre-existing since CCRM-104 (Pace Line Parity), easier to see since CCRM-108 (Reset Named) added "resets" · rechecked on the iPad 2026-11-13: no lower-case "am"/"pm" in any screen's accessibility tree, every clock reads "PM"/"AM"
- **Severity:** Low (cosmetic)
- **Symptom:** the open tile reads "resets Sun 10:17 AM" right above "Resets at Sun 10:17 am".
- **Cause:** the pace line uses CooldownCore `Fmt.dayClock` (en-US "AM/PM", core §6.3 and `printed.json`'s note), while
  the older card lines go through `CardContent.clock` (`ios/Shared/CardContent.swift`), which lower-cases "am/pm" on the
  belief that Android does ("as on Android"). Android uses `h:mm a` in the device locale, so on an en-US phone it prints
  "PM" everywhere; `spec/mobile/surfaces/foundations.md` records iOS's lower case as a known difference.
- **Fix:** one case on iOS, the spec's: drop the lower-casing in `CardContent.clock` (a restore to the core form; any
  capture that shows "pm" changes) — or, if Robin prefers lower case, change core and both clients together.

### CCBG-83 · Duet Reapply Residue — a SystemUI re-apply can leave a stale colour, alpha or width on the notification
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; blocked v2.0 per Robin; Fold 7 2026-11-13: the collapsed and expanded Duet drew correctly on the cover at 411 and 360 dp and on the inner shade, the stale-residue case itself did not occur) · Android · judge finding F4 of RUNBOOK Step A6 (older than A6) · every build now sets the stale alpha both ways (single, Duet header, row, ring), the Duet header label's bound and ring box with or without a 5h, the single layout's line 2 and ring box, and the plain state word's colour, an explicit ink at 72% (the theme attribute tried first drew dark grey on the dark shade on the Fold 7: judge F1). No reapply test: the Duet halves have no Robolectric harness; the Fold 7 recheck covered the word colour, light and dark
- **Severity:** Low
- **Symptom (by reading, not seen on a device):** when SystemUI re-applies a notification's RemoteViews, a few view
  settings that one update sets and the next leaves at default are not reset: the state word's colour, the stale alpha
  and the label's `maxWidth`. Each update builds new RemoteViews, so a fresh post is right; a re-apply onto a recycled view
  could show the previous state's colour or width.
- **Fix:** set every one of those properties on every build (the default explicitly), so a re-apply is idempotent; a
  `DuetTest` that applies two builds in turn to one inflated view.

### CCBG-84 · One-line Name Overrun — a long name runs under the bar on a one-line Summary row
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · option A, Robin 2026-11-12 (`design/2026-11-12-ios-step3-fix-wireframes.html` §1): once the glyph has left, the one-line name ellipsizes to its 64 pt floor and the bar keeps 50; folded Duo `-demo fitdrop` reads "Consult…" · iOS · iPhone Duo pass D1 (`design/2026-11-11-iphone-duo-pass.html` §3 "D1"), folded Duo, `-demo fitdrop` · **needs a wireframe** (the approved CCRM-115 (Row Tag Glyph) rule never covered a row narrower than its minimum) · iPad 2026-11-13: not present on the iPad (rows are two-line at its widths; the demo ten with "Consultancy" reads whole, landscape and portrait); the cover-screen case stays a Duo item, not reachable here
- **Severity:** Medium
- **Symptom:** with ten accounts (one-line rows) the name "Consultancy" runs its last letters under the bar's start dot
  on the folded Duo (318 pt row, 382 pt page column); the 17e (326 pt) shows a small gap. The glyph column has already
  left, as the rule says.
- **Cause:** on a one-line row the name is `.fixedSize()` and the bar has `minWidth: 50`, so a row narrower than 246 pt +
  the name overflows (331 pt for "Consultancy", 13 pt over). `ios/App/UI/Summary.swift` ≈ l. 367–374.
- **Fix (wireframe first):** once the glyph has left, let the name ellipsize down to its 64 pt floor, or let the bar go under 50 pt.
- **Unfolded (2026-11-12, `design/2026-11-11-iphone-duo-pass.html` U2):** not present on the inner screen; with it wide the one-line row is 795 pt, the glyph stays and
  "Consultancy" fits. Cover screen only.

### CCBG-85 · Reset Alert Labels — Settings › Reset alerts truncates the window word on every narrow iPhone
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · option A, Robin 2026-11-12 (`design/2026-11-12-ios-step3-fix-wireframes.html` §2): the account once as a header row, its rows "5h" and "Weekly"; checked on the folded Duo simulator · iOS · iPhone Duo pass D2 (`design/2026-11-11-iphone-duo-pass.html` §3 "D2"), also on the iPhone 17e · **needs a wireframe** · rechecked on the iPad 2026-11-13: Settings › Reset alerts shows each account once as a header, rows "5h" and "Weekly", Off / If busy / Always whole
- **Severity:** Medium
- **Symptom:** each account's two rows "Teams · 5h" and "Teams · Weekly" both read "Teams ·…" ("Personal" → "Persona…";
  only "Lab · 5h" fits), so an account's two rows cannot be told apart.
- **Cause:** the Off / If busy / Always control is `.fixedSize()` (≈ 186 pt) on a 350–358 pt card, so any name longer than
  about four characters truncates. `ResetModeRow`, `ios/App/UI/SettingsHistory.swift` ≈ l. 601–616.
- **Fix (wireframe first):** name the account once (a sub-header or the first row) and label the rows "5h" and "Weekly",
  or put the control under the label.
- **Unfolded (2026-11-12, `design/2026-11-11-iphone-duo-pass.html` U2, U5):** not present on the inner screen; Settings is a 653 pt form sheet and all six labels
  read whole. Folding with the sheet open brings "Teams ·…" back on the cover screen.

### CCBG-86 · Rail Marks Alike — the folded iPhone Duo's tab rail shows identical provider marks
- **Status:** **Fixed 2026-11-13** with CCRM-116 (Inner Panes); **since CCRM-118 (Header Glyphs), the same day, the rail's icon is the app's one account icon on every tab** (iPhone bar and More, iPad sidebar, both Duo rails, Android's strips; the person / briefcase badge follows the Appearance › Tag marks setting), so the rail-only detection below is gone. First fix: where iOS 27 draws the icon-only rail (the Duo folded and held wide; Robin 2026-11-13: the cover too) each account's icon is its mark in the account's accent with a person / briefcase badge (B + C); the spike showed the rail keeps the colour, light and dark (`design/research/2026-11-13-ccrm116/spike-*.jpg`, `duo-cover-rail.jpg`); plain iPhones, the Duo held tall and iPad keep the system marks · same-provider accounts with one tag and one accent (e.g. three Claude Work accounts) still match: only a per-account accent separates them · was: Open · iOS · iPhone Duo pass D3 (`design/2026-11-11-iphone-duo-pass.html` §3 "D3"), folded Duo only · **decided 2026-11-12: fix, B + C** — accent-coloured mark plus a person / briefcase badge on the wide inner screen's rail, after a colour spike; wireframe in `design/2026-11-12-iphone-duo-inner-screen.html` §9a; built with CCRM-116 (Inner Panes) · (earlier: needed Robin's decision, unless accepted as the system's chrome — "Native everywhere", Robin 2026-11-02) · rechecked on the iPad 2026-11-13: the sidebar's marks carry the person badge, and the portrait tab bar and the narrow Split View's bottom bar show the badged marks; the Duo rail is not reachable (no Duo device)
- **Severity:** Medium
- **Symptom:** iOS 27 draws the `.sidebarAdaptable` TabView as an icons-only rail on the right; each account tab's icon is
  its provider mark, so Teams, Lab and Atlas (all Claude) show three identical marks. With ten accounts the rail folds the
  toolbar and the extra accounts into "•••", so History and Settings each take one more tap.
- **Fix (decision first):** a monogram or accent-tinted mark per account where the system hides labels, another tab style
  on this device class, or accept it as is.
- **Unfolded (2026-11-12, `design/2026-11-11-iphone-duo-pass.html` U2):** also present with the inner screen **wide** (951 × 669 pt), which keeps the same
  icon-only rail on the right; with ten accounts it shows All, six marks and "•••", and the toolbar folds into one "•••". Not
  present with the inner screen **tall** (669 × 951 pt): iOS draws a bottom tab bar with labels there.

### CCBG-87 · Strip Under Rail — History's scrolling account strip runs under the folded Duo's rail
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · the scrolling strip is clipped to its own frame, so it stops at the page column; checked on the folded Duo simulator with `-demo dense` (without the clip a mark drew right of the rail; with it the strip ends at x 382 pt) · iOS · iPhone Duo pass D4 (`design/2026-11-11-iphone-duo-pass.html` §3 "D4"), folded Duo only · no wireframe needed: the fix restores the approved strip, which stays inside the page column · iPad 2026-11-13: History's strip with four accounts sits inside its column in both orientations; the folded Duo case is not reachable (no Duo device)
- **Severity:** Low
- **Symptom:** with four or more accounts History's strip scrolls across the whole 466 pt window, not the 382 pt column, so
  tabs slide under the status rail and "Gemini" shows as "em" on its far side; the divider under it stops at the column.
- **Fix:** keep the strip's scroll view inside the safe area (no trailing bleed). `AccountTabs`, `ios/App/UI/MainScreens.swift` ≈ l. 196.
- **Unfolded (2026-11-12, `design/2026-11-11-iphone-duo-pass.html` U2):** same cause with the inner screen wide: the strip's scroll view spans the whole 951 pt
  window, not the 867 pt column beside the rail. Not applicable with the inner screen tall (no rail).

### CCBG-88 · Tab Strip Truncates — iOS's History strip would truncate a label where the shared rule scrolls
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · `AccountTabs` measures each one-line label and is fixed in equal shares only while all fit, else scrolls with tabs sized to their labels; `TabStripFitTests` at 340 pt · iOS · latent: no current iPhone or iPad column is narrow enough to show it (`design/2026-11-11-iphone-duo-pass.html` §5) · the rule is approved (Robin's option B for CCBG-81 (History Tab Wrap), 2026-11-11), so no wireframe is needed · rechecked on the iPad 2026-11-13: History's four-account strip is fixed in equal shares while every label fits, portrait and landscape
- **Severity:** Low
- **Symptom:** the shared rule (`spec/mobile/surfaces/app.md` §2.3) keeps an account strip fixed while every label fits on
  one line and makes it scroll once one would not. iOS's History strip (`AccountTabs`) uses the account count instead —
  equal shares for one to three accounts, scrolling from four — with one-line 16 pt labels, so under a column of about
  354 pt a three-account strip would print "Perso…" instead of scrolling. Android follows the rule since `3ab1181`.
- **Fix:** measure each label at one line (mark + name + padding) and scroll when one does not fit its share, as Android's
  `ui/ProfileTabStrip.kt`; a test at a 340 pt column.
- **Unfolded (2026-11-12, `design/2026-11-11-iphone-duo-pass.html` U2):** the count rule also wastes width: with ten accounts on the wide inner screen (867 pt
  column) each scrolling tab is a third of the strip (≈ 293 pt), so only three names show and seven sit off screen, where the
  shared rule would size tabs to their labels.

### CCBG-98 · Chart End Labels — late in a heavy week the iOS trend chart's now figure runs into its guide labels
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · iOS · found checking CCBG-95 (Snapshot Label Overlap) on iOS · option A, Robin 2026-11-12 (`design/2026-11-12-ios-step3-fix-wireframes.html` §3): a guide label gives way within 4 pt of the now figure, the now-dot, the projection's end or its label; rendered at 3× for 95/99.6, 97/99.6, 88/120, 92 late, 60/80 and 40 — only the colliding labels drop · iPad 2026-11-13: the real accounts had no heavy late week; the `-demo max` chart (64% now, projection to the 100% line) shows no label collision; the 95%/99.6% case stays covered by the render tests
- **Severity:** Low
- **Symptom:** at 95% used with 95% of the week gone (~100% projected), the "95%" figure butts into the "100%" guide label and the now-dot covers "90%". Every iOS trend chart: the open tile and the share card.
- **Cause:** iOS draws the 100/90/80% guide labels inside the plot at its right edge (`TrendChart`, `ios/Shared/Charts.swift`); Android keeps them in a gutter (CCBG-7 (Chart Label Collision)).

### CCBG-99 · Live Activity 5h Cut — the single-account Live Activity cuts its 5h line mid-phrase
- **Status:** Fixed 2026-11-12 (v2.0 Step 3, iOS sister session) · approved by Robin 2026-11-12 as drawn (`design/2026-11-12-ios-step3-fix-wireframes.html` §4): `FitLine` over whole → the fold short ("~64%", "out ~3:25 PM") → the countdown alone ("runs out ~3:25 PM" alone when running out); `LiveFiveLineTests` · iOS · found checking CCBG-91 (One UI Expanded Column) on iOS (SurfaceRenderTests `la-single`, every display mode) · iPad 2026-11-13: the iPad's Live Activity is the two-account Duet (no collision); the single-account line is not reachable on this iPad (it needs one account); `LiveFiveLineTests` stay the evidence
- **Severity:** Medium
- **Symptom:** line 2, "resets in 2h 19m · on track for ~64%" (200 pt at 12.5 pt), has about 185 pt beside the 52 pt figure and reads "resets in 2h 19m · on trac…" / "· on t…".
- **Cause:** `LiveLines.fiveLine` (`ios/Shared/FaceViews.swift`) is one `Text` with `lineLimit(1)` and no drop order.

### CCBG-90 · Inner Portrait Stretch — the iPhone Duo's tall inner screen gets the phone page stretched to 637 pt
- **Status:** **Fixed 2026-11-13** with CCRM-116 (Inner Panes): every regular-width window is two panes by aspect (`PaneGeometry`), the 700 / 900 / 600 pt rules are gone, and History follows the same rule; checked on the Duo simulator tall and wide, flat and half open, and on iPad (`design/research/2026-11-13-ccrm116/`) · real-device check pending · was: Open · iOS · iPhone Duo unfolded pass (`design/2026-11-11-iphone-duo-pass.html` U1, U3), simulator, 2026-11-12, main @ 539f1a5 · **wireframe approved 2026-11-12** (`design/2026-11-12-iphone-duo-inner-screen.html`); built as CCRM-116 (Inner Panes) · rechecked on the iPad 2026-11-13: Usage | Pace side by side in landscape, stacked in portrait and in a half-width Split View, the phone layout with the bottom tab bar at a one-third Split View; History follows (5-hour and 7-day panes). The Duo cases (the scroll across a real fold, the 40 pt fold region, fold-nudge F2) are not reachable: no Duo device
- **Severity:** Medium
- **Symptom:** unfolded with the inner screen tall (669 × 951 pt, regular / regular), the main tabs show the phone page with
  the tile, chart and credits card stretched to 637 pt; held wide (951 pt) the same screen gets the iPad page, and History at
  669 pt already goes two columns, so opening History switches layout family.
- **Cause:** fixed width breakpoints between 600 and 1000 pt: `TabPage.iPad` needs ≥ 700 pt (`ios/App/UI/MainScreens.swift`
  ≈ l. 393), `HistoryLayout.twoColumnWidth` is 600 pt (`ios/App/UI/SettingsHistory.swift` l. 688). Apple's iPhone Duo
  guidance asks for a regular-width layout on the inner display in every pose and no fixed widths (report U6).
- **Fix (wireframe first):** an inner-screen layout of its own for both orientations and the half-open pose (Robin's starting
  ideas in report U6), with one rule shared by the main page and History.

### CCBG-89 · Map Axis Clip — Android's Pace map prints "00%" for its "100%" label at font scale 2.0
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; rechecked on the Fold 7 2026-11-13) · Android · **blocked v2.0** (Robin 2026-11-12; seen on the Fold 7 at font 2.0 the same day) · noted in RUNBOOK Step A3's Log (its font 2.0 captures, `design/research/2026-11-v20-build/A3/`), older than A3 · `PaceMapGeometry.leftPx`: the inset is 30 dp or the measured "100%" + 6 dp, whichever is wider · **iOS: not affected** (2026-11-12, iOS sister session): fixed 9.5 pt axis labels, no Dynamic Type on iOS surfaces
- **Severity:** Low (cosmetic)
- **Symptom:** at font scale 2.0 the map's y-axis "100%" is cut to "00%".
- **Cause:** the map's fixed 30 dp left inset does not grow with the label's scaled width.
- **Fix:** size the inset from the measured "100%" label (a restore of the drawn axis; no design change).

> **v2.0 feedback build, 2026-11-11 (RUNBOOK Lane A, Step A2 judge).**

### CCBG-80 · Fixed Pace Columns — the pace line is picked for a fixed column width, so a narrow shade clips it
- **Status:** **Fixed** `3ab1181` (RUNBOOK Step A6, with CCRM-114 (Narrow Duet)) · Android · the column is derived from the smallest width, the ring and the figure for both layouts, capped at 142 / 141 / 186 dp until Step 3 measures the Fold 7; on the emulator's 360 dp shade the Duet header now ends on its weekday, "21h 50m ahead · Mon", where A2 printed "Sun 6:…" (`design/research/2026-11-v20-build/A6/`)
- **Severity:** Medium (the approved drop order is not followed; the line is cut mid-clock)
- **Symptom:** on a 360 dp phone's AOSP shade the Duet's expanded header column measures 133 dp, but the pace line's
  form is chosen for 186 dp, so it is cut ("Sun 6:…", `design/research/2026-11-v20-build/A2/25-360-dark-vs-expanded.png`)
  instead of dropping to "· Wed 12:30 PM" → "· Wed" → the floor. The single layout's 142 / 141 dp constants have the
  same gap at 360 dp.
- **Fix:** derive the column from the screen's smallest width for both layouts (the build note in CCRM-114).

### CCBG-81 · History Tab Wrap — a long account name wraps in the History tab strip at 360 dp
- **Status:** **Fixed** `3ab1181` (RUNBOOK Step A6; Robin chose option B 2026-11-11 and approved it as captured, `design/2026-11-11-ccbg81-history-tab-strip.html`) · Android: Main and History share one strip, fixed while every label fits its share on one line, scrolling once one would not · found in RUNBOOK Step A5's captures (not caused by it) · **iOS: no wrap, by construction** — the History strip's names are one line at a fixed 16 pt (`lineLimit(1)`, no Dynamic Type), so they cannot wrap; "Personal" fits whole on the folded iPhone Duo (127 pt per tab) and the iPhone 17e (130 pt), and below a column of about 354 pt it would truncate ("Perso…"), never wrap (`design/2026-11-11-iphone-duo-pass.html` §5). iOS does not follow the shared fixed-then-scroll rule yet (`spec/mobile/surfaces/app.md` §2.3): CCBG-88 (Tab Strip Truncates)
- **Severity:** Low (cosmetic)
- **Symptom:** with three accounts the History screen keeps its fixed tab strip, and at 360 dp the tab "Personal" wraps to
  "Person / al" (`design/research/2026-11-v20-build/A5/23-sample-history-360dp-dark.png`). The Main screen's strip scrolls from four
  tabs and does not do this. The sample's three accounts make it the first thing a 360 dp reviewer sees on History.
- **Fix:** `ui/ProfileTabStrip.kt` measures each tab's label at its one-line width; a label plus 32 dp that will not fit its share makes the strip scroll (`TabStripFitTest`). Replaces `FIXED_TAB_LIMIT`; side effect approved with it: on the cover and inner screen Main's strip is fixed whenever its labels fit.

> **v2.0 device pass, 2026-11-02 (RUNBOOK-v2.0 Step 7, Fold 7, build 5636bde, github release).** CCBG-56 to
> CCBG-66 were found on the v2.0 branch against `design/2026-11-02-shape-grammar.html` rev D (CCRM-103 (Hybrid
> Notification)); captures in `design/research/2026-11-02-v20-device-pass/`. None ships in v1.9. Robin decides
> which block the release.

### CCBG-56 · Summary Readout Tap — tapping a Summary row's figure opens the account instead of the readout
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: the figure has its own 80 × 48 dp target over the figure and the bar end that consumes the tap (line 3 swaps; nothing without a readout); iOS: a ≥ 48 pt target, 12 pt past the figure
- **Severity:** Medium (the frozen page's P8 is not met)
- **Symptom:** on the All tab, tapping Work's figure (21%) opened Work's page (`14-cover-tap-readout-work.png`).
  The page has row line 3 swap to "Pace catches up …" for 3 s; the row-wide tap wins over the figure's.
- **Fix:** give the figure its own tap target (≥ 48 dp) that consumes the tap and swaps line 3.

### CCBG-57 · Readout Underline Clip — the 3-second readout's underline cuts through its letters
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: the font's own underline (`TextDecoration.Underline`), as iOS · **Severity:** Low
- **Symptom:** "Pace catches up Wed 4 Nov, 6:37 am" on the Work tile shows its underline across the lower part
  of the glyphs; descenders are cut (`15-cover-tap-readout-weekly.png`).
- **Fix:** draw the underline below the text's descent, or use `TextDecoration.Underline`.

### CCBG-58 · Tile Title Clip — "Weekly · All mo…" on the cover screen
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: the label takes the width the figure leaves; a lead label that still does not fit drops " · All models"; iOS the same · **Severity:** Low
- **Symptom:** at the cover's 411 dp the tile's Weekly title ellipsizes to "Weekly · All mo…" beside its figure
  (`03-cover-work-tile.png`); the page draws "Weekly · All models" in full.
- **Fix:** let the title take the width the figure leaves, or drop "· All models" under a measured width.

### CCBG-59 · Model Figure Alignment — the Fable figure is not right-aligned with the Weekly figure
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: every bar row's figure flush right on one edge (one weighted label); iOS already was · **Severity:** Low
- **Symptom:** on the tile, Fable's "8%" sits mid-row while Weekly's "34%" is flush right (`03-cover-work-tile.png`).
- **Fix:** right-align every bar row's figure to the same edge, as the page draws.

### CCBG-60 · Summary Line Clip — Summary line 3 and narrow-column names ellipsize
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: the name gives way before the pill; line 3 drops "· resets <day>" first under the measured width; iOS the same, and its six-account held word is "Held · 3:40 pm" · **Severity:** Low
- **Symptom:** cover All tab: "Use before reset · ≈31%/day · reset…" (`01-cover-app-launch.png`); inner two-column
  Summary: "Prod…" and every line 3 cut (`22-inner-summary.png`).
- **Fix:** shorten line 3 under a measured width (drop "resets <day>" first), and keep the name before the plan pill.

### CCBG-61 · Duet Line Clip — the expanded notification's second line ellipsizes on the cover
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: an expanded Duet header with the 44 dp ring takes the tight form ("Use before reset · ≈31%/day") · **Severity:** Low
- **Symptom:** Claude's half reads "Use before reset · ≈31%/day · res…" on the cover (`10-cover-notification-expanded.png`);
  the inner screen fits it.
- **Fix:** the tight form ("Use before reset · ≈31%/day") under the measured width.

### CCBG-62 · Plan Pill Case — "prolite" on the Summary, "Prolite" in Settings
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: one formatter, `Fmt.planLabel`, on the Summary pill, Settings, History and the plan condition (iOS already capitalises at the source) · **Severity:** Low
- **Symptom:** the Personal (ChatGPT) plan pill is lowercase on the All tab and capitalised in Settings.
- **Fix:** one plan-name formatter for every surface.

### CCBG-63 · Status Ring Wording — Alerts still says "ring" though the icon can be the Weekly bar
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: Robin's wording: "Status-bar icon shows", its caption and the switch subtitle's "status-bar icon" · **Severity:** Low
- **Symptom:** Settings › Alerts: "Status-bar ring shows" and "A clean ring for the 5h window…", and the
  switch's "with a status-bar ring", although rev D adds the Weekly bar (no 5h, or by choice).
- **Fix:** "Status-bar icon shows" and wording that covers both; copy to Robin before shipping.

### CCBG-64 · Inner Duet Ring — on the inner screen the 5h ring shrinks to a 14 dp dot above the figure
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: Robin's call: the 36 dp ring on the inner shade too (its halves measure about 180 dp) · **Severity:** Low · **Robin's call**
- **Symptom:** collapsed Duet on the inner screen: Claude's 5h ring is a 14 dp glyph at the top right, apart from
  its bar (`23-inner-notification.png`); the cover draws a 36 dp ring. Built as the 6d log expected (width bucket),
  but it reads as a status dot.
- **Fix (proposal):** use the 36 dp ring wherever the half's width allows it.

### CCBG-65 · Sheet Under Taskbar — the account sheet's last rows sit under the inner screen's taskbar
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: the sheet scrolls and pads for the taskbar's tappable-element inset · **Severity:** Low
- **Symptom:** inner screen ⋮ › Headline…: "Model limits" is covered by the taskbar until scrolled.
- **Fix:** apply the navigation-bar / taskbar insets to the sheet's content padding.

### CCBG-66 · Countdown Ring Small — the Countdown 2×2 face shows a small ring in an empty face
- **Status:** **Verified on the Fold 7 2026-11-02** (release build of ae27988, cover and inner; captures 30–37) · fixed in code on the v2.0 branch: Robin's call: on the 5h Countdown 2×2 the count sits above and the 5h ring is centred below it, sized from the face (Ø61 at 181×168, up to Ø160) · **Severity:** Low · **Robin's call**
- **Symptom:** Countdown 2×2 (Product): "4:18:02 at 12:00 AM", a ≈27 dp 5h ring left of centre and much empty
  space (`21-cover-widgets.png`).
- **Fix (proposal):** scale the ring to the face as the Ring face does.

### CCBG-67 · iPad Sidebar Tap — with two accounts a sidebar tap changes nothing visible
- **Status:** **Verified on the iPad 2026-11-02** (Debug build of ae27988), then **superseded the same day** by Robin's iPad layout change (no pinned half: the sidebar is "All accounts" plus one row per account, a tap shows only that account; RUNBOOK-v2.0 Step 7 log). Fixed in code before that: Reported by Robin in the Step 7 iPad
  pass (iPad Pro M4, landscape, Debug build of c8ef050): "when I select the left side … I don't think it is
  registering my tap." The highlight now follows the tapped row, the pinned one included
  (`IPadLandscape.highlightedKey`, `CardLayoutTests.theSidebarHighlightFollowsTheTap`), and every tap — even on the row
  already shown — scrolls the detail to that account's half (`ScrollViewReader`). No layout change.
- **Severity:** Medium
- **Symptom:** landscape puts the pinned account (Claude) in the top half and `bottomKey` in the bottom. With two
  accounts, tapping the pinned row left the highlight on the other account (`selected = account.key == bottomKey`,
  `ios/App/UI/MainScreens.swift`), and tapping the other row re-selected what was already shown.

### CCBG-68 · iPad Plan Chip Wrap — "Team Premium" wraps onto three lines in the sidebar
- **Status:** **Verified on the iPad 2026-11-02** (Debug build of ae27988) · fixed in code on the v2.0 branch: the sidebar's chip is one line
  (`lineLimit(1)` + `fixedSize`) and gives way to the name — whole beside it when it fits, else left out — since
  truncating the name first left "C…" beside "Team Premium" in the 300 pt sidebar (judge on 225f87c).
- **Severity:** Low
- **Symptom:** in the 300 pt sidebar, Claude's chip read "Team / Premiu / m".

### CCBG-69 · Lock Widgets Redacted — the locked iPad's lock-screen widgets show "??%" and "?d ??h"
- **Status:** **Closed — not reproduced** (iPad recheck 2026-11-02, Debug build of ae27988: the lock-screen widgets
  read while locked, the N3 Weekly-bar circular included; the one "??" sighting came right after the install, when
  iOS had not yet rendered a timeline). Investigated 2026-11-02: Not a v2.0
  regression: the lock-screen widgets read the same files since CCRM-94 (iOS App). What the code shows: no view is
  marked `.privacySensitive()`, nothing applies `.redacted`, and the app never prints "?" — so the "??%" / "?d ??h"
  is iOS's own redaction of the widget while locked, not our placeholder. The app group's files carry no explicit
  data protection (`Storage` writes with the default, readable after the first unlock), the entitlements set no
  `com.apple.developer.default-data-protection`, and the widget reads files only (no Keychain, no network), so the
  timeline can read while locked. A failed read would show "Add an account", not "??". The judge (225f87c) adds:
  no *lock-screen* face prints a d/h duration (the rectangular prints "Weekly · <day>"); "Xd Yh" comes only from the
  home faces (Number, Countdown, Overview), so which widget showed "?d ??h" is not yet known. **Next (Step 7, on the
  iPad):** note the redacted widget's kind and family (and whether it offers "Edit Widget"), note whether the figures show on the lock screen
  after a Face ID look (unlocked but on the lock screen) and only redact while fully locked, and check the iPad's
  Settings › Face ID & Passcode › Allow Access When Locked list; if iOS redacts there by policy, it is the user's
  setting, not a fix in the app.
- **Severity:** Medium
- **Symptom:** with the iPad locked, the lock-screen widgets show "??%" and "?d ??h" in place of figures.

### CCBG-70 · Stale Ring Widget — a dropped "Ring" widget keeps its last snapshot on the home screen
- **Status:** **Not a code defect — Robin's action** (identified 2026-11-02; before removing it, check it offers no · **checked on the iPad 2026-11-13**: no old Ring ("as of") widget on any Home Screen page; the small ChatGPT ring is the current Number widget (its menu offers Edit Widget, Robin)
  "Edit Widget", which confirms the orphaned kind). The small ChatGPT ring ("9%, as of 4:32
  pm") is the **Ring** widget kind, removed from the bundle in 5b79b42 (CCRM-94 iOS widgets rev C, 2026-10-24: "D1
  Ring goes"). A widget whose kind no longer exists is never asked for a timeline again, so WidgetKit keeps drawing
  its last snapshot — stale, and a ring for a 7-day window the grammar no longer allows. **Robin:** remove it from the
  home screen and add **Bars** (small) in its place. (Re-registering a "Ring" kind that draws the Bars face would
  migrate it silently; not done — it would keep a dropped name in the gallery.)
- **Severity:** Low
- **Symptom:** one small widget showed "9%, as of 4:32 pm" while every other widget was current at 8:08 pm.

### CCBG-71 · iPad Number Title Clip — the small Number widget's title reads "ChatGPT · We…"
- **Status:** **Verified on the iPad 2026-11-02** (Debug build of ae27988) · fixed in code on the v2.0 branch: the title is "ChatGPT · Weekly"
  when it fits, else the name alone (shrinking to 85% at most) — the face's figure and bar already say the window.
- **Severity:** Low
- **Symptom:** the small Number widget's title ellipsized to "ChatGPT · We…".

### CCBG-72 · Live Activity Stale Mode — the running Live Activity keeps the old Usage display after a change
- **Status:** **Fixed in code 2026-11-02** (v2.0 branch; iPad recheck pending). Found in the Step 7 iPad recheck · **rechecked on the iPad 2026-11-13**: with Vs pace the lock-screen Live Activity read −4% / −20%; after switching Usage display to Used it read 16% / 90% at once; set back to Vs pace
  (Debug build of ae27988). The Live Activity is now pushed a fresh content state whenever Appearance › Usage display
  or Usage end mark changes, as after a fetch.
- **Severity:** Low
- **Symptom:** on the iPad's lock-screen wake, the Live Activity first showed Vs pace figures (ChatGPT 22%, Claude 23%,
  red) after Usage display had gone back to Used, then switched to 51% / 36%: the display change did not reach the
  running activity until its next update.

### CCBG-73 · Plan Names — "Prolite" for ChatGPT Pro 100, and "Max 5x / 20x" outdated since 30 Oct
- **Status:** **Fixed in code 2026-11-02** (v2.0 branch; device recheck pending). Reported by Robin, who saw "Prolite" · **rechecked on the iPad 2026-11-13**: Settings reads Claude Pro, ChatGPT Plus, Work Team Premium, Gemini Pro; no "Prolite", no "Max 5x"
  on his ChatGPT account and asked to "find the right plan names for ChatGPT, Claude, and Gemini from the internet
  right now and use the right names"; he confirmed "ChatGPT has Free, Go, Plus, Pro 100, Pro 200, Pro 500. Claude has
  Free, Pro, Max, Ultra." spec/core API-CONTRACT §11 (57968bd) now names every provider's codes, with sources; both
  clients read it through one mapper (`PlanNames`, Android and CooldownCore) on the core fixtures
  (`fixtures/plans/`), at parse time and again when a stored plan is shown, so an older stored "Prolite" or 20x
  "Max" reads right at once. No multiplier is appended any more. The stored form differs by platform, the names do
  not: Android keeps ChatGPT's raw `plan_type` and names it at display; iOS stores the name at parse and re-maps at
  display (iOS sign-in, the Plan row and Details included).
- **Severity:** Low
- **Symptom:** the ChatGPT plan pill read "Prolite" (the raw `prolite` code capitalised); Claude Max showed "Max 5x" /
  "Max 20x" (Android) or "Max" for both (iOS), names Anthropic retired on 2026-10-30 ("Max" and "Ultra"); iOS read
  "business" as "Team"; Gemini's Ultra could not tell 5x from 20x.

### CCBG-74 · iPad ChatGPT Free — the iPad's ChatGPT account reads "Free", "No reading", "—" at 4a0d23f
- **Status:** **Closed — not a defect** (2026-11-04, Robin): his ChatGPT account was briefly downgraded to Free and
  is back on a paid plan, so the iPad showed a real free-account reply. He also confirmed the account was on Pro 100
  when the Fold read `plan_type` "prolite", so spec/core §11's prolite → "Pro 100" stands as confirmed.
- **Was:** **Open — no code cause found; device evidence needed** (2026-11-02). Seen on the iPad (Debug build of
  4a0d23f) an hour after 9970332 read the same account "Prolite" 51%; the Fold on 4a0d23f reads it "Pro 100", 51%.
  Investigated: no iOS change between 9970332 and 4a0d23f touches the ChatGPT fetch, parse or storage path (only the
  plan's name, API-CONTRACT §11); a new end-to-end test feeds the captured ChatGPT reply with each plan code
  (`prolite`, `pro`, `promax`, `plus`, `free`, an unknown one and none) through the iOS repository — every reading
  lands and its snapshot re-parses, so no plan code can blank the usage. "Free" can only come from a reply's
  `plan_type: "free"` (or a sign-in grant saying so), and "No reading" with "—" is what a 200 reply with no
  `rate_limit` block parses to (`fixtures/chatgpt/no-rate-limit.json`, tolerant by design) — together, the shape of a
  free ChatGPT account's reply. So the iPad's request most likely reached a free account or workspace: a different
  sign-in on the iPad, or a token renewal whose id_token named another `chatgpt_account_id` (both platforms prefer
  the renewed id_token's account id over the stored one). **Next (iPad):** Settings › Accounts › ChatGPT › Details —
  the email (same as the Fold's?), Plan and Last checked; pull to refresh once. If the email differs, sign in again
  with the Pro account; if it is the same, the renewal's account id is the suspect and gets its own fix.
- **Severity:** Medium (one platform's reading for one account)
- **Symptom:** All accounts Summary: ChatGPT "Free", "No reading", ring "—", empty bar.

### CCBG-46 · Keystore Wedge — a broken credential store could crash the app at every launch
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): sign-ins survive the upgrade from v1.8, a force-stop and a reboot; the store reads "Open · healthy". **Fixed in code 2026-09-30** (RUNBOOK Step 4), ships v1.9; Step 7 checks that sign-in
  persists across a restart on the phone. Built as the Fix line says, with two rulings from the fresh
  Opus judge adopted: only the main screen's repository may reset (workers, the pinned service and
  anything `BOOT_COMPLETED` starts never do, and defer to the next app open), and the marker counts
  anywhere in the cause chain, so Tink's "master key … exists but is unusable" `KeyStoreException`
  around a `KeyPermanentlyInvalidatedException` resets too. **Known residual, kept by Robin
  2026-09-30:** Tink reports one undecryptable *value* as a causeless "decryption failed", which
  preserves — the app then runs signed out in memory each launch until "Clear data". A sign-in made
  while degraded is lost at restart; the notice for that is CCBG-50 (Degraded Store Notice).
- **Severity:** Medium (a possible crash loop with no way out but "Clear data")
- **Symptom (suspected):** `data/CredentialStore.kt:20-32` builds the deprecated
  `EncryptedSharedPreferences` in its constructor with no failure handling. The store is built on
  hot paths (`Shortcuts.kt:33`, the repository, the workers). A wedged Keystore or an undecryptable
  file (`AEADBadTagException`) would throw on every launch.
- **Fix (Fable's call, 2026-09-27; narrowed after Astra round 1):** wrap the construction and walk
  the exception's cause chain.
  - **Wipe only on an established permanent failure:** an `AEADBadTagException`, or a
    `KeyPermanentlyInvalidatedException`, found in the cause chain of the store's own open or
    decrypt. That case deletes `secure_credentials` **and** the Keystore entry
    `MasterKey.DEFAULT_MASTER_KEY_ALIAS`. CredentialStore is the only user of that key (checked
    2026-09-27), so no other store is invalidated. It then rebuilds both and proves them with a
    write/read probe. It logs INFO "credential store reset — sign in again" and opens the app signed
    out (an existing state, so no new screen). If the probe fails, it falls back to the in-memory
    case below, and there is no second wipe.
  - **Never wipe for anything else**, including `UserNotAuthenticatedException`, a locked device
    (before first unlock), any other `InvalidKeyException` or `KeyStoreException`, and a transient
    error that is still failing after one retry. The app runs this process with an empty in-memory
    store (no crash), logs WARN, and retries on the next launch. The file stays untouched.
  - Nothing is ever wiped from a `BOOT_COMPLETED` path.
  - Tests cover each case above through an injectable store factory. The preserve cases assert the
    file still exists, and the recovery case asserts that a write after recovery reads back from a
    freshly built store. Step 7 checks that sign-in persists across a restart on the phone. The library is not replaced in v1.9,
  since that would mean migrating the tokens. The diff needs a fresh judge, because it can sign
  accounts out.

### CCBG-47 · Widget Theme Lag — widgets keep the old theme after a system light/dark switch
- **Status:** **Closed — fixed by design since CCRM-103 (Hybrid Notification)** (checked in RUNBOOK Step 3,
  2026-11-12): `PinnedService.onConfigurationChanged` refreshes every surface, widgets included, on any configuration
  change, a theme switch among them. On the Fold 7 Robin saw both Number widgets turn light within seconds of a
  switch. With the always-on notification off there is no running service, and the widgets follow at the next poll;
  no trigger exists for that case without a process (filed 2026-09-27 from the v1.8 HANDOVER notes).
- **Severity:** Low
- **Symptom:** after a system theme switch, the widgets keep the old theme until the next redraw.

### CCBG-48 · Reconfigure Label — a widget reconfigured later shows "Add widget", not "Save changes"
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** for a placed widget opened for reconfigure ("Save changes"); placement without config on One UI not exercised. **Fixed in code 2026-10-01** (RUNBOOK Step 5), ships v1.9. `WidgetPrefs.placed` is
  true once config is saved or the widget has been drawn (`w<id>.drawn`, set after each successful
  draw, moved by a restore, pruned by a delete). The config screen picks its label from that.
  `WidgetPrefsTest` pins it. It was not seen on the emulator, because placing through the Pixel
  launcher over adb is unreliable, so Step 7 checks it on One UI: place without config, then use
  Widget settings, and the button should read "Save changes". Filed 2026-09-27 from the v1.8
  HANDOVER notes. **Ruled a restoration on
  2026-09-30** (wireframe rev B, `design/2026-09-28-v19-play-ready.mockup.html` §6): rev D already draws "Widget settings" · "Save changes".
  Planned v1.9 (RUNBOOK Step 5): choose the label from whether the widget is placed, not from
  saved prefs.
- **Severity:** Low
- **Symptom:** the launcher placed the widget without config. When it is reconfigured later, the
  config screen's button reads "Add widget".

### CCBG-49 · Unassigned Label Overflow — "Personal (unassigned)" pushes the Ring 2×2 stamp off its row
- **Status:** **Closed — no longer applies** (RUNBOOK Step 3, 2026-11-12; Robin: fix all bugs "only if it's still
  applicable in the updated/new design"). Since CCRM-78 (Widgets Reborn), R5, an unassigned widget resolves to the
  first account and shows that account's own name, so no "(unassigned)" label is drawn anywhere (`WidgetHost`,
  `Transitions`). Filed 2026-09-27 from the v1.8 HANDOVER notes.
- **Severity:** Low
- **Symptom:** a long unassigned label pushes the Ring 2×2's "as of" stamp off its row.

### CCBG-50 · Degraded Store Notice — a sign-in made while the credential store is degraded vanishes at restart
- **Status:** **Shipped v1.9 (2026-11-05).** **Partly verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): Simulate shows the notice as the whole main page and above Accounts (every account "Not signed in"), and switching it off brings the accounts back. **Restart card verified on the Fold 7 2026-11-04** (github candidate 1f7fa0b): Simulate on, Product signed in and Work cleared while degraded, force-stop and reopen → one card, "2 sign-in changes … weren't kept", "you signed out of Work and signed in to Product", both accounts still signed in; OK removes it (`design/research/2026-11-04-v19-device-pass/01-…` and `02-…`). **2026-10-02:** CI lint had failed on every push since ce2b904 because the main page's "No account yet" card read the store state with `.value` during composition (`StateFlowValueCalledInComposition`); it now collects it, so the card also follows a state change without waiting for the next tick. **Fixed in code 2026-10-01** (RUNBOOK Step 5), ships v1.9. Checked on the API 36
  emulator at 360 dp, about 411 dp and 750 dp: the notice, Try again, recovery, the Remove dialog, the
  Debug switch, and the restart card (from a seeded record). The held-change wordings need a real
  sign-in, so Step 7 checks them on the phone: simulate, Clear an account, restart, and the
  "signed in again" card should appear. It was filed 2026-09-30 by the RUNBOOK Step 4 judge (finding
  6), and is suspected, not observed. **The wireframe is approved:** Robin approved rev B on 2026-10-01 with calls 1–7 all as
  drawn (`design/2026-10-01-ccbg50-degraded-store.mockup.html`). A fresh Fable judge ruled rev A
  blocking (Try again could reset the file, and a failed reset had no wording) and accepted rev B.
  The approved scope: an amber notice on the main screen and in Settings → Accounts, in four
  wordings; a one-time restart card that goes by each account's last change; one more use of that
  card when CCBG-46 resets a store; a "can't remove now" dialog; and a Debug switch to simulate the
  failure.
- **Fix:** `CredentialStoreOpener.state` publishes what the notice draws. `retryNow` re-checks
  without reset rights, and `simulate` runs the Debug switch in memory. `HeldChanges` keeps each
  account's last held change in plain settings (never a token) and turns it into the restart card
  at the first launch where the store opens. While degraded, a Clear leaves the usage cache alone,
  Remove refuses to run, and the shortcuts are not republished. At the launch that drops a sign-in,
  an account left without a token loses its cached snapshot. `StoreCopyTest`, `HeldChangesTest`
  and seven new `CredentialStoreTest` cases pin all of this.
- **Severity:** Low (tokens are never lost from disk; only a sign-in made in the degraded state is)
- **Symptom:** when CCBG-46 (Keystore Wedge) runs a process on the empty in-memory store, signing
  in looks like it works, but the tokens live only in memory and are gone at the next restart. The
  only trace is a WARN line in the app log. Nothing on screen says the store is degraded.
- **Policy, fixed in code 2026-09-30 (Astra C4-1):** once the in-memory store holds a write, the
  process stays on it until it ends. The write is discarded at restart, never merged into the file,
  and never overwrites it. The notice's wireframe draws that boundary; see RUNBOOK Step 5.

### CCBG-51 · Held Change Residue — a removed account's held-change item can stay in settings for good
- **Status:** **Shipped v1.9 (2026-11-05).** **Fixed in code 2026-10-01**, ships v1.9 (Robin's call, the same day). Filed by the
  RUNBOOK Step 6 judge (finding 4d) while checking `docs/privacy.md` against the code; never observed
  on a device. `removeProfile` calls `HeldChanges.forgetAccount`, and `card()` deletes the orphan
  items it skips; three tests in `HeldChangesTest`. `docs/privacy.md` says removing an account
  deletes its entries.
- **Severity:** Low (a few bytes of residue: an account key and a change kind, never a token; no
  visible effect)
- **Symptom (from code):** CCBG-50 (Degraded Store Notice)'s `store_held_changes` keeps
  `pending.<key>` items until the notice is dismissed. `HeldChanges.card()` drops an item whose
  account is gone (`HeldChanges.kt:132`), so if every item belongs to a removed account no notice
  appears, nothing is dismissed and the items stay. `UsageRepository.removeProfile` does not clear
  them either.
- **Fix:** `removeProfile` drops that key's `op.` and `pending.` entries, and `card()` drops orphan
  items it skips. Pure logic, no wireframe; one test in `HeldChangesTest`/`CredentialStoreTest`.

### CCBG-52 · Boot Pin Delay — after a reboot the always-on notification takes minutes, not seconds, to return
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-11-04** — found 2026-10-01 in RUNBOOK v1.9
  Step 7 (item 5) on the Fold 7. Robin, 2026-10-02: fix it in v1.9. The boot restart is now an
  expedited request with no delay (`BootRequestTest`). One reboot on the phone with the pin on
  (github candidate 1f7fa0b): user unlocked 20:28:19, app process 20:28:36.9, `PinBootWorker` started
  20:28:39.5, the `specialUse` service started 20:28:39.86 — the pin was back **20 s after unlock**
  (3 s after the process started), against 5 min 45 s before. The phone sat locked for 82 minutes
  after the reboot because adb stays offline until unlock, so the clock starts at unlock.
- **Severity:** Low (the pin does come back on its own; nothing is lost)
- **Symptom:** after a reboot with the pin on, the notification reappeared **5 min 45 s** after
  boot (boot 18:33:38, unlocked 18:33:45, pin 18:39:30). `PinnedBootReceiver` enqueued
  `PinBootWorker` with its 5 s delay at 18:33:54 and the process was then cached and killed; the job
  had every constraint satisfied from 18:33:59 but One UI's JobScheduler held it until 18:39:25. It
  then started the `specialUse` service without trouble (`am_foreground_service_start …
  SYSTEM_ALLOW_LISTED`). The receiver's KDoc promises "a handful of seconds". The status-bar ring
  and the widgets' alarm were not affected (the alarm was re-armed at boot).
- **Fix:** `PinnedBootReceiver` enqueues `PinBootWorker` expedited
  (`OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST`), without the 5 s initial delay (expedited
  work cannot be delayed); the KDoc no longer promises "a handful of seconds".

### CCBG-53 · History Footnote — the History screen prints a literal "%s"
- **Status:** **Fixed in code on Android** (RUNBOOK Step 3, 2026-11-12, blocked v2.0 per Robin; "Peak 5h readings…", "Peak weekly readings…", side by side "Peak 5h and weekly readings…") · **iOS fixed 2026-11-04** (the footnote names the window: "Peak 5h readings…", "Peak weekly readings…") — found 2026-11-02 while writing `spec/mobile/surfaces/app.md`.
- **Severity:** Low (cosmetic, every History visit)
- **Symptom:** both History footnotes read "Peak %s are sampled at the polling interval." The
  string is never formatted (`HistoryScreen.kt:228`); it should name the window ("Peak 5h
  readings…" / "Peak weekly readings…").

### CCBG-54 · Plan Copy Gap — iOS widget plan state reads "No usage on the  plan" for ChatGPT
- **Status:** **Fixed 2026-11-04** (ChatGPT and Antigravity read "No usage on this plan"; Claude keeps "… the Free plan") — was Open — found 2026-11-02 while writing `spec/mobile/surfaces/widgets.md`.
- **Severity:** Low (cosmetic, a ChatGPT account in the plan state only)
- **Symptom:** `ios/Shared/FaceViews.swift:45` interpolates "Free" for Claude and an empty string
  otherwise, so a ChatGPT face reads "No usage on the  plan" with a double space and no plan name.

### CCBG-55 · Spec Drift — the core spec and the apps disagree on chrome colour and the accent list
- **Status:** **Decided 2026-11-12 (Robin, RUNBOOK Step 3), all blocking v2.0:** (1) the spec follows Android — core §5 now allows the accent below 80% (done here; Desktop told); (2) iOS adds Claude Orange to its picker — **done on iOS** 2026-11-12 (2020365): `ThemeColours.options` leads with Claude Orange `#D97757` / `#E59980`, the twelve accents of §5, render approved by Robin; iOS already conformed to (1) (`Palette.severity` gives the accent below 80); (3) Android follows the spec — its three suppressions read differently and the young-window and minimum-usage floors withhold the tail, as iOS — **built** in Step 3: `Projection.suppression` (tested against core `projection/cases.json` severity cases) words the note, and `Projection.forecast` gates every Android forecast (chart tail, estimate line, share card, Summary map, widgets' "~ runs out", the tile's 5h readout). · item 2 rechecked on the iPad 2026-11-13: Claude Orange leads the Theme colour picker, swatch #E59980 (dark) = the spec's dark value
- **Severity:** Low (no wrong number; two installs could disagree in colour)
- **Symptom:** (1) core BEHAVIOR-SPEC §5 says always-on chrome stays monochrome below 80%; the
  Android status-bar gauge wears the account accent below 80 (since CCRM-62 (Duet Notification)).
  (2) §5 says every client ships the twelve accents; iOS ships eleven (no Claude orange entry).
  (3) §3.1 says the three pace suppressions must read differently; Android words them as one line.
  Details in `spec/mobile/surfaces/foundations.md` and `app.md`, "Differs from" notes.

### CCBG-75 · Antigravity Crash on Refresh — a Gemini account left by a v2.0 build crashes every v1.9 refresh
- **Status:** **Shipped v1.9 (2026-11-05); the guard is gone in v2.0 (merge of PR #21, 2026-11-06).** The v2.0 branch's `Sources.of(ANTIGRAVITY)` returns `AntigravitySource` and no longer throws, so the `hasSource` guard was dropped from `UsageRepository` (`refreshAll`, `doFetch`); the v1.9 `RefreshNoSourceTest` became `RefreshEveryProviderTest`, which pins what the guard stood in for: every `Provider` resolves a source, and a refresh loop over a Claude, a ChatGPT and a Gemini account attempts all three. **Verified on the Fold 7 2026-11-05** (RUNBOOK Step 7 Log): with the Gemini account still on the
  phone, the fixed build (e6130b8's APK, sha256 `8dad5c87…2e7e`) ran the real `UsagePollWorker` (forced through
  `cmd jobscheduler`), which refreshed Claude, ChatGPT and Work and left Gemini's data alone; a manual refresh
  of every card on the Accounts screen answered without a crash (Gemini: "Error: not supported in this
  version"); the crash card still read "7 reports, newest 10:18 AM" afterwards, and the crash log buffer was
  empty. **Fixed in code 2026-11-05** — found by Robin 2026-11-05 on the
  Fold 7 in the github build 1.9 (25): four crash reports (23:20, 01:21, 04:20, 06:16) plus a manual refresh
  tap on the Gemini card. Robin: "Fix, rebuild." Guard added in `UsageRepository` (`hasSource`): an account
  whose provider has no source is skipped by `refreshAll` and answers `refreshNow` with an error, its stored
  data untouched. `RefreshNoSourceTest` (failing first: three `NotImplementedError`s). **The v2.0 merge
  (PR #21) must drop `hasSource` once `AntigravitySource` lands**, and that PR edits the same
  `Sources.of` line; ID 75 was taken to stay clear of the v2.0 branch's CCBG-56 to CCBG-74.
- **Severity:** High (a crash on every background and manual refresh)
- **Symptom:** `kotlin.NotImplementedError` at `Sources.of` (`UsageSource.kt:47`) ← `UsageRepository.doFetch`
  ← `UsageRepository.refreshAll`, thread `DefaultDispatcher-worker`, every time.
- **Root cause:** on main `Sources.of(ANTIGRAVITY)` throws, because the real source lives on the v2.0 branch.
  v1.9 has no Gemini sign-in, but a phone that ran a v2.0 build first (same package and versionCode, so v1.9
  installs over it) still holds a Gemini account, and `refreshAll` loops over every account with a token.
- **Why the Step 7 pass missed it:** the pass ran on exactly such a phone (a Gemini account with a token sat on
  the Accounts screen) but never opened the crash-report screen, and a refresh of that account never ran
  inside the pass window: the Accounts card read "Checked 2h 51m ago" for Gemini, which was the hint, and
  it was read as "not polled yet". The first reported crash (23:20) came after the pass ended (about 22:00).
  Step 7 now also reads the crash-report screen at the end of every pass.

### CCBG-76 · Probe Crash — the Diagnostics endpoint probe can still crash on a leftover Gemini account
- **Status:** **Closed by the v2.0 merge (2026-11-06)** — `Sources.of(ANTIGRAVITY)` no longer throws on the v2.0 branch, so `probeEndpoint` has a source to reach. Found 2026-11-05 by the Fable judge's read of the v1.9 publish packet (not reproduced on the phone).
- **Severity:** Low (debug screen behind the 7-tap unlock, one phone population, never on a normal path)
- **Symptom:** `UsageRepository.probeEndpoint` reaches `Sources.of` through `refreshAccessToken` for a Gemini account whose
  token is near expiry or got a 401; `NotImplementedError` is an `Error`, which the surrounding `catch (e: Exception)` does not
  catch. Settings → Diagnostics → Gemini → Probe would then crash the process.
- **Fix:** a `hasSource` return at the top of `probeEndpoint` plus a test; or the v2.0 merge, where `Sources.of(ANTIGRAVITY)`
  stops throwing and CCBG-75 (Antigravity Crash on Refresh)'s guard is dropped.

### CCBG-77 · Gemini One-shot Retry — a per-profile poll aimed at a Gemini account retries three times
- **Status:** **Closed by the v2.0 merge (2026-11-06)** — the guard that answered `Error` is gone and a Gemini account is fetched through its real source like the others. Seen 2026-11-05 on the Fold 7 (a forced UsagePollWorker returned RETRY after 48 ms).
- **Severity:** Low (bounded, no crash, no data change)
- **Symptom:** `Polling.kt` runs `refreshNow(onlyProfile)` for a per-profile one-shot; for a Gemini account the CCBG-75
  guard answers `FetchResult.Error("not supported in this version")`, so the worker retries while `runAttemptCount < 3` and then ends.
- **Fix:** skip accounts with no source in the one-shot path too (same `hasSource`), dropped with the guard at the v2.0 merge.

> **v2.0 Fold 7 pass, 2026-11-06 (github release flavor of `d81fbe9`, release-signed, installed over v1.9).**
> CCBG-78 and CCBG-79 came out of it; report and captures in
> `design/research/2026-11-06-v20-fold7-pass/`. CCBG-78 was fixed in code the same day on Robin's word.
> CCBG-79 stays open (it needs a wireframe).

### CCBG-78 · Collapsed Pace Line Clip — the collapsed notification ellipsizes the pace line on the cover screen
- **Status:** **Fixed in code 2026-11-06** (Robin: "Fix 78 before v2.0"). `TextFit.COLLAPSED_COLUMN_DP` went from 184 to 142 dp: the measured 147 dp, less about 3.5% for the estimator's error. `TextFitTest` gains "CCBG-78 the collapsed column fits the Fold 7 cover's 147 dp", which fails on 184. **The device check is pending:** the phone was disconnected, and Robin will recheck it with his next batch of v2.0 feedback. On the Fold 7 cover and inner, expect "5h 45m behind · 9:30 pm" in full in the collapsed notification. Found 2026-11-06 on the Fold 7 cover (One UI 8, 420 dpi, font scale 1.0), in Used and Vs pace mode
- **Severity:** Medium (the always-on notification is the app's main surface; the reset clock is cut on the phone it was designed on)
- **Symptom:** the collapsed one-account notification reads "5h 45m behind · Sun 9:30 …"
  (`09-cover-notification-vs-pace-clip.png`, `10-cover-notification-used-clip.png`). CCRM-104 (Pace Line Parity)
  D10 says the line drops the weekday, then the clock, and never cuts. The inner screen's wider shade shows the
  full line, and the expanded notification (141 dp column) drops the weekday as designed (`15-inner-notification.png`).
- **Cause:** `TextFit.COLLAPSED_COLUMN_DP` assumes a 184 dp column (the tight 328 dp skin, wireframe §5/§8). On the
  cover the sub line's view is 385 px wide, about 147 dp (uiautomator bounds `[379,663][764,706]`). The full form
  is about 169 dp at 12 sp, so it passes the 184 dp check and gets ellipsized. The form without the weekday is
  about 144 dp, so it would have fitted.
- **Fix:** the constant is now 142 dp. Only the approved D10 forms are used, so no wireframe was needed. The weekday now
  drops on wider shades too, including the inner screen: one RemoteViews serves both screens and has to fit the narrower.
  **Residual:** the Duet header's 159 dp is still unmeasured, because Robin runs a one-account notification. A shade narrower than the
  Fold 7 cover would have a column below 142 dp, and there a long line steps down to the floor or to 10 sp as D10 says.

### CCBG-79 · Leader Reads as Trail — Pace map leader lines span the plot and cross other labels
- **Status:** **Fixed, device check pending** (RUNBOOK Step 2, 2026-11-12) · Android `92b4244` (RUNBOOK A3: `ui/MapLabels.kt` places names with dotted leaders of at most 48 dp, refused across a placed name or dot, no name when nothing is free; `design/research/2026-11-v20-build/A3/` 16–18) · iOS `42ad02e` (RUNBOOK I2: CooldownCore `MapLabels`, the same rules in pt; `design/research/2026-11-v20-build/I2/`) · both pinned by core §6.3 and `printed.json` → `mapLabels.placement` (the dense 200-wide map) · Robin rechecks it on the Fold 7 in RUNBOOK Step 3 · found 2026-11-06 on the Fold 7, cover and inner · **design approved 2026-11-10** in
  CCRM-111 (Map Layers) (`design/2026-11-10-v20-feedback-wireframes.html` §7: dotted leaders of at most 48 dp,
  refused across a placed name or dot, no name when nothing is free).
- **Severity:** Low (cosmetic, but the map can be misread)
- **Symptom 1:** Gemini's week has not started, so its dot sits at the origin. Its label gets a leader line
  that runs the whole width of the plot to "Gemini" at the right edge, just above "behind pace". It reads as a
  Gemini trail rising to about 18% (`02-cover-pace-map-gemini-leader.png`, `14-inner-summary.png`).
- **Symptom 2:** with synthetic data (five dots at one point), Work's leader runs straight through the "Claude"
  label and Product's grazes it (`18-inner-synthetic-map-leaders.png`).
- **Cause:** at the origin, every candidate spot (right, below, left, above-left) leaves the plot, so
  `PaceMapGeometry.placeLabels` always falls back to a leader to the right edge. Spec: core §6.3, which says
  "a short leader line". The leader is checked against labels only at its end spot, not along its path.
- **Fix (needs a wireframe and Robin's go):** for example, allow an origin dot's label to sit inside the plot
  above-right, end leaders short of the edge, or refuse a leader whose path crosses a placed label.

### CCBG-31 · Alert Crash — enabling alerts crashes the app
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed (2026-09-25)** — reproduced on the API 36 emulator, fixed, unit-tested and
  seen on the emulator the same day, and **on the Fold 7 the same evening** (the expanded one-account
  notification draws; no crash). Not yet in a release.
- **Severity:** High (crash)
- **Symptom:** **Reported by Raja, 2026-09-25:** *"Couple of crashes I observed when I enable
  Alerts."* No stack trace, device or Android version was given. Robin has not used alerts for a
  while (the always-on notification covers his use), so the alert path has gone unexercised
  since the multi-provider and widget work landed.
- **Cause:** turning on *Always-on usage notification* (Settings → Alerts) with one account
  shown crashed the app at once, and again on every restart of the foreground service:
  `BadForegroundServiceNotificationException … notif_panel_single: Class not allowed to be
  inflated android.view.View`. The four row spacers in `notif_panel_single.xml`, added with the
  native notification panel in v1.6, were plain `<View>`s, which RemoteViews refuses; for a
  foreground service's notification the refusal kills the process. Robin runs the Duet, whose
  `notif_panel_duet.xml` has no such spacer, so it never showed on his phone. The reset-ping
  toggles were never the cause.
- **Fix:** the spacers are empty `FrameLayout`s (the widget layouts' rule), so the panel looks
  the same. `WidgetLayoutsTest.onlyViewsRemoteViewsAllows` now checks the `notif_` layouts as
  well as the `widget_` ones — it fails on the old file.

### CCBG-32 · Accounts Button Wrap — the sign-in card's "Cancel" wraps one letter per line
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed (2026-09-25)** — seen on the API 36 emulator at 360 dp and 411 dp, and at
  font scales 1.0, 1.3 and 2.0, and **on the Fold 7** (the cover screen keeps the one-line row; the
  inner screen's two-column Accounts wraps Cancel to its own line, right-aligned). Not yet in a
  release.
- **Severity:** Medium (broken layout on the Accounts screen)
- **Symptom:** **Reported by Raja, 2026-09-25, with screenshots.** In a Claude account's *Finish
  signing in* card, the button row *Finish sign-in · Reopen page · Cancel* does not fit the
  width, so "Cancel" is squeezed into a one-character column ("C / a / n / c / el"). Seen on a
  newly added account after the latest Accounts redesign — Robin had not re-tested adding an
  account since it.
- **Cause:** the row has been a plain `Row` since v0.12. It needs about 323 dp and a 360 dp phone's
  card gives it 288 dp, so the last child was squeezed. It fitted only on wider phones (339 dp at
  411 dp).
- **Fix:** `SignInActionRow`, a small custom layout. When all three buttons fit it is the approved
  one-line row, pixel for pixel. When they don't, the buttons wrap in order and Cancel sits at the
  end of its own line; a label wider than a whole line wraps inside its button. This narrow
  arrangement is new, so it was wireframed (`design/2026-09-25-tester-fixes-wireframe.md`),
  approved by a Fable judge and reviewed by Astra.

### CCBG-33 · Device-Code Prerequisite — ChatGPT sign-in fails unless a ChatGPT setting is on
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed (2026-09-25)** — built and seen on the API 36 emulator the same day, where the
  link opened chatgpt.com/security-settings on the setting itself, and **on the Fold 7's cover
  screen**. Not yet in a release.
- **Severity:** Medium (sign-in cannot complete, and the app does not say why)
- **Symptom:** **Reported by Raja, 2026-09-25, with a screenshot.** ChatGPT's *Sign in with a
  code* only works after the user turns on **"Enable device code sign-in for Codex, Excel,
  PowerPoint, and Word"** in their ChatGPT settings. Robin had it on already (Codex on a headless
  Raspberry Pi), so the requirement never showed. Raja asks for a note in the ChatGPT section.
- **Fix:** built to `design/2026-09-25-tester-fixes-wireframe.md` (Fable approved it, Astra
  reviewed it). The sign-in sheet's WAITING state gains a tonal box naming the setting, with a
  link, *Open ChatGPT security settings*. EXPIRED and DENIED show the same box with retry
  wording, because a switched-off setting shows up as an expired code: the poll waits the code
  out. The subtitle on the ChatGPT card and in the Add-account picker names the prerequisite, and
  the user guide (`release/USER-GUIDE.md`, `release/docs/src/guide.html`) explains it, including
  the workspace-admin case. The copy lives in `DeviceCodeCopy.hint`, pinned by
  `DeviceCodeCopyTest`.

### CCBG-34 · Account Display Name — show the account's own name instead of "Account"
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 the same day** (release build: both Claude
  cards show their eam360.com login under the name within the hour, ⋮ → Details leads with "Email:",
  Rename offers the "robin" chip; ChatGPT's Personal shows none until an id_token carries it — as
  designed; no capture committed, it shows real emails) — not yet in a release. **Wireframe approved by Robin 2026-09-26**
  (`design/2026-09-26-account-email-wireframe.html`, Q1–Q4 as recommended; Robin wants it in v1.8).
  Built: `UsageCache.email` per account, from Claude's profile `account.email` (re-read within the
  hour while unknown, then with the daily plan check) and ChatGPT's id_token `email` (sign-in and any
  renewal that carries an id_token); removed with the account. The Accounts card shows it under the
  name (bodySmall, middle ellipsis keeping the `@domain`), not when the name already is the email and
  not while signed out; ⋮ → Details leads with "Email:"; Rename offers a chip — the local part, or the
  domain's first label when another login shares it. Never on the notification, widgets, share card
  or in the log.
- **Recommended placement, to wireframe:** only inside the app, where the phone's owner is the
  reader. That means the Settings → Accounts card, as a small line under the account name, and the
  ⋮ → Details sheet. The email should also be offered as the suggested name when an account is
  added or renamed. It should **not** go on the lock-screen notification, the widgets or the
  share card, which are all visible to anyone holding the phone, and it stays out of the
  diagnostics log. States to draw: email known, email unknown (an older sign-in, before the next
  profile fetch), a long email ellipsized at narrow widths, and the Fold 7 cover and inner
  screens.
- **Severity:** Low (labelling)
- **Symptom:** **Reported by Raja, 2026-09-25:** *"Rather than Account, if we get Meta data, we
  can show the Display Name."* Robin replied asking whether this means the account's email
  address; no answer yet. Read together with the screenshots, it likely means labelling an
  account by the name or email the provider returns rather than a generic default.
- **What the app already receives:** Claude's `/api/oauth/profile` carries `account.display_name`,
  `account.full_name` and `account.email`, and the app already fetches it once a day for the plan
  tag. ChatGPT's id_token carries `email`. Today a new account is named by position ("Account 3")
  until the user renames it.
- **Privacy, for whoever picks this up:** an account's label is shown on the lock-screen
  notification, on the widgets and on the share card. A name or an email there is visible to
  anyone holding the phone. The diagnostics log's rule is "no emails".

### CCBG-35 · Tab Clip — Settings tab titles are cut off on a 360 dp phone
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): the four Settings tabs fit without scrolling on the cover and fill the width on the inner screen. **Fixed in code 2026-10-01** (RUNBOOK Step 5), ships v1.9. Checked on the API 36
  emulator: at 360 dp the row scrolls with every title whole, and choosing More scrolls it into view;
  at 2.0× it scrolls too; at about 411 dp and 750 dp it stays the fixed row it was. Found
  2026-09-25 while checking CCBG-32 (Accounts Button Wrap) on the emulator. **Fix approved 2026-09-30** (wireframe rev B, `design/2026-09-28-v19-play-ready.mockup.html` §5): keep
  the fixed `TabRow` (10 dp a side) whenever every title fits its equal share at the current width
  and font scale, and switch to a `ScrollableTabRow` (edgePadding 0, 16 dp a side, 90 dp minimum)
  otherwise. Titles are never truncated, and the selected tab is kept in view. Accepted cost: at a
  large font the row can differ between the cover and inner screens.
- **Severity:** Low (a clipped label; every tab still works)
- **Symptom:** at 360 dp (API 36 emulator, `wm density 480`), the Settings tab row shows
  "Appearanc". At font scale 2.0 all four titles are cut ("Acco", "Alert", "Appe", "More"). Any
  fix changes what the user sees, so it needs a wireframe first (CLAUDE.md §2).

### CCBG-45 · Single Panel Wording — the one-account notification says "5-hour window" and "7-day"
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): collapsed "Work · 5h", expanded "Weekly". **Fixed in code 2026-10-01** (RUNBOOK Step 5), ships v1.9, under Robin's as-is ruling.
  The single row and its weekly panel row now say "5h" and "Weekly", as the Duet does. The collapsed
  "Personal · 5h" was seen on the API 36 emulator; the expanded Weekly row needs real usage, so
  `SinglePanelWordingTest` pins it and Step 7 sees it on the phone. Found 2026-09-26 in Robin's v1.8 doc shots (`release/docs/src/shots/v18-notif-single-*.jpg`);
  not blocking v1.8 — **Robin, 2026-09-27: "Ship with it open"**; v1.8 shipped with it, fix in a later release. A visible wording change, so it needs a wireframe (CLAUDE.md §2) — or the approved
  Duet wording applied as-is, if Robin rules it restores an approved design.
  **Robin, 2026-09-27 (v1.9 Q2): fix as-is under the exemption.** Planned v1.9.
- **Severity:** Low (wording)
- **Symptom:** the pinned notification with one account reads "Work · 5-hour window" collapsed and
  "7-day" in its expanded rows, while the two-account notification reads "Work · 5h" and "Work · Weekly".
  Tight surfaces say "5h" and "Weekly" everywhere else (R1 in ROADMAP's v1.8 section).

### CCBG-43 · Widget Settings Hidden — a widget added on One UI can't be pointed at an account
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 the same day** (adding a Ring opens "Add
  widget"; Back places nothing — `design/research/2026-09-26-v18-revh-device-check/07`) — not yet in a
  release.
- **Severity:** Medium (every widget shows the first account and the user can't find how to change it)
- **Symptom:** **Reported by Robin, 2026-09-26, with screenshots** (Fold 7 cover, v1.8 release
  candidate, `design/research/2026-09-26-v18-robin-home/`): every single-account widget reads
  "Personal (unassigned)" or carries the UNASSIGNED pill, and there is no visible way to choose
  the account: *"where is the widget settings?"*
- **Cause:** the providers declare `configuration_optional`, so One UI skips `WidgetConfigActivity`
  on add (seen at Step 7, `findings.md` line 20, and accepted as R5's unassigned state). The only
  way back in is the launcher's reconfigure entry on long-press, which Robin did not find, and a
  tap on an unassigned face opens the app, not the config (`WidgetHost.faceTap` sends only the
  "Account removed" face to config).
- **Fix (logic, no layout change):** the four `*_widget_info.xml` drop `configuration_optional`,
  so the approved config screen opens on add, and `WidgetHost.faceTap` sends a tap on an
  unassigned single-account face to its config, as R5 already did for a removed account. The
  Strip has no account to assign, so its tap still opens the app. Device check: One UI opens the
  config on add, and backing out of it leaves no widget placed. The "(unassigned)" wording itself is visible design and goes to the
  CCBG-44 (Widget Fill) wireframe.

### CCBG-44 · Widget Fill — the faces leave large empty areas at most sizes
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 the same day** on Robin's 21 cover placements
  (`design/research/2026-09-26-v18-revh-device-check/findings.md`: no SafeUpdate fallback, a live
  resize redraw; the Number 2×1 pill clip found there and fixed; fold/unfold not exercisable on
  one-frame placements) — not yet in a release. Design: Fable's review
  (`design/research/2026-09-26-ccbg44-fable-review.md`), wireframe rev H
  (`design/2026-09-26-widgets-fill-revh.html`), Q1–Q5 as Fable recommended — **approved by Robin
  2026-09-26** ("go with Fable's recommendations and don't wait for me"). Build plan Astra-reviewed
  (concerns, adopted: `design/research/2026-09-26-ccbg44-build-plan.md`). The device check must show
  no `SafeUpdate` fallback line and survive fold, unfold and tier resizes.
- **Severity:** Medium (looks unfinished on the home screen; the data is right)
- **Symptom:** **Reported by Robin, 2026-09-26, with four home-screen screenshots** (Fold 7 cover,
  `design/research/2026-09-26-v18-robin-home/1…4`): each face draws its data at every size but
  does not use the space. Ring: at 2×2-plus the ring stays small and centred in a large empty card.
  Number 4×2: the row floats mid-card, with the chips at the bottom and empty bands above and
  below. Strip 4×2: rings and names use the top half, with the bottom third empty. Countdown: the
  2×2 and larger faces pin the count to the top, the bar in the middle and the label at the
  bottom, leaving two empty bands. The layouts are three fixed buckets per face, so a resized
  widget between buckets gets the smaller bucket's layout inside the larger frame.
- **Direction (Robin):** a Fable design review, so every face looks right at any size placed on
  these home screens.
- **Fix:** one fill rule — the hero (ring Ø, figure, count) takes what the fixed rows leave, up to a
  cap — with three tiers inside the existing buckets (`Frame.tier`). Ring: Ø up to 160, name · reset ·
  stamp under it (tall) or beside it (wide), a companion ring for the other window on 4×3 and 6×2.
  Number: the figure up to 72 sp (96 at 4×3), a 2×2 with chips and the cycler on its own row. Countdown:
  the count up to 80 sp in tabular digits, a figure-over-bar column on 5×1 and up. Strip: rings up to
  Ø120 as a centred group, the reset beside the name on a roomy 4×1. "(unassigned)" leaves every
  label; the stamp slot says "tap to choose account". R10's budget is 4 MB. Heights use each line's
  real size (1.17–1.34× the text size) and subtract the synthetic ribbon, so the formulas fit.

### CCBG-42 · Kebab Drift — the Accounts card's ⋮ sits at a different spot on every card
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 the same day** (every ⋮ above its ↻,
  `design/research/2026-09-26-v18-revh-device-check/08`) — not yet in a release. Restores the approved CCRM-65 (Accounts Redesign) layout
  (`design/accounts-redesign-wireframe.html`: name · dot · chip · spacer · ⋮), so no new wireframe.
- **Severity:** Low (alignment; every control works)
- **Symptom:** **Reported by Robin, 2026-09-26, with a screenshot** (Fold 7 cover, v1.8 release
  candidate, Settings → Accounts), repeating what Raja Jawahar pointed out on v1.7: the ⋮ is
  not above the ↻ and moves from card to card. "Personal · Plus" and "Work · Team Premium" put it
  at one x, "Product · Team Premium" further right, "Account 4" (no dot, no chip) further left.
- **Cause:** the header `Row` in `AccountCard` had two weighted children, the label
  (`weight(1f, fill = false)`) and a `Spacer(weight(1f))`. Compose splits the free width between
  them, so the Spacer got only half of it and the ⋮ landed at a label-dependent x.
- **Fix:** the label, dot and chip sit in one inner `Row(weight(1f))`, with the label keeping its
  `weight(1f, fill = false)` inside it, so the ⋮ is pinned to the card's right edge. It is the same
  28 dp button as ↻, so the two line up.

### CCBG-36 · Widget Reapply Residue — a view one widget state shows survives into the next
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-25, verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 USB re-run, release build of 20328c3: after the banner tap turned Synthetic Off, the Strip carried no violet dot and the Countdown 2×2 showed the count alone, `34`→`35-usb-cover-faces-banner-off.png`; status recorded 2026-09-26 at the rev G check) — not yet in a release ·
  found the same day on the API 36 emulator while checking CCRM-15 (Above-Pace Verification)'s
  Off switch; `WidgetReapplyTest` reproduces it (fails without the fix) and pins it.
- **Severity:** Medium (a widget can show two states at once, or a marker for a mode that is off)
- **Symptom:** after Synthetic Off, the Accounts Strip showed the real figures with the violet
  synthetic dot still in its corner, and the Countdown 2×2 showed the live count *and* an absolute
  "Reset…" beside it ("2:44:54Reset…").
- **Cause:** the launcher's `AppWidgetHostView` *reapplies* an update onto the existing view tree
  whenever the layout id is unchanged. `WidgetFace.render` only ever sets the views a state needs
  to VISIBLE and relies on the layout's GONE defaults for the rest, which hold on a fresh inflate
  but not on a reapply — so anything an earlier state turned on stayed on. Any same-background state
  change on any face could leave residue; the synthetic marker made it obvious.
- **Fix:** `WidgetHost.single` adds each rendered face into a new `widget_fresh.xml` frame
  (`removeAllViews` + `addView`), so every update inflates the face fresh. The faces, their layouts
  and the size map are unchanged; `WidgetFitTest` still renders the faces directly.

### CCBG-38 · Cover Buckets — on the Fold 7 cover every widget draws its smallest face
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 the same day** (RUNBOOK.md Step 7 re-run over USB: all nine face × size pairs draw their own layout at One UI's cover frames, `21`–`28-usb-cover-*.png`) —
  found in the Step 7 device pass of CCRM-78 (Widgets Reborn); fixed to wireframe rev F.1
  (`design/2026-09-26-widgets-cover-refit.html`), approved by Fable on Robin's delegation after
  two rounds. Not yet in a release.
- **Severity:** High (every face on the cover screen showed the wrong layout; blocks Step 8)
- **Symptom:** the Ring added at its default 2×2 on the cover drew the 1×1 face — a small ring,
  no label — in the middle of a tall empty card, with the synthetic dot clipped by the corner
  (`design/research/2026-09-26-v18-device-pass/09-cover-ring-2x2-draws-1x1-synthetic.png`).
  One UI's logcat: `findBestFitLayout, widgetSize=155.80952x236.95238, bestFitSize=79.0x72.0`.
- **Cause:** `Bucket` assumed cover cells of 90.75×84 dp (2×2 = 181×168). The One UI launcher on
  Robin's grid reports cover frames of 1×1 84.2×107.8, 2×2 155.8×237.0, 4×2 333.0×237.0 — cells
  narrower and much taller than assumed. Every 2-column key (169 dp) and 4-column key (351 dp)
  was wider than the frame, so `RemoteViews` fell back to the smallest bucket. The picker
  previews showed the same mismatch (Ring 2×2 clipped left and right, Strip labels cut).
- **Fix (rev F.1):** the size map is keyed by the frames the launcher reports
  (`OPTION_APPWIDGET_SIZES`), 2 dp under each, and every face is drawn at its own frame
  (`Frame`): the bucket only picks the layout, by class thresholds (Ring 2×2 ≥140×140; Number
  4×1 ≥240 wide, 4×2 ≥240×150; Countdown 2×2 ≥140×150; Strip 4×2 ≥150 tall). Frames are taken
  smallest first under R10's 2 MB, at most four. Geometry follows the frame (Ring Ø up to 150,
  bars and clamps at the inner width, padding by size); a narrow tall Number 2×1 stacks its
  label over the figure, a narrow Countdown 2×1 stacks "at 9:10 PM", the 2×2 estimate takes its
  own line, absolute times step down to 18 sp, the "as of" stamp gives way before a name does,
  Strip 4×2 labels drop to 10 sp under 80 dp cells. Rev D's own frames draw exactly as before
  (`WidgetFaceTest.revF_revDFramesKeepRevDGeometry`); `WidgetFitTest` now lays every face and
  state out at the measured One UI frames and other grids. Picker previews shrink their rings to
  the box. Seen on the phone: not yet — the re-run of Step 7 checks it.

### CCBG-39 · Inner Duet Squeeze — on the Fold 7's inner shade the collapsed Duet keeps one letter of each name
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7, release build of c8d5fe7 over USB): the collapsed Duet reads "Personal" and "Work" whole on the cover and unfolded, in Used and Left, with the synthetic dot beside the name (`design/research/2026-09-26-v18-device-pass/60`–`63` cover, `66`, `67`, `69` inner) — not yet in a release · wireframe rev G §1 (`design/2026-09-26-v18-gate-fixes.html`) approved by Robin the same day: each collapsed half is two lines, the mark and label across the half, then the bar and the 30 sp figure; `Duet.labelClampDp(dots)` is the 156 dp ceiling less the mark and dots, the weight ellipsizes below it; `DuetTest` updated · found 2026-09-26 (RUNBOOK.md Step 7 re-run)
- **Severity:** Low (the mark and accent still tell the two accounts apart; the figures are right)
- **Symptom:** unfolded, the shade is a narrow pill and each collapsed Duet half is ~130 dp; the
  30 sp figure and the bar leave the label ~12 dp, so "Personal 12%" reads "P… 12%" and "Work
  23%" reads "W… 23%", in Used and Left alike
  (`design/research/2026-09-26-v18-device-pass/47-usb-inner-duet-collapsed-left.png`, `48-…-used.png`).
  The cover shows "Pers…". CCBG-24 (Duet Label Clamp) fitted its clamp to a 156 dp half.
- **Fix, not chosen:** a wireframe for narrow halves (drop the label for the mark alone, or stack it
  over the bar) — Robin's call.

### CCBG-40 · Picker Preview Ellipsis — the inner widget picker cuts the Countdown preview's "at 9:10 PM"
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7, release build of c8d5fe7): the Countdown preview's caption reads "5h · at 9:10 PM" in full on both pickers (`64-usb-cover-picker-countdown-revg.png`, `68-usb-inner-picker-countdown-revg.png`) — not yet in a release · rev G §3 option 2, chosen by Robin: the preview's caption reads "5h · at 9:10 PM" and the line beside the count is gone · the cover picker dropped the time silently too · found 2026-09-26 (RUNBOOK.md Step 7 re-run)
- **Severity:** Low (the picker only; the placed face is right)
- **Symptom:** in One UI's picker on the inner screen the Countdown 2×1 preview reads "2:41:07
  at…"; on the cover it reads in full (`design/research/2026-09-26-v18-device-pass/36-usb-inner-picker-previews.png`).
  The preview box is wider than tall there and the live count keeps its size.

### CCBG-41 · Cover Strip Type — the Strip 4×1's labels read ~6.8 sp on One UI's cover
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7, release build of c8d5fe7): a Strip 4×1 on the cover, reported frame 332×107 dp, draws the roomy layout — the rings, figures and names fill the height (`65-usb-cover-strip-4x1-revg.png`, against `23-…`) — not yet in a release · rev G §2 approved by Robin: on a 4×1 frame at least 100 dp tall (`WidgetFace.stripRoomy`), ring ceiling Ø64, figure 16 sp, name 12 sp, "Weekly" 9 sp, "Free" 15 sp; rev D's 84 dp frame unchanged; `WidgetFitTest` lays it out at One UI's 333×108 · Fable's open note in rev F.1 §7, confirmed on the Fold 7 2026-09-26
- **Severity:** Low (legible up close; the figures are right)
- **Symptom:** One UI draws cover widgets at 71 %, so the Strip 4×1's 9.5 sp labels and 13 sp
  figures read as ~6.8 / 9.3 sp (`design/research/2026-09-26-v18-device-pass/23-usb-cover-four-faces-default.png`),
  while the 108 dp-tall frame leaves ~13 dp unused under the names.

### CCBG-37 · Duet Dot Squeeze — the collapsed Duet's dots vanish when the label ellipsizes
- **Status:** **Shipped v1.8 (2026-09-27).** **Fixed 2026-09-26, verified on the Fold 7** (RUNBOOK.md Step 7) — not yet in a
  release.
- **Severity:** Medium (the synthetic marker, and the red fault dot, could silently not show)
- **Symptom:** with Synthetic "Above pace" on, the collapsed Duet on the Fold 7 cover showed no
  violet dot; "Personal" ellipsized to "Perso…" and TalkBack had no "Synthetic data" node
  (`07-cover-duet-collapsed-synthetic.png`).
- **Cause:** `Duet.labelClampDp` prices a 156 dp half; One UI's cover half is ~128 dp. The label
  took all of its row, so the 6 dp dots after it (condition and synthetic alike) were laid out
  past the row's end and clipped.
- **Fix:** in `notif_duet.xml` the label row is `wrap_content` and the label carries
  `layout_weight="1"`, so an overlong label gives way to the dots while a short label keeps them
  beside it. Seen on the Fold 7: dot shows with "Pers…" and TalkBack reads "Synthetic data"
  (`10-cover-duet-collapsed-synthetic-fixed.png`); synthetic Off reads "Personal 0% · Work 4%"
  exactly as before (`13-cover-duet-collapsed-real-fixed.png`).

### CCBG-30 · Phantom Window — ChatGPT's 5h window always counts down, even untouched
- **Status:** **Shipped v1.7 (2026-09-25).** **Fixed (2026-09-16)** — built, unit-tested (3 new cases) and **seen on the Fold 7 the
  same day**: the ChatGPT card's 5h window reads `0% used` with *"Starts when a message is sent"*,
  identical to Claude's idle view, with no creeping countdown. The inferred idle shape was correct.
- **Severity:** Medium (a number that is always wrong on an idle account, on the app's main
  surface; it reads as live data and is not)
- **Symptom:** **Reported by Robin, 2026-09-16.** The ChatGPT 5h window always shows a reset of
  *now + 5h*, creeping forward all day, even when no message has been sent and the window has not
  started. Claude in the same state says *"Starts when a message is sent"*.
- **Cause:** the two providers answer an untouched window differently. Claude **omits** `resets_at`,
  and `ResetRow` in `MainActivity.kt:630` already keys on exactly that — *"A window with no reset
  time hasn't started yet (0% and idle)."* OpenAI always answers with a reset: an untouched 5h
  window reports a full `reset_after_seconds` (18000 of 18000), so `resetFrom` faithfully computes
  `now + 5h` and the countdown is recomputed on every poll. The "not started" view was never
  reachable for ChatGPT.
- **Fix:** `ChatGptUsageParser.notStarted` — when `used_percent` is 0 **and** `reset_after_seconds`
  is the window's whole `limit_window_seconds` (one second of slack), the window parses with a null
  `resetsAt`, which is the shape Claude already produces and every surface already renders. Both
  conditions are required: a window one message in can still round to 0% and that window really has
  started, so percent alone would hide a real reset.
- **Knock-on, deliberate:** with a null window the 5h reset ping no longer fires for an idle
  ChatGPT account. That is the same behaviour Claude has had since `ResetRollover`'s idle arm, and
  it is correct — there is no reset to announce for a window that never ran.
- **Uncertainty to settle on the device:** no idle ChatGPT payload has ever been captured, so the
  exact idle shape is inferred from the observed one (`reset_after_seconds` 8798 of 18000 at 9%).
  If OpenAI instead reports something other than a full remaining time when idle, the guard will
  not fire and the symptom stays. **Capture an idle payload during the pass** (Diagnostics → Show
  last raw response) and add it as a fixture.
- **Where:** `data/source/ChatGptSource.kt` (`windowFrom`, new `notStarted`); the rendering it
  unlocks is already in `MainActivity.kt` (`ResetRow`) and the notification. Tests:
  `ChatGptUsageParserTest` — three new cases (untouched, one-message-in rounding to 0, and a used
  window with a coincidentally full remaining time).

### CCBG-29 · Refresh Swallowed — the pin's Refresh button silently does nothing off-network
- **Status:** **Shipped v1.7 (2026-09-25).** **Fixed (2026-09-16)** — regression-checked on the Fold 7: with airplane mode on,
  two Refresh taps, then airplane mode off, the next fetch landed (`Last success: just now`).
  **Honest limit of that test:** it does not distinguish REPLACE from KEEP, since both eventually
  fire once connectivity returns. What it proves is no regression; the swallowed-tap fix itself is
  correct by construction, not by observation.
- **Severity:** Medium (a button that visibly does nothing, in the everyday condition of being
  briefly out of signal; the user's only recourse is to open the app)
- **Symptom:** Tap **Refresh** on the always-on notification with no connectivity, then tap it
  again — and every tap until connectivity returns is discarded with no error, no toast and no
  visible change. When the network does come back, what fires is the *first* stuck request, so the
  reading can be older than the last tap suggests.
- **Cause:** `Polling.refreshOnce` (app/src/main/java/com/robin/claudeusage/work/Polling.kt:107-116)
  enqueues under a unique work name with `ExistingWorkPolicy.KEEP` and a `NetworkType.CONNECTED`
  constraint. With no network the worker never reaches RUNNING, so it sits ENQUEUED and `KEEP`
  drops every later request for that name on the floor. Both Refresh paths reach this —
  `notify/PinnedRefreshReceiver.kt` and `MainActivity.kt:143`.
- **Not fixed by CCRM-67 (Pin Service):** that fixes process survival, which is a different half
  of CCBG-28 (Pin Sinks). This was recorded as cause item 4 there with no ID of its own; filed
  here 2026-09-16 so it is not lost.
- **Fix:** key the policy off the `manual` flag `refreshOnce` already takes — `REPLACE` for a
  user's tap ("cancel whatever is stuck and try again now"), `KEEP` for the periodic auto-poll so
  background refreshes don't stack. Optionally surface a transient "No connection — will refresh
  when back online" line; that part is a visible string and wants a wireframe first.
- **Verifying:** a device pass (airplane mode on, tap Refresh twice, airplane mode off, confirm a
  fresh fetch lands) — there is no `PollingTest` and no Robolectric in the project.

### CCBG-28 · Pin Sinks — the always-on notification ranks below everything and stops refreshing
- **Status:** **Shipped v1.7 (2026-09-25).** **Fixed (2026-09-16)** — seen on the Fold 7: `dumpsys activity services` reports
  `PinnedService` with `isForeground=true` and `types=0x40000000` (SPECIAL_USE), and the pin posts
  with `flags=ONGOING_EVENT|ONLY_ALERT_ONCE|NO_CLEAR|FOREGROUND_SERVICE` on channel
  `pinned_usage_v2`. It survived a full airplane-mode cycle without the service dying.
- **Severity:** High (the app's headline feature — the always-on pin — is silently wrong for any user who doesn't regularly open the app; numbers stop updating and the notification ranks below unrelated alerts, defeating its purpose)
- **Symptom:** The always-on pinned notification is user-dismissible, gets no persistence guarantee, and stops refreshing when the app is backgrounded. Observed impact: without opening the app, a user's numbers become stale and the pin disappears behind other notifications in the shade.
- **Cause, three parts:**
  1. **Dismissibility.** The pin is posted via `NotificationManagerCompat.notify` from `PinnedNotification.update()` with `setOngoing(true)`. On targetSdk 34+, `setOngoing(true)` from a non-foreground-service app is silently ignored. The app targets SDK 36, so the "always-on" guarantee never existed.
  2. **Ranking.** Its channel is `IMPORTANCE_LOW`, which places it in the shade's "Silent" section — structurally below every alerting notification. On Samsung One UI it occupies a separate lower group. The low importance is correct and deliberate (keeps the status-bar icon while staying silent per the comment in `PinnedNotification.kt`); the consequence is the visual ranking.
  3. **Refresh failures.** Refreshes depend entirely on WorkManager (app/src/main/java/com/robin/claudeusage/work/Polling.kt). With no foreground process, Doze, app-standby buckets and OEM sleep (Samsung force-stops unused apps) defer or destroy the work. Observed symptom: numbers only updated when `MainActivity` launched, because it re-enqueues the work and fires an immediate refresh. For poll intervals under 15 minutes, the real cadence is a self-chained one-shot enqueued at the **end** of `doWork` — a single killed process breaks the chain permanently.
  4. **Related observation, not yet fixed:** `Polling.refreshOnce` enqueues with `ExistingWorkPolicy.KEEP` under a CONNECTED constraint. If an earlier one-shot is sitting enqueued-but-blocked, the notification's Refresh button silently does nothing with no feedback.
- **Where:** `notify/PinnedNotification.kt` (`update()`, `setOngoing` call), channel definition in `notify/Conditions.kt` (`IMPORTANCE_LOW`), `work/Polling.kt` (the refresh logic and the self-chained one-shot), `MainActivity.kt` (re-enqueueing on launch).
- **Fixed by:** CCRM-67 (Pin Service) — promote the pin to a foreground service, which earns a guaranteed shade position (foreground section, top, above silent notifications) and keeps a live process so refreshes no longer depend on WorkManager surviving backgrounding.

### CCBG-27 · Free Plan 403 — a Free Claude account reads as "Anthropic's server errored"
- **Status:** Fixed (2026-09-11) — built, unit-tested (`ClaudePlanTest`, 5 cases; `ErrorKindTest`
  extended; 313 green) and **seen on the Fold 7 the same day**: the Free card wears a red "Free"
  chip and the line "Claude doesn't report usage for the Free plan — upgrade to Pro, Max or Team to
  see numbers here."; the Free tab shows no cards, the notice *"Claude doesn't report usage on this
  plan — it needs a paid plan (Pro, Max or Team). HTTP 403 · free plan"* with **See Claude plans**;
  the expanded notification carries the red `Free: No usage on the Free plan` strip at full width
  (`design/research/2026-09-11-free-plan/`). Seen along the way: Anthropic answered the account's
  usage polls with **429** for ten minutes after the first 403, which is why the poll gate keys on
  the stored plan and not only on the last failure kind.
- **Severity:** Medium (wrong diagnosis on the main screen — "usually theirs, usually brief" for a
  permanent condition — and yesterday's numbers drawn crisply as if live; also the state every
  new Free sign-in lands in)
- **Symptom:** **Reported by Robin, 2026-09-11.** His personal Pro plan lapsed to Free (the login
  is fine). Every poll since reads `Error: HTTP 403` in Diagnostics; the Free tab kept showing the
  last Pro reading (38% / 88%) with "Resets any moment", and the error notice said *"Anthropic's
  server errored — usually theirs, usually brief. HTTP 403 · Check Anthropic status"*.
- **Cause, confirmed by probe:** `/api/oauth/usage` answers **403** for a Free organisation with
  `{"error":{"type":"permission_error","message":"OAuth authentication is currently not allowed for
  this organization.","details":{"error_code":"oauth_not_allowed_for_organization"}}}`, while
  `/api/oauth/profile` answers 200 with `organization.organization_type: "claude_free"`,
  `subscription_status: "canceled"`. `ClaudeSource.isAuthFailure` is 401-only (right — the token is
  valid), so the 403 fell through to the generic `HTTP 403` → `ErrorKind.SERVER` branch. The retained
  last-good snapshot, correct for every transient failure, is wrong here: an account with no windows
  has no number to be stale *from*.
- **Fixed by:** a new `ErrorKind.PLAN` (severe; title "Claude doesn't report usage on this plan — it
  needs a paid plan (Pro, Max or Team)", short "no usage on this plan"). `doFetch`: a Claude 403 whose
  body carries `oauth_not_allowed_for_organization` — or whose profile reads Free — reads the profile
  to name the plan, **clears the cached usage** (`UsageCache.clearUsage`, history untouched), stores
  `HTTP 403 · free plan` with kind PLAN, and returns "Signed in, but Claude doesn't report usage on the
  Free plan — Pro, Max or Team is needed." (which is also what a fresh Free sign-in shows on its card).
  While an account is in that state polls read the **profile instead of usage** — no 403/429 churn,
  and an upgrade is noticed the moment the profile stops saying Free. Surfaces: the main-screen notice
  offers "See Claude plans" (claude.ai/upgrade) instead of the status page and drops "try Refresh now";
  the account card says it under the chip; the notification carries a red `No usage on the Free plan`
  strip in place of the stale one (`Conditions.plan`), and the half's dot keys on it.
- **Where:** `data/ErrorKind.kt`, `data/source/ClaudePlan.kt` (new, with `isPlanRefusal`),
  `data/UsageRepository.kt` (`doFetch`, `refreshClaudePlan`), `data/UsageCache.kt` (`clearUsage`,
  `planCheckedAt`), `data/QuickLinks.kt` (`plansUrl`), `notify/Conditions.kt`, `MainActivity.kt`
  (`ErrorNotice`), `SettingsScreen.kt` (account card). Probe captures (they carry the account e-mail,
  so **not** committed): scratchpad only; the anonymised shapes are in `ClaudePlanTest`.

### CCBG-26 · Panel Scaling — a condition strip shrinks the whole expanded Duet panel, Weekly meters included
- **Status:** Fixed (2026-09-10) — option A of `design/duet-panel-fit-wireframe.html`, approved by
  Robin the same day: the panel is native RemoteViews rows (`notif_panel_duet.xml` /
  `notif_panel_single.xml`, filled by `fillPanel`), so it can only ever be full width; on the Duet a
  strip is one line of its `short` text, the cap is 1 with a "+ n more" tail, and model caps leave the
  Duet panel. `DuetTest` updated (308 green) · **verified on the Fold 7, 2026-09-11**: with the
  `Free: Stale — nothing since 4:39 pm` strip up, the strip and both Weekly rows drew at the header
  bars' full width (`design/research/2026-09-11-free-plan/notif-strip-full-width.png`).
- **Severity:** Medium (the Weekly meters — the panel's reason to exist — become ~60% size and
  narrower than the header bars whenever a strip is up; it is also the state in the README's,
  the User Guide's and the brochure's expanded-notification screenshot)
- **Symptom:** **Reported by Robin, 2026-09-10**, from the shipped v1.6 screenshot
  `release/docs/src/shots/v16-notif-expanded.png`: with two strips up (Product: Sign-in stopped
  working · Product: Usage data is stale) the strips and both Weekly rows are drawn at about 85%
  of the header bars' width, with correspondingly smaller text. Without a strip the same rows are
  full width. The device pass already had it unnoticed: `notif-5-second-signin-expanded.png`
  (one strip, three rows) is at 0.89×.
- **Cause:** `drawPanel` renders the strips and rows as one bitmap at a nominal 340 dp width and
  whatever height the content needs; `notif_duet_expanded.xml` shows it in an `ImageView` with
  `adjustViewBounds` + `fitStart`. Android caps the expanded custom view, so when the bitmap is
  taller than the room left under the two header blocks (~136 dp on the Fold 7, ~120 on stock)
  the `ImageView` scales it down uniformly to fit the height and the width follows. Two things
  compound it: the CCRM-62 (Duet Notification) height table priced a strip at 44–59 dp (title
  only / one-line sub) but `drawPanel` wraps the detail to two lines, so a real strip is 75 dp;
  and the bar budget (`4 − strips`) still draws both Weekly rows beside two strips although the
  same table said "at 2 strips the panel is full, no bar fits". Nothing measures the height, so
  nothing gives way. The single layout (`notif_big_number_expanded.xml`) has the same bitmap and
  the same `fitStart`, and overflows at two two-line strips plus its 71 dp Weekly row.
- **Where:** `notify/PinnedNotification.kt` (`drawPanel`, `PANEL_WIDTH_DP`, the Duet
  `barBudget`), `res/layout/notif_duet_expanded.xml` and `notif_big_number_expanded.xml` (the
  panel `ImageView`), `notify/Duet.kt` (`maxStrips`), `notify/Conditions.kt` (`MAX_STRIPS`).
- **Fix, proposed:** render the panel as native RemoteViews rows (TextViews at true sp, bar
  bitmaps in `fitXY` ImageViews — the technique the header blocks already use) so it can only
  ever be full width, and cut content to a fixed ~120 dp budget instead of scaling. What is cut
  is the decision the wireframe asks: option A keeps both Weekly rows and reduces a Duet strip to
  one line using its existing `short` text (cap 1, "+ n more" inline); option B keeps the
  two-line strip and drops Weekly rows. Model caps leave the Duet panel under either. Visible
  change to an approved layout, so it waits for the wireframe's approval.

### CCBG-24 · Duet Label Clamp — a seven-character label ellipsizes beside a three-character figure
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7): with CCBG-39 (Inner Duet Squeeze) fixed, the collapsed Duet reads "Personal" whole in Left and Used on both screens (`60`–`69-usb-*-revg.png`) — not yet in a release · **Its own symptom verified gone on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run): Left and Used now ellipsize alike — but on One UI's inner shade the collapsed half leaves one letter in either mode ("P… 88%" / "P… 12%"), which is CCBG-39 (Inner Duet Squeeze) · **Fixed 2026-09-25, pending device verification** (RUNBOOK.md Step 5 → Step 7): `Duet.labelClampDp(figureWidthDp, dotShown)` takes the 30 sp bold figure measured with `Paint.measureText` in the device font at the user's font scale, and the label gets the rest of the 156 dp half (floor 24 dp); `DuetTest` pins 54 dp → 76, "100%" ~74 dp → 56, "2%" ~32 dp → 98, the dot's 11 dp · was Open (2026-09-10) · fix scheduled in the v1.8 arc: option 1, measure-and-clamp, chosen by Robin 2026-09-25; `Duet.labelClampDp(figureWidthDp)` stays pure and tested; **wireframe rev D approved 2026-09-25** (`design/2026-09-25-widgets-reborn.html` §9a): on the Huge-number Duet row the label takes what the measured 30 sp bold figure leaves, so Left mode reads "ChatGPT 98%" in full; "100%" and "2%" drawn; a genuinely long label still ellipsizes. The same measure clamps the CCRM-80 (Number Face) label
- **Severity:** Low (the mark and the accent still identify the provider; the label only has to
  tell two accounts apart)
- **Symptom:** **Observed on the Fold 7, 2026-09-10**, during the CCRM-60/61/62 device pass
  (RUNBOOK.md Step 5), on the CCRM-62 (Duet Notification) collapsed row. With the figure at
  `2%` the first half reads `ChatGPT 2%` in full. Switch Usage display to Left and the same
  half reads `ChatG… 98%`: the label lost two characters to a one-character-wider figure. The
  wireframe's state 1 shows `ChatGPT 63%` fitting, so a three-character figure was meant to
  leave the 72 dp clamp intact. Capture: `design/research/2026-09-10-device-pass/notif-7-left-collapsed.png`.
- **Cause, probable:** `Duet.labelClampDp` only steps down (72 → 56 dp) at four characters;
  the row itself is `wrap_content` figure trailing a `0dp`-weight label, so on this device the
  30 sp bold `98%` in Samsung's font is wider than the ~50 dp the arithmetic in `Duet.kt`
  allows for, and the label column absorbs the difference and ellipsizes early.
- **Where:** `notify/Duet.kt` (`labelClampDp` and the width comment above it),
  `res/layout/notif_duet.xml` (the half's label / figure widths).
- **Fix options:** measure the figure with `Paint.measureText` at 30 sp and clamp the label to
  whatever is left, instead of a two-step table; or drop the figure to 28 sp for three
  characters. Either is a visible change to an approved layout, so the fix goes through the
  Duet wireframe first.

### CCBG-15 · Amber Ladder Blindness — the Amber theme's accent is the yellow warning rung
- **Status:** **Fixed on Android** (RUNBOOK Step 3, 2026-11-12; blocked v2.0 per Robin; rechecked on the Fold 7 2026-11-13: Amber's accent is distinct from the yellow rung on the Summary, tabs and Pace map, dark) · Amber is now `#B07D00` light / `#D9A84A` dark, off the `> 80` yellow; spec/core §5 updated (Desktop told) · **Fixed on iOS** (2026-11-12, 2020365): `ThemeColours` Amber is the same `#B07D00` / `#D9A84A` pair, render approved by Robin; no other iOS accent equals a severity colour · wireframe `design/2026-11-12-step3-fix-wireframes.html` §2, option A approved 2026-11-12 · **rechecked on the iPad 2026-11-13**: the Amber swatch in Settings measures #D9A84A (dark), the spec's iOS dark value
- **Severity:** Low (one theme, and the orange/red rungs still land)
- **Symptom:** Noticed 2026-08-21 during CCRM-50 (Weekly Flag) design. The Amber
  theme's accent pair (#F9A825 / #FDD663) is **identical** to `Palette.barColor`'s
  >80 yellow rung, so for an Amber user the first ladder step is invisible on every
  coloured surface — a bar or ring at 46% and at 84% are the same colour. The >90
  orange and ≥100 red rungs still read.
- **Where:** `Palette.barColor` vs the `Amber` entry in `Palette.options` — palette-wide,
  affecting the in-app bars, the widgets, the notification gauge and the status-bar glyph.
- **Fix options, undecided:** shift Amber's accent off the rung colour (visible change
  for Amber users, needs a wireframe per working agreement 2), or give the yellow rung a
  distinguishing shape on Amber only (inconsistent), or document it as a known trait of
  choosing Amber. Not a rider on any current work.

### CCBG-3 · Credits Visibility — credits card ignores extra-usage being switched off
- **2026-09-09:** Re-scoped to the in-app credits card — the widget credits bar is removed by CCRM-61 (Settings Diet).
- **Status:** **Fixed in code** (RUNBOOK Step 3, 2026-11-12; blocked v2.0 per Robin; Fold 7 2026-11-13: unit-tested only, the account's payload never switches extra usage off, so the card could not be seen hidden) · the parser drops credits only when the payload says `enabled: false` (`spend`) or `is_enabled: false` (`extra_usage`) **and** nothing was spent — a missing flag or real spend keeps today's reading, so the card never hides money used (`UsageParserTest`). Still unobserved on a real account
- **Severity:** Low (misleading display, no data loss) — and possibly unreachable
- **Symptom:** Suspected, not observed. The credits card renders whenever
  `limit > 0`, so an account that has *switched extra usage off* while keeping a
  non-zero monthly limit would still be shown a credits bar as though it were live.
- **Detail:** the payload carries `spend.enabled` and `extra_usage.is_enabled`, and
  `UsageParser` reads neither — see `creditsFrom()` in
  [Models.kt](app/src/main/java/com/robin/claudeusage/data/Models.kt). The render gate is
  the `limitMinor > 0` check in `MainActivity`, `UsageWidget` and `BarWidget`.
- **Why it's still open rather than fixed:** both flags read `true` on every account we
  can see, so the disabled-with-a-limit state has never been observed. Gating on a flag
  whose behaviour we can't verify risks hiding the card from people who should see it —
  the worse failure. Fix it when someone can actually produce the state.
- **Fix when confirmed:** treat `enabled == false` as "no credits" in `SpendCredits`, and
  add a `UsageParserTest` case with the real payload for that state.

---

## Fixed

### CCBG-22 · Credits Rows For All — "Usage credits" lists a toggle for every account, not only those with credits
- **Status:** Fixed (2026-09-11) · unit tests unchanged (the fix is one `filter` inside a
  composable; the predicate it filters on is the same `isReportable` read the section gate
  already used, so a test would only restate the line) — **not yet seen on a device**:
  confirming it means opening Settings → More on the Fold 7 and finding no "Show for ChatGPT"
  row under Usage credits.
- **Severity:** Low (a row too many; nothing wrong is shown on a card)
- **Symptom:** **Observed on the Fold 7, 2026-09-10**, during the Step 5 device pass, Settings →
  More. The Usage credits card's own explainer says the section "only appears for accounts that
  actually have a credit budget", yet it lists **Show for Pro, Teams, Product and ChatGPT** — all
  four accounts, including the ChatGPT Plus account, which has no credit budget. The
  settings-diet wireframe draws one row, "Show for Personal", with the note "(only if an account
  reports credits)". Capture: `design/research/2026-09-10-device-pass/settings-more-410.png`.
- **Cause:** `SettingsScreen.kt` gates the **section** on
  `profiles.any { credits?.isReportable == true }` and then loops `for (profile in profiles)`
  regardless. CCRM-61 (Settings Diet) Step 2 moved the card into the More tab and made the
  section conditional but kept the unconditional loop.
- **Where:** [SettingsScreen.kt](app/src/main/java/com/robin/claudeusage/SettingsScreen.kt),
  the `creditProfiles` / `pollingUpdatesCredits` block (the old `showCredits` flag).
- **Fixed by** deriving the list once and letting it drive both halves: `showCredits` (a
  `Boolean` from `profiles.any { … }`) becomes `creditProfiles` (a `List<Profile>` from
  `profiles.filter { … }`), remembered on the same `namesTick` key; the section renders when it
  is non-empty and the row loop runs over it. One list means the gate and the rows can no longer
  disagree, which is what the defect was.
- **Deliberately unchanged:** the row keeps its label — `"Show for ${labels.getValue(profile)}"` —
  even when one account is left, because two Claude plans can both report credits and the header
  alone would not say which. The explainer copy was already correct and is untouched.

### CCBG-21 · Zero-Point Shading — a 5-hour chart at 0% paints the whole above-pace region red
- **Status:** Fixed (2026-09-11) · unit-tested (three cases in `SparkGeometryTest`; 313 → 316
  green) — **not yet seen on a device**: confirming it means the ChatGPT tab's 5-hour chart at
  0% on the Fold 7, which is where it was found.
- **Severity:** Low (a wash, not a wrong number; but it is the exact state the code comment says
  the wash must not appear in)
- **Symptom:** **Observed on the Fold 7, 2026-09-10**, during the Step 5 device pass, on the
  ChatGPT tab (cover and inner screen). The 5-hour window at **0%** with a single sample at the
  start of the window draws the full triangle above the even-pace line in the red wash, with the
  caption reading "5 points below even pace" and later "On even pace". The Pro tab's 5-hour chart
  at 11% below pace shows no wash. Robin asked for it filed. Captures:
  `design/research/2026-09-10-device-pass/app-2b-chatgpt-room-dark-410.png` and
  `app-2-chatgpt-room-dark-750.png`.
- **Cause, probable:** `Sparkline.kt` draws the wash when `atOrAbovePace`; at the first sample
  of a fresh window the observed 0% equals the even-pace 0%, so "at pace" is true and the wash
  arrives on the safest state there is — the case the comment above the `if` says it was made
  to avoid. Pre-dates this arc (CCRM-43 (Bar Pace Marks) / CCRM-20 (Wide Chart) era); the
  ChatGPT account's fresh window made it visible.
- **Where:** [Sparkline.kt](app/src/main/java/com/robin/claudeusage/ui/Sparkline.kt)
  (`abovePaceWash`, and `showPaceWash` — the renamed `atOrAbovePace`, whose "at or" no longer
  applies — where the wash is drawn),
  [SparkGeometryTest.kt](app/src/test/java/com/robin/claudeusage/ui/SparkGeometryTest.kt).
- **Fixed by** making the gate strict and expressing it through `PACE_DEAD_ZONE` itself, in a
  new pure `abovePaceWash(percent, pacePercent)` beside `evenPacePercent` — `percent >
  pacePercent + PACE_DEAD_ZONE`, which is the *identical* comparison `BarGeometry.redSegment`
  and `RingGeometry.redSegment` make. Both of those document themselves as "the identical
  comparison the chart wash makes"; they were wrong by two dead-zone widths, and the wash is now
  what they say it is. It also agrees with the caption ladder directly beneath the chart
  (`pacePhrase`, same constant), so "On even pace" can no longer come with a red field behind it.
  The `clipPath(abovePace)` area fill is geometry rather than the wash and is untouched.
- **Tested through the constant, not a literal** (the `BarGeometryTest` / `RingGeometryTest`
  pattern, so the three surfaces cannot drift apart): 0% at pace 0 → no wash; exactly
  `+PACE_DEAD_ZONE` → no wash; `+PACE_DEAD_ZONE + 0.01` → wash; below the line → no wash.


### CCBG-20 · Pinned Identity Loss — the Progress-bar style names no account when collapsed
- **Status:** Fixed by removal (2026-09-09) — CCRM-61 (Settings Diet) deleted the Progress-bar style; Huge number is the only style.
- **Severity:** Medium (the collapsed row is the always-visible one, and with four accounts
  across two providers it does not say which account it is reporting)
- **Symptom:** **Observed on the Fold 7, 2026-09-06**, during the CCRM-56 (Provider Identity)
  device pass, with the pinned notification pointed at the ChatGPT account. Under the
  **Progress bar** style the collapsed row reads only `9% · resets in 6m` — neither the
  account label nor the window name appears. The other three styles all lead with
  `ChatGPT · 5-hour window`. Expanding the notification recovers the identity, so the loss is
  collapsed-only.
- **Cause:** in `PinnedNotification`, `title` is `"$pctShort · $resetShort"` for this style
  alone, because `setProgress()` occupies a row and the shade drops the content-text line
  when collapsed — so the title is made to carry the number *and* the reset. The identity is
  then put on `baseText` (`"$label · $headlineName"`), which is exactly the line the same
  comment acknowledges the shade drops. The identity therefore has no collapsed slot at all.
  A second path makes it worse: `collapsedText` gives its one line to the highest-priority
  strip when one exists and only falls back to `baseText` otherwise, so even where the line
  does survive, any live alert displaces the identity.
- **Why it did not show before:** with a single Claude account `9% · resets in 6m` was
  unambiguous. It became a defect when accounts multiplied (CCRM-6 (Multi-Account)) and again
  when providers did (CCRM-53 (Provider Model)). Pre-dates this arc; the provider-mark
  question in CCRM-54 (ChatGPT Account) surfaced it.
- **Where:** `notify/PinnedNotification.kt` — the `title` / `baseText` / `collapsedText` block
  (the `progress` branch), and the `"progress"` arm of the style `when`.
- **Fix options, undecided:** shorten the title to `"$label · $pctShort"` and let the reset go
  to the dropped line (the reset is also in the expanded panel); or give this style a custom
  RemoteViews row like `big` has, which would also give it the provider mark and close the
  build note in CCRM-54's status at the same time. Either is a visible change and needs a
  wireframe per working agreement 2.

### CCBG-19 · Fixture Unreachable — the debug faces activity cannot coexist with the install it must be compared against
- **Status:** Won't fix (2026-09-09) — superseded: CCRM-61 (Settings Diet) deleted the debug faces harness with the widgets.
- **Severity:** Medium (no wrong number ships, but it guarantees a class of visual state
  is never observed — the exact failure CCRM-15 (Above-Pace Verification) exists to remember)
- **Symptom:** **Found during the CCRM-56 (Provider Identity) device pass, 2026-09-06.**
  CCRM-56's own device-pass bullet asks for "a Claude account with the 7-day card hidden
  (simulate with a fixture in the debug faces activity)", and CCRM-54 (ChatGPT Account) asks
  for "a Ring widget on the absent window". Both are reachable only through
  `DebugFacesActivity`. RUNBOOK.md Step 5 mandates the opposite build: release-signed,
  installed **over the live install**. The two cannot both be satisfied on one phone, so
  both states went unobserved.
- **Cause:** `DebugFacesActivity` lives in the `debug` source set
  (`app/src/debug/java/com/robin/claudeusage/debug/DebugFacesActivity.kt`) and
  `app/build.gradle.kts` declares **no `applicationIdSuffix`** for the debug build type —
  its `buildTypes` block configures `release` only. Debug and release therefore share
  `applicationId com.robin.claudeusage` while being signed by different keys, so installing
  one uninstalls the other. On this device that would destroy four live accounts, their
  tokens, a year of history, the placed tiles and the widget bindings.
- **Second half:** the absent-window states are not reachable from live data either. The
  sentence only renders when a payload arrived and omitted that window
  (`absentWindowMessage`, `WidgetFace.kt:166`), and all four accounts on the device — the
  three Claude ones and ChatGPT `p5` — report both windows. The fixture is the only path.
- **Where:** `app/build.gradle.kts` `buildTypes` (no debug suffix);
  `app/src/debug/AndroidManifest.xml`; the device-pass bullets of CCRM-56 (Provider
  Identity) and CCRM-54 (ChatGPT Account).
- **Fix options, undecided:** add `debug { applicationIdSuffix = ".debug" }` so the harness
  installs alongside the real app (widget/tile component names shift for debug only; the
  release `applicationId` is untouched, so CLAUDE.md's package rule is not engaged) — or
  move the faces harness behind a hidden gesture in the release build, or accept a
  second device. Until one lands, every widget face state that needs a fixture is
  permanently unobservable on the phone the app actually runs on.

### CCBG-23 · Mark Size Mismatch — the Claude mark renders larger than the ChatGPT mark
- **Status:** Fixed (2026-09-10) — scaled the ChatGPT blossom 1.35x about its own centre inside
  the shared 24x24 viewport so its ink extent optically matches the Claude sunburst's.
- **Severity:** Low (cosmetic, but it is on every surface: top bar, tab strip, Settings chips,
  notification halves and headers)
- **Symptom:** **Noticed by Robin on the Fold 7, 2026-09-10**, during the Step 5 device pass,
  first on the pinned notification and then everywhere the two `ProviderMark`s sit side by side:
  the Claude sunburst reads visibly bigger than the OpenAI blossom at the same nominal size.
  `uiautomator` confirms both marks occupy identical 53 px boxes (20 dp) in the top bar, so the
  difference is inside the vectors, not the layout.
- **Cause:** `ic_provider_claude.xml` fills its viewport to the edge while
  `ic_provider_chatgpt.xml` carries internal padding (the blossom's bounding box is smaller than
  its viewport), so at equal box sizes the Claude glyph has more ink. Pre-dates this arc; CCRM-56
  (Provider Identity) introduced both vectors.
- **Measured:** rasterised both vectors (Chrome headless, 1000 px per 24-unit viewport) and took
  the ink bounding box. The sunburst's spikes touch all four edges — 100% x 100% of the
  viewport. The blossom's ink filled only 69.4% x 68.8%.
- **Fixed by** scaling only `ic_provider_chatgpt.xml`: added `android:scaleX`/`scaleY="1.35"`
  with `android:pivotX="10.005"` `android:pivotY="10.0"` (the original artwork's own centre) to
  the vector's existing `<group>`, leaving `translateX`/`translateY` and the path data verbatim.
  1.35x lands the blossom's ink at 93.8% x 92.8% of its viewport — inside a deliberately-chosen
  92-95% target band rather than 100%, because a solid blossom reads *larger* than a spiky
  sunburst at an equal bounding box (the spikes are mostly negative space), so equal optical
  weight needs a slightly smaller box than the sunburst's. The vector's `android:width`/`height`
  and `viewportWidth`/`viewportHeight` are unchanged, so intrinsic size — and every consumer that
  sizes off it — is unaffected.
- **Checked:** `ui/ProviderMark.kt` (Compose `Image` with an explicit `Modifier.size`),
  `notify/PinnedNotification.kt` (`RemoteViews.setImageViewResource` into a fixed 14dp `ImageView`
  in `notif_duet.xml`/`notif_duet_expanded.xml`/`notif_big_number.xml`/`notif_big_number_expanded.xml`)
  — both size the drawable to a fixed box regardless of intrinsic size, so nothing else needed to
  change. `ui/UsageIcon.kt` does not reference either provider mark. `ic_provider_gemini.xml` (the
  Gemini spark) fills 99.8% x 99.9% of its viewport already — left alone, per the fix options.
  The launcher icon vectors (`ic_launcher_*`) were not touched; they have their own geometry.
- **Where:** `res/drawable/ic_provider_chatgpt.xml` (only file changed);
  comparison render at `design/research/2026-09-10-device-pass/mark-balance-before-after.png`.

### CCBG-25 · Idle Reset Silence — a reset ping never fires while the account is idle across the reset
- **Status:** Fixed (2026-09-10) — an idle poll with no window now rolls the window over on
  the stored key, pings once, and clears it · unit-tested (`ResetRolloverTest`, 11 cases; 308
  green) · **not yet verified on a device** — confirming it means letting a 5h window expire
  unused on the Fold 7 with the ping set to Always and watching `reset_alerts` fire.
- **Severity:** Medium (the reset ping is the one standalone notification left after CCRM-61
  (Settings Diet), and its headline case — you hit the limit, stop, and wait for the window to
  come back — is exactly the case that stays silent)
- **Symptom:** **Observed on the Fold 7, 2026-09-10**, during the CCRM-60/61/62 device pass
  (RUNBOOK.md Step 5). Pro's 5h reset ping was set to **Always** at 08:20; its 5-hour window
  reset at 10:00; polls ran every 15 minutes on mobile data through 11:30. No notification was
  posted on `reset_alerts` (`dumpsys notification` lists only the pinned one; the channel exists
  and is enabled). At 11:31 the Pro card read `0% used · Starts when a message is sent`.
- **Cause:** `Alerts.checkReset` opens with `val key = window?.resetsAt?.toEpochMilli() ?: return`.
  After a 5-hour window expires with no new message, the Claude usage payload reports **no active
  session window**, so `resetsAt` is null and the function returns before the rollover test
  (`lastSeen != 0 && !sameWindow(lastSeen, key)`). The rollover is only noticed on the first poll
  of the *next* window — i.e. after the user has already sent a message — and the ping then says
  "Usage is back at 3%", late and pointless. There is no alarm-based scheduler; the ping rides on
  the poll. Pre-dates this arc (the guard is from the CCBG-4 (Alert Dedup) era) but was masked
  while threshold and pace alerts existed.
- **Fixed by** the plan the entry already named, with the decision lifted out of Android so it
  can be tested: `ResetRollover.decide(...)` is a pure function — the pattern `notify/Duet.kt`
  already uses — and `Alerts.checkReset` is now only the plumbing that reads the prefs, writes
  back what the decision returns, and posts.
  - The **idle arm**: `windowKey == null` with a stored `lastSeenKey` whose instant has passed
    is the rollover. It records the closed window to `SessionLog` with the stored peak exactly
    as the live arm does, pings under the same Always / If busy rule, and then **clears** the
    stored key and peak — so it fires once and the next real window starts clean.
  - The idle ping's body is **"Usage is back at 0%."** with **no "Next reset …" clause**: with
    no window there is no instant to name (the next one starts when a message is sent), and a
    guess would be a lie. The title keeps the tight-surface `"5h reset"` / `"Weekly reset"`.
  - **Silent cases kept silent:** a fresh install (`lastSeenKey == 0`) and a stored key still in
    the future — a payload that drops the window transiently before the reset — return no ping,
    no log, and write nothing back, so neither the key nor the peak is disturbed.
  - The **live-window arm is unchanged** byte for byte, including the CCBG-4 (Alert Dedup)
    proximity test, the peak accumulation, and the "Next reset …" clause. Weekly is unaffected
    in practice — it always carries a `resets_at` — but it goes through the same code and has
    its own test.
  - `evaluate` already passed a null window straight through, and `resetTimeout(null)` already
    fell back to its 60-minute floor, so neither needed changing.
- **Where:** [ResetRollover.kt](app/src/main/java/com/robin/claudeusage/alerts/ResetRollover.kt)
  (new — the whole decision),
  [Alerts.kt](app/src/main/java/com/robin/claudeusage/alerts/Alerts.kt) (`checkReset`, now thin),
  [ResetRolloverTest.kt](app/src/test/java/com/robin/claudeusage/alerts/ResetRolloverTest.kt).

### CCBG-16 · Stale Strip Label — a folded event keeps the account name it fired under
- **2026-09-09:** Moot — the fold machinery this fixed is removed by CCRM-61 (Settings Diet); the fix was never device-verified.
- **Status:** Fixed (2026-08-27) · unit-tested (`StripRulesTest`, 4 cases; 255 green) ·
  **not yet verified on a device** — confirming it means renaming an account on the Fold 7
  while one of its strips is still in the panel, and watching the strip follow.
- **Severity:** Low (cosmetic; the numbers and the routing are right)
- **Symptom:** **Observed on the Fold 7, 2026-08-21**, during the CCRM-6 (Multi-Account)
  device pass. The pinned panel's header read `Personal · 5-hour window` while the folded
  event strip below it read **`Pro: 7-day window will run out early`** — "Pro" being what
  that same account was called when the event fired, minutes earlier. Both the collapsed
  row and the expanded panel show the old name.
- **Cause:** `UsageCache.FoldedEvent` stores `title` and `detail` as **finished text**,
  composed at fire time by the alert copy (`"$label: $windowLabel window will run out
  early"`). A rename updates the registry, so every *live* read of `profileLabel` follows
  it — but the strings already sitting in the `foldedEvents` pref are frozen. The strip is
  not re-derived, so it cannot follow.
- **Where:** `Alerts.foldEvent` / `UsageCache.FoldedEvent` (the store), rendered by
  `Conditions.panelFor`. Note this is **not** the CCRM-6 label-prefix path
  (`Condition.labelled`), which reads `cache.profileLabel` live and is correct — the two
  look identical in the panel, which is what makes this confusing to read.
- **Pre-dates CCRM-6**, which is why it is filed separately: the frozen-text design came in
  with CCRM-44 (One Surface). But CCRM-6 made renaming a one-tap action on the account card
  and gave accounts default names people will want to change, so a state that was
  near-unreachable is now easy to hit.
- **Fixed by option A — the profile key travels with the event, the name is composed at
  draw time.** Chosen over re-titling stored events on rename (which has to string-match
  the old label out of the middle of a finished sentence — and the old label is the very
  thing the rename destroys) and over accepting it (events are short-lived, but CCRM-6
  (Multi-Account) made renaming a one-tap action, so the window is easy to hit).
  - `UsageCache.FoldedEvent` gains **`profileKey`**, and `title` is now the alert sentence
    **without** the account-name prefix. The alert copy in `Alerts` composes unprefixed
    titles; the **standalone notification path prefixes them at post time**, where nothing
    else names the account, so that copy is byte-identical to before.
  - The composition rule is a pure function, `StripRules.stripTitle`, beside the two rules
    CCBG-17 (Strip Revocation) and CCBG-18 (Strip Lifetime Stamp) already keep there — the
    same reason: it is the part that can be wrong. `Conditions.panelFor` calls it with the
    live `profileLabel` of the owning profile, giving events the identical `"label: title"`
    shape `Condition.labelled` gives the live fault strips.
  - **No migration.** `profileKey` doubles as the record's version marker: absent means the
    title is pre-fix finished text, drawn as it stands rather than prefixed twice, and it
    ages out through `alertLifetime` within one lifetime at most.
- **Deliberately unchanged:** the shown profile's own event strips still carry their account
  name, so a single-account panel reads exactly as it did — this fix restores an approved
  design rather than changing one. Whether that prefix should be *dropped* for the shown
  profile, to match its unprefixed fault strips and the header that already names it, is a
  visible change and therefore a separate, wireframe-gated call.
- **Where:** [UsageCache.kt](app/src/main/java/com/robin/claudeusage/data/UsageCache.kt)
  (`FoldedEvent` + its JSON),
  [StripRules.kt](app/src/main/java/com/robin/claudeusage/notify/StripRules.kt)
  (`stripTitle`),
  [Conditions.kt](app/src/main/java/com/robin/claudeusage/notify/Conditions.kt)
  (`panelFor`), [Alerts.kt](app/src/main/java/com/robin/claudeusage/alerts/Alerts.kt)
  (unprefixed copy, `foldEvent` stores the key).

### CCBG-18 · Strip Lifetime Stamp — "keep alerts for" is frozen at fire time and never re-read
- **2026-09-09:** Moot — the fold machinery this fixed is removed by CCRM-61 (Settings Diet); the fix was never device-verified.
- **Status:** Fixed (2026-08-26) · unit-tested (`StripRulesTest`); **not yet verified on
  a device** — the reported strips were stamped days out under `auto`, so confirming the
  fix means watching a fresh strip leave on time on the Fold 7.
- **Severity:** Medium (an alert the user has time-limited stays on screen for days)
- **Symptom:** **Observed on the Fold 7, 2026-08-26.** "Keep alerts in the shade for" is
  set to **15m**, yet two pace strips — `Product: 7-day window will run out early` and
  `Pro: 7-day window will run out early` — had been sitting in the pinned panel far
  longer than that, and were still there. Nothing the user can do in Settings shifts them.
- **Cause:** `FoldedEvent.expiresAt` is computed **once**, at fold time, from whatever
  `alertLifetime()` read at that moment (`Alerts.eventTimeout`). The store is then pruned
  against that frozen stamp (`UsageCache.foldedEvents`). Changing the chip afterwards
  changes nothing for events already folded. The setting reads like a display rule — "keep
  alerts in the shade for this long" — but behaves like a one-time stamp.
  The default is `auto`, and under `auto` a 7-day-window event is stamped to live **until
  that window resets**. So the strips the user was looking at were folded under `auto`,
  given a multi-day expiry, and are unreachable by the 15m they later chose.
- **Second half of the same defect:** expiry is only pruned **lazily, on read**, and
  nothing schedules a redraw when a strip is due to go. The panel re-renders on a poll
  (`UsageRepository`), at the end of `Alerts.evaluate`, or on a Settings change — so even a
  correctly-stamped 15m strip survives until the next poll, up to a further 15 minutes.
- **Where:** `Alerts.eventTimeout` / `Alerts.foldEvent` (the stamp),
  `UsageCache.foldedEvents` (the prune), `PinnedNotification.update` (no expiry alarm).
- **Fixed by** making the lifetime a **read-time** rule. `foldedEvents` computes an effective
  expiry of `min(stamped expiresAt, firedAt + alertLifetime)` — it can only ever *shorten*,
  so `auto` keeps the stamped window-reset ceiling and the deliberate 30-minute reset strip
  (`RESET_STRIP_MS`) is never *extended* by a longer chip. Persistent pruning still uses
  the hard stamp, so flipping back to `auto` doesn't find the events deleted. Then arm a
  one-shot alarm at the earliest live strip's effective expiry so it actually leaves on
  time rather than at the next poll.
- **Related:** [CCBG-17](#ccbg-17--strip-revocation--turning-an-alert-off-doesn-t-retract-strips-already-folded),
  found in the same session and the same store; both are consequences of CCRM-44
  (One Surface) treating a folded strip as a finished artefact rather than a live
  derivation. Same root as CCBG-16 (Stale Strip Label).

### CCBG-17 · Strip Revocation — turning an alert off doesn't retract strips already folded
- **2026-09-09:** Moot — the fold machinery this fixed is removed by CCRM-61 (Settings Diet); the fix was never device-verified.
- **Status:** Fixed (2026-08-26) · unit-tested (`StripRulesTest`); **not yet verified on
  a device**.
- **Severity:** Medium (the app shows alerts the user has explicitly switched off)
- **Symptom:** **Observed on the Fold 7, 2026-08-26.** Every notification toggle off —
  "Pace alerts" off, its three milestones off, Personal/Work/Product alerts all off, only
  the always-on notification on — and the pinned panel still showed two pace alerts:
  `Product: 7-day window will run out early` and `Pro: 7-day window will run out early`.
- **Cause:** with the pinned notification on, `Conditions.foldedInto` is true and alerts
  are written to the `foldedEvents` pref instead of being posted (`Alerts.foldEvent`). The
  panel then re-renders them from that store on every draw (`Conditions.panelFor`). They
  are not notifications; they are persisted records of past ones.
  *Generation* is gated correctly — `Alerts.evaluate` checks `paceAlertsEnabled()` before
  `checkPace` and returns early on `!profileAlertsEnabled(profile)` — so no new strips are
  being made. But `setPaceAlertsEnabled` / `setProfileAlertsEnabled` only write a boolean.
  Nothing clears the store, and nothing consults those toggles at draw time, so strips
  folded while a toggle was on outlive it — for as long as CCBG-18 (Strip Lifetime Stamp)
  lets them, which under `auto` on a 7-day window is days.
- **Applies to every folded kind**, not just pace: threshold strips survive their
  thresholds being deselected, reset strips survive their ping mode going to Off, and any
  profile's strips survive that profile's alerts being switched off.
- **Where:** `Conditions.panelFor` (draws unconditionally from the store),
  `UsageCache.setPaceAlertsEnabled` / `setProfileAlertsEnabled` (write-and-forget).
- **Fixed by** filtering at **draw** time, not only at fire time. `panelFor` drops an event whose
  governing toggle is now off — `pace.*` under `paceAlertsEnabled()`, `reset.<window>`
  under that window's ping mode, `sessionAlert`/`weeklyAlert`/`modelAlert.*` under a
  non-empty threshold set, and everything under the owning profile's
  `profileAlertsEnabled`. Clearing the store on toggle-off would work too, but filtering is
  reversible: switch a toggle back on and a still-live strip returns, which is what a
  toggle should mean. Which *threshold* fired isn't recorded on the event, so a strip for a
  single deselected rung is only caught when the whole set empties — the honest limit of
  this fix, and not worth widening the stored record for.
- **Related:** [CCBG-18](#ccbg-18--strip-lifetime-stamp--keep-alerts-for-is-frozen-at-fire-time-and-never-re-read).
- **Also changed:** every alert control in Settings' Notifications card now redraws the
  pinned panel on change (`refreshPanel()` / the two segmented rows), the way the theme
  swatches were taught to by CCBG-14 (Stale Notification Theme). Without it both fixes were
  correct but invisible until the next poll.
- **Where the rules live now:** `notify/StripRules.kt` — the lifetime arithmetic and the
  kind-to-toggle mapping as pure functions, apart from the preference reads in `Conditions`
  and `UsageCache`, following the `Projection.paceStep` split. `Alerts.eventTimeout` shares
  the same lifetime table, so a standalone notification's `setTimeoutAfter` and a folded
  strip can never disagree about what "15m" means.

### CCBG-14 · Stale Notification Theme — theme colour changes don't reach the pinned notification until the next poll
- **Status:** Fixed (2026-08-21) · **verified live on the Fold 7 the same day, v1.3
  build**: tapping the Blue swatch repainted the status-bar glyph's pace line to the
  Blue theme's spring-green partner within a second, and tapping Claude Orange flipped
  it straight back — no poll either way. (The same moment verified the ladder override
  live: the 5-hour had just crossed 80, and the fill stayed ladder-yellow through both
  theme changes, exactly as CCRM-49 (Glyph Legibility) specifies.)
- **Severity:** Low (cosmetic staleness, self-heals on the next poll)
- **Symptom:** Observed on the Fold 7, 2026-08-21, during CCRM-50 (Weekly Flag)
  verification. Picking a new theme colour in Settings recolours the app and the
  widgets immediately (`refreshWidgets()`), but the pinned notification — its gauge,
  bars and the CCRM-49 (Glyph Legibility) status-bar glyph — keeps the old theme until
  the next poll redraws it, up to 15 minutes later.
- **Where:** the theme-swatch `onClick` in `SettingsScreen` called
  `setThemeColorName` + `refreshWidgets()` but not `refreshPinned()`, which the
  status-bar icon style chips right next to it already call.
- **Fix:** add `refreshPinned()` alongside `refreshWidgets()` in the swatch click.

### CCBG-13 · Light Status Bar — status-bar icons stay white on the light theme's pale background
- **Status:** Fixed (2026-08-19) · **verified on the Fold 7, 2026-08-21** — system set to
  light mode, app open: dark clock and dark system icons on the pale bar, main screen.
  (The same pass verified CCRM-49/CCRM-50's light-mode icon rendering — light accent
  fill, the darker light-mode pace partner, light yellow flag dot — all sampled exact.)
- **Severity:** Low (poor contrast, nothing wrong with the data)
- **Symptom:** Observed on the Fold 7 (outer screen), 2026-08-18, during the release
  device pass. With the device in light theme, the app's screens draw their pale
  background edge-to-edge but the system status bar keeps **white** clock and icons,
  so the top row is white-on-pink and barely legible. Dark theme is fine (white on
  dark). The launcher and other apps flip to dark status-bar icons in light mode,
  so this is ours: the activity never sets `isAppearanceLightStatusBars` (or the
  windowLightStatusBar theme attribute) for the light palette.
- **Where:** every in-app screen — main, Settings, guide (screenshots from the
  2026-08-18 pass: main and Settings both show it).
- **Fix — one theme attribute, not code.** `android:windowLightStatusBar = true` in
  `values/themes.xml`; `values-night` keeps the platform default (light icons on
  dark). Both activities inherit `Theme.ClaudeUsage` from the manifest's application
  entry, so MainActivity and WidgetConfigActivity are covered in one place, with no
  per-activity code and nothing for a future activity to forget. When CCRM-29
  (Display Mode) adds the in-app light/dark override it must also set
  `isAppearanceLightStatusBars` programmatically from the *resolved* mode — a forced
  theme diverges from the system theme the XML attribute follows.

### CCBG-12 · Status Icon Swap — a second notification replaces the live meter with the app icon
- **2026-09-09:** Superseded in part — every standalone alert except the reset ping is removed by CCRM-61 (Settings Diet); a reset ping still posts as a second notification, by decision.
- **Status:** Fixed (built 2026-08-14 · verified on the Fold 7 by the user, 2026-08-18,
  release-signed build, two-notification state exercised)
- **Severity:** Medium (misleading display — the status bar shows a percentage that
  isn't the user's)
- **Symptom:** Observed on the Fold 7, 2026-08-14, by the user. While the CCRM-17
  (Window Pings) pinned notification is the app's *only* notification, the status bar
  carries the live meter drawn by `UsageIcon`. The moment a second notification from
  the app exists — a sign-in expiry warning, a pace alert, an update notice — the
  status-bar icon becomes the launcher icon instead. That icon is the CCRM-42 (App Icon)
  reset ring, whose arc sweeps 260° ≈ **72%**, so a user at 9% reads their status bar
  as nearly three-quarters spent. The alert itself may be hours old and long since
  irrelevant; the wrong reading persists for as long as it sits in the shade.
- **Cause — the OS discards every small icon we set.** With two or more ungrouped
  notifications from one package, the system creates its own summary record
  (`flags=…GROUP_SUMMARY|AUTOGROUP_SUMMARY`) and gives it `mipmap/ic_launcher`; the
  status-bar slot follows that summary, not any notification we posted. Confirmed on
  device: the app's live record carries `icon=Icon(typ=RESOURCE pkg=com.robin.claudeusage
  id=0x7f0b0000)`, which `aapt2` resolves to `mipmap/ic_launcher`. So neither the
  `IconCompat.createWithBitmap` meter in
  [PinnedNotification.kt](app/src/main/java/com/robin/claudeusage/notify/PinnedNotification.kt)
  nor the `R.drawable.ic_stat_bars` on the alerts in
  [Alerts.kt](app/src/main/java/com/robin/claudeusage/alerts/Alerts.kt) is consulted —
  changing either one fixes nothing.
- **It triggers at two notifications, not four.** AOSP's autogroup threshold is 4;
  One UI 8 / Android 16 aggregates at 2. A single lingering sign-in-expiry alert is
  therefore enough to hold the status bar wrong all day.
- **Verified fix — post our own group summary.** Measured with a standalone probe app
  built for this (`com.robin.iconprobe`, since a debug build of this app would have
  replaced the user's install), using three shapes readable at 24 dp: launcher =
  triangle, alert = square, ongoing = ring bitmap. Ongoing alone → ring. Ongoing + 1
  alert → triangle. Ongoing + 3 alerts → triangle. Ongoing + 3 alerts **with our own
  summary** → ring. A summary we post is `GROUP_SUMMARY` *without* `AUTOGROUP_SUMMARY`,
  which suppresses the system's and hands the slot back to our bitmap.
- **The cost, which is what needs deciding.** Grouping takes the pinned notification out
  of the top-level shade. With children present, One UI collapses the app to one row
  showing the *newest child* plus a count badge, and the meter row is only visible once
  expanded — this held whether the summary was separate or the pinned notification
  itself. A summary with no children renders as a normal row, so the cost lands only
  while an alert is pending, which is exactly when today's behaviour is already wrong.
  Pairing the fix with `setTimeoutAfter` on alerts shrinks that window.
- **Built — the one-notification path, plus the icon.** Four parts:
  1. **Icon** — `ic_launcher_foreground.xml` / `ic_launcher_monochrome.xml` go from a 260°
     arc to a closed ring with a filled bore dot (option B). A closed ring has no origin
     and the filled bore inverts the meter's empty one, so the mark can't be read as a
     percentage at any fill. Revises CCRM-42 (App Icon).
  2. **Conditions folded** — new `notify/Conditions.kt` derives the sign-in-expiry and
     stale-data conditions as data. `Alerts` stops posting them *only* when the pinned
     notification is on **and** showing that profile (`Conditions.foldedInto`); otherwise
     they post exactly as before, since folding into a surface that isn't there would
     delete them. The panel draws them as tinted strips above the bars; the collapsed row
     shows the condition in place of the reset line; a stale reading fades its number and
     bar in the `big` style.
  3. **Event timeout** — `alertLifetime` preference (15m / 30m / 1h / auto, default auto)
     plus `Alerts.eventTimeout`, applied to reset, threshold and pace alerts.
  4. **Type scale** — alerts previously rendered at the platform's 14 sp beside the pinned
     notification's 13/12 sp custom view. New `notif_alert.xml` /
     `notif_alert_expanded.xml` match it, used only while the pinned notification is on
     and set to `big` — the other styles use platform sizes, so alerts do too.
- **Deliberately not done:** the update notice keeps no timeout. It posts "once per version,
  ever", so expiring it would silently demote that to "once per version, for an hour, then
  never". Giving it one needs the CCRM-28 (Update Check) gate to re-post on a later check.
- **Residual, by design:** re-auth and window-not-started still post, so the swap still
  happens while either is live. With the icon no longer reading as a gauge that is a
  cosmetic swap rather than a misleading one.
- **Wireframes** per working agreement 2 — approved before build:
  `design/notification-grouping-wireframe.html` (own the group) and
  `design/notification-one-surface-wireframe.html` (fold conditions into the pinned
  panel, time out events — the approved one), and `design/app-icon-options-wireframe.html`
  for the icon, where option B was chosen.
- **Decided so far (2026-08-14), on the one-notification path:** the collapsed row drops the
  reset line while a condition is live (reset stays in the expanded panel); the event timeout
  becomes a setting — 15m / 30m / 1h / Auto, defaulting to Auto, where Auto means "until the
  window the alert is about resets"; the condition strip borrows the panel's existing type
  scale (13.5 dp label, 12 dp sub) and separates itself with a 13%-alpha tint rather than a
  border.
- **Why the icon change earns its blast radius:** it is what makes the swap *misleading*
  rather than merely wrong, and it holds whichever notification approach is in play — so a
  future OS change that reintroduces the swap costs a cosmetic icon, not a false reading.
- **Note on the alternative's coverage:** folding cannot cover `auth_alerts` re-auth or
  `ping_alerts`, both deliberately `IMPORTANCE_HIGH` — the ping's comment says finding
  out late "is the failure this feature exists to avoid". Those keep posting, so that
  path leaves the defect live in exactly those two cases.

### CCBG-11 · Ring Face Clutter — four stacked lines crowd the small ring's bore
- **2026-09-09:** Superseded — the Ring widget is removed by CCRM-61 (Settings Diet).
- **Status:** Fixed (2026-08-13) · verified on the Fold 7, 2026-08-19
- **Severity:** Low (legibility, no wrong numbers)
- **Symptom:** Observed on the Fold 7 outer screen, 2026-08-13, by the user: the
  CCRM-39 (Ring Widget) face reads as cluttered. Four lines stack inside the ring's
  bore — profile name, percentage, countdown, exact reset — and the fourth
  ("today at 9:10 pm") runs nearly wall to wall inside the bore, so the ring's inner
  edge crowds the text on both sides. Evidence:
  `release/screenshots/widget-ring-clutter-fold-outer.png`.
- **Detail:** the four lines are fixed regardless of the widget's size, so the bore
  has to hold all of them however small it gets; nothing drops out as the face
  shrinks. The exact reset stamp is the weakest of the four — the countdown above it
  already answers "when", and the in-app card and the notification both carry the
  exact time — which makes it the obvious candidate to drop, move under the ring, or
  gate on available height.
- **Not a regression from CCRM-43 (Bar Pace Marks):** the pace tick is drawn on the
  ring's stroke, outside the bore, and doesn't touch the text stack.
- **Worse than reported, at the size that matters.** The provider declares this widget
  **2×2, minimum 110×110 dp** (`ring_widget_info.xml`), so small is the intended shape and
  the 178×240 placement is the outlier. At 110×110 the bore holds about 51 dp of text and
  the stack needs about 71 — it doesn't crowd, it **overflows**, with the reset line
  crossing the ring stroke. Nobody had looked at the face at its own declared size.
- **Fixed — the bore holds the percentage and nothing else.** Profile, countdown and exact
  reset all moved outside the ring, which is what frees the ring to reach the edge of the
  face and stay legible small. [WidgetFace.kt](app/src/main/java/com/robin/claudeusage/widget/WidgetFace.kt)'s
  new `ringFaceLayout` picks a size class from the face: 110×110 → an 81 dp ring, 21 sp
  number, countdown under it; 150×150 → 108 dp with the account name above; 178×240 →
  140 dp (**capped** — past that a solo ring is a poster, not a gauge) with the exact reset
  as a second line under; wide and short → the lines in a column beside the ring. Pinned by
  `WidgetFaceTest`. Wireframe rev B approved 2026-08-13.

### CCBG-10 · Mini-Rings Emptiness — two rings marooned in a mostly empty face
- **2026-09-09:** Superseded — the Mini-rings widget is removed by CCRM-61 (Settings Diet).
- **Status:** Fixed (2026-08-13) · verified on the Fold 7, 2026-08-19
- **Severity:** Low (wasted space, no wrong numbers)
- **Symptom:** Observed on the Fold 7 outer screen, 2026-08-13, by the user: on an
  account with only two windows, the CCRM-40 (Mini-Rings Widget) face is mostly empty
  — two small rings sit in wide gutters with a dead band of roughly a third of the
  height beneath them. Evidence:
  `release/screenshots/widget-mini-rings-empty-fold-outer.png`.
- **Detail:** two independent causes, both in `widget/MiniRingsWidget.kt`. The ring is
  drawn at a **fixed 56 dp** (`ringBitmap(context, 56f, 5.5f, …)`) no matter how much
  room the face has; and the columns divide the **full width** between however few
  rows `windowRows` returns, so two rings on a 4×2 face spread to the quarter points
  and leave the middle empty. An account with four windows fills the same face
  reasonably, which is why this didn't show up in the wireframe.
- **It also overflows at its own declared minimum.** At 250×110 dp — what
  `mini_rings_widget_info.xml` asks for — a fixed 56 dp ring plus both text lines don't fit,
  so the countdown is clipped. The emptiness and the clipping are the same bug seen from
  two ends: a ring that ignores the face.
- **Fixed — the ring follows the space, and the row stops spreading.** `miniRingsLayout` in
  [WidgetFace.kt](app/src/main/java/com/robin/claudeusage/widget/WidgetFace.kt) computes the
  diameter from the column width and row height (ceiling **88 dp**, floor 36), scales the
  stroke and the percentage with it, and caps the column so one or two rings centre as a
  group instead of sitting at the quarter points. On a short face the countdown drops
  first, then the title — the ring never gives way. The row cap also drops **four → three**
  (`windowRows(data, max = 3)`), which is what allows a ceiling that high; the other caller
  keeps four. On the reported face the ring goes 56 → 88 dp. Pinned by `WidgetFaceTest`.
  Wireframe rev B approved 2026-08-13.

### CCBG-8 · Sonnet Cap Fallback — model caps vanish silently if the `limits` array is absent
- **Status:** Fixed (2026-08-07)
- **Fix as specced below**, plus one extension the captured payloads justify:
  when `limits` yields no caps, `UsageParser.parse()` now falls back to **both**
  attested flat siblings — `seven_day_sonnet` (OpenQuota reads it) *and*
  `seven_day_opus`, which is not a guess: it appears (as `null`) in our own 2026-07-27
  captured payload, so the field exists in the schema. No other `seven_day_*` model
  field is attested anywhere, and none was added.
- **Tests, which were the point:** a flat-fields-only payload (the older schema — what a
  server-side rollback would send) must yield both caps with their percents, and
  `realPayload` — `limits` present, `seven_day_opus: null` — must keep an empty cap
  list, pinning that a null flat field never materialises a cap. 85 tests, 0 failures.
- **Severity was:** Open · **Low** · latent, never observed
- **Found:** 2026-08-04, reading OpenQuota's Claude mapper (`src-tauri/src/providers/claude/
  mapper.rs`) alongside ours during the CCRM-21…38 review. Not a live failure — a gap in the
  fallback path.
- **What's wrong:** `UsageParser.parse()` reads the `limits` array first and derives the
  session window, the weekly window and every `weekly_scoped` model cap from it. When
  `limits` is missing it falls back to the flat sibling fields — but only two of them:

  ```
  if (session == null) session = windowFrom(root.optJSONObject("five_hour"))
  if (weekly == null)  weekly  = windowFrom(root.optJSONObject("seven_day"))
  ```

  There is no fallback for **`seven_day_sonnet`**, which OpenQuota reads directly as its
  Sonnet window. So if `limits` ever disappears from the payload, the two main bars degrade
  correctly and the model caps **silently become an empty list** — no cap rows on the main
  screen, no cap alerts, and no error anywhere, because `UsageData` with a session and a
  weekly window is a perfectly valid parse.
- **Why it matters despite being latent:** the schema is undocumented and carries transient
  experiment fields — the parser's own doc comment says so. `limits` is the newer shape; the
  flat fields are the older one. A rollback on Anthropic's side is exactly the scenario the
  fallback exists for, and it's the scenario where this half-works. The failure is also the
  hardest kind to notice: a *missing* row reads as "this account has no model caps", which is
  a legitimate state for some accounts.
- **Fix:** add `if (caps.isEmpty()) windowFrom(root.optJSONObject("seven_day_sonnet"))` as a
  `ModelCap("Sonnet", …)`, and cover it in `UsageParserTest` with a payload that has the flat
  fields and no `limits` — the test matters more than the two lines, since the whole point is
  that nothing currently proves the fallback path is complete.
- **Check while in there:** whether any other `weekly_scoped` model has a flat sibling field
  (an Opus- or Fable-shaped `seven_day_*`). Only `seven_day_sonnet` is confirmed to exist, via
  OpenQuota reading it; the rest is unknown and shouldn't be guessed at.

### CCBG-6 · Credits Denominator — the bar measures the monthly limit, not the balance that would actually stop you
- **Status:** **Won't fix (2026-08-07)** — until the server populates `spend.balance`.
  The one open question is answered, and the answer is no: **our subscription OAuth
  bearer does not authenticate on `claude.ai/api/…`.** Probed on-device through the
  Settings → Debug endpoint probe, both profiles, same result:
  `GET https://claude.ai/api/organizations` → **HTTP 403**,
  `{"type":"error","error":{"type":"permission_error","message":"Invalid authorization",
  "details":{"error_visibility":"user_facing","error_code":"account_session_invalid"}}}`
  (request ids `req_011CdoXhGxQMXVmApE7kF1Kt` Personal, `req_011CdoXw5TjibmHrYrm1dUG6`
  Work). That is a clean JSON auth rejection from the API itself — not a WAF shape, so
  no UA-variant retry applies; the endpoint wants a claude.ai browser *session*
  (`account_session_invalid`), which we don't have and shouldn't fake. `/api/bootstrap`
  returned 200 with anonymous content (feature-gate config), consistent with a
  session-gated API. This was the outcome the entry named as possible.
- **Shipped anyway — the inert remnant, so the fix arms itself** (2026-08-07):
  `SpendCredits.balanceMinor: Long?` parsed from `spend.balance` (null in every payload
  ever captured; absence ≠ zero), and `bindingRemainingMinor` =
  `min(monthly remainder, balance)` — the balance alone when uncapped, the remainder
  alone while the balance is absent. Every "left" figure (`MainActivity` card,
  `UsageWidget` large bucket, `BarWidget` credits mode) now reads the binding figure.
  With no balance it equals `remainingMinor` in every state, so **today's rendering is
  unchanged — pinned by test, not by inspection**; the day the server populates
  `spend.balance`, the binding constraint lights up without an app update. The balance
  *line* from the agreed display fix is deliberately **not** built — it would be a
  visual state that cannot be observed on any device, which is the CCRM-15 (Above-Pace
  Verification) failure mode. 6 new `UsageParserTest` cases (83 total, 0 failures)
  cover both captured payloads' null balance, binding in all four states, and a
  hypothetical populated `spend.balance`.
- **Reopen when:** `spend.balance` stops being null on `/api/oauth/usage` (the parser
  and binding maths are already live — what remains then is the balance line, per the
  agreed three-row display fix below), or Anthropic exposes the balance to OAuth
  clients some other way.
- **Severity:** Medium, and it worsens on its own — see the divergence note below
- **Symptom:** The credits meter always reads `$X / $100.00`, because the denominator is
  the *monthly spend limit*. The Claude app's own Usage tab shows a third figure we don't
  read at all — a **Balance** — and it is the number that actually runs out.
- **Confirmed against the Claude Android app, 2026-08-03.** Its Usage → Credits section
  showed three rows where we show one:

  | Row | Value |
  | --- | --- |
  | This month | `$2.97 of $100.00 spent` |
  | Monthly spend limit | `100 credits` |
  | Balance | `91.04 credits` |

- **What the arithmetic settles:** our captured 2026-07-27 payload had `used` = `$5.99`,
  and August's spend is `$2.97`. `100 − 5.99 − 2.97 = 91.04` **exactly**. So the balance
  is a **cumulative pot that does not reset monthly**, while `spend.used` / "This month"
  does. The monthly limit caps a month; the balance is the money that exists. Real
  headroom is `min(monthly limit − used, balance)` — today `min(97.03, 91.04)`.
- **Why it gets worse rather than staying cosmetic:** the balance only ever decreases
  while the monthly counter resets, so the two diverge monotonically. At a balance of 8
  credits our card would still read `$2.97 of $100.00 · 3% used · $97.03 left` — a full
  bar's worth of headroom that isn't there. The bug is mildest on the day it's filed.
- **The blocker, established 2026-08-03 and not a guess.** Both profiles' raw responses
  were captured minutes after the screenshot above. **`"balance":null` on both.** The
  Personal payload pins itself to that exact screenshot — `spend.used.amount_minor: 297`
  = the `$2.97` row, `limits[weekly_all].percent: 24` = the `24% used` row — so this is
  the same account in the same state, showing `91.04 credits` in the Claude app while
  this endpoint reports no balance at all.
  - So it is **not** a shape or denomination question, and not a field we failed to
    parse: the number is absent from the response. The Claude app sources it elsewhere.
  - `can_purchase_credits: false` and `auto_reload: null` on both profiles, so the pot
    is **granted, not purchased** — `balance`/`auto_reload` being null is evidently about
    the *purchase* flow, not about whether a balance exists.
  - Also captured: a batch of new all-null experiment windows (`seven_day_cowork`,
    `nimbus_quill`, `cinder_cove`, `amber_ladder`, …). The parser ignores unknown keys,
    so they cost nothing — but none of them carries a balance either.
- **Rejected: deriving it locally.** `cap.credits − Σ(monthly spend)` would need a spend
  history we don't have, and would be silently wrong for any install that starts
  mid-life — which is every install. A wrong balance is worse than no balance line.
- **Source located 2026-08-04 — the Claude app uses a different API family entirely.**
  Method: pulled `base.apk` from the phone over wireless adb (Claude `1.260721.20`,
  `com.anthropic.claude`) and string-searched `classes*.dex`, the same technique
  [ApiClient.kt](app/src/main/java/com/robin/claudeusage/data/ApiClient.kt) records for
  the token endpoint. Findings:
  - **Zero `api/oauth/` literals in the whole dex.** The app never calls the endpoint we
    call, so there is no OAuth-side sibling to find — that search is closed.
  - Base URL `https://api.claude.ai`; the only usage path is the Retrofit template
    **`organizations/{orgId}/usage`**. Comparable templates
    (`organizations/{organization}/chat_conversations`) match known `claude.ai/api/…`
    URLs, so the full shape is `https://api.claude.ai/api/organizations/{uuid}/usage`.
  - Models: `com.anthropic.claude.api.usage.UsageResponse`,
    `com.anthropic.claude.api.common.SpendSummary`,
    `com.anthropic.claude.api.common.Credits`.
  - Serialized names in the dex include **`balance_credits`** and **`granted_credits`**,
    plus `free_credits_status`, `amount_minor`, `exponent`, `org_spend_cap_reached`,
    `out_of_credits`. `granted_credits` corroborates the granted-pot reading above.
  - **Caveat on the field names:** the dex string table is sorted, so adjacency proves
    nothing about which class owns which name. `balance_credits_after` reads like
    purchase analytics, not a response field. Treat the list as candidates.
  - Also present: `organizations/{organization_uuid}/prepaid/iap/android` — Play-billing
    credit purchase, i.e. the flow the support article's "Add funds" describes.
- **`api.claude.ai` does not exist — the APK constant is dead.** First probe run
  (2026-08-04) returned `HTTP 0 · Unable to resolve host "api.claude.ai": No address
  associated with hostname`. Confirmed off-device: `dig api.claude.ai` returns **no A
  record**, while `claude.ai` and `api.anthropic.com` both resolve — to the same address,
  `160.79.104.10`. So it isn't DNS filtering on our network; that hostname has no
  addresses at all, and the live origin is **`claude.ai`**. `ApiClient.ProbeHost.CLAUDE_AI`
  now points there, pinned by `ProbePathTest`.
- **The question that decided it** (answered 2026-08-07 — see the status above): does our
  subscription OAuth bearer authenticate against `claude.ai/api/…`? It was proven only on
  `api.anthropic.com` with `anthropic-beta: oauth-2025-04-20`, and claude.ai rejects it.
- **Probe control verified:** `/api/oauth/usage` on `api.anthropic.com` returns 200 through
  the probe, so the plumbing is sound and any non-200 elsewhere is a real answer.
- **Dead ends, so nobody repeats them:** release logcat carries no request URLs; there is
  no DevTools socket to attach to; and `run-as` is refused because the installed build is
  release-signed — so the token cannot be read off the device (by design).
- **Where the denominator comes from:** `spend.limit.amount_minor` in `creditsFrom()`
  ([Models.kt](app/src/main/java/com/robin/claudeusage/data/Models.kt)), fed into
  `SpendCredits.percent` / `remainingMinor` and read by the card in `MainActivity`, the
  large bucket of `UsageWidget`, and `BarWidget`. `extra_usage.monthly_limit` reports the
  same figure on the fallback path — this is the user-set monthly extra-usage cap.
- **Fields in play:**
  - `spend.balance` — the one we want. `null` on both profiles, even with a live balance.
    **Parsed as of 2026-08-07** (the inert remnant above), waiting for the server.
  - `spend.cap` — `{"money": null, "credits": {"amount_minor": 10000, "exponent": 2}}`.
    `cap.credits` = `10000` lines up with the app's **`100 credits`** monthly-limit row,
    while `spend.limit` = `10000` lines up with **`$100.00`**. So credits and money are
    1:1 on this account but reported through different fields — don't collapse them.
- **Fix, decided (agreed 2026-08-03) — do NOT fold the balance into the denominator.** The Claude app shows
  three separate rows rather than one derived ratio, and it's right to: `used / (used +
  balance)` mixes a monthly counter with a cumulative pot and would print a `$94.01`
  that appears nowhere in the payload. Instead:
  - Keep the bar against the monthly limit — that *is* a true monthly ratio, and it
    matches the upstream "This month" row.
  - Add a balance line, and make the trailing "left" figure report **whichever
    constraint binds**: the balance when it is below the monthly remainder, the monthly
    remainder otherwise. The misleading part today is the `left` number, not the bar.
  - Parse into `SpendCredits.balanceMinor: Long?` so absence stays distinguishable from
    zero, and keep `remainingMinor` as-is (`limit − used`) so nothing silently changes
    meaning under existing callers — `MainActivity`, `UsageWidget`, `BarWidget`.
  - Pin it with a `UsageParserTest` case on the real captured payload, asserting both
    the non-null balance and the binding-constraint choice.

### CCBG-9 · Credits Vanish — the whole credits section disappeared when the account had no monthly limit
- **Status:** Fixed (2026-08-04)
- **Severity:** Medium (a whole section silently gone, and a widget asserting something
  false) — no data loss
- **Symptom:** The Usage credits card was **absent from the main screen** despite $2.97 of
  spend, and a `BarWidget` set to *Usage credits* read **"No credits · This account has no
  credit budget"** — untrue: spend was live, `spend.enabled` was `true`, and the Claude app
  showed a 91.04-credit balance.
- **Trigger, confirmed by the user:** they **switched the monthly spend limit off**
  (unlimited). The payload then returns `spend.limit: null`, `spend.cap: null` and
  `extra_usage.monthly_limit: null` while still reporting `spend.used.amount_minor: 297`.
  So this is a **user-reachable setting**, not a server glitch — anyone who turns the cap
  off loses the whole section.
- **Root cause — both branches of `creditsFrom()` bailed on a null limit**
  ([Models.kt](app/src/main/java/com/robin/claudeusage/data/Models.kt)):
  `optJSONObject("limit")` returns null for a JSON `null`, so the preferred `spend` branch
  was skipped even though `used` parsed fine; the fallback then hit
  `if (extra.isNull("monthly_limit")) return null`. `UsageData.credits` came back null and
  every consumer's `limitMinor > 0` render gate failed. Verified before fixing by parsing
  the captured payload: windows fine (`session 15.0`, `weekly 31.0`), `credits` null.
- **The bad assumption:** CCRM-1 (Credits Display)'s visibility rule, "render whenever
  `limit > 0`", equated *having a cap* with *having credits*. An uncapped account has
  credits and no cap.
- **Fix — the limit is optional data, never the existence test.**
  - `SpendCredits.limitMinor` is now `Long?`. `null` (no cap) and `0` (capped at zero) are
    different states and no longer render alike.
  - `percent`, `percentDisplay` and `remainingMinor` are **nullable, and null when
    uncapped**. Nothing is synthesised — a 0% bar would draw empty and read as "plenty of
    headroom" against a ceiling that doesn't exist.
  - New `isReportable` (`hasLimit || usedMinor > 0`) replaces `limitMinor > 0` as the
    render gate in `MainActivity`, `UsageWidget` and `BarWidget`. Accounts with no cap and
    no spend stay hidden — deliberately conservative, since they can't be told from a
    no-credits account without trusting `spend.enabled`, still unverified (CCBG-3
    (Credits Visibility)).
  - **Uncapped rendering:** the card reads `Usage credits · $2.97 spent · No cap` with
    **no bar**, and the trailing line "No monthly spend limit — credits cover you when you
    hit your plan limits". `UsageWidget`'s large bucket swaps its bar for a plain
    `Credits · $2.97 spent · no cap` row; `BarWidget` drops the bar, promotes the amount
    into the headline slot, and its sub-row reads `no monthly cap`.
- **Tests:** 3 new `UsageParserTest` cases pinning the captured 2026-08-04 payload — that
  credits survive a null limit, that no percentage or remainder is invented, and that the
  `extra_usage` fallback behaves identically. Two existing cases updated for the nullable
  contract. `./gradlew testDebugUnitTest` → 77 tests, 0 failures.
- **Found via:** the CCBG-6 (Credits Denominator) endpoint probe's *control* request. The
  probe was built to chase the balance and caught a live defect in its first payload
  instead.
- **Consequence for CCBG-6 (Credits Denominator):** with the cap off, the balance is now
  the **only** ceiling that exists — so the missing balance line is the whole story on this
  account, not a refinement.
- **Device verification:** the uncapped **card** was seen on the phone 2026-08-07 while
  verifying CCBG-6 (Credits Denominator)'s remnant build — `Usage credits · $10.75 spent ·
  No cap`, with the no-limit trailing line, exactly as designed. The two **widget**
  layouts (UsageWidget large row, BarWidget credits mode) are still unobserved; CCRM-15
  (Above-Pace Verification) exists because a visual state shipped unobserved — so look at
  them when one is next placed.

### CCBG-7 · Chart Label Collision — RETRACTED, never a bug
- **Status:** **Invalid — retracted 2026-08-04, same day it was filed.** Kept because IDs
  are never reused, and because the way it was filed is the lesson.
- **Claimed:** that a window projected to 100% drew its `~100%` label on top of the
  `100%` threshold label in the right-hand gutter.
- **Why it cannot happen.** The gutter labels are drawn at `plotRight + 3.dp`
  ([Sparkline.kt:325](app/src/main/java/com/robin/claudeusage/ui/Sparkline.kt#L325)), and
  the projection label's x is clamped to `coerceIn(0f, plotRight - width)`
  ([Sparkline.kt:418](app/src/main/java/com/robin/claudeusage/ui/Sparkline.kt#L418)), so
  its right edge can never pass `plotRight`. The two are separated by construction, in
  every state — not just the one that was inspected.
- **How it got filed:** from a screenshot downscaled to about 90% of its width, in which
  the two labels sit close together and read as overlapping. At full resolution they are
  plainly apart. The lesson is narrow and worth keeping: **verify a pixel-level claim at
  pixel resolution**, and prefer the geometry in the source over a reading of an image.
- **What is actually there**, at much lower severity and not filed as a bug: the `~100%`
  label is drawn across the even-pace diagonal and its own projection dashes, so the
  glyphs have dashed lines running through them. Legible, but not clean. A
  surface-coloured backing behind the text — the same treatment CCRM-20's tap callout
  already uses — would settle it if it ever becomes worth doing.

### CCBG-5 · Ping Verification — a working ping is reported as a failure
- **2026-09-09:** Superseded — window pings are removed by CCRM-61 (Settings Diet).
- **Status:** Fixed (2026-07-31)
- **Severity:** High (reported the opposite of what happened, and turned one ping into
  several)
- **Symptom:** observed on the Fold 7, 2026-07-30. **Test ping now** on Personal, from a
  genuinely cold state, reported `Ping sent but no window opened — nothing scheduled`.
  The ping had in fact worked — the 5-hour card later showed a live window.
- **Second symptom, worse than the first:** because "no window seen" counted as failure,
  it entered the *send*-retry backoff and pinged again at 1/3/8 minutes. The 2026-07-30
  run sent roughly four pings where one was wanted, and only recorded success at 8:13 pm
  once the window finally became visible. The false report was cosmetic; the ping storm
  was not.
- **Root cause: the usage endpoint lags the inference.** `sendWindowPing` sends the
  ping, immediately re-reads usage, and treats "no window in the response" as failure.
  But the window is not visible that soon.
  - **It is not rate limiting.** That was my first guess and the evidence refutes it:
    the main screen read `Last success: Thu 8:08 pm`, so the post-ping fetch *succeeded*
    — it just still showed no window. (A 429 did appear at 8:09, but that was a later,
    separate refresh triggered by returning to the main screen.)
  - Timeline: 8:06 pm no window · 8:08 pm ping `200`, successful usage read still shows
    no window · 8:41 pm window present, `[7:59 pm → 12:59 am]`.
  - **Measured lag:** invisible seconds after the ping; visible by 8:13 pm, i.e. within
    about **five minutes**. (An earlier reading put it at "no more than 33 minutes"; the
    8:13 pm success narrows it.) The 15s settle in the spike script would not have been
    reliably enough.
- **Consequence: synchronous verification cannot work at all.** Any read taken straight
  after a ping may legitimately show nothing, so "no window yet" carries no information
  about whether the ping succeeded.
- **Fix — send and verify are now separate operations.**
  - `UsageRepository.sendWindowPing()` reports only the *send* outcome (`Sent`,
    `AlreadyOpen`, or a real failure). It records the pre-ping `resets_at` and stamps
    the send time, then stops.
  - `UsageRepository.verifyWindowPing()` runs later from its own alarm
    (`PingScheduler.ACTION_VERIFY`) at +90s, with one re-check at +4min —
    `VERIFY_DELAY_MS`, `VERIFY_RETRY_MS`, `MAX_VERIFY_ATTEMPTS`. Together they reach
    past the observed lag, and a test pins that they do.
  - **`NotYet` / `GaveUp` are not failures and never notify.** Only send failures
    (non-200, auth, network) retry or raise `notifyPingFailed`.
  - A refresh that fails during verification yields `NotYet`, not evidence — the old
    code ignored its own `FetchResult` entirely.
  - **`PingSchedule.tooSoonToSend` / `MIN_SEND_INTERVAL_MS` (10 min)** is a hard floor
    between sends regardless of what the rest of the logic concludes. This is the
    backstop against the storm: worst case is one wasted ping, never a burst.
  - **On giving up, the window counts as started.** Every observation says pings work,
    and the send floor already prevents a burst, so miscounting one window is far
    cheaper than re-pinging in a loop.
- **Also fixed:** the settings status row never refreshed — it read `pingLastResult`
  during composition with nothing to trigger recomposition when the alarm wrote it, so
  it sat on a day-old result while a ping came and went. Now polls a revision counter.
- **Also:** the toggle's subtitle now says that turning it on starts a window
  immediately, which is what it has always done — both 2026-07-30 pings were fired by
  `rearm()` on enable, not by the Test button.
- **Tests:** 4 cases in `PingScheduleTest` (16 → 20) covering the send floor and an
  assertion that the verification window both covers the observed lag and finishes
  inside the send floor. 60 tests, 0 failures.
- **Found via:** the first on-device run of CCRM-17 (Window Pings).
- **Not yet device-verified:** the deferred path has not run on the phone.

### CCBG-4 · Alert Dedup — threshold alerts re-fired every poll because `resets_at` isn't stable
- **2026-09-09:** Superseded in part — threshold alerts are removed by CCRM-61 (Settings Diet); the `sameWindow` proximity test survives in `checkReset` for the reset pings.
- **Status:** Fixed (2026-07-30)
- **Severity:** High (repeat notifications; the dedup that existed didn't work)
- **Symptom:** once a window was past its lowest threshold (80% session, 90% weekly),
  the usage alert re-fired on **every poll** — every 15 min on the default interval —
  instead of once per window. `notify()` sets no `setOnlyAlertOnce`, so each repeat
  re-alerted with sound rather than quietly updating in place.
- **Root cause:** the same server-side `resets_at` drift as [CCBG-2](#ccbg-2--trend-chart-binding--trend-chart-and-projection-almost-never-appeared),
  in a consumer that fix didn't touch. `checkThresholds` used `resetsAt.toEpochMilli()`
  as window identity and compared it **exactly**:

  ```kotlin
  if (cache.alertKey(profile, keyName) != windowKey) {
      cache.setAlertState(profile, keyName, windowKey, 0)   // wipes "already notified"
  }
  val alreadyNotified = cache.alertThreshold(profile, keyName)   // reads back 0
  ```

  The key differed on every poll, so the state was wiped every poll, `alreadyNotified`
  was always 0, and `crossed` re-selected the lowest threshold already passed.
  Confirmed on the Work account 2026-07-30 — five polls 60s apart inside one unchanged
  window returned five distinct values:

  ```
  2026-07-30T09:19:59.913124+00:00  -> 1785403199913
  2026-07-30T09:19:59.625243+00:00  -> 1785403199625
  2026-07-30T09:20:00.333280+00:00  -> 1785403200333
  2026-07-30T09:20:00.950515+00:00  -> 1785403200950
  2026-07-30T09:20:00.698040+00:00  -> 1785403200698
  ```
- **Fix — tolerance, NOT truncation.** New `Projection.sameWindow(a, b, windowLengthMs)`
  reusing the existing `windowLength / 4` tolerance, so both consumers of `resets_at`
  now share one definition of window identity. `Alerts.checkThresholds` and
  `checkReset` take a `windowLengthMs` and compare through it;
  `Projection.SESSION_MS` / `WEEKLY_MS` are now the single source of truth for the
  lengths the tolerance derives from (`MainActivity` and `SettingsScreen` had their own
  copies — one a `Duration` pair, the other bare literals).
  - **Truncation was the tempting fix and is wrong:** the measured drift straddles the
    `09:20:00` boundary, so minute-truncation still flips between `09:19` and `09:20` —
    unstable less often, which is worse than never, because it looks fixed. Pinned by a
    regression test.
  - **Same-window re-anchoring:** on a matching window the stored key is refreshed to
    the newest reading (threshold preserved), so each comparison spans a single poll
    interval and the slide can't accumulate past tolerance over a 7-day window.
  - **Rejected: `setOnlyAlertOnce`.** Floated as belt-and-braces in the original
    report, but both thresholds share one notification id, so it would have muted the
    legitimate 80% → 95% escalation. The tolerance fix is sufficient on its own.
- **Also fixed:** the narrow `checkReset` race — a poll landing within ~1s of a true
  boundary could see drift push `lastSeen` into the past and spuriously log a closed
  window plus a reset ping. CCBG-2 audited `checkReset` and correctly cleared it for the
  *steady-state* case (the `isBefore(Instant.now())` guard holds while a window is open)
  but not the boundary case, and didn't audit `checkThresholds` at all.
- **Tests:** 5 cases in `ProjectionTest` (14 → 19), including all-pairs over the five
  real measured values and an explicit assertion that minute-truncation would have
  split them. `./gradlew testDebugUnitTest` → 31 tests, 0 failures.
- **Found via:** the [CCRM-17](ROADMAP.md) ping spike, which snapshotted usage either
  side of an inference call and showed `resets_at` moving when nothing had changed.
- **Rule going forward:** never compare `resets_at` with `==`, and never normalise it by
  truncation. Go through `Projection.sameWindow`.

### CCBG-2 · Trend Chart Binding — trend chart and projection almost never appeared
- **Status:** Fixed (2026-07-29)
- **Severity:** High (a whole feature silently dead, and it looked like flakiness)
- **Symptom:** The burn-rate sparkline and the "At this pace…" line showed up
  seemingly at random — present on Personal, absent on Work, then gone from both —
  despite ~8 days of recorded history for each profile.
- **Root cause:** `Projection.sessionSamples`/`weeklySamples` bound history points to
  a window by **exact `resets_at` equality**. The server slides that timestamp
  forward on nearly every poll: the on-device diagnostic measured **561 distinct
  7-day `resets_at` values across 672 history points**, with only **1** matching the
  live window. A chart needs 2. So it was broken continuously; the times it did
  render were luck — two consecutive polls happening to report an identical value.
- **Fix:** bind by proximity instead. A point belongs to the window when
  `|point.resetAt − window.resetAt| ≤ windowLength / 4`. Unambiguous because a
  *genuine* reset moves `resets_at` by a full window length — four times the
  tolerance — so the previous window can never leak into the current one. This also
  rescues the ~1,300 points already on disk, which normalising on write would not.
- **Checked and ruled out:** the same drift could have fired false reset pings and
  written bogus `SessionLog` records via `Alerts.checkReset`, since it treats
  `lastSeen != key` as a rollover. It's saved by the
  `Instant.ofEpochMilli(lastSeen).isBefore(Instant.now())` guard — during drift the
  old reset time is still in the future. History bars and reset pings were unaffected.
- **Also:** with binding fixed, a window carries hundreds of points, so
  `estimate()`'s first-to-last slope became the weak link (one early burst set the
  pace for the whole window). It's now a least-squares fit over every sample, still
  anchored on the latest reading so the dashed tail meets the point the chart draws.
- **Diagnostic kept:** Settings → Debug → **Trend samples** reports bound vs distinct
  counts per window. `distinct` above 1 for a live window is the signature of drift.

### CCBG-1 · History Retention — usage history is wiped on sign-out / re-auth
- **Status:** Fixed (2026-07-27) — took the preferred option below: dropped
  `historyStore.clear(profile)` from `clearCredentials()`. Both stores are now
  untouched by the credential lifecycle, so `HistoryStore` and `SessionLog` stay
  consistent, and stale points age out via the existing 8-day prune.
- **Follow-up:** nothing clears history any more — `HistoryStore.clear()` and
  `SessionLog.clear()` are both callerless. A genuine account switch needs its own
  explicit affordance rather than re-coupling it to sign-out; filed as
  [CCRM-14](ROADMAP.md).
- **Severity:** High (silent data loss)
- **Symptom:** After clearing credentials and signing back in, the accumulated usage
  history/trend for that profile is gone.
- **Root cause:** `clearCredentials()` unconditionally deletes the history file:
  [UsageRepository.kt:71](app/src/main/java/com/robin/claudeusage/data/UsageRepository.kt#L71)
  calls `historyStore.clear(profile)`. But history is stored per **profile slot** in
  `filesDir` ([HistoryStore.kt](app/src/main/java/com/robin/claudeusage/data/HistoryStore.kt)),
  keyed by `profile.key` — it isn't tied to the token/account at all. So clearing
  credentials to re-authenticate the *same* account needlessly destroys local trend data.
- **Fix — decide the intended contract, then:**
  - **Preferred:** decouple history from the credential lifecycle. Drop
    `historyStore.clear(profile)` from `clearCredentials()`. On re-sign-in to the same
    slot, history simply continues (windows self-identify by `resetsAt`, so stale points
    age out on their own via the 8-day prune).
  - **If we want a clean slate only on a genuine account switch:** keep history on
    "Re-sign in", and clear it *only* when the newly signed-in account differs from the
    previous one (compare an account/subscription identifier), not on every clear.
  - Note the inconsistency: `clearCredentials()` does **not** clear `SessionLog` (the
    long-term per-window peak log), only `HistoryStore`. So after a clear, the history
    *bars* may survive while the raw sparkline is gone. Whatever contract we pick,
    apply it to both stores so they stay in sync.
- **Note:** also relevant to CCRM-6 (multi-account) — a dynamic profile registry should
  define history ownership per stable key from the start.
