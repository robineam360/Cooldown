# App Store listing — first draft

Draft copy for App Store Connect, app "EAM360 Cooldown" (iPhone and iPad). **Nothing here is submitted.** Robin
reads it first; the submission still passes its gate and needs Robin's Go. Counts were measured with Python `len()`
on the exact text. Re-read Apple's limits in App Store Connect on the day.

Source: `release/play/listing.md` (nearest text), `spec/mobile/surfaces/` (what the iOS app shows), README "Before you
install", `docs/privacy.md`. It describes only what the iPhone and iPad app has: no always-on notification and no
status-bar ring (Android only).

**Not verified (so left out of the copy):** that Plan Fit and pay-as-you-go credits exist on iOS; the 2.0 (4) build
number and its contents; the iPad layout beyond what the surfaces spec says.

## 1. Name (limit 30)

`EAM360 Cooldown` — **15**. Matches the App Store record and the Play name.

## 2. Subtitle (limit 30)

`AI usage limits and resets` — **26**

## 3. Promotional text (limit 170)

```text
See your weekly and 5-hour AI usage limits, your pace and when they reset, on widgets, the Lock Screen and Live Activities.
```

**123.** Can be changed any time without a new build.

## 4. Description (limit 4000)

**3,722 characters** (text inside the block, trailing newline excluded; blank lines count). Plain text with "•"
bullets. It carries the unofficial notice and the risk sentence in the words README "Before you install" and the
Play listing use.

```text
Cooldown shows how much of your AI usage limits you have used, and when they come back, for your Claude, ChatGPT and Gemini accounts, on your Home Screen, your Lock Screen and in a Live Activity.

What it shows
• The weekly window first, with the 5-hour window beside it as a small ring: how much is used, and when each one resets
• Pace: a mark on every bar shows where even use would be by now, and one line says how far ahead or behind you are and when the window resets
• Charts with a column for every day of the week, and a forecast of where the window will end, from a local history of your readings
• Per-model weekly limits where your plan has them
• Usage history by 5-hour session and by week

Summary
With two or more accounts, the app opens on All: every account's week on one page, ranked by the most room for the time left, or in your own order. The Pace map plots each account against its own week.

Widgets
• Home Screen: Number, Countdown, Bars, Strip and Overview, in small, medium, large and extra large
• Lock Screen: a circular, rectangular and inline widget
• Control Center: one tap opens an account

Live Activity
A Live Activity on the Lock Screen and in the Dynamic Island shows one, two or three accounts. Choose All, Personal or Work, and how many to show.

Reset alerts
For every account, choose Off, If busy or Always for an alert when the 5-hour window resets, and again for the weekly window.

Several accounts
Mix as many Claude, ChatGPT and Gemini accounts as you use. Each has its own colour, and a Personal or Work tag filters the Summary and the widgets. Light and dark themes.

Sharing
Share one account's usage, or a snapshot of the whole Summary, as an image. Account names are shown; email addresses never are.

Try it first
Tap "Try with sample data" on the first screen to see the app with three made-up accounts. Nothing is fetched, sent or saved.

Sign-in happens on your device
• Claude: sign in on Anthropic's page, then paste the code it shows
• ChatGPT: type a short code at auth.openai.com on any device
• Gemini: sign in on Google's own page, then paste the code it shows
No computer and no copied token are needed.

Good to know
• Claude accounts need a Pro, Max or Team plan. A Free account can sign in, but Anthropic's usage endpoint refuses it, and the app says so.
• Gemini accounts show the usage windows that Google's Antigravity reports for your Google account.
• The app only reads usage. It never sends prompts and never spends your quota.

Privacy
• Your sign-in tokens stay on your device, in the iOS Keychain
• Each one is sent only to its own service: Anthropic, OpenAI or Google
• No servers, no analytics, no ads and no tracking
• Removing an account deletes its sign-in from the device

Free and open source. The code is at github.com/robineam360/Cooldown

Please read: this app is unofficial
Cooldown is an independent community project. It is not affiliated with, endorsed by or supported by Anthropic, OpenAI or Google. "Claude" is a trademark of Anthropic, PBC. "ChatGPT" is a trademark of OpenAI. "Gemini" and "Antigravity" are trademarks of Google LLC. Provider names are used only to describe which accounts the app works with.

Before you install: none of the three services offers a public way for an app to read your plan usage. Cooldown signs in the way each service's own command-line tool does, on that service's own page, and reads the usage numbers its apps show. For Gemini it must also send that tool's identifier, so this sign-in is the least certain of the three. No provider has approved this. A provider can change or close this route at any time, sign Cooldown out, or act on an account that uses it. Use it at your own discretion.
```

Notes for Robin:
- The "Before you install" paragraph is README's, verbatim. It says "No provider has approved this", which is true
  today (RUNBOOK Step 8 Log) and must stay in step with the 5.2.2 answer in `review-notes.md`.
- "The code is at github.com/robineam360/Cooldown" assumes the repo is public and stays so (not verified today).
- Claude "Pro, Max or Team" and the Free-plan line are copied from the Play listing; the iOS footnote reads "No usage
  on the Free plan" (`spec/mobile/surfaces/widgets.md` §2.1), so the claim holds.

## 5. Keywords (limit 100, comma-separated, no spaces after commas)

```text
AI,usage,limits,quota,meter,tracker,pace,reset,widget,lock screen,live activity,weekly,monitor,gauge
```

**100.** Provider names are deliberately left out of the keywords: they are already in the description, and using
another company's trademark as a keyword is a review risk. Robin decides if he wants them in.

## 6. What's New — first version (limit 4000)

```text
The first App Store release of Cooldown.
• Your weekly and 5-hour usage limits for Claude, ChatGPT and Gemini, with a pace mark and when each window resets
• A Summary page with every account and a Pace map
• Home Screen, Lock Screen and Control Center widgets
• A Live Activity for one to three accounts
• Personal and Work tags, and a shareable snapshot
• Try with sample data, no account needed
```

**397.** Apple shows this text from the second version on, so for a first release it is mostly unused. Not verified: that 2.0 (4) changes nothing in this list.

## 7. Category

- **Primary: Utilities.** A small meter that lives on widgets and the Lock Screen.
- **Secondary: Productivity.** Optional. Robin decides.

## 8. URLs — Robin decides

| Field | Suggestion | Where it comes from |
|---|---|---|
| Support URL (required) | `https://github.com/robineam360/Cooldown/issues` | The repo's Issues page. Not verified that Issues is enabled. |
| Support URL, alternative | `https://github.com/robineam360/Cooldown` | The repo's front page, the "Website" on the Play listing |
| Marketing URL (optional) | `https://github.com/robineam360/Cooldown` | Same page; leave empty if Robin prefers |
| Privacy policy URL | `https://github.com/robineam360/Cooldown/blob/main/docs/privacy.md` | Already used on Play; `docs/privacy.md` names EAM360 Cooldown |
| Contact | `robin@eam360.com` | Play listing, privacy policy |

An Issues page asks the user to sign in to GitHub. If Robin wants a support route with no account, use the mailto
contact in the support text and the repo front page as the URL.
