# Handover — Cooldown (Android)

The prompt for the next session lives here. Each session that ends with a next step replaces
the "Next session" block below (RUNBOOK.md Conventions §5). Statuses stay in ROADMAP.md and
BUGS.md; the ordered plan stays in RUNBOOK.md.

## ▶ Next session — the next beta, then the stores (written 2026-12-21)

**Robin, 2026-12-04:** the stores no longer wait for the providers' consent; the order of work is ROADMAP's "Plan of
record". One session coordinates; Opus or Sonnet workers on the Product account build
(`model-mesh-review worker build --account ~/.claude-product --model opus|sonnet`, one worktree each), the other family
checks (`model-mesh-review terra <packet>`).

Done since 2026-12-04:
- **Fold 7 (2026-12-08, wireless adb):** CCBG-113 (Tap Stack) and CCBG-121 (Recreation Reset) verified. Not checked: a
  tap during a sign-in, the share chooser, "Choose group", CCBG-120 (Stale Strip Glyph), CCBG-122 (Notification Build
  Cost) timing.
- **CCBG-124 (Portrait Pane Gap), iOS, fixed on main (`f389b69`, `430c3f9`, `5e7c2ce`):** on a stacked, flat window
  (iPad portrait, the Duo's inner screen flat) the top pane fits its content (120 pt up to half) and the Pace map or the
  account chart takes the rest. Wireframe `design/2026-12-12-ipad-fit-list-wireframe.html` rev B, approved (Robin: Q1
  cap at half, Q2 the chart fills; Fable decided Q3, the Duo divider move). Tests green; simulator frames within 1 pt.
  **Device checks open** (BUGS CCBG-124): the 0.2 s motion, the Duo (its simulator hung), More Space zoom, pull to
  refresh on an exactly fitting list, and three edge cases from the Sol check.
- **App Store screenshots:** branch `claude/appstore-shots` (5091709, not on main) holds five iPhone shots at
  1320 × 2868 that look ready (the tab bar half covers "Checked" on the Summary) and five iPad shots taken in a Stage
  Manager window before the CCBG-124 fix — **reshoot the iPad set** on main's build: the CCBG-124 worker's iPad 11″ and
  13″ simulators ran full screen. Widgets and the Live Activity were skipped (not drivable from simctl). Then merge the
  set to main.
- TestFlight public link (2.0 (3)): https://testflight.apple.com/join/TncpZQFM.

Still to do before the beta builds:
- The iPad screenshot reshoot above; then merge `claude/appstore-shots`.
- CCBG-123 (Signed-out Group Wording): Robin to choose — match iOS (wireframe first), new wording only, or leave it.
- CCBG-122: measure first (needs a debuggable build on the Fold 7).
- Two findings inside CCBG-118 (Lock Held At Suspend) need a design call on the fetch time budgets.
- **Version:** Android v2.0.1, versionCode 28; iOS 2.0 (4). Cutting the beta waits for Robin's Go. Then the iPhone and
  iPad TestFlight checks (CCBG-109, 114, 115, 116, 124; an Overview widget surviving the update; Live Activity rows),
  tell Gautham in his Slack thread, and the Play screenshots and FGS video on build 28 (Fold 7).
- Store step: `release/STORE-READINESS-2026-12.md` is the checklist; drafts in `release/appstore/` and `release/play/`.
- December: CCRM-125 (Plan Changes) wireframe and the talk with the Desktop session.

## ▶ (superseded by the block above) — the next beta, then the stores (written 2026-12-04)

**Robin, 2026-12-04:** the stores no longer wait for the providers' consent (RUNBOOK Step 8 Log). The order of work is
ROADMAP's "Plan of record" at the top of that file. One session coordinates; Opus or Sonnet workers on the Product
account build (`model-mesh-review worker build --account ~/.claude-product --model opus|sonnet`, one worktree each).

Done since 2026-11-29: the Fold 7 cover and inner passes; CCBG-110 (Glyph In The Corner), CCBG-111 (Header Bars Drift)
and CCBG-112 (Ring Box Squeeze) verified; CCBG-113 (Tap Stack) fixed in code (ebf787f, merged); CCRM-125 (Plan Changes)
filed. The Gemini client secret is back on this Mac (`~/.gradle/gradle.properties`, the main checkout's
`ios/Config/Antigravity.secrets.xcconfig`; a copy in `~/.cooldown-private/`). Release builds are local, not CI.

Still to do before the beta builds:
- **Fold 7 (needs the phone on USB):** CCBG-113 — a ring tap and a body tap leave one screen in the stack, Back leaves
  the app from a tapped Alerts or Accounts, a tap during a Gemini or ChatGPT sign-in keeps the sign-in, the share
  chooser survives a widget tap. Then the empty group's "Choose group".
  **Robin connects the Fold 7 on 2026-12-06.** The APK to install is a fresh `assembleGithubRelease` from main.
  Added 2026-12-05 by the pre-release review, same visit: CCBG-120 (Stale Strip Glyph) — a Work-filtered Strip, then
  empty the group: no corner glyph over the message; CCBG-121 (Recreation Reset) — tap the notification, move to
  another screen, switch dark mode: the app stays where it was; CCBG-122 (Notification Build Cost) — time a
  notification build with three accounts and on a cold boot before changing any code. Then the Play screenshots (8
  phone, 5 foldable) and the foreground-service video on the same build (`release/STORE-READINESS-2026-12.md` §1).
- **Pre-release review, 2026-12-05** (`design/research/2026-12-05-pre-release-review/` on branches
  `claude/review-android` and `claude/review-ios`): no High finding. Fixed and on main: Android CCBG-120, CCBG-121
  (`44d675a`); iOS CCBG-114 (Glance Fetch Cut), CCBG-115 (Reload-All Budget), CCBG-116 (False Reset Frame), CCBG-117
  (Sheet Swap), CCBG-118 (Lock Held At Suspend), CCBG-119 (Forget Race) (`5ecff22`; the other family's check blocked
  on CCBG-119 and was closed by named tests and one code fix). All eight wait for a device check. Open: CCBG-122,
  CCBG-123 (Signed-out Group Wording — Robin to choose: match iOS, new wording, or leave), and two findings inside
  CCBG-118 that need a design call on the fetch time budgets.
- **iPhone and iPad, after 2.0 (4) is on TestFlight:** besides the checks below, an Overview placed under 2.0 (3)
  surviving the update, the widget reload count over a day (CCBG-115), opening and leaving the app at once
  (CCBG-114), and the Live Activity's final frame (CCBG-116).
- **Version:** Android v2.0.1, versionCode 28; iOS stays 2.0, build (4) (RUNBOOK Step 8 Log, 2026-12-05). Release
  notes drafted: `release/docs/release-notes-v2.0.1.md` (fill the marked iOS line, the digest and the size).
- **Store drafts ready:** `release/appstore/` (listing, review notes with two 5.2.2 wordings), `release/play/`
  (listing §3 and §6, App access redraft, Data safety "Decision for Robin": the coordinator says keep Required).
- Done 2026-12-04: the refresh follow-up from the Sol build check (`5f7f6bb`), the v2.0 status sweep (`dde99cf`), the
  store readiness audit (`release/STORE-READINESS-2026-12.md`, the checklist for the store step) and the docs wording
  for the lifted hold (`f942135`).
- Then cut Android 28 and iOS 2.0 (4), run the iPhone and iPad checks below, and tell Gautham.
- Decided by Robin 2026-12-04 (RUNBOOK Step 8 Log): the store builds keep Gemini and the provider logos; both stores
  go under EAM360. Still open for the store step: the Apple 5.2.2 answer and the four November gate findings (audit §5
  step 2), the store screenshots and FGS video on build 28, the App Store metadata (audit §2).

## ▶ (superseded by the block above) — device pass for Robin's beta batch, then the next beta builds (written 2026-11-29)

Robin's five v2.0 beta items of 2026-11-29 are built on `main` on Android and iOS. Wireframe
`design/2026-11-29-beta-feedback-wireframes.html` (rev C, approved). The decisions are in ROADMAP's "v2.1 beta feedback —
Robin's batch" section:
- CCBG-109 (Widget Refresh Stall): iOS home widgets now fetch for themselves.
- CCRM-121 (No 5h Hidden).
- CCRM-122 (Third Account): the notification and the Live Activity show a group (All · Personal · Work), in the Summary
  order, with a count.
- CCRM-123 (Widget Group Filter).
- CCRM-124 (Tap to All). "Tapping a number opens" is removed.

**The Fold 7 cover-screen pass ran 2026-11-29** (record in BUGS.md above CCBG-110) and passed all four. It found
CCBG-110 (Glyph In The Corner), fixed with option A (`design/2026-11-29-ccbg110-glyph-corner.html`, Robin: "A"), and
CCBG-111 (Header Bars Drift), fixed. Both are on `main` and still need a device check.

**Next: finish the device pass**, then file defects as CCBG-N:
- **Fold 7, still open:**
  - The Strip glyph at 16 dp, inside One UI's corner.
  - The expanded headers' bars lining up when the time lines differ ("in 18m" against "in 1h 42m").
  - The condition strip at the largest font (needs an account with a fault).
  - The empty group's "Choose group".
- **iPhone/iPad (TestFlight):**
  - Leave the app closed for an hour or more. The home widget's "as of" line should clear (CCBG-109).
  - The Live Activity with 1, 2 and 3 rows, and row-boundary ring taps.
  - The Live Activity ending on an empty group and coming back.
  - Overviews placed before the update surviving it, the edit sheet, and the glyph on iPad.
- Then the beta builds: Android versionCode 28 (GitHub APK) and iOS 2.0 (4) (TestFlight), via RELEASING.md. Each new
  TestFlight build moves the README and About expiry date.
- When 2.0 (4) is on TestFlight, tell Gautham in his Slack DM thread. On 2026-11-29 Robin replied that his two items
  (an Overview filtered by tag, and lock-screen widgets that only update with the app open) are fixed in that build, and
  said "I'll share here once the build is up on TestFlight".

This Mac's Android SDK was reinstalled 2026-11-29 at `/opt/homebrew/share/android-commandlinetools` (worktrees need
`local.properties` with `sdk.dir`). It has no emulator and no AVD.

