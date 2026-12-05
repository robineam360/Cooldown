# Google Play store listing — draft copy

This is the draft copy for the Play Console's **Main store listing**, written for RUNBOOK Step 6,
CCRM-90 (Listing Pack). **Nothing here is published** until CCRM-66 (Play Store Launch), which
is Robin's decision; v1.9 only goes as far as the Console account and the internal-testing track.
Every limit below is Play's character limit as of drafting: **re-read it on the day** in the
Console before pasting, because Play changes them. Counts were measured with Python `len()` on the
exact text (an em dash counts as one character). Provider names appear only as nominative use
(which accounts the app works with), never as the app's own name, icon or graphic.

**Rewritten for v2.0 on 2026-11-11** (RUNBOOK Step D1), row by row against
[V2.0-ASSET-CHECK.md](V2.0-ASSET-CHECK.md). It describes the app as it will be once the v2.0 feedback
items, CCRM-105 to CCRM-113 (Duet Stack to Sample Port), are built; **read every claim against the
v2.0 release build before pasting** (Step 5 shoots the same build).

| Asset-check row | Verdict | What changed | Count / limit |
|---|---|---|---|
| Short description | Rewrite | Weekly leads, pace added (§2) | 75 / 80 |
| Full description, opening line | Wrong for v2.0 | Names Gemini | in the full text |
| "Good to know" Gemini line | Wrong for v2.0 | The greyed-out line is gone; Gemini's sign-in is under *Sign-in*, and one line says what a Gemini account shows | in the full text |
| "What it shows" | Incomplete | Weekly first with the 5h ring; the pace mark and the pace line naming the reset (CCRM-108 (Reset Named)); the Vs pace figure; the day grid (CCRM-107 (Day Grid)); per-model limits and their switch; a new *Summary* section with the Pace map | in the full text |
| Always-on notification | Wrong for v2.0 | Weekly bar and figure, 5h ring, two accounts at once (CCRM-103 (Hybrid Notification), CCRM-105 (Duet Stack)) | in the full text |
| Home-screen widgets | Check | The fourth face is the Strip, as the picker names it | in the full text |
| Several accounts | Extend | Gemini, the Personal/Work tag and the Summary filter (CCRM-110 (Account Tags)) | in the full text |
| Sharing | Add | One account's card or the Summary snapshot (CCRM-112 (Summary Snapshot)) | in the full text |
| — | New | *Try it first*: the sample mode, CCRM-113 (Sample Port) | in the full text |
| Privacy, recipients | Wrong for v2.0 | Each token goes only to its own service: Anthropic, OpenAI or Google | in the full text |
| Full description, whole | — | Measured after the rows above | 3,985 / 4000 |

Kept as they were: the app name, "Please read: this app is unofficial", the account-risk line, category,
contact, website and the privacy policy URL (the policy itself gains the Google rows in the same
commit as this rewrite). The text dropped to fit 4000: the second opening paragraph, the Compact /
Comfortable sentence and the expanded notification's per-model rows.

## 1. App name (limit 30)

None of these contains Claude, ChatGPT, OpenAI, Anthropic, Gemini or Google (checked).

| | Name | Chars |
|---|---|---|
| **Chosen (Robin, 2026-11-17, RUNBOOK Q7)** | `EAM360 Cooldown` — matches the App Store record | 15 |
| Drafted earlier | `Cooldown — AI usage limits` | 26 |
| Alternative A | `Cooldown: AI Usage Limits` | 25 |
| Alternative B | `Cooldown — Usage Limit Meter` | 28 |

## 2. Short description (limit 80)

No provider names in any of these (checked). v2.0: the weekly window leads, CCRM-96 (Weekly First).

| | Text | Chars |
|---|---|---|
| **Recommended** | `See your weekly and 5-hour AI usage limits, your pace, and when they reset.` | 75 |
| Alternative A | `Weekly and 5-hour AI usage limits, your pace and resets, at a glance.` | 69 |
| Alternative B | `Your AI usage limits on a notification, widgets and one summary page.` | 69 |
| v1.9 (replaced) | `See your 5-hour and weekly AI usage limits, and when they reset.` | 64 |

## 3. Full description (limit 4000)

