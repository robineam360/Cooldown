# Store readiness audit — the first Play and App Store release (2026-12-04)

Built from the repo at `e35a55b` (branch `claude/store-readiness`). Docs only: nothing was changed, uploaded or
opened in a console. "Not verified" marks what the repo does not record.

**States:** **ready** · **stale — needs X** · **missing** · **Robin's action**.
**Who:** *worker* (a session in this repo) · *coordinator* (the orchestrating session) · *Robin* (in a console).

## 0. Facts this audit rests on

- v2.0 shipped 2026-11-19: GitHub APK versionCode 27 at `37bc83f`, TestFlight 2.0 (3) (`RUNBOOK.md:1536-1566`).
  The tree still reads versionCode 27 / "2.0" (`app/build.gradle.kts:25-26`) and iOS 2.0 (3) (`ios/project.yml:21-22`).
- Play release 26 was prepared on 2026-11-18 and never submitted; the submission gate returned `blocking`
  (`RUNBOOK.md:1643-1665`). Robin then held both stores until all three providers consent (`RUNBOOK.md:1684-1686`).
- **The 2026-12-04 lift of the hold is not recorded anywhere in the repo.** `RUNBOOK.md:1692` still reads "The store
  hold stands". The memory index points at a ROADMAP "Plan of record"; no such section exists in `ROADMAP.md` (grep).
  Record Robin's decision first (step 1 of §5). *Coordinator's note, same day: recorded since in `c6396a6` —
  ROADMAP "Plan of record", RUNBOOK Step 8 Log, HANDOVER.*
- **Conflict on the Play account.** `ROADMAP.md:2176-2180` (CCRM-66 (Play Store Launch) status) still says a
  **personal** account with a 12-tester, 14-day closed test. The newer records say EAM360's **organisation** account and
  no closed test: `release/play/CONSOLE-STEPS.md:7-12`, `release/play/CHECKLIST.md:3`, `RUNBOOK.md:1573-1574`, and the
  Console itself on 2026-11-18 ("The dashboard offers Production directly; no closed-test gate", `RUNBOOK.md:1607`).
  Memory agrees with the newer records. CCRM-66's status line is stale.