## ▶ (superseded by the block above) — after v2.0: beta feedback, provider replies (written 2026-11-20)

v2.0 is out as a beta:
- GitHub APK v2.0 (versionCode 27, commit 37bc83f).
- TestFlight 2.0 (3), until 17 Feb 2027.

The v2.0 docs are on `main`: 0edd97e and 0c40c4e (the 3-page brochure). Robin announced the beta on EAM360 Slack
on 2026-11-20. **Play and the App Store wait** until Anthropic, OpenAI and Google all consent (RUNBOOK Step 8 Log).
Play release 26 stays saved and unsubmitted. The next Android build is **28** on every channel, and iOS 2.0 (4) or
later.

Robin opens a new session when one of these comes in:
- **A beta bug or feature request:** file it in BUGS.md or ROADMAP.md. A visible change needs a wireframe first
  (CLAUDE.md §2).
- **A provider reply:** log it in RUNBOOK Step 8. Anthropic's auto-reply says the Claude logo needs prior written
  approval. Store submission resumes only when all three have consented.

Open and not urgent:
- CCBG-108 (Wedge Word Bounds), Low.
- Gemini is not yet checked on a live account (CCBG-107 (Gemini Bucket Prefix)).
- Guide page 4 ("Before you install") still says a provider can "sign Cooldown out, or act on an account that uses
  it". The README's matching section has not been checked against it.
