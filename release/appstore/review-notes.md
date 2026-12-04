# App Review notes — first App Store submission, first draft

For App Store Connect → App Review Information → Notes. **Nothing here is submitted.** Robin reads it first.
Replaces `release/testflight/beta-review-notes.md` for the store (that file stays for TestFlight). Sections 1–5 are
ready to paste; section 6 is a draft that Robin decides.

Sources: `release/testflight/beta-review-notes.md`, `docs/privacy.md` (iPhone and iPad section),
`ios/App/UI/SampleMode.swift`, `spec/mobile/surfaces/widgets.md` §2.5–2.7, RUNBOOK Step 8 Log.

## 1. What the app is

Cooldown is a read-only usage monitor. It shows how much of a person's own Claude (Anthropic), ChatGPT (OpenAI)
and Gemini (Google) usage windows is used and when each resets. It never sends a prompt, never spends quota and has
no server of its own. It is unofficial and says so in Settings → About and in the App Store description.

## 2. How to see the whole app without an account

No sign-in is required, and none is offered for review. In App Store Connect leave "Sign-in required" off.

1. Open the app. On the first screen (or in Add account) tap **Try with sample data**.
2. The app shows three made-up accounts with sample usage. A purple banner, "Sample data — made-up accounts",
   stays at the top of each tab.
3. Look around: the account tabs, the Summary with the Pace map, History, Settings and the share card.
4. Tap **Exit** in the banner to return to the real app.

Nothing is saved or sent in the sample, no service is contacted and no Keychain item is written. The sample never
reaches the widgets, the Lock Screen, the Control Center control or the Live Activity: they keep reading the real
accounts. Reset alerts and the Lock Screen section of Settings are hidden in the sample because they need
notification permission and real widgets.

## 3. What each sign-in does

The services have no public usage API for personal accounts, so Cooldown signs in the way each service's own
command-line tool does and reads the same usage numbers its apps show. The user signs in on the provider's own page
and Cooldown never sees a password.

| Account | Sign-in | Hosts |
|---|---|---|
| Claude | The user signs in on Anthropic's page in the system browser and pastes back the code the page shows | `claude.com`, `platform.claude.com`, `api.anthropic.com` |
| ChatGPT | OpenAI's device-code flow: the app shows a short code, the user types it at `auth.openai.com` on any device | `auth.openai.com`, `chatgpt.com`, `api.openai.com` |
| Gemini | The user signs in on Google's own page in a system web session (never an embedded web view) and pastes back the code it shows | `accounts.google.com`, `oauth2.googleapis.com`, `daily-cloudcode-pa.googleapis.com` |

For Gemini the requests also carry the identifier of Google's own Antigravity command-line tool, because Google
returns Gemini usage only to that identifier.

## 4. What leaves the phone

From `docs/privacy.md` (iPhone and iPad section):

- Requests go over HTTPS, only to the hosts in the table above, and only for the service an account belongs to. Each
  token goes only to its own provider. Every request carries `User-Agent: Cooldown/<version> (iOS)` and, like any
  connection, reveals the IP address to the service that receives it.
- Status pages (`status.anthropic.com`, `status.openai.com`, `status.cloud.google.com`) open in the browser only
  when the user taps a link.
- **Nothing goes to the developer.** No servers, no analytics, no tracking, no third-party SDK, no advertising
  identifier. App Privacy: Data Not Collected; no tracking.
- Tokens are kept in the iOS Keychain, "this device only", in an access group shared only with the app's own widget
  extension. They are not synced to iCloud. Removing an account in Settings deletes its sign-in, cached usage,
  history and settings from the device.
- A share card goes where the user sends it through the share sheet. Nothing else leaves the device.
- Permissions asked: Notifications (reset alerts), Live Activities, background app refresh (keeping widgets
  current). No location, contacts, camera or photos.

## 5. The Live Activity and the widgets

These need a real account, so they cannot be seen in the sample.

- **Live Activity** (Lock Screen and Dynamic Island): one, two or three accounts. In Settings → Lock Screen the user
  picks a group (All, Personal or Work) and a count (1, 2 or 3); accounts are ranked as the Summary ranks them. One
  account shows a single panel, two show two rows, three show three compact rows. It reads from what the app
  already fetched and never fetches by itself.