**3,985 characters** for v2.0 (measured on the text inside the block, trailing newline excluded; blank
lines count). Plain text with "•" bullets, no markdown inside the copy. Every claim is taken from the
approved v2.0 designs and ROADMAP.md; it deliberately omits the GitHub update check (the Play build has
none), the build story and version history. Gemini is named only as an account the app reads.

```text
Cooldown shows how much of your AI usage limits you have used, and when they come back, for your Claude, ChatGPT and Gemini accounts, in places you can see without opening anything.

What it shows
• The weekly window first, with the 5-hour window beside it as a small ring: how much is used, and when each one resets
• Pace: a mark on every bar shows where even use would be by now, and one line says how far ahead or behind you are and when the window resets, such as "6d 23h behind · resets Wed 12:30 PM"
• A big figure for what you have used, what is left, or your distance from the pace mark: green with room to spare, red when ahead of it
• Charts with a column for every day of the week, and a forecast of where the window will end, from a local history of your readings
• Per-model weekly limits where your plan has them, with a switch to hide them
• Usage history by 5-hour session and by week, and a Plan Fit view that says whether your plan fits how you use it
• Pay-as-you-go usage credits, where your plan has them

Summary
With two or more accounts, the app opens on All: every account's week on one page, ranked by the most room for the time left, or in your own order. The Pace map plots each account against its own week; tap a dot for its details.

Always-on notification
A silent notification shows the weekly window as a bar with the pace tick and a big figure, and the 5-hour window, where your plan has one, as a ring beside it. It shows All, Personal or Work, one to three accounts. Expand it for reset times and a one-tap refresh. The status-bar ring follows the first.

Reset pings
For every account, choose Off, If busy or Always for a ping when the 5-hour window resets, and again for the weekly window.

Home-screen widgets
Four faces: Ring, Number, Countdown and Strip, which carries up to four accounts and can show just Personal or Work. Each fills whatever size you place it at.

Several accounts
Mix as many Claude, ChatGPT and Gemini accounts as you use. Each has its own tab, colour and pings, and a Personal or Work tag filters the Summary. Light and dark themes, 15 theme colours and Material You.

Sharing
Share one account's usage, or a snapshot of the whole Summary, as an image. Account names are shown; email addresses never are.

Try it first
Tap "Try with sample data" on the first screen to see every tab with three made-up accounts. Nothing is fetched, sent or saved.

Sign-in happens on the phone
• Claude: sign in through your browser, then paste the code the page shows
• ChatGPT: type a short code at auth.openai.com on any device
• Gemini: sign in on Google's own page, then paste the code it shows
No computer and no copied token are needed.

Good to know
• Claude accounts need a Pro, Max or Team plan. A Free account can sign in, but Anthropic's usage endpoint refuses it, and the app says so.
• Gemini accounts show the usage windows that Google's Antigravity reports for your Google account.
• The app only reads usage. It never sends prompts and never spends your quota.

Privacy
• Your sign-in tokens stay on your device, encrypted with the Android Keystore
• Each one is sent only to its own service: Anthropic, OpenAI or Google
• No servers, no analytics, no ads, and no tracking or crash-reporting SDKs
• Crash reports stay on your phone until you choose to share them

Free and open source. The code is at github.com/robineam360/Cooldown

Please read: this app is unofficial
Cooldown is an independent project by EAM360. It is not affiliated with, endorsed by or supported by Anthropic, OpenAI or Google. "Claude" is a trademark of Anthropic, PBC. "ChatGPT" is a trademark of OpenAI. "Gemini" and "Antigravity" are trademarks of Google LLC. Provider names are used only to describe which accounts the app works with.

Account risk: Cooldown reads undocumented usage endpoints using your own sign-in. The providers have not sanctioned this, so they could revoke the sign-in or flag the account. Use it at your own discretion.
```

## 4. Category and contact details

- **Category:** Tools. It is a small utility that sits in the notification shade and on the home
  screen; Productivity implies task or work management, which it is not.
- **Tags:** pick from Play's own tag list in the Console on the day (it is a fixed list);
  usage tracking, widgets and notifications are the closest fits.
- **Contact email:** robin@eam360.com
- **Website:** https://github.com/robineam360/Cooldown
- **Privacy policy URL:** https://github.com/robineam360/Cooldown/blob/main/docs/privacy.md
  (the policy file is CCRM-89 (Privacy Policy) work; check the URL resolves before submitting)