- Each new TestFlight build moves the expiry date in the README and the repo About text.

## ▶ (superseded by the block above) — RUNBOOK Step 7 (publish GitHub v2.0), once Step 6 is approved (written 2026-11-17, after Step 5)

Step 5 closed: the Play screenshots, the FGS video and the feature graphic are in `release/play/` (RUNBOOK Step 5
Log); the guide's pages 5, 7, 9 and 10 show v2.0. Step 6 (TestFlight upload and Beta App Review) is Robin's at the
Mac. Per Q2, **Step 7 starts only when Step 6's Log records Beta App Review approved**; then run RUNBOOK Step 7's
fenced prompt in a fresh worktree session (Opus 5.5). It fills `<TestFlight public link>` in
`release/docs/release-notes-v2.0.md`, README, `release/USER-GUIDE.md` and the guide's page 3, and tags `8deaf01`.

Step 8 (Play Day 0) needs Step 7 published plus R1/R2; the assets it uploads are listed in `release/play/listing.md`
§5, and Robin uploads `fgs-demo.mp4` to YouTube unlisted first.

The README screenshot table and every guide page now show v2.0 screens.

## ▶ (superseded by the block above) — RUNBOOK Step 5 (store assets) and Step 6 (TestFlight, Robin) (written 2026-11-17, after Step 4)