- **Home Screen widgets:** Number, Countdown, Bars, Strip and Overview, in the sizes each supports.
- **Lock Screen widget:** circular, rectangular and inline, one account's 5-hour window.
- **Control Center control:** one account's headline number; tapping opens the app on that account.

Widgets refresh from the shared container and fetch what is due when the system gives them a timeline.

**Contact.** robin@eam360.com

## 6. Guideline 5.2.2 — draft answer, Robin decides

Apple's rule asks that a service the app uses be one the developer is permitted to use, with authorization provided
on request. **No provider has given written permission.** This section states the facts and does not claim or
imply permission. Robin picks one wording, or edits either. Use it only if App Review asks, or paste it into the
Notes if Robin wants to raise it first.

**The facts, as recorded in `RUNBOOK.md` Step 8 Log:**

- The app is unofficial and independent. It is not affiliated with, endorsed by or supported by Anthropic, OpenAI
  or Google, and says so on its store page and in Settings → About.
- Each user signs in to their own account, on the provider's own page. The app reads that user's own usage with
  that user's own sign-in. It never sends prompts and never spends quota.
- No provider has given written permission.
- On 2026-11-18 and 2026-11-19 Robin sent permission and consent requests to Anthropic, OpenAI and Google
  (`release/outreach/2026-11-18-provider-permission-requests.md`,
  `release/outreach/2026-11-19-provider-consent-requests.md`). Replies logged to date:
  - **Anthropic:** an automatic reply from Anthropic Marketing, saying a person reads every message. It says the
    name may be used in plain text without implying endorsement, and that any logo use needs prior written
    approval. No approval has been logged.
  - **OpenAI:** support (case 20481229) said it cannot give written approval for the device-code sign-in or the
    undocumented endpoints, and pointed to its public docs and the Sign in with ChatGPT interest form. Robin
    submitted that form the same day. No reply to it has been logged.
  - **Google:** the request went through the Google Cloud contact form on 2026-11-19. No reply has been logged.
- No consent from any of the three has been logged since 2026-11-19 (checked in the repo on 2026-12-04; not
  verified after that date).
- If a provider asks, the app comes down.

### Wording A — short

> Cooldown is an unofficial, independent app. It is not affiliated with Anthropic, OpenAI or Google. Each user signs
> in to their own account, on the provider's own page, and the app only reads that user's own usage. No provider has
> given us written permission. We asked Anthropic, OpenAI and Google on 18 and 19 November 2026; OpenAI replied that
> it cannot give written approval, and Anthropic and Google have not approved. If any provider asks us to, we will
> remove the app from the App Store.

### Wording B — fuller

> Cooldown shows a person their own usage limits on Claude (Anthropic), ChatGPT (OpenAI) and Gemini (Google). It is
> an independent community app, published by EAM360. It is not affiliated with, endorsed by or supported by any of
> the three, and its store page and Settings say so.
>
> None of the three offers a public way for an app to read a personal plan's usage. Cooldown therefore signs in the
> way each service's own command-line tool does. The user signs in on the provider's own page, in the system browser;
> the app never sees a password. It then reads the usage numbers that the provider's own apps show. It never sends
> a prompt and never spends quota. Tokens stay in the iOS Keychain on the device, are sent only to the provider they
> belong to, and nothing goes to us.
>
> We have no written permission from any provider, and we do not claim any. On 18 and 19 November 2026 we asked
> Anthropic, OpenAI and Google for permission. Anthropic's Marketing team sent an automatic reply and has given no
> approval. OpenAI's support replied that it cannot give written approval for this sign-in, and pointed us to the
> Sign in with ChatGPT interest form, which we have submitted; we have had no answer to it. Google has not
> replied to the request we sent through its Cloud contact form. As of 4 December 2026 we hold no consent from any of
> them.
>
> We will take the app down at once if any provider asks us to. The app's description tells users the same: that no
> provider has approved it, and that a provider can change or close this route at any time, sign the app out, or act
> on an account that uses it.

**Not verified:** anything after 2026-12-04 (a reply may have arrived that the repo does not record); that the two
outreach files are the text that was actually sent (the RUNBOOK says "sent by Robin"). Re-check both the day before
submitting.

**Related, Robin decides:** the provider logos. Anthropic's automatic reply says any logo use needs prior written
approval, and none has been given. Robin decided on 2026-12-04 to keep the logos; the answer above does not mention
them. Apple's separate content-rights declaration (checklist A11) is where logos come up in App Store Connect.