- **Conflict on Gemini.** The precedent research says store builds ship **without Gemini**
  (`design/research/2026-11-19-provider-signins-precedent.md:162-181`). Robin's lift (per this audit's brief) keeps all
  three providers. No code gate for Gemini exists in the `play` flavor today (not verified beyond the research's list).

## 1. Google Play (EAM360 organisation account, app "EAM360 Cooldown", package `com.robin.claudeusage`)

| # | What | Where | State | Who |
|---|---|---|---|---|
| P1 | Account access, admin rights | `RUNBOOK.md:1604-1636` | **ready** — Robin is an admin since 2026-11-18 | — |
| P2 | App record created, Free, en-GB | `RUNBOOK.md:1605-1607` | **ready** | — |
| P3 | Play App Signing with our key (`8B:C2:…:F6:4F`) | `RUNBOOK.md:1636-1639` | **ready** (done, permanent) | — |
| P4 | The release: 26 (2.0) sits in Production as a draft; AAB 26 is a draft on Internal testing | `RUNBOOK.md:1640-1649` | **stale — needs 28+.** Discard release 26; build `bundlePlayRelease` from the 28 release commit with RELEASING.md §5's checks; new Production release | worker builds; Robin uploads |
| P5 | Play-signed universal APK digest = trusted digest | `RUNBOOK.md:1656-1657`, `CONSOLE-STEPS.md:127-128` | **missing** — never checked on 26; run on 28 | Robin reads it; worker compares |
| P6 | Staged rollout (planned) vs "Start full rollout" (as saved) | `RUNBOOK.md:1648`, `:1657` | **stale — needs a choice** (gate finding 5) | Robin |
| P7 | Managed publishing | `RUNBOOK.md:1649` | **ready** — on since 2026-11-18 | — |
| P8 | App name, short description (75), full description (3,930) | `release/play/listing.md` §1–3 | **stale — needs the beta batch.** Line 80 "It can carry two accounts at once" → a group with 1–3 accounts; 5h hidden where a plan has none (CCRM-121 (No 5h Hidden)); widget group filter (CCRM-123 (Widget Group Filter)); the store draft in the Console is the old text | worker drafts; Robin pastes |
| P9 | Release notes (420/500) | `release/play/listing.md` §6 | **stale — needs a rewrite**: says "Cooldown 2.0" and "carries two accounts"; the 28 versionName is not decided in the repo (not verified) | worker |
| P10 | App icon 512 | `release/play/app-icon-512.png` | **ready** (Icon v3, uploaded) | — |
| P11 | Feature graphic 1024×500 | `release/play/feature-graphic.png` | **ready** — shows no surface the batch changed (not re-checked against the batch pixel by pixel) | — |
| P12 | Phone screenshots, 8 | `release/play/screenshots/` | **stale** — see the list below | worker shoots on the 28 build; Robin approves and uploads |
| P13 | Foldable screenshots, 5 | `release/play/screenshots-foldable/` | **stale — likely**; also show CCBG-105 (Corner Label Collision), fixed in `5f33b6a` (`listing.md:167`) | worker; Robin uploads |
| P14 | FGS video (27 s) and its YouTube link | `release/play/fgs-demo.mp4`; `RUNBOOK.md:1646` | **stale — likely**: recorded on 26's Duet notification, before the group/count layout (CCRM-122 (Third Account)). Re-record on 28 | worker records; Robin uploads unlisted |
| P15 | FGS declaration text (856 chars in the Console) | `release/play/fgs-declaration.md` | **ready** — text names all three; re-read against the batch | worker re-reads |
| P16 | Data safety | `release/play/data-safety.md`; `RUNBOOK.md:1613-1615` | **stale — needs a decision**: gate finding 3 (User IDs "required" vs the sample mode) is open. Batch removed the provider `<queries>`; no new data leaves the phone (not verified in code) | worker drafts; Robin submits |
| P17 | App access ("full access" ticked, sample mode) | `release/play/app-access.md`; `RUNBOOK.md:1609-1610` | **stale — needs a decision**: gate finding 2 ("full access" vs the notification and widgets needing a real account) | Robin |
| P18 | Content rating (IARC: Everyone, PEGI 3, 3+) | `RUNBOOK.md:1611-1612` | **ready** | — |
| P19 | Target audience 18+, ads No, AD_ID No, gov/finance/health No | `RUNBOOK.md:1610-1612` | **ready** | — |
| P20 | Device and Network Abuse question (provider terms) | `RUNBOOK.md:1651-1655`; `design/research/2026-11-18-provider-terms-store-review.md:37-40` | **Robin's action** — gate finding 1, open; the lift answers it by accepting the risk, which must be on the record | Robin (maybe EAM360's owner) |
| P21 | "Independent community project" wording vs an EAM360 listing | `listing.md:117`; `RUNBOOK.md:1657` | **stale — needs a wording call** (gate finding 6) | worker drafts; Robin approves |
| P22 | Privacy policy URL and deletion anchor resolve, name EAM360 Cooldown | `docs/privacy.md:10-11`; `RUNBOOK.md:1658` | **ready** (200 on 2026-11-18); re-check on the day | worker |
| P23 | Store settings (Tools, contact, website) | `RUNBOOK.md:1620-1622` | **ready** | — |
| P24 | Fresh submission gate on 28 (judge + other family, it publishes) | `RUNBOOK.md:1650` | **missing** — the 26 packet is void | coordinator |
| P25 | Upload rules on the day (target API 36, 16 KB pages) | `CONSOLE-STEPS.md:174-175` | **ready** on 26 (`RUNBOOK.md:1641-1642`); re-read Play's rules on the day | worker |

**Phone screenshots against the beta batch** (`release/play/screenshots/`, captured 2026-11-17 on 26):
- `08-settings-alerts.png` — **stale, certain.** Shows "First" / "Second · optional" pickers, "Tapping a number opens"
  and "Status-bar icon shows", all removed (CCRM-122 (Third Account), CCRM-124 (Tap to All)).
- `03-notification-duet.png` — **stale, likely.** The two-account expanded notification predates the group and count
  (1–3 accounts) layout. ChatGPT already shows no 5h ring there.
- `02-summary.png`, `07-share-snapshot.png` — **check**: Summary rows and the snapshot drop 5h for no-5h plans
  (CCRM-121 (No 5h Hidden)).
- `05-widgets.png` — **check**: the Strip gained a group filter (CCRM-123 (Widget Group Filter)); an "All" Strip may look the same.
- `01-main-weekly.png`, `04-chart-chatgpt.png`, `06-accounts.png` — **check**: the account tile drops 5h where a plan
  has none; otherwise not touched by the batch.