Step 4 closed: the release commit is `8deaf01` on `main`, CI green; APK, AAB and the iOS archive 2.0 (1) are built
and checked (RUNBOOK Step 4 Log has the hashes and paths). The v2.0 release APK is installed on the Fold 7.

- **Step 5** starts from RUNBOOK Step 5's fenced prompt in a fresh worktree session (Opus 5.5), on that installed
  build. Its captures can also refresh the guide's v1.9-era pages 5, 7, 9 and 10 and the README screenshot table
  (Step 4 Log, "Open"), a docs-only change on `main`.
- **Step 6 is Robin's** at the Mac: Xcode Organizer lists "Cooldown 2.0 (1) 8deaf01"; Distribute App → App Store
  Connect re-signs it for distribution. Then the fields in `release/testflight/`, Beta App Review, the public link.
- **Step 7** fills the TestFlight link in `release/docs/release-notes-v2.0.md`, README, `release/USER-GUIDE.md`
  and the guide's page 3 (all carry `<TestFlight public link>`).
  The APK and AAB were built from `8deaf01`, so the tag goes on that commit (or Step 7 rebuilds from its own
  tagged commit and re-checks, RELEASING §4); later docs-only commits do not change the build.

## ▶ (superseded by the block above) — RUNBOOK Step 3's iPad half, then Step 4 (written 2026-11-12, after Step 3's Fold 7 half)