## 5. Graphics checklist

- [x] **App icon, 512×512 PNG** — `release/play/app-icon-512.png`, exported 2026-11-18 with headless Chrome
  from CCRM-101 (Icon v3)'s master `design/icon-v3/shared-pace.svg` (full-bleed plate; Play applies its own
  mask). No provider marks on it.
- [x] **Feature graphic, 1024×500** — `release/play/feature-graphic.png` (24-bit RGB, no alpha), exported
  2026-11-17 (RUNBOOK Step 5) from variant C of `design/2026-11-11-play-feature-graphic-v20.html`
  (`?only=c`), approved by Robin on 2026-11-11.
- [x] **Phone screenshots, 8** — `release/play/screenshots/`, captured 2026-11-17 on the v2.0 release build
  (8deaf01) on the Fold 7 cover screen, real accounts, cropped to 1080×2160 (Play's 2:1 rule; Q3). Upload in
  this order:
  1. `01-main-weekly.png` — an account tab, Weekly first, Fable cap, the 7-day chart and its projection
  2. `02-summary.png` — the Summary (All), every account ranked
  3. `03-notification-duet.png` — the always-on notification, Duet, expanded (the shade held nothing else)
  4. `04-chart-chatgpt.png` — a ChatGPT tab, the weekly chart against even pace
  5. `05-widgets.png` — the widget faces on one home-screen page
  6. `06-accounts.png` — Settings → Accounts, Claude, ChatGPT and Gemini with Personal/Work tags; **the
     e-mail line under each name is blanked** (Robin, 2026-11-17)
  7. `07-share-snapshot.png` — the Summary share snapshot
  8. `08-settings-alerts.png` — Settings → Alerts
  Every shot was checked for e-mail addresses and other private data before commit.
- [x] **FGS demo video** — `release/play/fgs-demo.mp4`, re-recorded 2026-11-17 on the release build
  (switch on → Duet notification → expand → Refresh → switch off), 27 s, no e-mail on screen; Robin
  uploads it to YouTube unlisted and pastes the link into the FGS declaration.
- A provider logo that appears inside the app's own UI in a screenshot is fine (it is the real
  UI). No screenshot may be framed, captioned or arranged to suggest endorsement by a provider.
- [x] **Foldable screenshots, 5** — `release/play/screenshots-foldable/`, captured 2026-11-18 on the Fold 7 (release
  build 2.0 (26), real accounts, Summary on All, Pace map with Trails off, no e-mail on screen). Play's required trio:
  1. `fold-01-inner-summary.png` — unfolded, portrait, 1:1 (1968×1968; full screen with the taskbar hidden, status bar
     cropped)
  2. `fold-02-inner-landscape.png` — unfolded, landscape, 4:3 (2184×1638)
  3. `fold-03-cover-summary.png` — folded cover screen, 10:16 (1250×2000; sides padded with the app background)
  4. `fold-04-inner-account.png` — unfolded, the Product tab: weekly and Fable bars over the two side-by-side charts, 1:1
  5. `fold-05-inner-settings.png` — unfolded, Settings → Accounts in two columns, 1:1; **every e-mail line blanked**
  They show CCBG-105 (Corner Label Collision); retake if it is fixed before launch.
- [ ] **7-inch and 10-inch tablet screenshots** — optional.

## 6. Release notes on Play — the closed track and production (limit 500)

Pasted at CONSOLE-STEPS.md step 26 (and again for production). Plain text, the app only. Written
2026-11-11 (RUNBOOK Step D1) from `release/docs/release-notes-v2.0.md`; **updated 2026-12-05 for version
2.0.1** (the first Play release is built from v2.0.1, versionCode 28), now **443 characters**. Re-read
Play's limit on the day.

```text
Cooldown 2.0.1, the first release on Google Play.
• Gemini accounts, beside Claude and ChatGPT
• The weekly limit leads, with a 5-hour ring and a pace line that says when it resets
• A Summary page with every account and a Pace map
• An always-on notification for a group (All, Personal or Work) of one to three accounts, and four home-screen widgets
• Personal and Work tags, and a shareable snapshot
• Try with sample data, no account needed
```