- Foldable: `fold-01-inner-summary.png`, `fold-03-cover-summary.png` (Summary rows), `fold-05-inner-settings.png`
  (Settings › Accounts) — **check**; all five carry CCBG-105.

## 2. App Store (EAM360 team, "EAM360 Cooldown", app id 6835858365)

**What exists** (`RUNBOOK.md:1482-1503`, `:1550-1551`, `:1670-1673`):
- App record made by Xcode; name EAM360 Cooldown; SKU `com.eam360.cooldown`; bundle `com.robinrichardrajan.cooldown`;
  primary language English (U.S.).
- TestFlight: builds 2.0 (1)–(3) approved in EAM360 (internal) and Public Beta (external); public link live; 2.0 (3)
  expires 17 Feb 2027 (`README.md:16`).
- Mac (Apple Silicon) and Vision Pro availability unticked.
- Test Information, beta review notes (`release/testflight/beta-review-notes.md`), privacy URL, encryption via
  `ITSAppUsesNonExemptEncryption` false.
- App Privacy "Data Not Collected": planned in `RUNBOOK.md:1473`; **not verified** that it was saved (Step 6's Log
  does not say).

**What a first App Store review needs that TestFlight did not:**

| # | What | Where | State | Who |
|---|---|---|---|---|
| A1 | Build 2.0 (4) (or the 28 version) archived per RELEASING.md §6 | `ios/project.yml:21-22`; `RELEASING.md:218-238` | **missing** | worker bumps; Robin archives and uploads |
| A2 | iPhone screenshots (6.9" or 6.5" class) | none in the repo | **missing** | worker shoots (simulator or device, sample or real data, no e-mails); Robin uploads |
| A3 | iPad screenshots (13" class; the app runs on iPad) | none in the repo | **missing** | same |
| A4 | Name, subtitle (30), promotional text, description, keywords (100) | none for the App Store; `release/play/listing.md` is the nearest source | **missing** | worker drafts; Robin pastes |
| A5 | Support URL (required), marketing URL (optional) | none recorded | **missing** — GitHub page or Issues is the likely answer | Robin |
| A6 | App Privacy labels on the App Store page | `release/testflight/privacy-ios-draft.md`; `docs/privacy.md` iOS section | **not verified** (see above); re-read on the day | Robin |
| A7 | Age rating questionnaire | none recorded | **missing** (TestFlight external review may have asked; not verified) | Robin |
| A8 | Pricing (Free) and availability (countries) | none recorded | **missing** | Robin |
| A9 | App Review notes and sample mode for review | `release/testflight/beta-review-notes.md` | **stale — needs the batch**: Live Activity rows now 1–3 by group; add the 5.2.2 answer (A10). Sample mode itself is **ready** (`ios/App/UI/SampleMode.swift`) | worker |
| A10 | Guideline 5.2.2 answer ("specifically permitted … Authorization must be provided upon request") | `design/research/2026-11-18-provider-terms-store-review.md:41-42`; `…-precedent.md:63-64` | **missing — no written permission exists.** OpenAI support said it cannot give written approval; Anthropic and Google had not replied by 2026-11-20 (`RUNBOOK.md:1674-1692`). A review that asks cannot be answered with proof | Robin decides; worker drafts the notes |
| A11 | Content rights declaration (third-party content: provider names and logos) | none recorded | **missing** | Robin |
| A12 | Version release: manual release after approval | none recorded | **missing** — the App Store's analogue of Managed publishing | Robin |
| A13 | Fresh gate before "Submit for Review" (it publishes) | — | **missing** | coordinator |

## 3. Docs that state the old hold or the old risk wording

Quoted exactly; not rewritten here.

- `README.md:13` — "We plan to release on Google Play and the App Store once Anthropic, OpenAI and Google have each
  reviewed and approved how Cooldown reads plan usage from their services."
- `README.md:62` — "No provider has approved this. A provider can change or close this route at any time, sign
  Cooldown out, or act on an account that uses it. Use it at your own discretion." (still true; keep or sharpen,
  Robin's call)
- `release/docs/src/guide.html:125` and `:172` — the same sentence as `README.md:13`.
- `release/docs/src/guide.html:169` (page 4 box) — the same text as `README.md:62`.
- `release/docs/src/guide.html:375` — "Beta. Store releases follow once each provider has reviewed and approved it."
- `release/docs/src/brochure.html:307` — "We plan to release on Google Play and the App Store once Anthropic, OpenAI and
  Google have each reviewed and approved how Cooldown reads plan usage from their services."
- `RELEASING.md:204` — "Until v2.0 ships, iOS distribution is GitHub plus TestFlight only; Google Play and the public
  App Store come after v2.0."
- `release/testflight/README.md:4` — "Google Play and the public App Store stay out until after v2.0." and `:8` — "It
  is a TestFlight-only app for colleagues, not on the public App Store."
- `ROADMAP.md:1572` — "the Play side waits until after v2.0 (CCRM-66 (Play Store Launch))."
- `ROADMAP.md:2176-2180` — CCRM-66's status: personal account and closed test (see §0).
- `RUNBOOK.md:1685` — "Play and the App Store wait until **all three** providers consent." (a Log line: append, do not
  edit)
- `HANDOVER.md:50` — "**Play and the App Store wait** until Anthropic, OpenAI and Google all consent" and `:58` —
  "Store submission resumes only when all three have consented."
- `docs/privacy.md:10-11` — "On Google Play and the App Store it is published by EAM360 under the name **EAM360
  Cooldown**" — **ready**, already written for the stores.
- **About text:** the in-app About cards (`app/src/main/java/com/robin/claudeusage/SettingsScreen.kt:3486`,
  `ios/App/UI/SettingsHistory.swift:264`) carry only the unofficial notice, no hold — **ready**. The GitHub repo's
  About description lives on GitHub, not in the repo — **not verified**.
- **Release-notes template:** none exists; RELEASING.md:141-142 names one file per version. The newest,
  `release/docs/release-notes-v2.0.md:43-44`, says iOS is "a public beta on TestFlight" — right for v2.0, to be
  replaced in the next notes.
- Not the hold but stale from the beta batch: `README.md:36` ("can carry two accounts side by side") and `README.md:86`
  ("Pick a first account and, if you like, a second"); the PDFs built from `guide.html` and `brochure.html` follow
  their sources.

## 4. Risks Robin should decide knowingly

- **Provider logos.** Anthropic's auto-reply says any logo use needs prior written approval (`RUNBOOK.md:1676-1677`);
  none was given. A store listing whose screenshots show the Claude mark is the visible case; the app keeps the logos.
- **Strike risk for EAM360's other apps.** A Play removal or suspension counts against the account, and repeated
  strikes can end it and "any related" accounts (`…-terms-store-review.md:37-40`); EAM360's account has live apps.
- **Gemini in store builds.** Google's Antigravity terms name this use as a breach, with confirmed user suspensions
  (`…-precedent.md:148-166`); the research said ship stores without Gemini. Keeping it is the highest of the three.
- **Claude sign-in (context for the two above).** Anthropic's page forbids third-party Claude.ai login
  (`…-precedent.md:46-64`); Apple 5.2.2 asks for proof of permission on request (A10).

## 5. Suggested order, with rough effort

1. **Record the decision** (coordinator, 15 min): Robin's 2026-12-04 lift, the logos and Gemini call, and the risk
   acceptance for P20 in `RUNBOOK.md` Step 8's Log and CCRM-66; fix CCRM-66's personal-account status.
2. **Robin decides the open gate items** (Robin, 15 min): P6 staged rollout, P16 data safety "required", P17 "full
   access", P21 wording, A10 what to tell Apple, A5 support URL.
3. **Ship the next beta** (coordinator + workers; per the brief): versionCode 28, iOS 2.0 (4), from one release commit.
4. **Copy pass** (worker, 1–2 h): `listing.md` §2–3 and §6 for the batch; App Store copy (A4); review notes (A9);
   Data safety and App access drafts per step 2.
5. **Assets on the 28 build** (worker with Robin at the Fold 7, 2–3 h): the 8 phone and 5 foldable Play shots, the FGS
   video; iPhone and iPad App Store shots (A2, A3, another 1–2 h).
6. **Docs pass** (worker, 1 h): §3's sentences, the guide and brochure PDFs rebuilt, HANDOVER and RELEASING.
7. **Play** (worker builds the AAB, 30 min; Robin in the Console, 1 h): discard 26, upload 28, digest check (P5),
   listing and assets, fresh gate (P24), submit with Managed publishing on.
8. **App Store** (Robin in App Store Connect, 1–2 h): metadata, screenshots, privacy, age rating, pricing, content
   rights, manual release, fresh gate (A13), submit.
9. **After approval** (Robin, minutes): Publish on Play, release on the App Store; then step 6's store links.