Step 3's **Fold 7 half** landed on `main` (RUNBOOK Step 3 Log): CCBG-91…97 filed, and every Android defect fixed and
rechecked, because Robin made every open defect block v2.0 ("we have to fix all our bugs and not keep it after
v2.0"). spec/core §5 changed (Amber #B07D00 / #D9A84A; always-on chrome may wear the accent below 80%): Desktop
re-pins. **The iPad half and the iOS fixes run in the sister session "v2.0 iOS bug fixes + iPad device pass"**, from
the findings note `v20-step3-fold7-findings-2026-11-12.md` in the side-session notes folder and the iOS items in
BUGS.md: CCBG-15's hex in `ios/Shared/Display.swift`, CCBG-55 item 2 (Claude Orange in the iOS picker), CCBG-82, 84,
85, 87, 88, and an iOS check of CCBG-89 and 92–97. CCBG-86 and 90 ship with CCRM-116 (Inner Panes), which is approved
and scheduled after this pass; CCRM-117 (Fold Panes) is only proposed.

When the iOS session has landed and ticked Step 3's iPad items, Step 4 (the release commit) starts from RUNBOOK
Step 4's fenced prompt in a fresh worktree session (Opus 5.5).

## ▶ (superseded by the block above) v2.0 is on main (2026-11-06) — the arc continues on main

PR #21's branch `worktree-v20-arc-and-antigravity` was merged with v1.9's `main` and landed on `main` (Robin: "Yes, land it now"). Gate G0 is lifted; the next session works on `main` in a fresh worktree, not on the old branch. CCBG-75 (Antigravity Crash on Refresh) is closed by dropping `hasSource`; CCBG-76 (Probe Crash) and CCBG-77 (Gemini One-shot Retry) closed with it. versionCode and versionName are **not** bumped: that is RUNBOOK-v2.0 Step 8. The iOS parity PR #23 was based on the old branch and is retargeted by its own session.

**Still open on `main`** (the list in the block below still applies, minus "app code stays off main"): the Fold 7 and iPad Step 7 leftovers, the Android half of the Weekly-first share card (needs its own wireframe under CCRM-24 (Share Card)), Robin removing the old Ring widget (CCBG-70 (Stale Ring Widget)), then Step 8 with Robin's go in chat. Replace this block when the next step is known.

## ▶ (older, written before the landing) v2.0 arc + Gemini — finish Step 7, then Step 8 (written 2026-11-04)

**Where it stands.** Branch `worktree-v20-arc-and-antigravity` (worktree `.claude/worktrees/v20-arc-and-antigravity`),
PR robineam360/Cooldown#21, at bbc19db. **App code stays off main** until v1.9 ships (Gate G0); Robin lifted G0 *for
the device pass only*. main = 1f7fa0b (spec-only landings: §6.3 `markTime` 0951dae, §11 plan names 1f7fa0b; the
desktop pins 1f7fa0b). RUNBOOK-v2.0 Steps 1–6d ticked; **Step 7 is mostly done** (log: RUNBOOK-v2.0 "Step 7" entries;
captures `design/research/2026-11-02-v20-device-pass/`).

**Built and checked on devices since the 6d freeze** (Fold 7 release build, iPad Pro M4 Debug build): the shape
grammar (rings = 5h, bars = 7-day, no "5h" label), tap readouts, end mark, status-bar icon choice; CCBG-56–68, 71
fixed and verified; CCBG-69 closed (not reproduced); Robin's later calls — iPad shows one account at a time with no
pinned account, native iOS/iPadOS `TabView` (Liquid Glass sidebar/tab bar), Appearance › Summary order (Your order
default · Most room first · Resets soonest · Most used), the title shows Claude/ChatGPT/Gemini marks (or the app mark
where they don't fit), plan names per spec/core §11 (Claude Free/Pro/Max/Ultra; ChatGPT Free/Go/Plus/Pro 100/200/500;
Gemini Pro/Ultra 5x/Ultra 20x), no pace pip on Summary rows. **Gemini (CCRM-55) works** on both devices — Robin signed
in; the client secret is in `~/.gradle/gradle.properties` and `ios/Config/Antigravity.secrets.xcconfig` (both outside
git, copied from `~/.cooldown-private/gemini-client-secret` without printing it; proven by the Mac sign-in).

**Open, in order** (Robin, 2026-11-04: the device checks run before v1.9 is cut and v2.0 is prepared for release;
CCBG-74 is closed — his ChatGPT account was briefly Free, and he confirmed prolite = Pro 100):
1. Connect the Fold 7 and the iPad (ask Robin).
2. **iPad recheck of bbc19db**: portrait Liquid Glass tab bar, the title marks, the Summary order setting, CCBG-72
   (Live Activity follows a Usage display change), plan names on the iPad.
3. **Step 7 leftovers** (RUNBOOK log "Unverified"): a running/binding/full 5h and Headline 5-hour/Auto on it, a spent
   week, Gemini's pool shown once used and a refresh after an hour, the 4×2 picker previews. CCBG-70: Robin removes
   the old "Ring" widget on the iPad.
4. **Step 8 (release v2.0)** per RUNBOOK-v2.0 and RELEASING.md — needs G0 (v1.9 shipped first), a fresh judge plus
   Sol cross-check, and **Robin's go in chat** for the named commit and the APK/IPA sha256s.

**How the pass was run** (for the next device session): Fold over wireless adb (`adb mdns services`; the Fire TV at
192.168.0.14 is *not* the phone); USB adb answered "not responding". Keep the screen on (save and restore
`screen_off_timeout`, normally 300000). Release builds need `keystore.properties` + `ccooldown-release.jks` copied
from `~/Projects/Cooldown` (git-ignored; delete after). iPad: build from a clean copy (the nested worktree
`.claude/worktrees/v20-spec-land`, detached at the commit; `xcodegen` then `xcodebuild … DEVELOPMENT_TEAM=546C62BX57
-allowProvisioningUpdates`), install with `xcrun devicectl device install app`, screenshots with `devicectl device
capture screenshot`; the session can't tap the iPad, so Robin drives it while a 4-second capture loop runs. Home
pages, shade and Settings captures show private data: keep them out of the repo, commit only Cooldown crops.
Sub-agents run on claude-product (`model-mesh-review worker … --account ~/.claude-product`); workers can't run gradle
or xcodebuild, so the seat runs tests and commits. Robin's design decisions are recorded in the RUNBOOK-v2.0 log and
the CCBG entries.

New session in this worktree, model Opus 5.5:

> Read CLAUDE.md, WORKTREE.md, RUNBOOK-v2.0.md (Progress, Step 7 and its log) and this block of HANDOVER.md; load
> the model-mesh skill; run the git gate. Work the "Open, in order" list above: ask Robin to connect the devices,
> recheck bbc19db on the iPad, then the Step 7 leftovers; file every
> defect in BUGS.md, Robin decides what blocks, then tick Step 7. Stop and ask at anything visible beyond the frozen
> designs and at Step 8's release go. Before stopping, replace this block.

## ▶ (superseded by the block above) v2.0 arc + Gemini — Step 7, the device passes (written 2026-11-02)

Superseded 2026-11-04: Step 7 ran on the Fold 7 and the iPad (see the block above and the RUNBOOK-v2.0 log).

## ▶ (superseded by the block above) v2.0 arc — Android, iPhone and iPad (written 2026-11-02)

New session in `~/Projects/Cooldown`, **worktree ticked**, model **Opus 5.5**:

> Read CLAUDE.md, WORKTREE.md, RUNBOOK-v2.0.md and this block of HANDOVER.md, and load the model-mesh skill (you are
> the seat: Opus at effort medium; spawn only for a named purpose and name the model on every spawn). Run the git
> gate and the sweeper. Execute RUNBOOK-v2.0.md in order from its first unticked step: for each step do the work,
> run its check, tick Progress, put code, its ROADMAP/BUGS status and its `spec/mobile/surfaces/` update in one
> commit, and get one fresh Opus judge round on every code step before moving on. Gate G0: until RUNBOOK.md's v1.9
> Step 8 is ticked, app-code commits stay on your branch with the PR open and never reach `main` (Step 2's spec
> commits may land). Stop and ask me at: anything visible beyond the approved wireframes (`design/2026-11-02-*.html`),
> Step 7 (I connect the Fold 7 and the iPad), and Step 8's release go. Before you stop for any reason, replace
> this block of HANDOVER.md with the prompt for the next session.

## ▶ Desktop repo, part 1 — rename CooldownMac to CooldownDesktop (written 2026-11-02)

GitHub already renamed the repo to `robineam360/CooldownDesktop` (private; the old URL redirects). Session in
`~/Projects/CooldownMac`, **worktree not ticked** (main mode), no other session open in that repo:

> Read CLAUDE.md, WORKTREE.md, notes/README.md and HANDOVER.md, load the model-mesh skill, run the git gate. Goal:
> prepare the local repo for its new name, CooldownDesktop, per Cooldown's `docs/REPO-STRUCTURE.md` step 5. Do not
> move the folder yourself — this session runs inside it.
> 1. Check what the rename touches and report it before changing anything: `sources/ccooldown-core/UpdateCheck.swift`
>    (the repo name compiled into the update check — which builds are installed on my Mac and the testers', and
>    whether the old `CooldownMac` API URL still answers after GitHub's rename), every other in-repo reference to
>    `CooldownMac` (docs, scripts, notes, CLAUDE.md, HANDOVER.md; the product name "Cooldown for Mac" and the bundle
>    ids stay), and `git worktree list` (nine `agent-*` worktrees: say which are merged and safe to prune).
> 2. After my go: set `origin` to `https://github.com/robineam360/CooldownDesktop.git`, update the references
>    (the update-check URL as its own CCM item with an [Epic] name, gated on the tests), prune the merged worktrees,
>    commit and push.
> 3. Finish by giving me the exact Terminal commands to run after this session closes: quit any session still open
>    in the folder; `mv ~/Projects/CooldownMac ~/Projects/CooldownDesktop`; `git -C ~/Projects/CooldownDesktop
>    worktree repair`; copy Claude Code's memory folder
>    `~/.claude/projects/-Users-robinrichardrajan-Projects-CooldownMac` to
>    `~/.claude/projects/-Users-robinrichardrajan-Projects-CooldownDesktop` (copy, keep the old one); and anything
>    else you find that keys on the old path (VS Code workspaces, scripts, model-mesh lists).
> Record what you did in notes/ and replace HANDOVER's next-session block with part 2 below.

## ▶ Desktop repo, part 2 — the weekly-first arc on the desktop (written 2026-11-02)

After the move, session in `~/Projects/CooldownDesktop`:

> Read CLAUDE.md, WORKTREE.md, notes/README.md and HANDOVER.md; load the model-mesh skill; run the git gate and the
> sweeper. Call Astra with `CODEX_BIN=/Applications/ChatGPT.app/Contents/Resources/codex-cli/bin/codex`.
>
> **Context.** The mobile repo (`~/Projects/Cooldown`) decided and approved a new arc on 2026-11-02 for Android
> and iOS: CCRM-96 (Weekly First), CCRM-97 (Pace Number), CCRM-98 (Summary Tab), CCRM-99 (Model Limits Toggle),
> CCRM-100 (Vs Pace Display). Why: the weekly window is the only limit every plan carries (Claude Ultra dropped the
> 5-hour limit for verified accounts on 2026-10-30; ChatGPT Pro has had none since 2026-07-12). The shared maths is
> in Cooldown's master spec: `spec/core/BEHAVIOR-SPEC.md` §6.1 (the Pace number: formula, bands, allowance) and
> §6.2 (when the 5-hour session binds), cases in `spec/core/fixtures/pace/cases.json`. The mobile product choices
> are in `spec/mobile/BEHAVIOR-MOBILE.md` §5, and the approved mobile wireframes are Cooldown's
> `design/2026-11-02-*.html` (weekly-first-pace, pace-line-label, summary-tab, model-limits-toggle,
> vs-pace-display, ios-weekly-first). Read them as the reference; the desktop's own layer decides its surfaces.
>
> **1. Bring in the shared spec** — Cooldown `docs/REPO-STRUCTURE.md` step 3 (Astra-reviewed 2026-10-23). Pin
> Cooldown commit `27929a239692c772bb615cbc96c7ef614ef948e3` (on Cooldown `main`). `contract/` becomes `spec/`:
> `spec/core/` = a verbatim copy of Cooldown's `spec/core/` at that commit (`git -C ~/Projects/Cooldown fetch`,
> then `git -C ~/Projects/Cooldown archive <sha> spec/core | tar -x`), with a `spec/core/PIN` naming it; and
> `spec/desktop/` = everything the core cut that is desktop's (alerts §8, polling cadence, gauge geometry, Mac
> surfaces, §9.3–9.5, §11 Ledger, and the ledger/logins/pricing/alerts fixtures). Diff the current `contract/`
> against the pinned core first: anything the desktop has that the core lacks is either desktop layer or a core fix
> that goes to Cooldown first, through a worker rooted there. Move the tests' fixture paths, add the pull script and
> the pin test the plan names; tests green before and after; gate it per model-mesh.
>
> **2. Decide the desktop version of the arc, one question at a time, wireframe first** (CLAUDE.md §1). Weekly
> leads the menu-bar item and the popover, with 5h as the companion; a per-account Headline (Weekly · 5-hour ·
> Auto), and the §6.2 takeover for the single-window menu-bar item; Pace words (band · allowance) on weekly-length
> windows replacing the gap verdict, the signed Pace never printed; the pace-mark caption under bars; Vs pace as a
> third Used/Left value; a Summary view of all accounts ranked by room to spare, with a Pace map; a per-account
> "Show model limits" switch; and a 5h-first path for existing users. Map each onto the desktop's own surfaces
> (menu-bar item, popover/panel, widget, Settings, Usage pane) and draw wireframes with every state — layouts may
> differ from mobile; the numbers may not. Mac first; keep each decision written so Windows and Linux can follow.
>
> **3. Then** file the CCM items with [Epic] names, write the desktop rules into `spec/desktop/` (fixtures where a
> desktop number exists), and write the desktop runbook for Astra review. Anything shared that looks wrong goes to
> Cooldown's `spec/core/` first.

## ▶ iOS track — a separate session, runs beside v1.9 (written 2026-10-24, after the iPad device check)

> CCRM-94 (iOS App) is built and on main (last 0a6b6fb): the app, widgets rev C (Bars small; the Overview as
> account cards in five tiers across Medium, Large and Extra Large; the Ring dropped), lock-screen widgets, the
> Control Center control, reset alerts, the Live Activity Duet, the iPad sidebar 5h/Weekly switch, and Android's
> Appearance, Theme colour and account extras. Weekly-only plans lead with Weekly everywhere. Designs approved
> 24 Oct: `design/2026-10-24-ios-widgets.html`, `-ios-sidebar-window.html`, `-ios-appearance-accounts.html`.
> The iPad (UDID 00008132-001C398E14D9001C) runs the latest build, signed on the Sedin team
> (`DEVELOPMENT_TEAM=546C62BX57 -allowProvisioningUpdates`, never committed); install with
> `xcrun devicectl device install app`. Debug builds print `[LiveActivity]` lines to a
> `devicectl device process launch --console` session; widget crashes are in the device's systemCrashLogs.
> Still open from the device check: (1) a reset alert with the window set to "Always" (none arrived on "If busy",
> correctly, at a 55% peak); (2) on the iPad lock screen, tapping a second placed widget didn't reopen its Account
> picker — unresolved, a screen recording would help. Then CCRM-95 (Dual Release) phase B: the IPA to colleagues
> through the EAM360 team (TestFlight or ad hoc), which waits on EAM360 agreeing to publish; one GitHub release
> carries both the APK and the IPA, never an iOS-only one. Separately, in the desktop repo: REPO-STRUCTURE step 3.

## ▶ v1.9 is published (2026-11-05) — what is left, then the v2.0 session

**Published.** GitHub release **v1.9** (APK only, no AAB), `releases/latest` = v1.9. Release commit
`3905c147865bee70da39429b3a6ab81873070575`, tag `v1.9`, CI green on it. **Uploaded asset: sha256
`6ff15bdc64cf8544b28d948bd6ed59a8bb9961ffcd893c005154268180736037`**, 1.9 / 25, signer = the trusted digest. It is a clean
rebuild of the tagged commit and **not** the earlier `8dad5c87…2e7e` build (a rebuild is not byte-identical); the
rebuild is what was tested on the Fold 7. The crash that blocked the first candidate was CCBG-75 (Antigravity Crash on Refresh): a Gemini
account left on a phone by a v2.0 build made every v1.9 refresh throw; fixed in e6130b8 and shipped. RUNBOOK Step 8 Log has the full record.
**Gate G0 is lifted** for the v2.0 branch (PR #21), with one obligation: **the v2.0 merge must drop `hasSource` in
`UsageRepository.kt` (CCBG-75's guard) once `AntigravitySource` lands**, and CCBG-76 (Probe Crash) / CCBG-77 (Gemini One-shot Retry) (both Low, filed) go with it.

**Done on the phone (2026-11-05, after publishing):** screen timeout restored to 300000; the published asset installed with
`adb install -r` (installed sha256 = `6ff15bdc…6037`, 1.9 / 25); the crash card unchanged ("7 reports, newest 10:18 AM"), crash log buffer empty.
Robin tapped Check for updates and it reads up to date: **Step 8 is closed.**

**Robin, morning questions still open:** keep the FGS demo video (recorded on v1.9) or re-record on v2.0? Keep the Play feature graphic or
redo it after CCRM-101 (Icon v3)? Anything in `release/play/CHECKLIST.md` to decide now? Play is after v2.0.

The v2.0 session prompt is the "v2.0 arc" block above (Gate G0 no longer applies).

---

### What changed on 2026-09-25 (Step 4, the short version)

**The four widgets are built** — CCRM-78 (Widgets Reborn) to CCRM-82 (Accounts Strip) read Built:
Ring, Number, Countdown and "All accounts" providers (R9 names), the config screen, the on-face
chips and account cycler, the one transition alarm, and the system receiver. All four were
placed on an API 36 emulator and every R7 trigger redrew them; that pass found and fixed
cover-cell overflows and broken chip backgrounds, now guarded by `WidgetFitTest`. The Countdown
ships a live H:MM:SS count (H:MM is not reachable through RemoteViews). Calls made: the widget
bars take rev D's 3 dp tick and the Number figure keeps its severity colour (Robin); "No reading
yet", R7's fourth kind (the stamp's weekday) and the Strip 4×1 "Free" placement (Fable).

### Open for Robin or the Step 7 device pass

- A system light/dark switch has no R7 trigger: widgets keep the old theme until the next redraw.
- A widget the launcher placed without config, reconfigured later, shows "Add widget" rather
  than "Save changes".
- A long unassigned label ("Personal (unassigned)") pushes the Ring 2×2's "as of" stamp off
  its row.
- One UI's handling of `configuration_optional` and `previewLayout` (the Pixel launcher skipped
  config on add and showed the previews).
