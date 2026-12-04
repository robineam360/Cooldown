# Roadmap

Future work for Claude Cooldown. Each item has a stable ID (`CCRM-N`) — use it in
commits and notes. IDs never change or get reused; only status and priority move.

Sections are ordered by when we intend to build them. **Within a section, items are
in priority order.** Bugs live in [BUGS.md](BUGS.md) (`CCBG-N`), not here.

**Status legend:** `Planned` · `Needs design` · `In progress` · `Blocked` · `Done` · `Dropped`

---

## ▶ Plan of record — what we do next, in order · **Robin, 2026-12-04**

**Decision (Robin, 2026-12-04):** the stores no longer wait for the providers' consent. If Anthropic, OpenAI or Google
asks, the app comes down. This ends the hold of 2026-11-19 (RUNBOOK Step 8 Log). Work is driven by one coordinating
session; Opus or Sonnet workers build by severity and complexity.

**Also decided (Robin, 2026-12-04):** the store builds keep **Gemini** and the **provider logos**, and both stores are
submitted under **EAM360**, with the risks stated first (`release/STORE-READINESS-2026-12.md` §4; RUNBOOK Step 8 Log).
That file is the checklist for step 2. The Fold 7 is back on 2026-12-07, so step 1's device check starts then.

1. **The next beta** — Android versionCode 28 (GitHub APK) and iOS 2.0 (4) (TestFlight).
   - Land CCBG-113 (Tap Stack) and check it on the Fold 7 (taps reuse the open screen; Back leaves the app; a tap
     during a sign-in keeps the sign-in).
   - Fold 7: the empty group's "Choose group".
   - Cut both builds (RELEASING.md; the Gemini secret is checked before each build), then the iPhone and iPad checks:
     CCBG-109 (Widget Refresh Stall), the Live Activity with 1, 2 and 3 rows, Overviews surviving the update.
   - Tell Gautham in his Slack thread when 2.0 (4) is on TestFlight.
2. **Store submission from that beta build** — CCRM-66 (Play Store Launch) and the App Store.
   - Play release 26 is stale: prepare the release from build 28 or later, and refresh the store screenshots that
     show the notification (CCRM-122 (Third Account) changed it).
   - The store wording in the README, guide and brochure is updated (`f942135`); the guide and brochure PDFs are
     rebuilt at the release.
   - Open: what to tell Apple under guideline 5.2.2 (no written permission exists), and the four findings of the
     November gate (staged rollout, Data safety "required", "full access", the "independent project" wording).
   - The submission gate (a fresh judge and the other family, since it publishes) and Robin's Go.
3. **CCRM-125 (Plan Changes)** — wireframe and the Desktop talk in December; Robin's ChatGPT Pro → Plus downgrade
   around 2027-01-02 is the real test.
4. **Desktop parity for CCRM-121 to CCRM-124** — send the frozen designs to the Mac session once the beta holds up.
5. **Parked design items,** in this order: CCRM-119 (Share Tint), CCRM-31 (Combined Total), CCRM-52 (Spend Meter).
6. **Housekeeping:** ~~sweep the v2.0 items that still say "Built, device check pending"~~ (done 2026-12-04, `dde99cf`),
   CCRM-37 (Contract Tests), CCBG-108 (Wedge Word Bounds, Low, shared core: talk to Desktop first).

---

## Multi-provider — Claude + ChatGPT + Gemini (Antigravity) · **the next thing we build**

**Decided 2026-09-06: the "Claude usage only" scope line is retired.** The app tracks the
5-hour / 7-day usage windows of **three** services — Claude, ChatGPT and Google's Antigravity
(the Gemini subscription) — and nothing else. Not "any AI provider": three named ones, each
with its own colour and its own mark. The 2026-08-04 appendix ruled multi-provider out because
everything enviable in OpenQuota read the developer's own machine. That is still true of *most*
of OpenQuota, but a fresh crawl of its source and of the official CLIs (four sub-agent reports,
kept in `design/research/2026-09-06-*.md`, summarised in the appendix addendum) found that the
two things we actually need — a usage endpoint and a way to mint a token — are plain HTTPS for
ChatGPT, and half-way there for Antigravity. Nothing below reads a local file or a local
process.

**The shape, in one sentence:** CCRM-6 (Multi-Account) already made *the account* the unit
every surface loops over — tabs, widgets, tiles, alerts, history, shortcuts — so a ChatGPT
account is **just another profile with a different fetcher**, and a provider is a **field on
`Profile`**, not a new axis on any screen. The user picks Claude / ChatGPT / Gemini when adding
an account and signs into that one; everything downstream already works per account.

**Review 2026-09-06 — every question answered, recorded here and in the wireframe:**
1. **Provider colour is the account's default accent, overridable per account** the way the
   theme picker works today (the picker is global today; per-account is new — see CCRM-56 (Provider Identity)).
2. **Name: Cooldown.** Package, namespace and repo stay `com.robin.claudeusage` / `CCooldown`.
   *Superseded in part 2026-09-07:* the **repo** is renamed to `Cooldown` — see CCRM-58 (Repo
   Rename). `applicationId` and namespace are unchanged and unchangeable.
3. **Icon: the hourglass with three sands**, all three colours now (not two-then-three), the
   colours made more obvious; Antigravity is greyed in the Add-account sheet as "coming".
4. **Official provider logos, not dots**, identify the service on every surface — the user's
   explicit call, overriding the trademark caution in rev A. Colour is for bars and theme.
5. **Antigravity greyed in Add account** until CCRM-55 (Antigravity Account) unblocks.
   *Superseded 2026-09-08:* CCRM-55 (Antigravity Account) is dropped, not unblocked — see its
   entry below. The greyed "coming" row is now stale copy describing a state that will never
   arrive; changing it (to permanently absent, or to a different reason) is a visible UI change
   and needs its own wireframe review per working agreement 2 before anyone touches it.
   *Superseded again 2026-11-02:* CCRM-55 (Antigravity Account) is Planned; the Gemini row
   comes back through its wireframe.
6. **Repo not renamed.** *Reversed 2026-09-07 at Robin's call — see CCRM-58 (Repo Rename); the
   second half of this decision stands unchanged.* And a new rule: **a window the account does
   not have is not shown at all** — no placeholder card, no dash, on any surface.
7. **Pace ticks are neutral ink on faces that show more than one account**, resolving the
   Gemini-blue / ChatGPT-green partner clash. Confirmed on rev B.

**Rev B confirmed 2026-09-06** (B1–B3 in the wireframe): logos approved **larger** — 20 dp on
cards and tabs, 14 dp in chips and on the pinned label line, 28 dp in the Add-account sheet;
the per-account accent override and the "Per provider" swatch as drawn; absent windows hidden
everywhere and ink ticks on multi-account faces. **Nothing in this arc is waiting on a design
decision.** The step-by-step execution order lives in [RUNBOOK.md](RUNBOOK.md).

**Build order for fresh sessions** (each item below is written so a fresh Opus or Sonnet
session can build it from the text plus the wireframe, without this conversation):

| Session | Item | Model | Needs Robin? |
|---|---|---|---|
| 1 | CCRM-53 (Provider Model) — pure logic, tests | Sonnet | No |
| 2 | CCRM-54 (ChatGPT Account) part 1 — source, device flow, **payload capture** | Opus | Yes: one sign-in on the phone, own ChatGPT account |
| 3 | CCRM-56 (Provider Identity) — rename, icon, marks, per-account accent, Add-account sheet, hidden windows | Sonnet | Wireframe rev B confirmed first |
| 4 | CCRM-54 part 2 — the ChatGPT account on every surface + CCRM-57 (Provider Plumbing) | Sonnet | Device pass |
| any | CCRM-55 (Antigravity Account) **spike** — terminal on the Mac | any | Yes: Antigravity signed in on the Mac |
| — | Release v1.5: README, guide, brochure (per [RELEASING.md](RELEASING.md)) | — | — |

Sessions 1 and 3 can run in parallel; 2 depends on 1; 4 depends on 1–3.

### CCRM-53 · Provider Model — an account carries which service it tracks
- **Status:** Done (2026-09-06). Added the `Provider` enum, the `provider` field on
  `Profile` with registry persistence (absent → `CLAUDE`), the `data/source/` `UsageSource`
  seam with `ClaudeSource` wrapping the existing `ApiClient`/`UsageParser` code untouched,
  `Credentials.accountId`, `classifyWindow`, the `SpendCredits.unlimited` widening and the
  `[poll][provider:key]` log prefix rule. `./gradlew testDebugUnitTest` green (all existing
  tests unchanged, plus `WindowKindTest`, `SpendCreditsTest`, `ClaudeSourceTest` and the new
  `ProfileRegistryTest` provider cases). The device check (a release build over the live
  install still polling every Claude account with identical `[poll]` lines) is deferred to
  Step 5 of [RUNBOOK.md](RUNBOOK.md), since it needs the phone in hand.
  **Amended 2026-09-06 during CCRM-54 (ChatGPT Account) part 1:** the seam covered the
  *fetch-time* parse in `doFetch` but not the *read-time* one — `Snapshot.data` re-parses
  the cached body on every read and was hardcoded to Anthropic's `UsageParser`. A ChatGPT
  account therefore fetched HTTP 200, recorded "Last success", and showed "No data yet" on
  the tab, every widget, the tile and the pinned notification at once. `Snapshot` now
  carries `provider` (defaulting to `CLAUDE`, so nothing else moved) and parses through
  `Sources.of`, guarded so a provider with no source yet reads as no data rather than
  throwing inside a lazy the whole UI touches. `SnapshotTest` is the regression. The
  lesson generalises: a seam has to cover every place the provider's *format* is read,
  not just every place its *endpoint* is called.
- **Why:** [Profile.kt](app/src/main/java/com/robin/claudeusage/data/Profile.kt) is
  `(key, slot, label)`; [ApiClient.kt](app/src/main/java/com/robin/claudeusage/data/ApiClient.kt),
  [OAuthSignIn.kt](app/src/main/java/com/robin/claudeusage/data/OAuthSignIn.kt) and
  `UsageParser` in [Models.kt](app/src/main/java/com/robin/claudeusage/data/Models.kt) are
  Anthropic to the byte. Everything *above* them — the registry, the per-key stores, the
  `configuredProfiles()` loops on every surface — is already provider-agnostic without knowing
  it. This item adds the field and the seam; it changes no behaviour for a Claude account.
- **Build — the enum.** New `data/Provider.kt`:
  ```kotlin
  enum class Provider(val key: String, val displayName: String, val vendor: String, val themeName: String) {
      CLAUDE("claude", "Claude", "Anthropic", "Claude Orange"),
      CHATGPT("chatgpt", "ChatGPT", "OpenAI", "ChatGPT Green"),
      ANTIGRAVITY("antigravity", "Gemini", "Google", "Gemini Blue");
      companion object { fun fromKey(key: String?): Provider = entries.firstOrNull { it.key == key } ?: CLAUDE }
  }
  ```
  `themeName` names a `Palette.options` entry; the two new entries are added in CCRM-56
  (Provider Identity), so until then `Palette.byName` falls back to the first option, which
  is harmless. `vendor` is for error copy ("Couldn't reach OpenAI").
- **Build — the field.** `Profile` gains `val provider: Provider = Provider.CLAUDE` as a
  fourth constructor parameter. **Equality and `hashCode` stay key-only** — a provider is as
  immutable as a key, but the rule that identity is the key must not be diluted. The registry
  persists it as `"v": provider.key` in `ProfileRegistry.encode`, and `decode` reads
  `Provider.fromKey(o.optString("v"))` — **absent → `CLAUDE`**, so every existing install and
  both seeded slots read unchanged with no migration. `ProfileRegistry.add(label, provider)`
  and the pure `Companion.add(state, label, provider)` take the provider; `seed` stays
  Claude-only. `UsageRepository.addProfile(label, provider)` passes it through.
- **Build — the seam.** New package `data/source/`:
  ```kotlin
  /** Everything a poll needs that differs per provider. Sign-in does NOT live here — the two
   *  flows have different shapes (browser + pasted code vs device code) and different UI. */
  interface UsageSource {
      val provider: Provider
      /** GET the usage payload with this provider's headers. */
      fun fetchUsage(creds: Credentials): HttpResult
      /** Redeem the refresh token. */
      fun refresh(creds: Credentials): HttpResult
      /** Token endpoint body → the new credentials plus what rides along (plan, account id). */
      fun parseTokenResponse(body: String, previous: Credentials?): TokenGrant?
      /** Usage body → the shared model. Null only when nothing usable is present. */
      fun parseUsage(body: String): UsageData?
      /** Which HTTP statuses mean "the token is dead", as opposed to "their server is down". */
      fun isAuthFailure(status: Int): Boolean
  }
  data class TokenGrant(val creds: Credentials, val plan: String?, val tier: String?)
  object Sources { fun of(provider: Provider): UsageSource }
  ```
  `ClaudeSource` **wraps the existing code untouched**: `fetchUsage` → `ApiClient.fetchUsage`,
  `refresh` → `ApiClient.refreshToken`, `parseUsage` → `UsageParser.parse`, `isAuthFailure`
  → `status == 401`, `parseTokenResponse` → the exact block `refreshAccessToken` runs today
  (rotated refresh token kept if present, `expires_in` → `expiresAt`). The authorize-URL
  encoding and the two-opposite-User-Agents rule are the most empirically fragile lines we
  own and are **not** generalised; `ApiClient` keeps every function it has. `Sources.of` for
  `CHATGPT` throws `NotImplementedError` until CCRM-54 (ChatGPT Account) lands; for
  `ANTIGRAVITY` until CCRM-55 (Antigravity Account).
- **Build — the repository.** In `UsageRepository`, `doFetch` and `refreshAccessToken` resolve
  `val source = Sources.of(profile.provider)` once and replace the three direct calls:
  `ApiClient.fetchUsage(token)` → `source.fetchUsage(creds.copy(accessToken = token))`;
  `UsageParser.parse(resp.body)` → `source.parseUsage(resp.body)`; the refresh block →
  `source.refresh(creds)` then `source.parseTokenResponse(body, creds)`. The `401` tests become
  `source.isAuthFailure(resp.code)`. The gates, backoff, `saveSuccess`/`saveFailure`,
  `historyStore.record` and alerts are untouched — they never knew the provider.
- **Build — credentials.** `Credentials` gains `val accountId: String? = null` (ChatGPT sends
  it back as a header; Claude never has one). `CredentialStore.load/save/clear` add the
  `k(profile, "accountId")` entry. Nothing else in the store changes; the Claude paste path
  (`parsePasted`) is Claude-only and stays where it is.
- **Build — the window classifier.** Lesson from OpenQuota's `codex/mapper.rs`: classify a
  window by **its duration**, never by which JSON slot it arrived in. New pure helper in
  `Models.kt`:
  ```kotlin
  enum class WindowKind { SESSION, WEEKLY, OTHER }
  fun classifyWindow(lengthSeconds: Long?): WindowKind = when (lengthSeconds) {
      18_000L -> WindowKind.SESSION; 604_800L -> WindowKind.WEEKLY; null -> WindowKind.OTHER; else -> WindowKind.OTHER
  }
  ```
  A weekly-only account puts its weekly limit in `primary_window`; and OpenAI suspended the
  5-hour limit for Plus / Pro / Business on 2026-07-12, so `session` may simply be **absent**.
  A parser must then return a valid `UsageData(session = null, …)`, never a null payload.
- **Build — credits.** `SpendCredits` is money-in-minor-units against a monthly cap. ChatGPT's
  `credits` is `{has_credits, unlimited, balance}` — a balance with no cap and an explicit
  "unlimited". Two small widenings: `val unlimited: Boolean = false`, and `isReportable`
  becomes `!unlimited && (hasLimit || usedMinor > 0L || (balanceMinor ?: 0L) > 0L)`.
  An unlimited account has nothing to measure and, by review decision 6, shows nothing.
- **Build — logging.** `AppLog` lines read `[poll][p2] manual → OK`. Non-Claude accounts log
  `[poll][chatgpt:p3]` — prefix the key with `provider.key` **only when `provider != CLAUDE`**,
  so every existing log line stays byte-identical.
- **Not built here, deliberately:** `UsageData` stays `session / weekly / modelCaps / credits`.
  ChatGPT maps onto it 1:1 (CCRM-54 (ChatGPT Account)). Antigravity's *second* pool has its own 5-hour window,
  which this shape cannot hold; the `lanes` generalisation waits for CCRM-55 (Antigravity
  Account) to unblock rather than being built speculatively.
- **Tests** (`app/src/test/…`): `ProfileRegistryTest` — round-trip with `v`, absent `v` →
  `CLAUDE`, unknown `v` → `CLAUDE`, `add` with a provider; `WindowKindTest` — the two
  constants, null, and 3600; `SpendCreditsTest` (new or in `UsageParserTest`) — unlimited
  hides, a positive balance alone reports, the existing cap/used rules unchanged;
  `ClaudeSourceTest` — `parseTokenResponse` keeps the old refresh token when none is
  rotated, and `isAuthFailure(403) == false`. Every existing test passes unchanged.
- **Acceptance:** `./gradlew testDebugUnitTest` green; a release build installed over the
  live install fetches all three Claude accounts with identical `[poll]` lines; the
  `profiles` prefs file carries `"v":"claude"` on every entry after the first write.
- **Contract is `layer:core`.** The Mac repo's `API-CONTRACT.md` and `fixtures/` gain a
  provider dimension and a captured ChatGPT payload once CCRM-54 (ChatGPT Account) has one. Android leads and
  is the reference implementation, as CCRM-8 (Mac Menu-Bar) established.
- **Interacts with:** CCRM-17 (Window Pings) — Claude-only and ToS-disabled, stays behind
  `provider == CLAUDE`; `ApiClient.ProbeHost` — grows one origin per provider in CCRM-54 (ChatGPT
  Account) and CCRM-55 (Antigravity Account),
  the GET-only rule holds; CCRM-38 (Plan Tier) — `Fmt.tierMultiplier` is Claude's `default_5x`
  grammar and must not run on `plan_type: "pro"` (gated in CCRM-57 (Provider Plumbing)).

### CCRM-54 · ChatGPT Account — Codex device-code sign-in and the two windows
- **Status:** **Done** — part 2 landed 2026-09-06 (368 tests). The device-code sheet
  replaces the debug path with all five states (waiting / expired / denied /
  unavailable / done) and a live `m:ss` countdown; the account card is mark + status
  chip + `PlanChip(plan, tier = null)` with *Sign in with a code* / *Refresh* /
  *Clear*, no "expires around" line and no backup / paste / QR; the main-screen tab
  renders Spark rows as model caps and credits as "$X balance"; a Ring or Bar widget
  configured on a window the account lacks says "No 5-hour window on this account";
  and the pinned headline and the Quick Settings tile both fall back to the 7-day
  window. The debug capture button is gone, and `UsageRepository.captureUsagePayload`
  with it — the fixture is captured and nothing else called it. Copy and the sheet's
  state table are pure and tested (`DeviceCodeCopy`, `Fmt.mmss`, `absentWindowMessage`)
  since this module has no Robolectric. **Not built, and deliberately:** the provider
  mark on the pinned label line exists only in the *Huge number* (`big`) style — the
  other three styles are plain `NotificationCompat` slots with no ImageView to hang it
  on, so giving them a mark means converting them to custom RemoteViews, which the
  wireframe does not show. Filed as a build note, not a defect. **Device pass, 2026-09-06 — the build note stands, confirmed by looking at all four styles.** *Gauge* and *Number tile* carry no mark and still read, because their label line leads with `ChatGPT · 5-hour window`; the mark is reinforcement, not the only identifier. The fourth style is a different matter: *Progress bar* names no account at all when collapsed, filed as CCBG-20 (Pinned Identity Loss) — a single-account assumption this question surfaced, not a consequence of the missing mark. **Seen on the device:** the sheet's *waiting* state with a live `m:ss` countdown (the `Fmt.mmss` fix holds) and its *expired* state, by waiting the 15 minutes out; the tab's real numbers; the account card with `tier = null`, no expiry line and no backup/paste/QR; OpenAI-not-Anthropic quick links; the pinned panel on the ChatGPT account; and `[poll][chatgpt:p5]` carrying no token material. **Not seen, with reasons, in the wireframe's table:** *done*, *denied* and *unavailable* (not provocable from the phone, or needing an interactive OpenAI login); the forced-`Clear` re-sign-in (destroys the live token); the Quick Settings tile on a ChatGPT slot; and the absent-5-hour case on Ring and Bar — that last blocked by CCBG-19 (Fixture Unreachable), since no live account omits a window and the fixture needs a build that cannot coexist with the release install.
- **Status of part 1** (2026-09-06). `ChatGptSource` +
  `ChatGptUsageParser`, `CodexDeviceSignIn`, `UsageRepository.completeDeviceSignIn` and
  the `ProbeHost.CHATGPT` allowlist entry are built and green (321 tests). **Signed in on
  the phone with a real account and captured a real payload** — the fixture is
  `app/src/test/resources/chatgpt-usage-2026-09.json` (Plus, `user_id` / `account_id` /
  `email` redacted; the live endpoint returns all three). `[poll][chatgpt:p5] auto → OK`
  with no token material, and the account renders 9% / 79% on the tab with correct resets.
  Two source facts settled against `openai/codex` and recorded in code comments: the
  refresh grant is **JSON** (`request_chatgpt_token_refresh` in `login/src/auth/manager.rs`,
  not form-encoded as the research file recorded — the code *exchange* at the same URL is
  form-encoded), and **403 and 404 both mean "keep polling"** in `poll_for_token`, with no
  distinct denied status. `/usercode` did **not** 404, so the loopback fallback is not
  needed and Step 4 stands as written.
- **Confirmed live on the phone, 2026-09-06** (Fold 7, release-signed build over the live
  install): device sign-in completes end to end; the usage body is HTTP 200 and carries
  **both** windows on a Plus account (`limit_window_seconds` 18000 and 604800), so the
  July suspension of the 5-hour limit is not universal and neither branch may be assumed.
  The live payload also carries five keys the documented shape didn't mention —
  `code_review_rate_limit`, `model_usage`, `spend_control`, `promo`,
  `rate_limit_reset_credits` — plus `allowed` / `limit_reached` inside `rate_limit`; none
  is a usage reading and all are ignored. **`credits.balance` arrives as a JSON *string***
  (`"0"`), not the number the documented shape showed; both spellings are pinned by test.
  And the body carries `user_id`, `account_id` and `email`, so the capture button's output
  is personal data — the committed fixture is redacted and a test guards it.
- **Verified in `openai/codex` source, 2026-09-06** (`codex-rs/login/src/device_code_auth.rs`,
  `codex-rs/backend-client/src/client/rate_limit_resets.rs`, `codex-rs/login/src/auth/manager.rs`,
  `codex-rs/login/src/token_data.rs`; full notes in `design/research/2026-09-06-phone-feasibility.md`):
  - **Sign-in is a device-code flow.** `POST https://auth.openai.com/api/accounts/deviceauth/usercode`
    with JSON `{"client_id": "app_EMoamEEZ73f0CkXaXp7hrann"}` → `{device_auth_id, user_code,
    interval}`; show the user `https://auth.openai.com/codex/device` and the code (15-minute
    expiry); poll `POST …/api/accounts/deviceauth/token` with `{device_auth_id, user_code}`
    every `interval` seconds until it returns `{authorization_code, code_verifier}` — **the
    server hands back the PKCE verifier**; exchange at `POST https://auth.openai.com/oauth/token`
    (form-encoded) `grant_type=authorization_code&code=…&redirect_uri=https://auth.openai.com/deviceauth/callback&client_id=…&code_verifier=…`
    → `{id_token, access_token, refresh_token}`. **No localhost, no app link, no pasted
    secret**, completable on a different device. The client id is the Codex CLI's own.
  - **Usage** is `GET https://chatgpt.com/backend-api/wham/usage` with `Authorization: Bearer`,
    `ChatGPT-Account-Id: <id>` when known, `Accept: application/json`. Response: `plan_type`,
    `rate_limit.{primary_window,secondary_window}.{used_percent, reset_at, limit_window_seconds}`
    (`reset_at` is epoch **seconds**; some builds send `reset_after_seconds` instead),
    `credits.{has_credits, unlimited, balance}`, `additional_rate_limits[]` (each
    `{limit_name, rate_limit{…}}`, e.g. Spark), `rate_limit_reached_type`. Generated from an
    OpenAPI spec in that repo — changes are additive and diffable.
  - **Refresh** at the same token endpoint, `grant_type=refresh_token`, `client_id`,
    `refresh_token`. The CLI refreshes 5 minutes before the JWT `exp` and proactively at 8
    days. Failure bodies name `refresh_token_expired` / `refresh_token_reused` /
    `refresh_token_invalidated`. **`refresh_token_reused` is a rotation trap**: never import a
    desktop `auth.json` — the phone mints its own family, as it does for Claude.
  - **Plan and account id come free** from the `id_token` JWT claims under
    `https://api.openai.com/auth` (`chatgpt_plan_type`, `chatgpt_account_id`), no signature
    check needed for our purpose. `PlanType` is `free, go, plus, pro, prolite, team,
    business, enterprise, edu…` with a serde `other` — render unknown tiers title-cased.
- **Build — part 1, the source** (`data/source/ChatGptSource.kt`), constants first:
  `CLIENT_ID`, `ISSUER = "https://auth.openai.com"`, `TOKEN_URL = "$ISSUER/oauth/token"`,
  `USAGE_URL = "https://chatgpt.com/backend-api/wham/usage"`, `USER_AGENT =
  "Cooldown/${BuildConfig.VERSION_NAME} (Android)"` — **honest, ours**. OpenQuota sends its
  own UA and is served; no UA gate is reported, unlike Anthropic's. `fetchUsage` sends the
  three headers above and the UA. `refresh` posts the refresh grant — **check the encoding
  against `manager.rs` at build time**: OpenQuota sends `application/x-www-form-urlencoded`
  and is served; if the CLI sends JSON, match the CLI. `parseTokenResponse` reads
  `access_token`, `refresh_token` (keep the previous one if absent), `expires_in` or, absent
  that, the access token's JWT `exp`; decodes `id_token` for `chatgpt_plan_type` → `plan`
  and `chatgpt_account_id` → `Credentials.accountId`; `tier = null` always.
  `isAuthFailure` → `status == 401 || status == 403` (OpenQuota maps both to token-expired
  before reading the body).
- **Build — part 1, the parser** (`ChatGptUsageParser` in the same file, pure, tested):
  - Collect `rate_limit.primary_window` and `secondary_window`, skipping nulls. For each,
    `classifyWindow(limit_window_seconds)`: `SESSION` → `session`, `WEEKLY` → `weekly`,
    `OTHER` → dropped with a debug log line. If `limit_window_seconds` is absent on both,
    fall back to positional (primary → session, secondary → weekly). `percent =
    used_percent`; `resetsAt = Instant.ofEpochSecond(reset_at)`, else `now + reset_after_seconds`,
    else null; `serverSeverity = null`.
  - `additional_rate_limits[]`: take each entry's **weekly** (`604800`) window as a
    `ModelCap(limit_name.title-cased, window)`. A 5-hour additional window is dropped in this
    item — `ModelCap` is weekly by contract (alerts drift it on the 7-day clock, `windowRows`
    gives it `WEEKLY_MS`); recorded, not solved.
  - `credits`: `SpendCredits(usedMinor = 0, limitMinor = null, exponent = 2, currency = "USD",
    serverSeverity = null, balanceMinor = round(balance × 100), unlimited = unlimited)` when
    `has_credits`; null otherwise. Hidden by `isReportable` when unlimited or zero.
  - `plan_type` → returned alongside (the live value beats the id_token's; store via
    `cache.setTokenMeta(profile, 0L, plan, null)` after a successful fetch).
  - Return null only when no window, no cap and no credits parsed.
  - Not read, deliberately: the `x-codex-*-used-percent` header fallbacks (OpenQuota-only
    resilience for a shape change we have not seen) and `rate_limit_reached_type` (no field
    in `UsageData` yet; revisit if the payload shows it set).
- **Build — part 1, the device flow** (`data/CodexDeviceSignIn.kt`):
  ```kotlin
  object CodexDeviceSignIn {
      data class Started(val deviceAuthId: String, val userCode: String, val intervalSec: Int,
                         val verifyUrl: String, val expiresAtMs: Long, val profileKey: String)
      sealed class Poll { object Pending : Poll(); object Expired : Poll(); object Denied : Poll()
                          data class Granted(val authorizationCode: String, val codeVerifier: String) : Poll() }
      class Unavailable : Exception()  // HTTP 404 from /usercode — OpenAI has the flow switched off
      fun start(profile: Profile): Started          // POST usercode; persists Started to prefs "device_pending"
      fun pending(context): Started?                 // survives process death like OAuthSignIn.pending
      fun poll(started: Started): Poll               // POST token; map statuses exactly as device_code_auth.rs does
      fun exchange(granted: Poll.Granted): HttpResult // POST /oauth/token authorization_code, device redirect_uri
      fun clearPending(context)
  }
  ```
  Which poll statuses mean pending vs denied is read off `device_code_auth.rs` (the
  `poll_for_device_token` loop) at build time and pinned by a unit test. The poll loop runs in
  a `viewModelScope`-style coroutine while the sheet is open, resumes on return to the
  foreground, and gives up at `expiresAtMs`; no WorkManager — 15 minutes does not justify it.
  `UsageRepository.completeDeviceSignIn(profile, granted)` mirrors `completeSignIn`: parse
  the grant via `ChatGptSource.parseTokenResponse`, `credStore.save(stampAdded = true)`,
  `setAuthState(OK)`, `setTokenMeta(profile, 0L, plan, null)`, `setRefreshExpiryEstimated(false)`,
  `setNativeSignIn(true)`, then `doFetch(ignoreGates = true)`. **`refreshExpiresAt` stays 0**:
  OpenAI's family has no fixed life we know, so the card shows no "expires around" line
  (CCRM-16 (Sign-in Expiry Accuracy) rule: no estimate is better than a wrong one).
- **Build — part 1, the capture.** Before any UI polish: a debug-section button "Capture
  ChatGPT payload" on a ChatGPT card, which runs `fetchUsage` and writes the raw body to the
  diagnostics log at DEBUG (the body has no tokens; `plan_type` and percentages only). Robin
  signs in once on his own account; the body becomes
  `app/src/test/resources/chatgpt-usage-2026-09.json` and replaces the synthetic fixture. If
  `/usercode` returns 404 for this client, stop and file it — the fallback (below) moves up.
- **Build — part 2, the surfaces** (all per the CCRM-56 (Provider Identity) wireframe, rev B):
  - **Add account → ChatGPT** opens the **device-code sheet**: the URL, the code in a
    monospace 30 sp line, "Copy code", "Open in browser" (Custom Tab, same picker as Claude),
    a countdown from `expiresAtMs`, and a "Waiting for you to finish…" line. States:
    *waiting*, *expired* (button "Get a new code"), *denied*, *unavailable* (copy names the
    browser fallback), *done* (sheet closes, the new tab appears). Process death mid-flow
    reopens the sheet from `pending()`.
  - **Account card** for a ChatGPT profile: provider mark before the label, `StatusChip` as
    today, `PlanChip(plan, tier = null)` → "Plus" / "Pro" / "Team" title-cased, **no
    multiplier**, no "expires around" line, buttons **Sign in with a code** / **Refresh** /
    **Clear**; the Claude-only *Backup method*, paste and QR paths are not rendered.
  - **Main screen tab**: the 5-hour card and the 7-day card each render **only when their
    window is non-null** (decision 6 — applies to Claude too); Spark rows sit under the 7-day
    card as model caps; the credits card shows **"$12.40 balance"** when `usedMinor == 0 &&
    balanceMinor != null` (new copy branch), nothing when unlimited.
  - **Widgets**: `windowRows` already skips null windows. A Ring or Bar widget configured on a
    window the account no longer has shows one line, "No 5-hour window on this account", in
    the face's small text; the Pace widget hides the absent side of its 5h/7d toggle.
  - **Pinned notification**: headline = `session` if present, else `weekly`; the provider mark
    (12 dp) sits on the label line in every style; a folded strip from another account carries
    *that* account's mark. **Tile**: same headline fallback.
  - **Alerts**: nothing to do — `data.session?.let` already skips a missing window.
- **Fallback sign-in**, built only if the device endpoint 404s: the browser PKCE flow with a
  loopback `ServerSocket` on `127.0.0.1:1455` (only 1455 / 1457 are allowlisted) inside a
  Custom Tab — a phone can serve localhost to its own browser; it needs a
  `network-security-config` cleartext exception for `localhost` and port-contention handling.
- **Rules we bind ourselves to:** never send `x-openai-codex-luna-reserve` (the source
  reserves it for clients that can *apply* Reserve, "not passive account usage readers" — that
  is us); never call `rate-limit-reset-credits/consume` — a **write** that spends a credit;
  `ProbeHost.CHATGPT("https://chatgpt.com")` joins the GET-only allowlist; poll at the existing
  cadence; log status codes only, never tokens, headers or bodies (the capture button is the
  one DEBUG-level exception, body only).
- **Multi-account for free:** every ChatGPT login is a profile. OpenQuota cannot show two
  ChatGPT accounts at all; we get it from CCRM-6 (Multi-Account) without a line of new code.
- **Tests:** `ChatGptUsageParserTest` — the fixture (synthetic from the documented shape
  until the capture replaces it): both windows classified by duration; weekly-alone-in-primary;
  absent `primary_window` → `session == null` and a non-null payload; epoch-seconds and
  `reset_after_seconds`; Spark weekly → `ModelCap("Spark")`, Spark 5-hour dropped;
  `credits.unlimited` → `isReportable == false`; `balance 12.4` → `balanceMinor 1240`;
  junk → null. `CodexDeviceSignInTest` — JWT payload decode (a hand-built unsigned token),
  poll-status mapping, `Unavailable` on 404. `ChatGptSourceTest` — `isAuthFailure(403)`,
  refresh keeps the old refresh token when none is returned, `expires_in` absent → `exp`.
- **Device pass (Fold 7, cover screen, Huge number style):** device-code sheet in all five
  states; the new tab with real numbers; the absent-5-hour case if the plan has it lifted;
  a Ring widget on the absent window; the pinned panel showing the ChatGPT account with a
  Claude strip folded in; Quick Settings tile on the ChatGPT slot; re-sign-in after a forced
  `Clear`; `[poll][chatgpt:pN]` lines in the log with no token material.
- **Disclosure:** the README risk box grows an OpenAI paragraph — same posture as the
  Anthropic one (our own token, the official CLI's client id, an internal endpoint, read-only,
  honest User-Agent), same honesty. Ships with the v1.5 docs.

### CCRM-55 · Antigravity Account — Gemini windows from a phone, code-paste sign-in
- **Status:** **Building in v2.0** (Robin, 2026-11-02: "let's build the Gemini/Antigravity option as well in
  this build"; RUNBOOK-v2.0 Steps 6a–6c) · **wireframe rev B approved 2026-11-02**
  (`design/2026-11-02-antigravity-account.html`) · spec/core in (API-CONTRACT §10, BEHAVIOR-SPEC §1.1,
  `fixtures/antigravity/`). **Decided 2026-11-02 (Robin):** the open questions below — (1) the Claude + GPT
  pool is hidden until used, then a second card pair "Claude + GPT in Antigravity"; (2) only Cooldown's
  reset copy, never Google's `description`; (3) no new disclosure box: the existing "Unofficial. Not
  affiliated with …" lines add Google, the README carries the ToS detail; (4) **Android and iOS** in the
  same release. Rev A review: the provider is named **"Gemini"** (not "Gemini (Antigravity)"); every v2.0
  rule applies to Gemini unchanged; tiny readings truncate as everywhere ("0%"); the pool-only reply notice
  as drawn (H); theme colours unchanged (Gemini Blue through "Per provider", option A); a spent week greys
  the 5h on every account (split out as CCRM-102 (Spent Week Gate)); a new app icon designed with ChatGPT
  (CCRM-101 (Icon v3)). Earlier text below, kept: Planned (reopened 2026-11-02) · after the v2.0 arc
  (RUNBOOK-v2.0.md) · **wireframe first** (working agreement 2). Robin accepted the ToS posture:
  Cooldown presents as Google's Antigravity CLI (its User-Agent token and its public OAuth
  client), and Google can change or close either at any time. The app says so as plainly as the
  Anthropic box does. Android first; iOS ships Claude and ChatGPT today
  (`spec/mobile/surfaces/foundations.md`) and gets Gemini only by a separate call.
- **Protocol** (every line tested 2026-11-02, record in
  `design/research/2026-11-02-antigravity-respike.md`):
  1. *Sign in:* Custom Tab (never a WebView — Google refuses them) on
     `https://accounts.google.com/o/oauth2/v2/auth`, `client_id
     1071006060591-tmhssin2h21lcre235vtolojh4g403ep.apps.googleusercontent.com`, `redirect_uri
     https://antigravity.google/oauth-callback`, `response_type=code`, PKCE S256,
     `access_type=offline`, `prompt=consent`, `state`, scopes `cloud-platform userinfo.email
     userinfo.profile openid` (full `https://www.googleapis.com/auth/…` URLs for the first three).
     The hosted page shows a `4/…` code; the user pastes it (or the whole callback URL — accept
     both, check `state` when present).
  2. *Exchange:* form POST `https://oauth2.googleapis.com/token`, `grant_type=authorization_code`,
     code, client id, the same redirect, `code_verifier`, and the client's **public installed-app
     secret** (`GOCSPX-…`, the second of three in agy 1.4.11; the first is `invalid_client`). →
     access (1 h) + refresh token; keep only the refresh token and the email from `id_token`.
  3. *Refresh:* `grant_type=refresh_token`, same client id and secret.
  4. *Project and plan:* `POST https://daily-cloudcode-pa.googleapis.com/v1internal:loadCodeAssist`,
     body `{"metadata":{"ideType":"ANTIGRAVITY"}}` → `cloudaicompanionProject` (cache it with the
     credentials; fetch again on any 4xx from step 5) and `paidTier.id` (`g1-pro-tier` = Pro;
     Ultra / free by the same field — **`currentTier` is wrong**, it reads free on a Pro account).
  5. *Usage:* `POST …/v1internal:retrieveUserQuotaSummary`, body `{"project": <id>}`, headers
     `Authorization: Bearer`, `Content-Type: application/json`, and a User-Agent containing a
     **versioned `antigravity/cli/<v>`** token — `Cooldown/<app version>
     antigravity/cli/1.4.12 (aidev_client; os_type=android; arch=arm64; auth_method=consumer)`.
     Without the version Google returns only the Claude + GPT group.
- **Build — the secret.** It is public by design but GitHub push protection rejects it, so it
  never enters the repo: a Gradle property `antigravityClientSecret` (in `~/.gradle/gradle.properties`
  locally, a repository secret in CI) becomes a `BuildConfig` field. A build without it hides the
  Gemini row in Add account instead of failing; a unit test asserts the field is wired, not its value.
- **Build — `AntigravitySource`** (`data/source/`), replacing the `NotImplementedError` in
  `Sources.of`. `fetchUsage` is a **POST read** — `ApiClient.ProbeHost`'s GET-only rule gains a
  named exception for these two `v1internal` reads and nothing else. `Credentials` gains
  `project: String?`. Mapping: `used = (1 − remainingFraction) × 100`, unrounded; `gemini-weekly`
  → `weekly`; `gemini-5h` → `session`; `gemini-argon-wtu-weekly` → a `ModelCap("Argon")` (so
  CCRM-99 (Model Limits Toggle) hides it like any per-model limit); the `3p-*` pool per open
  question 1. **Not started:** fraction 1 and a `resetTime` within 2 minutes of "now + window" →
  the window has no reset to show (it slides on every call). The User-Agent version is one
  constant, with a test that it contains `antigravity/cli/` followed by a digit.
- **Build — sign-in.** The Claude paste path's shape: Custom Tab, then a paste field, in
  `SignInScreen` with the provider's copy. Logs never carry the code, a token or the secret.
- **Spec first** (CLAUDE.md §3): the endpoint, body, bucket ids, the not-started rule and a
  redacted capture as a fixture land in `spec/core/` before Android code; the parser test reads
  that fixture.
- **Open questions for the wireframe round, one at a time:**
  1. The Claude + GPT pool (`3p-5h`, `3p-weekly`): hide it while untouched (review decision 6),
     show it as a second card pair, or build the `lanes` generalisation CCRM-53 (Provider Model)
     deferred. Its 5h window is what forces lanes.
  2. Whether to show Google's own `description` line on a used bucket ("…fully refresh in 3 days,
     12 hours"), or only our own reset copy.
  3. The disclosure copy and where it sits (Add-account sheet, sign-in screen, or both).
  4. The Add-account sheet's Gemini row — the row was removed when this was dropped.
- **States the wireframe must show:** signed in with every window **not started**; Gemini 5h
  used, weekly not; **weekly spent while 5h is fresh** (the Pro confusion this item exists to
  explain); Argon used and hidden by CCRM-99; the 3p pool untouched and used; plan Free / Pro /
  Ultra; token dead (re-sign-in); Google returns only the 3p group (UA rejected — say "Google
  changed something", never 0 % or 100 %); and the narrowest width.
- **Steps:** (1) wireframe and Robin's approval; (2) `spec/core/` facts and fixture; (3)
  `AntigravitySource`, credentials, the secret and sign-in, with tests; (4) every surface the
  Claude and ChatGPT accounts already reach (CCRM-6 (Multi-Account) loops over accounts, so this
  is mostly the parser plus the states above); (5) a device pass on the Fold 7 with a real Pro
  account; (6) docs and the ToS line in README and the guide.
- **Interacts with:** CCRM-96 (Weekly First) — Gemini weekly leads like every account; CCRM-17
  (Window Pings) stays Claude-only; CCRM-59 (Antigravity Mac Relay) stays dropped — nothing here
  needs the Mac at run time.
- **Respike 2026-11-02 — both blockers closed.** Google's cloud
  quota for Antigravity is real now (the `agy` CLI 1.4.11 reads it with no IDE and no local
  RPC). **Data:** a one-off proxy capture of agy (plan
  `design/research/2026-11-02-agy-proxy-capture-plan.md`, Astra-reviewed, machine restored)
  showed the only gate is the User-Agent: with a versioned `antigravity/cli/<v>` token in it
  (any OS, even after an app's own name), a plain HTTPS client gets every window from one
  call — `POST https://daily-cloudcode-pa.googleapis.com/v1internal:retrieveUserQuotaSummary`,
  body `{"project": <cloudaicompanionProject from loadCodeAssist>}` → `gemini-5h`,
  `gemini-weekly`, `gemini-argon-wtu-weekly` (Gemini 4 Argon, weekly only, its own limit on Pro)
  and `3p-5h` / `3p-weekly`, each an unrounded `remainingFraction` and a `resetTime` anchored to
  first use (sliding to "now + window" while unused). **Auth:** agy's documented headless
  sign-in returns to a hosted page, `https://antigravity.google/oauth-callback`, that shows a
  code to paste — no localhost. Run end to end as a phone would (sign in, paste the code,
  exchange with the Antigravity client's public secret, read the quota with an Android-shaped
  UA, refresh): all 200. The September "permanent stub" verdict and the auth blocker below are
  both superseded. The ToS posture was the owner's call; Robin accepted it the same day. Record:
  `design/research/2026-11-02-antigravity-respike.md`.
- *(Status 2026-09-08 to 2026-11-02, superseded above, kept for the record):* Dropped. A second, decisive round of the spike proved the data
  blocker is not just soft-degraded but absolute: a real, substantial Gemini task run inside
  Antigravity moved the app's own local usage view from 100%/100% to 99%/98% (screenshot in
  `design/research/2026-09-08-antigravity-spike.md`), but the exact same moment, queried
  through `retrieveUserQuotaSummary` — the only endpoint a phone-only app could ever reach —
  still came back with all four buckets pinned at `remainingFraction: 1` and `resetTime`
  sliding to "now + window" as always. Real Gemini usage data provably exists only behind the
  local, `127.0.0.1`-only language-server RPC (confirmed unreachable from a phone in the
  appendix's addendum below); the cloud endpoint is permanently a stub for any caller that
  isn't the live IDE itself. **Robin's call 2026-09-08:** even setting the data blocker aside,
  a Mac-dependent relay (CCRM-59 (Antigravity Mac Relay)) contradicts this app being
  standalone, so that route is also off the table on product grounds, not just technical ones.
  No further work planned — this is the fourth provider this repo has permanently ruled out
  (alongside Cursor, Copilot, OpenRouter and the rest, see CLAUDE.md), just discovered later
  than the others because it looked, at first read of OpenQuota's cloud fallback, like a plain
  HTTPS call the phone could make itself. It never was. **ID retained per CLAUDE.md's rule —
  never reused, never renumbered.**
- **Full record:** `design/research/2026-09-06-openquota-antigravity.md` (original protocol
  research) and `design/research/2026-09-08-antigravity-spike.md` (both spike rounds, verdict).
- *(Superseded 2026-11-02 — the row was since removed; its return is open question 4 above):*
  the Add-account sheet's Antigravity row still reads "coming" (review decision 3/5 above).
- *(Original filing, superseded above, kept for the record):* large · filed 2026-09-06 · after
  CCRM-54 (ChatGPT Account) · shown greyed in Add account meanwhile (review decision 5)
- **What the data is** (OpenQuota `providers/antigravity/*`, corroborated by CodexBar and
  OpenUsage docs; `design/research/2026-09-06-openquota-antigravity.md`):
  `POST https://cloudcode-pa.googleapis.com/v1internal:retrieveUserQuotaSummary` with
  `Authorization: Bearer`, `User-Agent: antigravity`, body
  `{"metadata":{"ideName":"antigravity","extensionName":"antigravity","ideVersion":"unknown","locale":"en"}}`
  returns `response.groups[].buckets[]` with four `bucketId`s — `gemini-5h`, `gemini-weekly`,
  `3p-5h`, `3p-weekly` — each with `remainingFraction` (0–1, **remaining**, so
  `used = (1 − f) × 100`) and `resetTime` (ISO-8601). Two shared pools × two windows: the
  Gemini pool (Pro and Flash draw from one quota) and the "Claude + GPT via Antigravity" pool.
  Fallbacks `fetchAvailableModels` / `retrieveUserQuota` (per model, 5-hour only, pooled by
  **worst** remaining fraction) and `loadCodeAssist` for the plan (**Ultra / Pro / Free**).
  Google returns **no absolute numbers**, only fractions, and the signal is reported to move
  in ~20 % steps. Token refresh is a form POST to `https://oauth2.googleapis.com/token` with
  the installed-app client id **and secret** (`1071006060591-…apps.googleusercontent.com` /
  `GOCSPX-…`, both public by design, both lifted from Google's binary).
- **Why it is not "Planned": two blockers of different kinds.**
  1. **Auth (hard).** Antigravity's Google OAuth client redirects to
     `http://localhost:51121/oauth-callback`, has **no code-paste page** (Google retired the
     OOB flow), and is a client we do not own. Google has been rejecting that very redirect
     since January 2026 ("doesn't comply with Google's OAuth 2.0 policy" — `localhost`
     hostname rather than the `127.0.0.1` literal), and we cannot fix a registration we do
     not control.
  2. **Data (soft).** CodexBar, which runs both the local and the remote path, reports that a
     token minted *outside* an Antigravity session can get an availability-shaped payload —
     every bucket at 100 % — rather than live quota, and that weekly grouping is unreliable
     remotely. Unproven either way from a phone.
- **The spike — a terminal on the Mac, no app code, do it whenever the Mac is free:**
  1. Sign into Antigravity on the Mac. Read its refresh token:
     `security find-generic-password -s gemini -a antigravity -w` (decode a
     `go-keyring-base64:` prefix if present; the JSON's `refresh_token` field).
  2. Quit Antigravity and `agy`. Refresh from a plain client:
     `curl -s https://oauth2.googleapis.com/token -d client_id=… -d client_secret=… -d grant_type=refresh_token -d refresh_token=…`.
  3. `curl -s -X POST https://cloudcode-pa.googleapis.com/v1internal:retrieveUserQuotaSummary -H "Authorization: Bearer …" -H "User-Agent: antigravity" -H "Content-Type: application/json" -d '{"metadata":{"ideName":"antigravity","extensionName":"antigravity","ideVersion":"unknown","locale":"en"}}'`
     with **no IDE running**. Record whether the four buckets carry real fractions or all
     `1.0`. Repeat after a Gemini prompt to see the fraction move.
  4. If real: repeat step 3 from the phone through a debug paste of the refresh token.
  Save the redacted bodies in `design/research/`. The answer picks the auth route:
  - **a. Mac relay.** CCRM-8 (Mac Menu-Bar)'s client owns Antigravity — the Mac is where
    Antigravity lives, where the *richest* source (the local language server's
    `RetrieveUserQuotaSummary`) is reachable, and where a loopback redirect is
    uncontroversial — and relays a normalised snapshot to the phone. Best data, sidesteps the
    auth blocker, but needs a phone↔Mac channel that **does not exist**; if chosen, that is
    its own item.
  - **b. Refresh-token paste.** Sign in on a computer once, paste the refresh token into the
    phone; the phone refreshes forever after (Google refresh tokens for published apps do not
    expire on a schedule). Ugly onboarding, fine steady state; the existing Claude paste path
    is the precedent. **Best phone-only option.**
  - **c. Loopback `127.0.0.1:51121` in a Custom Tab.** Technically the same trick as the
    ChatGPT fallback; bets on a redirect Google is already flagging for a client we do not
    own. One policy sweep from dying.
  - Rejected: scraping `?code=` out of the failed page's address bar.
- **Not Gemini CLI / Code Assist.** Google stopped serving individuals, AI Pro and AI Ultra
  through it on **2026-06-18** (official deprecation notice) and points them at Antigravity;
  only Code Assist Standard / Enterprise remain, which is not our audience. Its open-source
  client is the **first-party reference for the `cloudcode-pa` protocol** and has the one
  Google paste-page precedent (`authWithUserCode`, redirect
  `https://codeassist.google.com/authcode`) — on a different client id. Read it; do not ship
  it.
- **States to wireframe when unblocked, every one new to this app:** **not started** (a
  5-hour window with no usage has *no reset time at all*; the rails gauge has no such
  state); **unknown** (`resetTime` present, fraction absent — never 0 % or 100 %); **an
  untouched pool** (a Gemini-only user gets a Claude + GPT pair regardless — by decision 6 a
  pool whose every lane is known-zero is **not shown**); a **stepped signal** against our
  continuous pace line (suppress the verdict for quantised input rather than let it flap);
  and the Pro plan's **weekly-empties-so-the-5-hour-refresh-does-nothing** interaction — the
  thing Pro users are confused about and the strongest product argument for building this.
- **Model impact:** the second pool's 5-hour window forces the `lanes` generalisation
  deferred in CCRM-53 (Provider Model). Do it then, with the real payload in hand.
- **ToS posture:** the highest of the three. Disclose it as plainly as the Anthropic box does.

### CCRM-59 · Antigravity Mac Relay — the only route left for real Gemini fractions
- **Status:** Dropped (2026-09-08), same day it was filed. Robin's call: a design that makes
  the phone app's Gemini data depend on a Mac being awake and running Antigravity contradicts
  this app being standalone — a bar this item would fail even if CCRM-55 (Antigravity Account)
  hadn't independently confirmed the data itself is unreachable any other way. **Do not revive
  this as a way back into Antigravity support** — the standalone requirement is a settled
  product decision, not a temporary constraint. ID retained per CLAUDE.md's rule. *(Rest of
  this entry kept for the record of what the option would have required.)*
- *(Original filing, superseded above):* filed 2026-09-08, spun off CCRM-55 (Antigravity
  Account)'s spike · large · blocks CCRM-55 (Antigravity Account)
- **Why this exists.** The 2026-09-08 spike in
  `design/research/2026-09-08-antigravity-spike.md` found that
  `cloudcode-pa.googleapis.com:retrieveUserQuotaSummary`, called with a token refreshed and
  used outside a live Antigravity session, returns an availability-shaped stub — every bucket
  pinned at `remainingFraction: 1`, `resetTime` sliding to "now + window" on every call,
  unmoved by real Gemini usage in between — rather than tracked quota. That closes off
  CCRM-55 (Antigravity Account)'s option **c** (loopback Custom Tab) and makes option **b**
  (refresh-token paste) useless even if the auth blocker were solved, since the phone would
  only ever see the same stub. The **local** language-server RPC
  (`RetrieveUserQuotaSummary` over `127.0.0.1`, research doc §2 "Local RPC") is the one path
  confirmed to carry real per-bucket fractions — see OpenQuota's own fixture and its priority
  order, which tries the local RPC before ever falling back to the remote one. A phone cannot
  reach `127.0.0.1` on the Mac; the Mac can.
- **What it is.** CCRM-8 (Mac Menu-Bar)'s client — already the thing that lives on the Mac,
  already the thing Antigravity itself lives on — polls the local language-server RPC while
  Antigravity is running, normalises the four buckets into the `lanes` shape CCRM-53 (Provider
  Model) defers for this exact case, and relays a snapshot to the phone. Needs, and this is the
  large part: (a) a phone↔Mac channel, which **does not exist today** — CCRM-8 (Mac Menu-Bar)
  is Mac-only and this repo has never talked to it; (b) a decision on transport (push over the
  open internet vs. LAN-only vs. piggybacking on an existing sync channel) and on what happens
  to the Gemini lane when the Mac is asleep or Antigravity isn't running; (c) the CCRM-55
  (Antigravity Account) wireframe states (not started / unknown / untouched pool / stepped
  signal) still apply once real data exists.
- **Not started until:** the phone↔Mac channel gets its own design pass — this is not a small
  follow-on to an existing feature, it's new plumbing between two repos that have never talked
  to each other before.

### CCRM-56 · Provider Identity — Cooldown: the name, the three-sand hourglass, the marks and the accents
- **Status:** Done (2026-09-06) — name, icon (rev C: 1.3x scale on review), marks (Claude/Gemini
  paths from Simple Icons, ChatGPT from Wikimedia Commons — all cross-checked against a real
  source rather than recalled), three-level accents, Add-account sheet, hidden windows. **Device
  pass run 2026-09-06** (Fold 7, release build over the live install) — recorded as a table at
  the foot of the wireframe. Name, About and its four trademark lines, the 48 dp launcher tile in
  dark, the "Per provider" swatch, the Add-account sheet with Gemini greyed, and the three-level
  accent at levels 2 and 3 all confirmed on the device; the per-account override, the light and
  themed launcher tiles, and the widget-follows-accent half are **not seen** and stay open, and the
  hidden-7-day-card state is blocked by CCBG-19 (Fixture Unreachable). The two narrative-only
  refinements below are open follow-ups, not blockers · wireframe
  rev B `design/provider-identity-wireframe.html` approved 2026-09-06 (decisions 1–7 and B1–B3
  recorded at its foot) · gated every visible part of CCRM-54 (ChatGPT Account) · keep the
  wireframe until the device pass is signed off.
- **What cannot change — settle this first:** `applicationId com.robin.claudeusage`. Changing
  it is a **different app** to Android: every install, placed widget, tile, credential and
  year of history is lost, and the update checker can never reach the old installs. Package,
  namespace, repo and the `UpdateCheck` URL stay exactly as they are.
- **Build — 1, the name.** `res/values/strings.xml`: `app_name` → `Cooldown`; the three
  widget descriptions → "Cooldown — …". Copy sweep (each is a literal today):
  `MainActivity.kt:272` top-bar title → "Cooldown"; `SettingsScreen.kt:1855` About title →
  "Cooldown", and the About body's disclaimer → *"Unofficial. Not affiliated with, endorsed
  by, or supported by Anthropic, OpenAI or Google. "Claude" is a trademark of Anthropic, PBC.
  "ChatGPT" is a trademark of OpenAI. "Gemini" and "Antigravity" are trademarks of Google
  LLC."*; `SettingsScreen.kt:424` tap-target labels → `"app" to "Cooldown"`, and the second
  option becomes the **pinned account's provider app** (`"provider" to "${provider.displayName} app"`;
  packages: Claude → the constant `PinnedNotification.claudeLaunchIntent` uses today, ChatGPT
  → `com.openai.chatgpt`, Gemini → `com.google.android.apps.bard`; the existing stored value
  `"claude"` reads as `"provider"`); `SettingsScreen.kt:2572` log e-mail subject;
  `widget/UsageWidget.kt:206` → "Cooldown · $profileLabel"; `alerts/Alerts.kt:80/85/112/158`
  channel descriptions and the re-auth title lose "Claude" ("a usage window is nearly
  exhausted", "a usage window has reset", "A newer Cooldown release…", "$label: Cooldown needs
  re-auth"); `HistoryScreen.kt:289` → "as you use the account"; `tile/UsageTileService.kt:46/99`
  and the manifest's four static tile labels → "Cooldown account 1…4", live label →
  `"$profileLabel"` alone, or `"${provider.displayName} · $profileLabel"` when the configured
  accounts span more than one provider. The Claude sign-in guide copy (`:1243, :1422, :1518,
  :2191–2300, :2636`) is *about* Claude's sign-in and stays — it is only shown on a Claude
  card. `UsageCache.themeColorName()`'s default string is handled in step 4.
- **Build — 2, the icon (option A, all three colours).** Three vector edits, the geometry of
  `ic_launcher_foreground.xml` otherwise kept:
  - `ic_launcher_background.xml`: the warm radial → a **slate radial** (`#3A4356` at 0 % →
    `#242B38` at 60 % → `#12161E` at 100 %, light top-left), so the three colours sit on a
    neutral ground. The foreground's container circle (`r=31`, `#C4622D`) → `#1E2430`.
  - **Lower bulb = three sands.** Wrap three horizontal slabs in a `<group>` with a
    `<clip-path>` equal to the lower-glass interior
    (`M45,71 c0,-9 7,-12 9,-17 c2,5 9,8 9,17 z`): blue `#4285F4` from y 66.5 to 71, green
    `#10A37F` from 62.5 to 66.5, orange `#D97757` from 58.5 to 62.5 — the mound rises to
    ~58.5 (today's `69.5`→`61.5` mound is replaced). The **falling grain and the top sand turn
    orange** (`#D97757` → `#E59980` gradient): the Claude window is the one pouring. Cream
    glass and caps unchanged.
  - `ic_launcher_monochrome.xml`: the single silhouette gains the three slabs as separate
    paths with `fillAlpha` 1.0 / 0.65 / 0.35 (orange, green, blue) — the launcher tints the
    layer, alpha survives, so "three" survives without colour. `drawable/ic_launcher.xml`
    (About screen) redrawn to match. Preview at 48 dp before committing: the three bands must
    each be at least 3 dp tall on a 48 dp tile or the middle one vanishes.
  - **Rev C, confirmed on the 48 dp render (2026-09-06):** all the geometry above stays
    exactly as specified, but the whole glyph now sits inside a `<group android:scaleX="1.3"
    android:scaleY="1.3" android:pivotX="54" android:pivotY="54">` in all three colour/mono
    files — Robin found the unscaled render too small/padded at 48 dp. Container effectively
    r≈40, intentionally past the nominal 66dp safe circle; accepted as a tradeoff since modern
    launcher masks are lenient in practice.
- **Build — 3, the marks (review decision 4: logos, not dots).** `ui/ProviderMark.kt`:
  `@Composable fun ProviderMark(provider: Provider, size: Dp = 16.dp, tint: Color? = null)`
  drawing `drawable/ic_provider_claude.xml`, `ic_provider_chatgpt.xml`,
  `ic_provider_gemini.xml`; `providerMarkRes(provider): Int` for RemoteViews and Glance. The
  three drawables are **hand-traced vector paths of each company's public mark** (Anthropic's
  Claude starburst, OpenAI's knot, Google's Gemini spark), unmodified in shape, single-colour
  so `tint` works; each file's header comment links the brand page it was traced from and its
  usage terms. Rev A proposed a coloured dot to stay clear of trademarks; the user chose the
  marks for legibility — identifying a service by its mark alongside a "not affiliated"
  notice is how OpenQuota ships the same three glyphs. (CCRM-45 (Tracker Icon)'s constraint
  was about Anthropic's *mascot* artwork, which stays out.) Placement and sizes, as approved (B1 — bumped from 16 / 12 / 24):
  **20 dp** before the label on account cards and tab strips (6 dp gap); **14 dp** in the
  pinned panel's "Show profile" chips, on the pinned label line in every style (a new
  `ImageView` in the Huge-number layout row; drawn into the panel bitmap for the gauge style),
  in widget labels when `multiProfile` and in the widget config picker; **28 dp** in the
  Add-account sheet. Tiles cannot carry it (icon slot is the gauge) — the tile's label rule in
  step 1 covers it. Status-bar and QS gauge glyphs untouched. **Landed:** cards, tab strips
  (Main + History), the pinned Huge-number label line (both collapsed and expanded layouts),
  the widget config picker, the Add-account sheet, and Settings' own "Show profile" chip row
  (the pinned notification's profile picker — not literally inside the panel bitmap, but the
  same 14dp chip treatment). **Deferred, follow-up:** the mark in the four bar-face widgets'
  own `"5-hour · $profileLabel"`-style labels (baked into a plain string passed to a shared
  bar-row composable — needs that row to take a leading icon slot first) and on the pinned
  panel's own folded condition strips (decision 7's "carries its mark in ink" — needs
  `Conditions.Condition` to carry a `Provider` through several construction sites). Neither
  blocks CCRM-54 (ChatGPT Account) part 2.
- **Build — 4, the accents (review decision 1).** Today `themeColor` is one global pref
  read at eight sites (`MainActivity:178`, `PinnedNotification:99`, `BarWidget:71`,
  `RingWidget:84`, `UsageWidget:107`, `MiniRingsWidget:84`, `PaceWidget:112`,
  `WidgetConfigActivity:117`). It becomes a **three-level resolution**:
  ```kotlin
  object Palette {
      const val PER_PROVIDER = "Per provider"          // new global pseudo-option
      // new options, appended: ThemeOption("ChatGPT Green", 0xFF10A37F, 0xFF19C39A)
      //                        ThemeOption("Gemini Blue",  0xFF4285F4, 0xFF8AB4F8, PACE_VIOLET_LIGHT, PACE_VIOLET_DARK)
      fun accentName(cache: UsageCache, profile: Profile): String =
          cache.accountAccent(profile)                              // 1. per-account override, if set
              ?: cache.themeColorName().takeIf { it != PER_PROVIDER } // 2. global choice, if not "Per provider"
              ?: profile.provider.themeName                          // 3. the provider's colour
  }
  ```
  `UsageCache.accountAccent(profile): String?` / `setAccountAccent(profile, name?)` at
  `k(profile, "accent")` (add to `LEGACY_PROFILE_KEYS`). **Migration without a flag:** on
  first read, if the `themeColor` key is **absent** the user never chose a colour → return
  `PER_PROVIDER` (Claude accounts render Claude Orange, pixel-identical to today); if present,
  their explicit choice stays the global override for every account. The eight call sites
  become `Palette.accentName(cache, profile)`; the app's `MaterialTheme.primary` follows the
  **selected tab's** account on Main and History, and the global/default on Settings
  (`PER_PROVIDER` → `Palette.DEFAULT` there). `WidgetConfigActivity` themes from its initial
  profile. Two visible additions: the Settings theme grid gains a first swatch **"Per
  provider"** (a tri-colour dot) ahead of Material You; and the account card's ⋮ menu gains
  **Accent colour…**, opening the same grid with a first swatch **"Provider colour (default)"**
  that clears the override. Material You stays a global-only option.
  **Decision 7 (confirmed B3):** faces that draw more than one account (Mini-Rings, the pinned
  panel's folded strips) draw pace ticks in **neutral ink**; single-account faces keep the theme's
  cool partner via `Palette.paceColor(accentName, dark)`.
- **Build — 5, the Add-account sheet.** `+ Add account` opens a `ModalBottomSheet` with
  three rows (28 dp mark, `displayName`, one line): Claude — "Signs in through your browser,
  then paste the code back — as before."; ChatGPT — "Shows a short code to type at
  auth.openai.com — on this phone or any other device."; Gemini (Antigravity) — **disabled,
  55 % alpha**, "Not available yet — Google's sign-in for Antigravity can't finish on a phone.
  Coming when it can." Picking a row calls `repo.addProfile(label = null, provider)`,
  `Shortcuts.publish`, dismisses, and **immediately starts that provider's sign-in** on the
  new card (Claude: `beginSignIn()`; ChatGPT: the device sheet). No name-first dialog, as
  CCRM-6 (Multi-Account) settled.
- **Build — 6, hidden windows (review decision 6).** In `ProfileScreen`, the 5-hour `Card`
  renders only when `data.session != null`, the 7-day `Card` only when `data.weekly != null
  || data.modelCaps.isNotEmpty()`; with neither and no credits, one line: "This account
  reports no usage windows right now." Same rule in the History screen's 5h/7d toggle, the
  Pace widget's toggle, and the pinned headline / tile fallback (spelled out in CCRM-54
  (ChatGPT Account) part 2). Applies to Claude accounts too; today they draw "—".
- **Rejected from OpenQuota, deliberately:** a per-provider *layer* (their one-stack
  dashboard, one card per provider) — accounts stay the unit, no providers screen; a
  **cross-provider combined percentage** — CCRM-31 (Combined Total) is a spend share across
  Claude accounts, and averaging a ChatGPT window with a Claude window is meaningless;
  auto-detecting installed tools — nothing to detect on a phone. **Adopted:** hide what is
  not signed in (we already drop unconfigured tabs); per-provider brand colour on every
  reading; their three brand values (Claude `#DE7356` → ours stays `#D97757`).
- **Tests:** `SurfaceTokensTest` / a new `AccentResolutionTest` — the three-level rule,
  absent-key → `PER_PROVIDER`, present-key → global wins, override wins over both;
  `ThemeModeTest` unchanged; `ContractTest` (CCRM-37 (Contract Tests)) learns the four trademark lines.
- **Device pass:** launcher tile at 48 dp in light and dark, themed (monochrome) under a
  Material You launcher; About screen; Settings grid with the new first swatch; ⋮ → Accent
  colour on one account and the widget for that account following it; the Add-account sheet
  with the greyed third row; a Claude account with the 7-day card hidden (simulate with a
  fixture in the debug faces activity).
- **Docs ride with the release:** README hero and disclaimer, guide and brochure regenerate
  for v1.5 when the first ChatGPT account ships.

### CCRM-57 · Provider Plumbing — the long tail of Claude-only assumptions
- **Status:** **Done** 2026-09-06, in the same session as CCRM-54 (ChatGPT Account)
  part 2 · filed 2026-09-06. Every item below is built. Two of them turned out to be
  **already satisfied and were verified rather than changed**: the diagnostics prefix
  (CCRM-53 (Provider Model) shipped `[poll][chatgpt:pN]` and CCRM-56 (Provider Identity)
  the log subject), and the sign-in expiry gate — `Conditions.expiry` and
  `Alerts.checkUpcomingExpiry` already return on `refreshExpiresAt <= 0`, and
  `SignInExpiry.line` yields `Line.None` for a ChatGPT-shaped sign-in, now pinned by a
  test. `SignInExpiry.line` itself deliberately keeps no `refreshExpiresAt > 0` guard: a
  Claude sign-in that died before the estimate was ever stamped is a real case the
  existing tests cover, and an early return would swallow it.
- **Contract tests, scope:** the CCRM-57 slice landed as `ContractCopyTest` — three
  provider names, three vendors, the four trademark lines in the About disclaimer, and
  each mark drawable's ownership header. **CCRM-37 (Contract Tests) stays Planned:** its
  registry-contract grep and visual-parity assertions are not built. The README's
  "unofficial" notice still names Anthropic alone and is deliberately *not* asserted —
  it is rewritten in the v1.5 release step, and a test failing until then is noise.
- **Beyond the listed items, same class, fixed in passing:** `sendWindowPing` and
  `PingScheduler.reschedule` now refuse a non-Claude profile at the data layer rather
  than trusting the UI never to offer it, and the main screen's "No <label> account
  yet" card no longer tells a ChatGPT account to tap Claude's sign-in button.
- **Error taxonomy** (CCRM-27 (Error Taxonomy)): `ErrorKind.title`/`short` are fixed strings
  naming Anthropic. Make them functions of the provider — `fun title(p: Provider)`, `fun
  short(p: Provider)` — substituting `p.vendor` ("Couldn't reach OpenAI — check your
  connection, or see if it's them."), and `AUTH`'s fix names the flow ("re-sign in from
  Settings" is right for both). Persisted kinds are keys, so nothing stored changes.
- **Quick Links** (CCRM-26 (Quick Links)): per provider — Claude: as today; ChatGPT:
  `https://status.openai.com` and `https://chatgpt.com/#settings`; Gemini: Google Cloud
  status and `https://antigravity.google`. A `Provider → List<QuickLink>` table, tested.
- **Plan chip:** `PlanChip(plan, tier)` calls `Fmt.tierMultiplier(tier)` — pass `tier = null`
  for non-Claude accounts so Claude's `default_5x` grammar never runs on `"pro"`. No
  multiplier is invented for OpenAI (OpenQuota's `prolite → "Pro 5x"` has no source) or
  Google.
- **Window Pings** (CCRM-17 (Window Pings)): the section and the per-account toggle render
  only for `provider == CLAUDE` (no inference endpoint we would send to; ToS-disabled anyway).
- **Sign-in expiry** (CCRM-16 (Sign-in Expiry Accuracy)): the 30-day estimate is Anthropic's;
  the "expires around" line, the expiry strip and the expiry alert are gated on
  `refreshExpiresAt > 0`, which a ChatGPT account never sets.
- **Diagnostics** (CCRM-34 (Diagnostics Log)): the `[poll][chatgpt:pN]` prefix from CCRM-53
  (Provider Model); the log e-mail subject from CCRM-56 (Provider Identity).
- **Contract tests** (CCRM-37 (Contract Tests)): the copy-drift test learns three provider
  names, three vendors and four trademark lines.
- **Probe allowlist:** `ProbeHost.CHATGPT` (CCRM-54 (ChatGPT Account)) — GET-only rule unchanged.

### CCRM-58 · Repo Rename — `CCooldown` → `Cooldown`, and the redirect we now depend on
- **Status:** Done (2026-09-07), shipped with v1.5 · filed 2026-09-07 · **reverses review
  decision 6**, which said the repo was not renamed. Robin's call, taken during the release
  step: the app had already become *Cooldown* on every user-visible surface in CCRM-56
  (Provider Identity), and leaving the repo, the README title and the PDF filenames on the old
  name was the last inconsistency.
- **What is renamed:** the GitHub repo `robineam360/CCooldown` → `robineam360/Cooldown`; the
  two hardcoded URLs in the app (`UpdateCheck.LATEST_RELEASE_URL`,
  `UpdateGate.FALLBACK_RELEASE_URL`) and `UpdateCheck`'s `User-Agent: Cooldown-android`;
  README, RELEASING, `release/USER-GUIDE.md`, the four `.github/` files, `build.sh`'s three
  output filenames, and the guide and brochure sources.
- **What is not, and must not be:** `applicationId` / `namespace` `com.robin.claudeusage` —
  unchanged for the reason CCRM-56 (Provider Identity) records, which has not weakened. Also
  unchanged: the keystore filename `ccooldown-release.jks` (a real file on disk, gitignored,
  and nothing reads its name but `keystore.properties`); the Mac repo's names `CCooldownMac`
  and `CCooldownCore`, which are a different repo's business; the historical `0.7` changelog
  entry in `release/USER-GUIDE.md`, which records the *old* rename and would be a lie if
  edited; the approved wireframes in `design/`, which are the record of what was approved on
  the day; and the PDFs already built as `CCooldown-*`.
- **The one real cost, and the rule it creates.** Every install of v1.4 and earlier has
  `api.github.com/repos/robineam360/CCooldown/releases/latest` compiled in. GitHub serves a
  permanent redirect from a renamed repo and OkHttp follows it, so *Check for updates* keeps
  working on those installs — **for as long as no repo named `robineam360/CCooldown` exists
  again.** Creating one, even empty, even briefly, silently breaks the update check on every
  older install, with no error the user would recognise. **Never re-create that name.** The
  rule is repeated as a comment above the URL in `UpdateCheck.kt`, which is where someone
  would actually be standing when it mattered.
- **Local working copy:** the git remote was rewritten in place with `git remote set-url` at
  v1.5, and the folder was renamed `~/Projects/CCooldown` → `~/Projects/Cooldown` on
  2026-09-10. Nothing in the build, the app or any tracked file reads the folder path — every
  absolute path in the tree is gitignored generated output (`app/build/`, `.gradle/`), cleared
  before the move. The one thing that *is* keyed to the path is Claude Code's per-project state
  directory, `~/.claude/projects/-Users-robinrichardrajan-Projects-CCooldown`, which holds the
  session transcripts *and* the `memory/` folder; it was renamed to match, or a session opened
  at the new path would have come up with no memory and no resumable history. The Mac repo's
  folder `~/Projects/CCooldownMac` is deliberately untouched — a different repo's business.
- **Closed follow-up: the brochure QR (2026-11-20).** `release/docs/src/repo-qr.svg` encoded the
  **old** repo URL. The v2.0 brochure rebuild replaced it with `release/docs/src/brochure/qr-github.svg`
  (`github.com/robineam360/Cooldown/releases/latest`) and `qr-testflight.svg`. Both are made with
  `python3-qrcode` in a scratch venv and decoded from the rendered PDF. The brochure and the guide
  both use them, and `repo-qr.svg` is deleted.
- **Tests:** `UpdateGateTest`'s sample URL follows the rename (it asserts parsing, not the
  host, but a stale name in a fixture is the kind of thing that gets copied forward).

---

## Dual identity and diet — the arc after v1.5

Reviewed 2026-09-08/09 from two wireframes kept in `design/`:
`dual-identity-wireframe.html` (icon, app) and `settings-diet-wireframe.html` (Settings, the
always-on notification, what leaves). The removal footprint is in
`design/research/2026-09-08-removal-audit.md`. Decisions below are Robin's, taken one question at
a time per the design-review workflow; [RUNBOOK.md](RUNBOOK.md) is the ordered build plan.

### CCRM-60 · Dual Identity — the icon and the app, for Claude and ChatGPT
- **Status:** **Shipped v1.6 2026-09-10** (RUNBOOK.md Step 6; the Pulse tile confirmed in the Fold 7 drawer and on About, the two top-bar marks confirmed equal) · previously: Built 2026-09-10 (RUNBOOK.md Step 4), **seen on the Fold 7 2026-09-10** (Step 5) —
  the round-7 icon was approved from its 48 dp render, seen live in the drawer, taskbar and About,
  and **withdrawn the same day: it reads as the Indian flag**. Replaced by the Pulse tile (A2 +
  B1 ECG, charcoal), decided 2026-09-10 in `design/app-icon-v2-wireframe.html` rounds 8–9 and
  rebuilt into the four vectors; Robin approved the tile from the round-9/10 wireframe views, and the shipped vectors render
  pixel-identical to the wireframe symbol (`design/research/2026-09-10-icon-render/pulse-48dp.png`);
  the drawer check on the phone rides in Step 6; top bar leads with the two 20 dp marks on the main screen; two
  rooms via `ui/Rooms.kt` (surface and card tints on Main and History, serif headline figures on
  Claude tabs, tab indicator in the room accent, labels neutral); 297 tests. Device pass: app
  states 1, 2, 5 (as a strip with four accounts) and 6 seen at 410 and 750 dp, dark and light;
  state 3 seen in light but not at 100% (no window was full); state 4 (error) not seen (needs the
  radios off, which severs wireless adb). Findings: CCBG-23 (Mark Size Mismatch), to fix after
  v1.6; the wireframe's "600 dp cap" caption for state 2 is stale — Main keeps CCRM-20 (Wide
  Chart)'s 760 dp column. Captures in `design/research/2026-09-10-device-pass/` · medium ·
  supersedes CCRM-42 (App Icon) and CCRM-45 (Tracker Icon); revises CCRM-56 (Provider Identity)
  decision 3.
- **Icon, decided 2026-09-10 (rounds 8–9, `design/app-icon-v2-wireframe.html`), replaces the
  horizontal split below:** the round-7 tile shipped to the Fold 7 at Step 5 and read as the
  Indian flag (saffron / cream band / green, sunburst where the wheel sits), so Robin reopened
  the icon the same day. Twelve abstract concepts were drawn; Robin chose **Pulse**, then from
  seven size/shape variants **A2 (Bleed) + B1 (ECG)** on a **charcoal `#1F1B19` plate**, then in
  round 10 (Robin: "draw it square and let the launcher crop") the taller **S2** cut of the same
  trace. Geometry in the 108 viewport: an ECG trace at stroke 9, round caps and joins, spanning
  x 12 → 96 so every mask cuts the flat runs at its edge; baseline y 64; terracotta `#D97757` P
  bump x 27–41 peaking y 50, red `#FF5252` Q–R–S (dip y 72, apex y 20 — its cap runs 2.5 units
  off the visible top under every mask, by choice — dip y 74), green `#10A37F` T bump x 71–85
  peaking y 50; a cream `#F3EBE3` even-pace ceiling at y 42, stroke 3.9, dashed 7/5.5 with butt
  caps (short subpaths, since VectorDrawable has no dash), the beat crossing it is the over-pace
  statement. The beat uses 60.5 of the 72 visible units. About (`drawable/ic_launcher.xml`) clips
  to the One UI squircle inscribed in the visible 72 square, not a disc, so it is the same
  picture as the tile. No provider marks
  on the tile (colour carries identity; no trademark exposure). Monochrome layer: two paths, the
  whole trace at full alpha and the ceiling at ~0.55. `drawable/ic_launcher.xml` (About) is the
  same geometry in one file. Considered and dropped in round 8: trend tile, cooling curve, two
  panes, Venn, pause pair, two bubbles, fused marks, portrait seam, ice plate, chevron shield,
  stacked cards; in round 9: sizes A1/A3, pulses B2 stepped, B3 wave, B4 twin beat; in round 10:
  S1 (the A2 height, 50 units) and S3 (apex on the edge, a mesa tip and a fused wedge).
- **Icon, round 7 (superseded 2026-09-10; kept for the record):**
  the launcher tile is the Claude app tile's top half over the ChatGPT app tile's bottom half,
  with the app's own usage bar at the seam. Ground: **horizontal split at y 54** of the 108
  viewport, Claude terracotta `#D97757` above, ChatGPT green `#10A37F` below (green, not the
  store's black, by decision). Marks: the **top half of the Claude sunburst** on the terracotta
  and the **bottom half of the OpenAI blossom** on the green, the app's own `ic_provider_*`
  paths scaled so the full glyph would be 60 units tall and centred on (54, 54), each clipped at
  the seam, cream/white at **0.45 opacity** ("lightly visible"). Bar: a **thick inset capsule,
  16 units tall, x 10 to 98**, centred on the seam, drawn with `BarGeometry`/`BarRenderer`'s own
  ratios: track translucent black 28%, cream `#FFF6F1` fill from the left cap to the pace tick
  at **45%**, the pace tick in ink `#26211E` at 70% with the app's tick geometry (about 5 units
  wide, 4.8 overhang above and below), **red `#FF5252` from 45% to 80%** ending in the round cap
  (the reviewer asked for the red to cover at least a third of the bar). The tile is static, so
  this is a fixed sample reading, above pace by design. Adaptive layers: foreground carries
  bar and marks, background the two-colour ground (the slate radial retires), monochrome layer
  with bands at alpha 0.55/0.3, track 0.32, fill solid, red 0.85, tick solid, marks 0.2.
  `drawable/ic_launcher.xml` (About) redrawn to match. The old ban on a meter in the tile
  (CCRM-42 (App Icon)) is waived: the OS status-icon swap that motivated it was fixed by
  CCBG-12 (Status Icon Swap). The marks on the tile are the reviewer's call for a personal-use
  app; the About screen's disclaimer stands.
- **Top bar, decided:** the word "Cooldown" led by the two provider marks at 20 dp (the app's
  existing `ProviderMark` drawables), main screen only.
- *2026-09-17: the dark half of the Claude room is reversed by CCRM-76 (Black Room) — Claude's dark surfaces go black like ChatGPT's; light room and serif headline stand.*
- **App, decided ("two rooms"):** the selected tab's account already drives the accent (CCRM-56
  (Provider Identity) decision 1). Now also: Claude tabs get a warm ivory surface (`#F5EFE8`
  light / `#1B1715` dark) and headline percentages in the system serif (`FontFamily.Serif`);
  ChatGPT tabs get a neutral surface (`#F7F7F8` / `#0D0D0D`) and the default sans. The tab
  indicator takes the room accent; tab labels stay neutral ink. **Nothing on any card changes:**
  same windows, bars, pace tick, trend chart with all its guides, axis and projection, reset
  rows, credits card, hidden-window rule. Reviewer's rule, recorded: looks never cost function.
- **Rejected:** the "Duet strip" (a two-up summary above the tabs) — duplicates the notification.
- **Considered and dropped, for the record:** round 1 twin ice pop / two-sand hourglass /
  split coin / snowflake / fan; round 2 plush-crab mascots and tracker glyphs; round 3 official
  marks with meters on a diagonal split; round 4 interlocking two-colour seam with rings and
  bars; round 5 cream rings and stopwatch faces; round 6 the horizontal split with ten bar
  treatments; round 7 five thick inset bars, variant 5 chosen.

### CCRM-61 · Settings Diet — four tabs, and everything that leaves
- **Status:** **Shipped v1.6 2026-09-10** (RUNBOOK.md Step 6; docs diet done — README, USER-GUIDE.md, guide, brochure and hero carry no widget, tile or alert-matrix copy) · previously: Built 2026-09-09, both parts (RUNBOOK.md Steps 1–2) — part 1 the removals
  (widgets, tile, standalone alerts except reset pings, fold machinery, three pinned styles,
  three glyphs; unit tests 368 → 287, `Alerts.kt` 665 → 231 lines, per-account `resetPingMode`
  with legacy fallback); part 2 the four-tab Settings with the new `pinnedSecondProfile`,
  `statusRingShows` and merged `showOverPace` prefs (291 tests). **Seen on the Fold 7
  2026-09-10** (RUNBOOK.md Step 5): four tabs swipe and tap on both screens, Appearance two-column
  at 750 dp, Debug appends under About after the 7-tap unlock; placed widgets and the Quick
  Settings tile are gone from the device, the six old channels are deleted (`dumpsys
  notification` shows them `mDeleted=true`, only `reset_alerts` and `pinned_usage_v2` live), and
  the account cards stay without a percentage (Robin's call at Step 5). Not seen: the "no account"
  and "one account" Settings states (the live install has four accounts). Findings: CCBG-22
  (Credits Rows For All), CCBG-21 (Zero-Point Shading, pre-existing), and the one that matters:
  CCBG-25 (Idle Reset Silence) — "Reset pings survive" is true only for an account that keeps
  chatting across the reset; an idle account gets no ping. Captures in
  `design/research/2026-09-10-device-pass/` · large (mostly deletion) · supersedes CCRM-39 (Ring Widget), CCRM-40 (Mini-Rings Widget), CCRM-41 (Pace Widget), CCRM-4
  (Widget Quick-Edit), CCRM-13 (Chart Widget), CCRM-21 (Pace Alerts), CCRM-17 (Window Pings),
  CCRM-44 (One Surface) in part, CCRM-11 (Tile Reset Time), CCRM-3 (Unified Theming) phase 1;
  resolves CCBG-20 (Pinned Identity Loss) by removal; re-scopes CCRM-5 (Per-Profile
  Notification) into CCRM-62 (Duet Notification).
- *2026-09-25: the widget half is reopened by CCRM-78 (Widgets Reborn) for v1.8 — a new suite built to answer the four reasons above (no clone faces, no Glance, no Settings rows or redraw worker, a harness reachable on the live phone). The tile and the alert removals stand.*
- **Removed:** all five home-screen widgets (providers, config activity, Glance dependency,
  redraw worker, widget prefs, "Show on widgets", "On widgets"); the Quick Settings tile
  (service and manifest entries — placed tiles vanish on update, say so in release notes, as do
  placed widgets); every standalone notification except reset pings (usage thresholds, pace
  alerts, sign-in and stale alerts, alert lifetime, the update notification and its skip action,
  the dormant window-ping code) and their channels (`usage_alerts`, `auth_alerts`,
  `health_alerts`, `ping_alerts`, `pace_alerts`, `update_alerts` — delete them once at start on
  upgraded installs); the Gauge, Number tile and Progress bar pinned styles (Huge number is the
  only style); the Pie, Battery and Number status-bar glyphs (Ring only); the fold-into-panel
  event machinery (strip store, strip rules, expiry alarm; CCBG-16 (Stale Strip Label), CCBG-17
  (Strip Revocation), CCBG-18 (Strip Lifetime Stamp) moot). **Kept:** the three live condition
  strips (sign-in stopped working, unconditional now; stale; update available), the in-app update
  check card, `Alerts.evaluate` as the per-poll pinned re-render, `checkReset` as the history
  log writer (see the audit: `alerts/Alerts.kt` is an edit, not a delete). `UsageCache` drops
  the pace ladder in `Projection` with its tests.
- **Reset pings survive, per account:** for each account a "5h reset" and a "Weekly reset" mode
  (Off / If busy / Always). They post as real notifications even while the always-on
  notification is on; the `reset_alerts` channel stays. `resetPingMode` becomes per account.
- **Settings become four swipeable tabs** (fixed `TabRow` + `HorizontalPager`, the main
  screen's own pattern): **Accounts** (cards, Add account) · **Alerts** (always-on toggle, Show
  accounts First/Second, Tapping a number opens, Status-bar ring shows, System notification
  settings, Reset pings per account) · **Appearance** (Theme, Time format, Usage display, Reset
  time, one "Show red past the pace mark" toggle for app and notification, Theme colour) ·
  **More** (Polling, Usage credits only when an account reports credits, Updates, Diagnostics,
  About, Debug once unlocked). "Alerts" not "Notifications" because four fixed tabs at 410 dp
  give ~102 dp each and "Notifications" does not fit; tab padding 10 dp a side, scrollable
  `TabRow` as the fallback. Inner screen: a tab's content goes two-column as Settings does
  today. 43 rows in 13 sections become 24 rows in four tabs.
- **Docs:** README, `release/USER-GUIDE.md`, guide/brochure/hero sources and eleven screenshots
  describe widgets, alerts, tiles and the four styles; all need the same diet. `CLAUDE.md`
  working agreement 2 still names "both widget providers" and the tile.

### CCRM-62 · Duet Notification — the always-on notification carries two accounts
- **Status:** **Shipped v1.6 2026-09-10** (RUNBOOK.md Step 6; the release captures are the two-account collapsed and expanded states with ChatGPT · Pro) · previously: Built 2026-09-10 (RUNBOOK.md Step 3), seen on the Fold 7 — collapsed Duet, expanded
  two-header view with compact "· Weekly" rows, ring following First / Second / higher; Robin
  approved the shade and asked for one change, taken the same day: at 100% the ring is smooth
  and carries an × in the hollow instead of the 12 o'clock post (`design/spent-ring-wireframe.html`,
  option A). **Device pass 2026-09-10** (RUNBOOK.md Step 5): notification states 1, 2, 5, 7, 8
  and 9 seen and passed on the Fold 7 (state 5 for real — the Product account was in re-auth);
  the ring switched green → terracotta → terracotta under First / Second / Whichever is higher;
  the reset ping did **not** fire for Pro (Always on its 5h reset, window reset at 10:00, polls through 11:30): with no new message the payload has no session window, `checkReset` returns on the null `resetsAt`, and the ping waits for the next window to start — CCBG-25 (Idle Reset Silence), Medium, filed for the v1.6.1 fix. Not seen: state 3 (this ChatGPT account has a 5h window), state 4 and
  the 100% cross (no window was full), state 6 (stale needs six hours). Findings: CCBG-24 (Duet
  Label Clamp), CCBG-23 (Mark Size Mismatch). Device shots in
  `design/research/2026-09-09-duet-device/` and `design/research/2026-09-10-device-pass/` ·
  medium · Huge number style
  only (CCRM-61 (Settings Diet) removes the rest) · replaces CCRM-5 (Per-Profile Notification);
  supersedes CCRM-50 (Weekly Flag) and CCRM-49 (Glyph Legibility)'s chooser.
- **Collapsed (option 1, "Duet"):** one row, two halves of ~156–172 dp with a 16 dp gutter.
  Each half: 14 dp provider mark + account label at 12 sp (no window name; clamps at ~72 dp,
  ~56 dp when the figure is four characters), an 8 dp bar with the neutral pace tick, a 30 sp
  bold figure trailing in that half's severity colour. No reset line collapsed. A condition on a
  half shows as a 6 dp dot after its label in the condition's hue. One account, or Second =
  None, renders today's single layout unchanged.
- **Expanded:** two header blocks (mark + "Personal · 5h" / "ChatGPT · Weekly" at 14 sp, 13 dp
  bar, reset sub at 12 sp, 36 sp figure), then the panel: each account's weekly row labelled
  "Personal · Weekly" (none for an account whose headline is already weekly, the CCRM-54 (ChatGPT
  Account) promotion), model caps in the shared budget, condition strips label-prefixed. Wording
  everywhere: **"5h" and "Weekly"**, never "5-hour window" / "7-day". Height budget: the panel
  bar row is recut to ~30 dp (label, figure and reset on one line over the bar) and the strip
  cap falls from 3 to 2 when a Second account is set, or two weekly rows do not fit the ~256 dp
  cap. "LEFT" caption (CCRM-22 (Used or Left)) only in the expanded headers.
- **Status bar:** the Ring glyph for the 5h window only, **no weekly hub dot**, coloured in the
  shown account's accent below 80% then the yellow/orange/red ladder, so colour says which
  account. New setting "Status-bar ring shows": First / Second / Whichever is higher (auto may
  switch during the day; the colour change is the tell).
- **Tap:** each half is its own click target (per-view `PendingIntent`): Cooldown on that
  account's tab, or that service's app when chosen (CCRM-2 (Notification Tap Target) per half).
  Refresh stays the one action.
- **Settings rows:** Show accounts as two chip rows (First drives the glyph; Second optional,
  None). Style and glyph choosers gone.
- **States drawn and approved:** normal; one account; Second without a 5h window; 100%;
  Second's sign-in broken (dot, strip, figure "—"); First stale (that half dimmed); Left mode;
  long labels; light shade.

## v1.7 — the main-screen redesign · **shipped 2026-09-25**

**Decided 2026-09-17.** Robin asked for one big item before v1.7 ships and chose the main screen:
the one surface never redesigned, and the one everybody looks at. The Accounts tab got this
treatment in CCRM-65 (Accounts Redesign); the main screen is ~2.5 screens per account — two
charts of 180–300dp between the 5-hour bar and the credits card, a Refresh button and two
timestamp lines. Three decisions, taken one at a time:
1. **Compact cards *and* per-account customisation** — CCRM-25 (Card Layout) and CCRM-35 (Layout
   Reset) are built under CCRM-72 (Main Screen Redesign) rather than reopened separately.
2. **Charts stay open by default; Compact is opt-in** via a Density chip in Appearance, so nobody's
   screen changes under them.
3. **One status line** replaces the Refresh button and the "Last success / Last attempt" pair, in
   the CCRM-65 (Accounts Redesign) grammar.
And one new ask, filed as CCRM-73 (Model Cap Chart): the 7-day chart draws the pool only; the
per-model cap (Fable) has a bar and no curve. A toggle — All models by default, the cap on demand.

**The CCRM-3 (Unified Theming) in-app ruling is reversed.** "The in-app screen gets tokens only —
no per-card configuration" (2026-07-30) existed so the screen stayed the reference rendering for
the widgets. The widgets left in v1.6 with CCRM-61 (Settings Diet); the reference has nothing left
to be a reference for, and CCRM-25 (Card Layout)'s argument — visibility and order are not
styling — stands unopposed.

The execution order lives in [RUNBOOK.md](RUNBOOK.md).

### CCRM-72 · Main Screen Redesign — compact cards, a layout of your own, one status line
- **Status:** **Shipped v1.7 (2026-09-25).** **Built 2026-09-17** to wireframe rev E (`design/2026-09-17-main-screen-redesign.html`, five review rounds in one day; sub-agents built, an Opus review fixed eight findings) · **Verified on the Fold 7, 2026-09-17** (cover and inner screens, dark and light; captures in `design/research/2026-09-17-v17-device-pass/`). Two bugs found on the pass and fixed the same evening: the chart's now divider followed the last poll rather than the clock, and a downward drag across the layout sheet's divider dismissed the sheet. 537 tests. Three calls taken on review: the layout sheet lists only the cards the account has and the never-blank invariant counts those, so a ChatGPT account cannot hide its last real card; a card behind More always starts collapsed and opens for the session only; the Reset copy names no cards.
- **Why:** length. `ProfileScreen` in `MainActivity.kt` is a fixed sequence — 5-hour card,
  7-day card, credits card, Refresh, two timestamps, error notice — and the two `TrendBlock`
  charts (`chartHeight`: 180–300dp each) push everything below the first bar off the screen. The
  fix CCRM-3 (Unified Theming) deferred ("one chip: trend charts always / when they project / off")
  and the general one CCRM-25 (Card Layout) argued for are built together here.
- **Three parts, one wireframe:**
  1. **Density** — a global `Comfortable` / `Compact` chip row in Settings → Appearance, after
     Usage display, hoisted in `App` like `showOverPace`. *Comfortable* is today's layout
     (plus the status line below). *Compact* redraws each card: title row with the headline
     percentage, the bar with its pace mark, and one line — "Resets in 2h 41m · 32 pts below
     pace" — with a trailing chevron; **tap the card to expand the chart in place**, the
     existing `TrendBlock` unchanged (mocks and builds keep full functionality). The expanded
     state is remembered per card per account. Target 96–110dp per collapsed card. The 7-day
     card keeps its All-models and per-cap `SubBar`s in both densities.
  2. **Card Layout (CCRM-25 (Card Layout)) + Layout Reset (CCRM-35 (Layout Reset))** — an
     overflow ⋮ in the Main top bar → *Main screen layout* opens a bottom sheet in the
     CCRM-71 (Account Order) idiom (`ReorderAccountsSheet` / `ReorderRow` / `DragHandleIcon`,
     the drag mechanics extracted into a shared helper rather than copied): one row per card —
     5-hour window · 7-day window · Usage credits — each with a show/hide switch and a drag
     handle, a *Behind "More"* divider rows can be dragged under, and a *Reset layout* text
     button confirmed in the `RemoveAccountDialog` shape. **Invariant, enforced in the model:**
     at least one card stays shown above More; the sheet disables the switch that would break
     it. Cards behind More render collapsed under a "More ▾" disclosure at the foot of the
     list. Per account, keyed by `profile.key`.
  3. **Status line** — one row under the cards: "Checked just now · ↻" (`AccountStatusLine`
     reused; spinner replaces ↻ while refreshing). "Tried 2m ago" appears only when the last
     attempt failed after the last success. `ErrorNotice` stays beneath it, unchanged.
- **Model (pure, Android-free, tested):** `data/CardLayout.kt` — `CardLayout(order, hidden, more)`
  over a `CardId` enum, with `Companion.move / hide / show / toMore / toMain / normalize /
  default`; `normalize` enforces the never-blank invariant and drops unknown IDs. Persisted as
  JSON in `UsageCache` under the per-account key `layout` (added to `LEGACY_PROFILE_KEYS`);
  `density()` global; `expanded(profile, card)` per card. Tests modelled on the `move` block of
  `ProfileRegistryTest`.
- **States the wireframe draws:** comfortable and compact; chart folded and expanded; credits
  card compact; no data; Free plan (CCBG-27 (Free Plan 403)); error notice under the status
  line; 100% and above-pace in compact; cover screen (~360dp) and inner screen (~750dp); the
  layout sheet with a card hidden, a card behind More, and the invariant blocking the last
  switch; the Reset confirm; Appearance with the Density chips; dark and light. Plus every
  CCRM-73 (Model Cap Chart) state, since they share the 7-day card.
- **Decided on review, 2026-09-17** (rev A reviewed by the orchestrator, rev B and C by Robin):
  - **"All", not "All models"** — the 7-day card's top row and the new chip. The only place the
    old label lived in the app was that row.
  - **Inner screen: the 7-day card is two chart columns** when the account has a cap — *All* on
    the left, the cap on the right, each with its own row, bar, chart, pace line, estimate line
    and reset row; 16dp gutter, ~331dp per column, so the chart sits at the 180dp floor. With
    two caps the right column carries a small chip pair; with no caps the card is single column,
    full width, as today. Applies in Comfortable too — **the one deliberate place Comfortable
    differs from v1.6**, at Robin's request. Compact-collapsed on the inner screen stays the
    stacked rows.
  - **Free plan stays bare** — nothing above the status line, as today (CCBG-27 (Free Plan 403)).
  - **Credits card has no chevron** and is identical in both densities: it has no chart, so
    there is nothing to fold.
  - **The ⋮ layout entry shows only when the selected account has two or more cards**; with one
    card the invariant leaves nothing to hide or fold.
  - **The chevron lives in the title row** in both states, and the whole card is the tap target.
  - **The 7-day chart choice is per account and persisted** (`UsageCache.weeklyChart`);
    collapsing or expanding the card never changes it.
  - **No explainer under the "Behind More" divider**; the sheet subtitle already says show, hide
    and reorder. **No inner fold for a third row** — caps are real data.
  - **"More ▾ · 1 card"**, not "hidden": a card behind More is folded, a hidden card is not shown
    at all.
  - **The invariant surfaces as a disabled switch with static helper text**, not a toast.
  - **Reset layout uses the `RemoveAccountDialog` shape but the accent-coloured confirm**, since
    a layout reset is reversible where removing an account is not.
  - **Measured:** 5-hour collapsed 107dp (expanded 345dp, same as Comfortable); 7-day collapsed
    143 / 196 / 249dp for 0 / 1 / 2 caps; credits 107dp; the whole Teams account collapsed
    ≈ 458dp, one cover-screen viewport.
- **Not in scope:** the pinned notification and its panel (CCRM-62 (Duet Notification) stands),
  the History screen, any change to the charts themselves.
- **Where:** `MainActivity.kt` (`ProfileScreen` split into `SessionCard`, `WeeklyCard`,
  `CreditsCard`, `MoreDisclosure`, `StatusLine`; the top-bar ⋮), `SettingsScreen.kt` (Density
  chips; the layout sheet), `data/UsageCache.kt`, new `data/CardLayout.kt`.

### CCRM-73 · Model Cap Chart — the 7-day chart for Fable, not just the pool
- **Status:** **Shipped v1.7 (2026-09-25).** **Built 2026-09-17** — data half and UI half (the All / cap chips, the persisted selection with fallback to All, the two-column inner card) · **Verified on the Fold 7, 2026-09-17** (cover and inner screens, dark and light; captures in `design/research/2026-09-17-v17-device-pass/`); the Fable curve began recording at 19:47 that day, so its first projections are volatile until history accrues.
- **Why:** Robin, 2026-09-17: "The chart is there for the 5h window and the 7d window for all
  models but no visibility for the 7d Fable window." A Max or Team account is often capped on
  Fable while the pool reads 40% — CCRM-70 (Plan Fit) already records exactly that case as a
  `mc` tag — and the only view of it today is a bar with no history and no projection.
- **Data half (landed 2026-09-17):** `HistoryStore.record` writes two name-keyed maps per line,
  `mc` = `{capName: percent}` and `mr` = `{capName: resetsAt}`, omitted entirely when there are
  no caps so old and new lines are indistinguishable; `HistoryPoint` gains `capPcts` /
  `capResets` (empty for old lines, every existing reader untouched);
  `Projection.capSamples(history, capName, resetAt, len)` binds through the same `bind` as the
  pool series. The line format moved into pure companion functions (`HistoryStore.encode` /
  `parsePoint`) so `HistoryStoreTest` can round-trip it without a Context. **Landed first for the
  same reason CCRM-70's tags did:** it cannot be backfilled, and every day the phone polls after
  this is a day of Fable history the chart will have on the day it ships.
- **UI half (wireframe, then build):** segmented chips inside the 7-day card, above the chart —
  `All` plus one chip per `data.modelCaps` entry (`Fable`; `Sonnet` + `Opus` on older
  payloads). *(Robin, 2026-09-17: "All", not "All models" — the row label changes too.)* On the
  inner screen the toggle gives way to two chart columns, All beside the cap — see the "Decided on
  review" list under CCRM-72 (Main Screen Redesign). Absent when the account has no caps (ChatGPT, Free): the card looks exactly as it
  does today. Default All models; the choice is remembered per account (`UsageCache.weeklyChart`).
  The chart, the pace readout and the estimate line all follow the selected series; until the
  cap has enough samples the existing "Not enough history in this window yet to chart a pace"
  guard shows. The cap's `SubBar` stays in the card whichever series is charted — the toggle
  changes the chart, never the bars.
- **States:** one cap, two caps, no caps; the cap chart with no history yet; the cap at 100%
  while the pool is under; compact (CCRM-72 (Main Screen Redesign)) with the toggle inside the
  expanded card only.
- **Where:** `data/HistoryStore.kt`, `data/Projection.kt` (done); `MainActivity.kt` (`WeeklyCard`),
  `data/UsageCache.kt`.

### CCRM-74 · Chart Polish — the chart lines up with the bar, and the numbers lose their words
- **Status:** **Shipped v1.7 (2026-09-25).** **Built 2026-09-17** · **Verified on the Fold 7, 2026-09-17** (cover and inner screens, dark and light; captures in `design/research/2026-09-17-v17-device-pass/`) — the now divider sits exactly under the bar's pace mark and walks with it. The compact line's pace clause is the short symmetric form ("12% above pace"); the credits headline takes the same row style as the windows.
- **Why:** four things Robin saw on the rev C frames that are true of the live app too:
  1. **The chart's "now" divider does not sit under the bar's pace mark.** The plot stops short of
     the card's right edge to leave a gutter for the 80/90/100% labels, so the two elapsed
     fractions are drawn against different widths. **Fix:** the guide labels move *inside* the
     plot, right-aligned and sitting just above their dotted line, and the plot spans the full
     card width — the same width as the bar — so the divider and the pace mark share an x.
     The value callouts near the right edge yield to the labels, not the other way round.
  2. **"14% used" becomes "14%"**, as the always-on notification already does: the headline uses
     `Fmt.usageShort`, which reads "14%" under *Used* and "86% left" under *Left* — the word
     survives only where it carries the flipped meaning.
  3. **The 5-hour headline was a size larger than the 7-day rows.** Both now use the 7-day row's
     style (`bodyMedium` bold, serif on Claude): the 5-hour card's top row becomes a `SubBar`
     like the rest.
  4. **"points" → "%"** in every pace phrase — "12% above even pace", "32% below pace" on the
     compact line; the chart's own short label ("+12 vs pace") gains the sign too: "+12% vs pace".
     `TrendBlock`, `Sparkline.pacePhrase`/`paceLabel`, the compact line.
- Also: the 100% guide label clipped in the rev C mock. The live app fits it; the inside-the-plot
  labels above make the question moot, and the device pass checks it.
- **Where:** `ui/Sparkline.kt` (guide-label placement, `plotRight`, callout avoidance),
  `MainActivity.kt` (`SubBar` for the 5-hour row, `Fmt.usageShort`), `ui/Palette.kt` if a helper
  is wanted, `BEHAVIOR-SPEC` copy pins if any test asserts the old phrases.

### CCRM-75 · Chart Height — Small / Medium / Large, like a widget size
- **Status:** **Shipped v1.7 (2026-09-25).** **Built 2026-09-17** · **Verified on the Fold 7, 2026-09-17** (cover and inner screens, dark and light; captures in `design/research/2026-09-17-v17-device-pass/`). **Default decided by Robin: Medium** (120dp); Large and Small are the options. This is the one visible change a user who never opens Appearance will notice — the chart is shorter — and Robin chose it knowingly.
- **Why:** Robin, 2026-09-17: "give me a setting in the app to control the chart height
  (Small/Med/Large) like the widget size option on the Mac. The current one can be Large. For
  Small, focus on the chart lines and hide things that can't fit." Density (CCRM-72) folds the
  chart away; this sizes it when it is showing. Orthogonal, and both live in Appearance.
- **Sizes:** **Large** = today, `chartHeight(width)` = width × 0.35 clamped 180–300dp.
  **Medium** = 120dp: everything Large draws, the guide labels and the value callouts included.
  **Small** = 72dp: the three guides, the even-pace diagonal, the curve with its fill, the now
  divider and the projection dot and dash — **no guide labels, no x-axis dates, no value
  callouts, no legend**; the pace readout and estimate lines under the chart carry the numbers.
  A global chip row *Chart height · Small / Medium / Large* in Appearance under Density.
- **Default:** **Medium**, decided 2026-09-17. Large restores today's height.
- **Where:** `ui/Adaptive.kt` (`chartHeight` takes the size), `ui/Sparkline.kt` (a `detail`
  level that drops labels), `SettingsScreen.kt`, `data/UsageCache.kt` (`chartSize`).

### CCRM-76 · Black Room — Claude's dark room goes black like ChatGPT's
- **Status:** **Shipped v1.7 (2026-09-25).** **Built 2026-09-17** · **Verified on the Fold 7, 2026-09-17** (cover and inner screens, dark and light; captures in `design/research/2026-09-17-v17-device-pass/`).
- **Why:** Robin: "ChatGPT accounts show the green theme on a black background, but Claude
  accounts show orange on a dark-orange background which doesn't stand out. Can Claude also have
  a black background?" CCRM-60 (Dual Identity) gave Claude a warm room (`surfaceDark` #1B1715,
  `cardDark` #26201C); against it the orange accent and the amber pace line lose contrast.
- **Decision:** the Claude room's **dark** surfaces adopt the neutral room's — surface #0D0D0D,
  card #1A1A1A. The light room (#F5EFE8 / #FCF8F4) and the serif headline are unchanged; the
  room still exists as a concept, it just stops tinting the dark theme. Partially reverses
  CCRM-60's "two rooms" decision, recorded there.
- **Where:** `ui/Rooms.kt` (`CLAUDE_ROOM.surfaceDark`, `cardDark`); the History screen follows
  automatically since it reads the same room.

### CCRM-77 · Transposed Chart — time runs down, usage runs across
- **Status:** **Shipped v1.7 (2026-09-25).** **Approved as a toggle — 2026-09-17, Robin's call on rev E.** Ships as a global *Chart orientation · Time across / Time down* chip row in Appearance under Chart height; default *Time across* (today's chart). **Built 2026-09-17** · **Verified on the Fold 7, 2026-09-17** (cover and inner screens, dark and light; captures in `design/research/2026-09-17-v17-device-pass/`) — the transposed 5-hour chart's current point sits under the bar's fill end and its diagonal under the pace mark.
- **Why:** Robin, thinking aloud: instead of forcing the chart's now-divider to line up with the
  bar's pace mark (CCRM-74 (Chart Polish) item 1), **transpose the chart** — usage % across the
  x axis, time down the y axis (window start at the top, reset at the bottom), so the even-pace
  line runs top-left to bottom-right. Then the bar above and the chart below **share the x axis
  outright**: the curve's current point sits directly under the bar's fill end, the pace line's
  current point directly under the bar's pace mark, and the 80/90/100 guides become vertical
  lines under the bar's own colour rungs. The bar becomes the chart's header row.
- **What to paint:** the 5-hour and 7-day cards in both orientations side by side, Large and
  Small heights, with the projection continuing downward to the reset row; the above-pace state
  (curve right of the diagonal, amber wash to its right); the inner-screen two-column 7-day card.
- **Decided 2026-09-17:** ships as a toggle, not the default. Stored as `UsageCache.chartOrientation` ("across" | "down").
- **Where (if it proceeds):** `ui/Sparkline.kt` (a second geometry, sharing `SparkGeometry`'s
  bindings), `SettingsScreen.kt`, `data/UsageCache.kt`.

## v1.8 — Widgets, reborn · **shipped 2026-09-27**

**Decided 2026-09-25.** Robin's brief: a fresh widget suite that is *not* a clone of the app — the
status-bar ring at several sizes with any account per widget, the Huge-number style for one account
with account and 5h/Weekly toggles on the larger sizes, and one or two genuinely new faces. Riding
along: CCRM-24 (Share Card), which shares the renderer; CCBG-24 (Duet Label Clamp); CCRM-14 (Clear
History); and CCRM-15 (Above-Pace Verification)'s synthetic series. The concept came from a Fable
plan call; Robin took ten questions one at a time and the answers are recorded under each item. Two
cross-family reviews (Astra, xhigh) came back blocking on the first draft and its patch; this text is
the Fable redraft of 2026-09-25, written so each finding is met by the design rather than by a
footnote. The execution order is in [RUNBOOK.md](RUNBOOK.md).

**This reopens the widget half of CCRM-61 (Settings Diet), deliberately, and answers its four
reasons rather than arguing past them:**
1. *They cloned the app* (a tall usage widget, a bar widget, a pace chart) → no chart, no card list,
   no credits bar. Four faces, each doing one thing neither the app nor the always-on notification
   does.
2. *Glance and its theming shims* → **no new dependency.** RemoteViews and the bitmap renderers the
   notification already uses. Text stays in real `TextView`s at true sp; only the ring and the bar are
   bitmaps.
3. *A redraw worker, and `refreshWidgets()` threaded through nine Settings controls* → **no Settings
   rows and no 15-minute tick.** One seam, `notify/Surfaces.refresh(context, cache)`, redraws the
   notification and the widgets together. It replaces the 13 `PinnedNotification.update` call sites
   (eleven in `SettingsScreen.kt`, `Alerts.evaluate`, `UsageRepository.removeProfile`), so every poll
   and every Settings change already ends there.
4. *The fixture harness was unreachable on the phone that runs the app* (CCBG-19 (Fixture
   Unreachable)) → the Faces gallery and the synthetic series ship in the **release** build behind the
   existing 7-tap Debug unlock. No `applicationIdSuffix`.

The last tree that still holds the old widgets is `530781f`; `d599b87` removed them. Read for
pattern, never restored wholesale: `widget/WidgetFace.kt`, `widget/ChartBitmap.kt` (share card only),
`ui/RingRenderer.kt`, `widget/WidgetConfigActivity.kt`, `app/src/debug/.../DebugFacesActivity.kt`.

### The rules every face obeys (R1–R10, decided 2026-09-25)

**R1 · Wording.** "5h" and "Weekly", never "5-hour window" / "7-day".

**R2 · Clock times are 12-hour on every face, always** (Robin, Q6: no military time anywhere). H
runs 1–12; AM/PM is dropped only where it does not fit; a day is added only when the time is more
than 24 h away ("Sat 9:10 PM"). Widgets ignore the Time format chip's "24" setting; the app and the
notification keep honouring it. One `Fmt` helper, unit-tested, formats every widget time.

**R3 · Identity.** Colour is the account accent below 80%, then the yellow/orange/red ladder — the
status bar's own grammar. Provider marks at 12–14 dp wherever a label appears.

**R4 · A time is a claim; a percentage is a snapshot.** Every time on a face is either **live** (a
chronometer the launcher ticks) or **absolute** ("Resets 9:10 PM", "at 9:10 PM"). No static relative
time — "Resets in 2h 41m", "5d 3h" — appears on any widget: it goes false between redraws and stays
false through a polling failure. Whether a face is past its reset is decided **at draw time** from
`resetsAt` and `fetchedAt`, never from an expectation that a redraw will arrive, so a redraw from any
trigger is true and a late one is merely late. A percentage cannot be made live; its age shows through
the stale dim (R6) and, on the faces with room, through an absolute "as of 9:10 PM" stamp **if Robin
wants one** (Q11 — **decided 2026-09-25, wireframe rev D: kept** on Number 4×1/4×2, Countdown 2×2, Ring 2×2 and Strip 4×2, 10 sp at 55% ink, in-flow, never overlaid — the earlier "no Updated Xm ago" ruling was against
a *relative* stamp).

**R5 · Never repoint silently.** A removed account's widget shows "Account removed · tap to choose";
the tap opens that widget's config, and so does a tap on an unassigned face (CCBG-43 (Widget Settings
Hidden)). **Unassigned is a state, not a guess:** a launcher that skips config anyway, an unknown id after a launcher reset, or a restored id with no
prefs stores nothing and draws the first account in registry order (CCRM-71 (Account Order)) at draw
time — the label says which — or the no-accounts face while the registry is empty, picking up the
first account the moment one is added. Saving the config is the only thing that assigns.

**R6 · Stale.** `fetchedAt + Alerts.STALE_DATA_MS` (6 h) dims the figure (0.5) and the bar or ring
(0.45) and puts "Stale" where a sub-line exists. No "Updated Xm ago" and no ↻ on any face: the
notification owns Refresh.

**R7 · One scheduler, best effort — no periodic worker.** Redraws come from `Surfaces.refresh`
(every poll, every Settings change), the provider's `onUpdate` / `onEnabled` /
`onAppWidgetOptionsChanged` (fold, unfold, resize), a config save, an on-face toggle, and **one
app-wide transition alarm**. `updatePeriodMillis` is 0. The alarm: the pure
`widgets/Transitions.nextTransitionAt(nowMs, placed, snapshots): Long?` returns the earliest future
instant among, over every placed widget's shown account and window, (a) `resetsAt` — the
reset-passed state S6; (b) `fetchedAt + STALE_DATA_MS` — the stale dim; (c) for a Countdown on
Weekly, `resetsAt − 24 h` — live ticking begins; (d) `fetchedAt + 24 h` — the "as of" stamp
gains its weekday (R2), for every placed widget's shown account (added at Step 4 on a Fable call,
2026-09-25: the stamp is the one time that moves *away* from now, so without it a face last fed
yesterday reads as today); null when nothing is placed. `Surfaces.arm(context)`
sets exactly one `AlarmManager.setAndAllowWhileIdle(RTC, at, → WidgetActionReceiver)` or cancels it
when null — RTC, not RTC_WAKEUP, because a widget is only looked at while the screen is on and a
non-wakeup alarm fires on wake. Firing redraws every placed widget from the cache and re-arms. It
fetches nothing: `Polling.scheduleResetChecks` already queues a poll two minutes after every reset.
**Re-armed on:** every `Surfaces.refresh`; `onUpdate` / `onEnabled`; **every change to what any
placed widget shows** — a config save, an on-face window or account change, `onDeleted`,
`onDisabled` and `onRestored` (Android calls `onDisabled` per provider, so it only re-arms like the
rest; the alarm is cancelled only when `nextTransitionAt` finds **no widget of any of the four
providers** placed) — through the one `Surfaces.arm`, which always
recomputes over *all* placed widgets, never just the one that changed; and, through a new exported
`widgets/WidgetSystemReceiver`, `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET` and
`TIMEZONE_CHANGED` — each of which also redraws, because a clock change moves every chronometer base
and a zone change moves every absolute time. All four reach a manifest receiver (the first is a
protected broadcast, the second is addressed to this package, the last two are on the
implicit-broadcast exemption list). Not `LOCKED_BOOT_COMPLETED`: prefs and cache are
credential-encrypted. Not behind `PinnedBootReceiver`'s `pinnedEnabled()` early return — the widgets
do not need the pin. No exact-alarm permission. **Nothing is claimed about delivery.** Inexact alarms
have no bound under Doze; One UI's deep sleep and a force-stop (Android's stopped state, cleared only
when the user opens the app) suspend them entirely. R4 is what makes that survivable; the Step 7
device pass measures it, and the guide tells widget-only users about "Never sleeping apps".

**R8 · Synthetic data is marked and dies with the process** (CCRM-15 (Above-Pace Verification)).
The mode is a process-wide in-memory holder, `data/SyntheticSeries`, applied where `UsageRepository`
hands a snapshot out, so every surface — chart, bars, rings, notification, widgets — renders the same
series. It is never written to any store; a unit test proves the stores stay untouched. While on: a
SYNTHETIC DATA banner on Main **which is also the off switch** (the 7-tap unlock is `remember` state
and relocks on recreation, so the chip row alone could strand the mode on); a strip on the
notification; a marker on every widget face (**approved at rev D, 2026-09-25**: a full-width violet "SYNTHETIC" ribbon on faces 160 dp tall or more, a 7 dp violet corner dot on the shorter ones; neither overlaps content). Process death resets it
to Off and the next redraw of every surface is real data — the safe direction. The device pass
therefore simulates process death with `am kill`, never `force-stop`.

**R9 · Provider class names are a permanent contract.**
`com.robin.claudeusage.widgets.{Ring,Number,Countdown,Strip}WidgetProvider` in a fresh package, so no
v1.5 launcher record can resurrect; never renamed after release, because a rename deletes every
user's placements. The same for the `widget_prefs` keys (`w<id>.account`, `w<id>.window`,
`w<id>.bg`, `w<id>.v`). Free to change later: the picker label, `previewLayout`, the `res/xml`
info file's contents, the layouts. **Recovery is forward-only.** Android refuses versionCode 23 over
a non-debuggable 24, and uninstalling loses app data, so an installed v1.8 is never rolled back; a
defect is fixed in **v1.8.1 (versionCode 25)**, built from the fix or from a revert, which keeps all
four components registered. A face that must be pulled keeps its provider and draws the **unavailable
face** (S14, "Unavailable in this version · update Cooldown" on 4×1, 2×2 and larger, "Update Cooldown" on 1×1 and 2×1 — approved at wireframe rev D, 2026-09-25), so the
recovery release needs no design round.

**R10 · Memory.** Bitmaps are drawn at bucket size, never scaled; at most three buckets per face and
five bitmaps per bucket. A pure `WidgetFace.bitmapBytes(face, sizeMap, density)` estimate over the **whole composed size
map** (every bucket's bitmaps together, as one update carries them) is unit-tested under 2 MB at both
Fold 7 densities, for every face at its largest state. **Rev H (CCBG-44 (Widget Fill), 2026-09-26): 4 MB**,
for the Strip's Ø120 rings on a Fold's two frames (the host's own cap is 1.5 × screen px × 4 B, ≈16 MB on
the cover); the worst cover + inner pairs are tested whole at 2.625×, and at the 3.5× headroom density
`withinBudget` drops the larger frame. Rev H's tiers (short / tall / wide) live inside the buckets, so
"three buckets per face" and "five bitmaps per bucket" stand. `AppWidgetManager.updateAppWidget` goes
through one wrapper, `widgets/SafeUpdate`, which catches `IllegalArgumentException` (the host's
bitmap-memory cap), `TransactionTooLargeException`, and a `RuntimeException` whose cause chain
holds a `RemoteException`/`TransactionTooLargeException` (how `AppWidgetManager` rethrows Binder
failures). It falls back to a single-size RemoteViews at the current `OPTION_APPWIDGET_SIZES` size
and logs to `AppLog` at INFO. The fallback is **one attempt only**: if it throws too, `SafeUpdate`
contains it, logs both failures, and leaves the launcher's last good face in place. It never
retries in a loop and never lets an exception out of a provider or receiver. The fallback is exercised
through `SafeUpdate` itself, with an injected updater that throws each of the three shapes, and
one that throws on both attempts, not by testing a bucket in isolation.

### The states every face draws (S1–S14)

S1 normal · S2 above pace · S3 100% · S4 no 5h window (a weekly-only ChatGPT account gets a Weekly
headline, tagged) · S5 window not started ("Starts when a message is sent") · **S6 reset passed**
(`resetsAt` ≤ now and `fetchedAt` < `resetsAt`: figure, bar and ring drop to *no reading* — the
extent alone, never 0% — with "Reset 9:10 PM" where a sub-line exists, until the poll brings data) ·
S7 sign-in broken (last snapshot dimmed, 6 dp red dot after the label) · S8 stale (R6) · S9 account
removed (R5) · S10 unassigned / no accounts ("Open Cooldown to sign in") · S11 Left mode (CCRM-22
(Used or Left)) · S12 Free plan ("No usage on this plan") · S13 synthetic (R8's marker) · S14
unavailable (R9) · and each narrow size, with what drops out. The wireframe draws every one on every
face; `WidgetFaceTest` covers every state × bucket.

### CCRM-78 · Widgets Reborn — the suite, its config, and one refresh seam
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): every face at every size draws its own layout on the cover (Ring 1×1/2×2, Number 2×1/4×1/4×2, Countdown 2×1/2×2, Strip 4×1/4×2) and at the inner defaults plus Ring 1×1, Number 2×1, Countdown 2×2; frames measured again — cover as before, inner 2×2 211×291, 2×1 211×126, 4×1 467×126 on this page's grid; picker previews fit (the first pass's ring and Strip clips are gone; inner Countdown preview ellipsizes, CCBG-40 (Picker Preview Ellipsis)); One UI skips config on add (`configuration_optional`) on both screens and leaves the face unassigned; One UI adds no background or radius of its own; faces survive a launcher restart, a fold and a reboot; R7: a clock jump redraws in ~15 s from a cold process, a timezone change redraws absolute times, the transition alarm fired in forced deep idle 53.8 s after a reset and 18.8 s after the stale mark (its window is 0.75× the lead, capped at 1 h — Cooldown is on the battery allowlist, standby bucket EXEMPTED, so not in One UI's sleeping apps), and is re-armed after a reboot; the unassigned Ring 2×2's "as of" gives way to the name as rev F.1 says; inner 4×2 not placed (no free span without moving Robin's widgets) — covered by the cover 4×2 and `WidgetFitTest` · **Built 2026-09-25** (RUNBOOK.md Step 4; device pass at Step 7) · was Planned · large · **wireframe rev D approved by Robin 2026-09-25** (`design/2026-09-25-widgets-reborn.html`; RUNBOOK.md Step 2) · **Step 3 done 2026-09-25** (the pure layer, no visible change): `notify/Surfaces.refresh` replaces all 13 `PinnedNotification.update` call sites (widget half and `arm` no-ops until Step 4; `SurfacesSeamTest` keeps it that way); `widgets/WidgetFace.kt` built — the pure S1–S14 table (`FaceStates`), nine cover-sized buckets, `render(face, bucket, state)` → one single-size RemoteViews on generated layouts (`tools/widget_layouts.py`), `bitmapBytes` — with `WidgetFaceTest` over every state × bucket × background × theme and R10 at 420 dpi; `Fmt.widgetClock` is R2's one formatter; `widgets/Transitions.nextTransitionAt` per R7 with `TransitionsTest` (each kind, earliest-wins, a past reset, empty); `widgets/WidgetPrefs.kt` (`w<id>.account/.window/.bg/.v`, stored values `5h`/`weekly` and `solid`/`gradient`/`transparent`, an empty account = unassigned) with `WidgetPrefsTest`; no provider, manifest entry or reachable layout yet · **Step 4 done 2026-09-25:** the shared plumbing — `widgets/WidgetHost` (cache → `FaceInput`, the size map keyed 12 dp under each cover bucket, the bucket picker, taps: S9 opens the config, any other face opens Cooldown on its account), `widgets/SafeUpdate` (R10's three shapes, one fallback, contained), `FaceWidgetProvider`, `WidgetActionReceiver`, `WidgetSystemReceiver`, `WidgetConfigActivity`, `Surfaces.arm` on one `setAndAllowWhileIdle(RTC)` alarm; the widget bars take rev D's 3 dp tick (Robin, Step 4) and R7 gains kind (d) (Fable); the four providers placed and every R7 trigger exercised on an API 36 emulator, which found and fixed cover-cell overflows and chip rendering (`WidgetFitTest` now guards them) · **open for Robin / Step 7:** a system light/dark switch has no R7 trigger, so widgets keep the old theme until the next redraw; a widget placed without config and then reconfigured says "Add widget", not "Save changes"; a long unassigned label can push the Ring 2×2's "as of" stamp off its row · next: Step 5 · reopens the widget half of · **CCBG-38 (Cover Buckets), 2026-09-26:** the Step 7 device pass measured One UI's real frames (cover 2×2 = 155.8×237 dp, 1×1 84×108, 4×2 333×237; inner 2×2 202×264) — narrower and taller than rev D's 90.75×84 dp cell, so every cover face fell back to its smallest bucket; wireframe **rev F.1** (`design/2026-09-26-widgets-cover-refit.html`, approved by Fable on Robin's delegation) keys the size map by the reported frames and draws each face at its own frame; built the same day, device re-run pending
  CCRM-61 (Settings Diet); supersedes CCRM-4 (Widget Quick-Edit) and closes the history of CCRM-39
  (Ring Widget), CCRM-40 (Mini-Rings Widget), CCRM-41 (Pace Widget) and CCRM-13 (Chart Widget).
- **Faces (Robin, Q1): four.** CCRM-79 (Ring Face), CCRM-80 (Number Face), CCRM-81 (Countdown Face)
  and CCRM-82 (Accounts Strip). Never a combined figure.
- **Config:** one `WidgetConfigActivity`, exported with the `APPWIDGET_CONFIGURE` filter,
  `widgetFeatures="reconfigurable"` (no `configuration_optional` since CCBG-43 (Widget Settings Hidden): One UI used it to skip the config on add). On entry it calls
  `setResult(RESULT_CANCELED)` with the id, and finishes at once on `INVALID_APPWIDGET_ID` or an id
  whose provider is not this package. Controls: **Account** (chips with marks; none on the Strip),
  **Window** (5h / Weekly; hidden when the account has one window; the Strip is fixed to each
  account's headline window) and **Background** (Solid / Gradient / Transparent — Robin, Q4, a per-widget
  toggle, widened to three at rev C; default Solid). Solid is the account's Room card colour with
  `system_app_widget_background_radius`; Gradient is a light wash of the account's accent over that
  card, top-left to bottom-right; Transparent draws on the wallpaper, with a soft shadow in the
  opposite tone under every text run and ring so a mismatched wallpaper stays legible (rev D). The
  Strip, which no account owns, uses the neutral card (#1A1A1A / #FCF8F4) and a neutral 6%-ink wash
  (Fable review, rev D). Padding: 12 dp on the cover (8 dp top and bottom on 84 dp-tall faces), 14 dp
  on the inner grid. Save writes `w<id>.*` and `w<id>.v = 1`, redraws that widget, re-arms (R7) and
  returns `RESULT_OK`. Reconfigure by long-press ("Widget settings" / "Save changes"). Prefs are
  pruned in `onDeleted` and remapped in `onRestored`; unknown ids are unassigned (R5).
- **On-face controls** (Number 4×2): the 5h|Weekly chips and the account cycler are
  `PendingIntent.getBroadcast(FLAG_IMMUTABLE)` to `widgets/WidgetActionReceiver`
  (`exported="false"`), each with a **unique identity per widget and action**: intent data
  `cooldown-widget://<appWidgetId>/<action>` (extras do not distinguish PendingIntents) and a
  request code derived from both; `WidgetActionReceiver` reads the id from the data, not the extras.
  Tested with two placed Number 4×2 widgets on different accounts: a tap on one never moves the
  other. The receiver writes the pref, redraws that widget and re-arms the transition alarm (R7).
  The intents go to this receiver, not to the provider: its receiver is exported for the launcher, and a custom action on an
  exported receiver could be sent by any app. They work with the app swiped away — a receiver needs
  no activity.
- **Sizing:** API 31 `RemoteViews(Map<SizeF, RemoteViews>)`, at most three buckets per face,
  `previewLayout` (a PNG `previewImage` is added only if One UI's picker shows nothing — Step 7
  checks). Cover cells from CCBG-10/11 (4×2 = 363×168 dp); the inner grid (~118×100 dp per cell) is
  **unverified** until Step 7.
- **Refresh, transitions, memory:** R7 and R10.
- **Where:** `widgets/` (new package) — `WidgetFace.kt` (the pure state table, the buckets,
  `render(face, bucket, state)` returning one single-size RemoteViews, from which the providers
  compose their size maps and the gallery inflates, so the two cannot drift; `bitmapBytes`),
  `Transitions.kt`, `WidgetPrefs.kt`, `WidgetConfigActivity.kt`, `WidgetActionReceiver.kt`,
  `WidgetSystemReceiver.kt`, the four providers; `notify/Surfaces.kt`; `res/xml/*_widget_info.xml`;
  manifest.

### CCRM-79 · Ring Face — the status-bar ring at home-screen size
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): Ring 1×1 and 2×2 seen on both screens in every placed state · **Built 2026-09-25** (RUNBOOK.md Step 4; device pass at Step 7) · was Planned · medium · **wireframe rev D approved 2026-09-25** — Q10: the spent × at 100% on
  2×2 as on 1×1; the needle and hub replaced by a pace tick on every ring with a figure in its bore
  (3.5 dp on the 9 dp stroke, never under 2.5 dp, round caps, 90% ink, 1 dp halo in the face colour,
  overhanging the stroke equally inside and out); the usage band has round ends; S5 labels "Pro · not
  started", S7's red dot sits at 1×1's top-right inset, S11 adds " · left" on 2×2. · **Provider in (Step 4, 2026-09-25):** `widgets.RingWidgetProvider` (R9), 1×1 and 2×2 in its size map, `ring_widget_info.xml` (default 2×2, `updatePeriodMillis` 0, a static `previewLayout`), picker name "Ring".
- **What:** the rails gauge from `UsageIcon.railsGauge` (hairline extent, usage band, red slice, spent
  ×, with the pace tick in place of the hub and needle — rev D) for one account's 5h window, or its headline window when it has no 5h. It bears no
  time; at S6 it draws the extent alone.
- **1×1:** ring Ø 64 dp, stroke 6 dp, **16 sp figure in the bore** (Robin, Q3 — two Claude accounts
  share a hue). At 100% the × replaces the figure.
- **2×2:** ring Ø 110 dp (cap 140), stroke 9 dp, 26 sp figure, one line under with the 12 dp mark and
  a 12 sp label (the account name only; the window is tagged only when it is not 5h). At 100% the ×
  (Q10, decided 2026-09-25).
- **Omits:** window name, credits. **Rev H (CCBG-44 (Widget Fill), Q1–Q2, Robin 2026-09-26):** from 2×2
  and on 3×1-and-up rows the Ring carries "Resets 9:20 PM" under its name (absolute, R4-true), and on a
  4×3 or 6×2 whose account has both windows a Ø100 companion ring for the other window, its word in the
  bore; `Transitions` counts both windows for a Ring (R7).

### CCRM-80 · Number Face — the Huge-number row for one account
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): 2×1 (stacked on the cover, side by side on the inner), 4×1 and 4×2 with chips and cycler seen · **Built 2026-09-25** (RUNBOOK.md Step 4; device pass at Step 7) · was Planned · medium · **wireframe rev D approved 2026-09-25** — Robin (rev C): the label and
  the figure share one row, label left baseline-aligned to the figure on the right, with the
  full-width bar under both — a deliberate departure from the notification's geometry. 4×2 grows to a
  44 sp figure over a 10 dp bar, centred above the control row. S5's sub-line reads "Starts when a
  message is sent". At 2×1 a weekly-only account shows the name with "Weekly" as a 10 sp second line;
  an unassigned one shows an 8 sp "UNASSIGNED" pill above the name (Fable review, rev D). · **Provider in (Step 4, 2026-09-25):** `widgets.NumberWidgetProvider` (R9), 2×1/4×1/4×2, default 4×1, picker name "Number"; the 4×2 chips and cycler go to `WidgetActionReceiver` with `cooldown-widget://<id>/<action>` identities; `WidgetAlarmTest` proves a tap on one of two Number widgets moves only it and re-arms the one alarm; the figure keeps the severity colour (R3, Robin 2026-09-25).
- **What:** the Huge-number parts — 14 dp mark, 13 sp label, 8 dp bar with the pace tick, 32 sp bold
  figure — laid out as above.
- **2×1:** mark + label and the figure on one row, the bar under. The label is clamped to what the
  measured figure leaves: CCBG-24 (Duet Label Clamp)'s measure.
- **4×1:** adds a 12 sp sub-line that is **always absolute** (R4): "Resets 9:10 PM", "Resets Sat
  9:10 PM" for Weekly, "Reset 9:10 PM" at S6, "Stale" at S8.
- **4×2:** adds a 28 dp control row: `[5h | Weekly]` chips on the left — only the windows the account
  has; a single-window account shows a fixed tag instead — and the **account cycler** on the right
  (Robin, Q5): a tap on "Pro ⇄" steps through registry order (CCRM-71 (Account Order)) and stores the
  account *key*, so reordering accounts never repoints it. Wiring per CCRM-78 §On-face controls.
- **Omits:** chart, credits, model caps. Below 4×1 the LEFT caption is dropped and the bare figure
  flips.

### CCRM-81 · Countdown Face — when the window comes back
- **Rev H (CCBG-44 (Widget Fill), Q3, Robin 2026-09-26):** the figure fills the frame (up to 72 sp, 96 at
  4×3); a 2×2 (the 2×1 layout at 180 dp tall and up) stacks name, figure, bar, reset and stamp over the
  5h|Weekly chips and the cycler on its own row; the 4×2's control row is 32 dp with 26 dp chips.
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): 2×1 and 2×2 seen; the live count reads H:MM:SS, MM:SS under an hour (15:10), runs negative past the reset (−00:29) until the alarm draws S6 "Reset 9:20 PM", then "Stale" · **Built 2026-09-25** (RUNBOOK.md Step 4; device pass at Step 7) · was Planned · medium · **wireframe rev D approved 2026-09-25** · new — Robin: the face
  ignores the Reset time chip; the Weekly absolute form is the "Weekly reset" caption over "Sat 9:10 PM"
  at the count's 24 sp (it fits 2×1, "Resets Sat 9:10 PM" did not). 2×2 draws the count at 28 sp with
  "at 9:10 PM" under it, then the 18 sp figure on the left and "~ runs out …" on the right of one row
  over the 6 dp bar, the account line at the bottom. No count at S5 ("Starts when a message is sent")
  or at S6 ("Reset 9:10 PM"), and no estimate at S3, S5 or S6. Inside the last 24 h the Weekly clock
  time drops its day (R2). · **Provider in (Step 4, 2026-09-25):** `widgets.CountdownWidgetProvider`
  (R9), 2×1/2×2, default 2×1, picker name "Countdown". **Chronometer form shipped: live H:MM:SS**
  (MM:SS under an hour, a negative duration past zero), `setChronometer` + `setChronometerCountDown(true)`
  with base `elapsedRealtime + (resetsAt − now)`. **Why not H:MM:** `Chronometer` builds its text
  with `DateUtils.formatElapsedTime`, which always carries seconds, and `setFormat` only wraps that
  string (`%s`) — RemoteViews exposes no other formatter, so seconds cannot be dropped. Step 7
  confirms on the phone.
- **Ticking (Robin, Q6):** try a live **H:MM** without seconds. RemoteViews' `Chronometer` formats
  only through `DateUtils.formatElapsedTime`, so expect it cannot; then a live **H:MM:SS** —
  `setChronometerCountDown(true)`, base `elapsedRealtime + (resetsAt − now)`. Under one hour the same
  view reads **MM:SS** ("41:23"); past zero it reads a negative duration ("−0:05:12"). The launcher
  ticks it: no alarm, no per-minute redraw. Which form shipped, and why, is recorded here at Step 4.
- **The absolute time is always on the face** ("at 9:10 PM", R2), so the count is readable when its
  form is ambiguous and true after zero. The caption holds on both sides of zero ("5h reset", not
  "Resets in"). The face does **not** follow the Reset time chip (CCRM-23 (Reset Display)): the clock
  time is already there, so Clock mode has nothing to add. *(Changed from the first draft's static
  Clock-mode variant — one fewer state, the same information; Robin sees it on the wireframe.)*
- **Weekly:** a chronometer would read "123:45:10", so outside the last 24 h the Weekly form is the
  absolute "Resets Sat 9:10 PM"; inside 24 h the transition alarm (R7) switches it to live ticking,
  and if that alarm is late the absolute form is still true.
- **2×1:** caption at 11 sp, the count at 24 sp bold with "at 9:10 PM" beside or under it, and a
  "Pro · 5h" line at 11 sp with the mark.
- **2×2:** adds an 18 sp figure over a 6 dp bar and, **only when `Projection.estimate` is non-null**,
  one 11 sp line "~ runs out 4:20 PM" (Robin, Q2); the "~" is CCRM-30 (Estimate Honesty)'s marker.
  Runway is not a face of its own: the estimate is null on most days, so the face would be empty.
- **Past zero:** the negative count beside the true clock time until the alarm or the poll redraws to
  S6, then S5 once the payload has no window; `Polling.scheduleResetChecks` fetches. CCBG-25 (Idle
  Reset Silence) is not made worse.

### CCRM-82 · Accounts Strip — every account as its own ring, never a sum
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): 4×1 and 4×2 seen on the cover, 4×1 on the inner; the 4×1's 9.5 / 8 sp read ~6.8 / 5.7 sp at One UI's 71% cover scale — fixed as CCBG-41 (Cover Strip Type) to rev G and verified on the cover 2026-09-26 (`65-usb-cover-strip-4x1-revg.png`) · **Built 2026-09-25** (RUNBOOK.md Step 4; device pass at Step 7) · was Planned · medium · **wireframe rev D approved 2026-09-25** · new — the diameters below
  are ceilings: on the cover four rings are Ø53 at 4×1 and Ø80 at 4×2, which is what fits with 6 dp gaps
  and every line kept; the inner grid keeps Ø56 / Ø88 (Fable review, delegated by Robin). A weekly-only
  ring carries "Weekly" in the bore under the figure (8 sp at 4×1, 9 sp at 4×2), kept under the × at
  100% on 4×2 and dropped on 4×1. A state lands on one ring; a removed account simply leaves the row.
- **What:** one rails ring per account in registry order, each in its own accent, each on its
  headline window (a Weekly-only ring is tagged). **No sum, no average, no combined figure, ever** —
  the appendix's ruling against a cross-provider percentage and CCRM-31 (Combined Total)'s scope both
  stand. A row of separate gauges, which the two-account notification cannot show.
- **4×1:** up to four rings Ø 56 dp, stroke 5 dp, 13 sp figure inside, 9.5 sp label under.
  **4×2:** rings Ø 88 dp, 18 sp figure, 11 sp label, 10 sp absolute reset under ("9:10 PM", R4). Two
  buckets.
- More than four accounts: the first four and a "+N" cell. One account: centred. No accounts: S10.
  S6–S8 and S12 apply per ring. Narrow: the reset drops first, then the label; the ring never gives
  way (CCBG-10's rule). S12 on 4×1 puts "Free" in the empty bore (regular weight, 70% ink):
  measured at Step 4, a line under the name has 0 dp left there (Fable call, 2026-09-25; the
  wireframe's S12 branch updated to match).
- **Provider in (Step 4, 2026-09-25):** `widgets.StripWidgetProvider` (R9), 4×1/4×2, default
  4×1, picker name "All accounts"; its tap opens Cooldown as it was (no one account to open).

### CCRM-83 · Ring Renderer — one ring painter for the status bar, the widgets and the share card
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): the status-bar ring on the cover matches `design/research/2026-09-17-v17-device-pass/24-main-statusbar.png` in diameter, stroke, needle and colours (`52-usb-statusbar-ring-v17-vs-v18.png`) · **Built 2026-09-25** (RUNBOOK.md Step 3a): `ui/RingRenderer.kt` with a NEEDLE mark (the status bar, `UsageIcon.draw` now a 24 dp call into it) and the rev D TICK mark (halo in the face colour, or cleared on Transparent; an optional soft shadow); `RingRendererTest` proves the icon byte-identical to the frozen pre-extraction copy over 16 states × both themes × mdpi/420dpi/xxhdpi. Robolectric 4.17 added as a test-only dependency for it. The Fold 7 comparison stays at Step 7 · small · **no visible change** · closes the ring half of
  CCRM-3 (Unified Theming) phase 3; lifts CCRM-24 (Share Card)'s gate. **Wireframe rev D (2026-09-25)
  adds a pace-tick variant** for rings with a figure in the bore (widgets, share card): no hub, no
  needle, a 3.5 dp round-capped tick with a 1 dp halo, round ends on the usage band. The 24 dp
  status-bar call keeps the needle and hub and stays pixel-equivalent.
- **What:** `ui/RingRenderer.draw(context, sizePx, strokePx, pct, elapsed, fillArgb, dark,
  showOverPace, spentCross)` generalises `UsageIcon.railsGauge`; `UsageIcon.draw` becomes a 24 dp
  call into it. `BarRenderer` is unchanged.
- **Check:** a bitmap-equality unit test at 24 dp for every state the icon draws, and the status-bar
  ring compared on the Fold 7 against
  `design/research/2026-09-17-v17-device-pass/24-main-statusbar.png` at Step 7. Pixel-equivalent, or
  it does not ship.

### CCRM-84 · Faces Gallery — every face and state, reachable on the live phone
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): 126 tiles, every face × bucket × S1–S14, render with no clipping in the release build (`33-usb-gallery-sheet0…5.jpg`) · Built 2026-09-25 (RUNBOOK.md Step 5) · **wireframe rev D approved 2026-09-25** (`design/2026-09-25-widgets-reborn.html` §9d: tiles captioned "Ring 2×2 · S3 · 14 KB") (debug-only screen) · `FacesGalleryActivity`, `android:exported="false"`, entry in Settings → Debug wired by the seat · supersedes CCBG-19 (Fixture
  Unreachable)'s won't-fix path and CCRM-15 (Above-Pace Verification)'s harness paragraph.
- **What:** a Debug-section screen after the 7-tap unlock, in the release build, that inflates every
  face × bucket × state through `WidgetFace.render` — the providers' own function — with
  `RemoteViews.apply` inside the app, each tile captioned with its state and its `bitmapBytes`
  estimate. It is the `DebugFacesActivity` idea, on the phone that runs the app.

## v1.9 — Play-ready and steady · **planned 2026-09-27**

**Decided 2026-09-27.** Robin's brief: *"stability and readiness for a possible Play Store
release — don't worry about the check with Anthropic and OpenAI for now, we'll do that when we're
sure we're ready to launch."* The plan came from a Fable call. Robin took four questions one at a
time:
- **Q1:** v1.9 goes as far as a Play Console account and the **internal-testing track**. It does
  not start closed testing and does not publish to production.
- **Q2:** CCBG-45 (Single Panel Wording) is fixed as-is, under CLAUDE.md §2's "restores an approved
  design" exemption.
- **Q3:** Play App Signing uses **our existing key** (PEPK upload), so one signer covers both
  channels.
- **Q4:** the account type (personal or organisation) is **open**. Robin will talk it through with
  Fable, weighing a portfolio of small single-purpose apps under one developer name, all free and
  open source now, with a possible one-time "Pro" in-app purchase later. Step 9 of
  [RUNBOOK.md](RUNBOOK.md) cannot start until Q4 is answered.
  **Answered 2026-11-10 by Robin: a personal account**, registered and verified by Robin himself (it
  does not exist yet). Play launches at v2.0; the mandatory closed test (12 testers opted in for 14
  continuous days) starts after the eight v2.0 feedback items land. The checklist and the test plan
  are `release/play/CONSOLE-STEPS.md` and `release/play/CLOSED-TEST-PLAN.md`.

**What v1.9 is not.** It is not the launch. CCRM-66 (Play Store Launch) stays the launch decision.
The launch and the provider check are one gated decision, and it is Robin's. The execution order is
in [RUNBOOK.md](RUNBOOK.md).

### CCRM-86 · Play Readiness — a Play-uploadable build from the same commit as the GitHub APK
- **Status:** **Shipped v1.9 (2026-11-05)** as a GitHub APK release; the Play side is CCRM-66 (Play Store Launch): release 26 was prepared on EAM360's organisation account and never submitted, and the hold on it was lifted by Robin on 2026-12-04 (ROADMAP "Plan of record" step 2; RUNBOOK.md Step 8 Log 2026-11-18).
- **What:** v1.9 produces two artefacts from one commit, signed by one permanent key, with one
  versionCode sequence across both channels: the GitHub APK as always, and an AAB for Play. Calls
  made (Fable, 2026-09-27):
  - product flavors rather than a runtime install-source check (the 2026-09-11 assessment under
    CCRM-66);
  - minify stays off, since it is not a Play requirement and unobfuscated traces are what CCRM-85
    (Crash Capture) reports need;
  - the privacy policy lives at the repo blob URL of `docs/privacy.md`, so no Pages setting is
    needed;
  - the AAB is **not** attached to the GitHub release. It is rebuilt from the tag when needed, and
    its sha256 and signer go in the release step's Log.
- **Done when:** every sub-item reads Shipped v1.9. `bundlePlayRelease` output passes
  `bundletool validate`, and its signer matches RELEASING.md's trusted digest.

### CCRM-87 · Update Channel — `github` and `play` flavors; the Play build has no out-of-store update path
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): github keeps the Updates card and Check for updates; the play build (installed from the AAB's device splits over github, same key and versionCode) has no card, no strip and no check. **Built 2026-09-30** (RUNBOOK.md Step 3): flavor dimension `channel` with `github` and `play` on one `applicationId`; `channel/UpdateChannel.kt` in `main`, `object Channel` in each flavor; `UpdateCheck`, `UpdateGate`, `UpdateNotification` and the Updates card moved to `src/github/`; the play no-op drops inherited update prefs on the first poll (`PlayChannelTest`). `tools/check_artefact.py` checks the artefacts. Ships in v1.9 · planned v1.9 (RUNBOOK Step 3). **Wireframe rev B approved 2026-09-30** (`design/2026-09-28-v19-play-ready.mockup.html` §4).
  In the play flavor the whole Updates section goes, so Polling and Usage credits run straight into
  About. The invalidResponse notice keeps its title and detail and has no action row.
- **Why:** Play's policy is about *offering* update paths outside Play. A static scan finds
  `api.github.com/…/releases/latest`, so the classes must be **absent** from the Play artefact, not
  hidden behind a flag.
- **What:** add a flavor dimension `channel` with `github` and `play`, both on the same
  `applicationId`. Move these under `src/github/`: `data/UpdateCheck.kt`,
  `notify/UpdateNotification.kt`, the Polling auto-check hook (`work/Polling.kt:64-66`), the
  Updates card and release-page button (`SettingsScreen.kt:2935-3071`), and the "Check for updates"
  action in the invalidResponse notice (`MainActivity.kt:972`). `src/play/` supplies a no-op
  channel: it hides the card, never writes `latestKnownVersion`, and **clears an inherited one**,
  so a github→play install shows no "Update available" strip (`notify/Conditions.kt:176-192`).
- **Done when:**
  - the play artefact holds no update endpoint (`api.github.com`, `releases/latest`) and no
    `UpdateCheck` / `UpdateNotification` class. A `tools/` script checks this, and Step 8 reruns it
    on the final artefact. The privacy policy's github.com blob URL is allowed;
  - unit tests pass on both flavors, including a test for the stale `latestKnownVersion`;
  - RUNBOOK Conventions and RELEASING.md name the real flavor task names.

### CCRM-88 · Scoped Queries — `QUERY_ALL_PACKAGES` goes
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): the picker lists every enabled browser (Brave, Edge, Samsung Browser; Chrome is disabled on this phone) in both flavors, so QUERY_ALL_PACKAGES is not re-added. **Built 2026-09-30** (RUNBOOK.md Step 3): the permission is gone from `main`; `<queries>` names VIEW + BROWSABLE + https (the picker's probe moved from http to https to match) and, beyond the spec, `<package>` lines for the three provider apps, because `getLaunchIntentForPackage` (the pinned notification's "open the provider's app" tap, CCRM-56 (Provider Identity)) returns null for an invisible package. `ManifestQueriesTest` keeps that list equal to `Provider.appPackage`. The device check is RUNBOOK Step 7 · planned v1.9. Not a layout change, so it needs a device check but no wireframe.
- **What:** drop the permission (`AndroidManifest.xml:29-30`) from `main` and add a `<queries>`
  block for `ACTION_VIEW` + `BROWSABLE` + `https`. This serves the browser picker
  (`SettingsScreen.kt:1434-1450`). If the Fold 7 pass shows One UI under-reporting browsers, re-add
  the permission in `src/github/AndroidManifest.xml` only, decided on evidence.
- **Done when:** Samsung Internet, Chrome and any third installed browser appear in the picker on
  the Fold 7, in both flavors.

### CCRM-89 · Privacy Policy — the policy, the Data-safety answers, and a row on the About card
- **Status:** **Shipped v1.9 (2026-11-05).** **Built 2026-10-01** (RUNBOOK Step 6): `docs/privacy.md` (both flavors, every host and every store, CCBG-50 (Degraded Store Notice)'s `store_held_changes` record included) and `release/play/data-safety.md` (question by question, maximal honest answers, unclear lines marked "re-read on the day"); a fresh Opus judge checked both against the code (round 1 blocking: the hidden Debug endpoint probe was undisclosed; 13 findings fixed, delta accepted). CCBG-51 (Held Change Residue) was filed from it. `.github/SECURITY.md` and README's Privacy paragraph now agree with it. Step 6 closed 2026-10-01: the policy is on main, so the About row's link resolves · planned v1.9. **Wireframe rev B approved 2026-09-30** (`design/2026-09-28-v19-play-ready.mockup.html` §2): a centred
  "Privacy policy" TextButton 8 dp below "Share feedback", the same in both flavors. It opens the
  policy through the browser picker (`openInBrowser`).
  **The row is built** (2026-10-01, RUNBOOK Step 5) and was checked at 360 dp on the emulator. It opens
  `PRIVACY_POLICY_URL`, the `docs/privacy.md` blob on main. That file and `release/play/data-safety.md`
  are RUNBOOK Step 6, so the link 404s until then.
- **What:**
  - `docs/privacy.md`: what is stored and where, where it is sent, what is never sent, deletion
    (remove the account), the github-only GitHub call, and the crash report staying on the phone.
    It must agree with README and `.github/SECURITY.md`.
  - `release/play/data-safety.md`: the form answered question by question from code, with the
    maximal honest answer wherever Play's definitions are unclear.
  - a "Privacy policy" row on the About card, in both flavors.
- **Done when:** all three exist, and the row opens the policy.

### CCRM-90 · Listing Pack — everything the Console asks for, drafted in the repo
- **Status:** **Shipped v1.9 (2026-11-05).** **Drafted 2026-10-01** (RUNBOOK Step 6): `release/play/listing.md`, `fgs-declaration.md` (its video is Step 7's) and `app-access.md` (which reviewer account to give is Robin's call at Step 9); the feature graphic: **variant B approved by Robin 2026-10-01**, exported to `release/play/feature-graphic.png` (1024×500, RGB, no alpha) from `design/2026-10-01-play-feature-graphic.html`. Step 6 closed; **the FGS demo video was recorded 2026-11-04** (`release/play/fgs-demo.mp4`, 45 s, Accounts tab cut for its email addresses; not uploaded, since Play work waits until after v2.0) · planned v1.9. The feature graphic is reviewed by Robin in `design/`. It is a docs
  artefact, not an app screen.
- **What:** everything goes in `release/play/`:
  - the title and the short and full descriptions, with no provider mark in the title, icon or
    feature graphic;
  - the FGS `specialUse` declaration text (seeded from the manifest subtype) and its demo video,
    recorded on the Fold 7 in Step 7;
  - the "App access" note for reviewers (every function sits behind a provider sign-in);
  - the screenshot list, from Robin's full-frame shots;
  - the 1024×500 feature graphic, as `design/2026-09-xx-play-feature-graphic.html`.
- **Done when:** every file is present, and Robin has approved the graphic.

### CCRM-91 · CI Gate — tests, builds and lint on every push
- **Status:** **Shipped v1.9 (2026-11-05).** **Built 2026-09-30** (RUNBOOK.md Step 3): `.github/workflows/ci.yml` on push to `main` and every PR — `testGithubDebugUnitTest testPlayDebugUnitTest`, unsigned `assembleGithubRelease bundlePlayRelease`, `lintGithubDebug lintPlayDebug` (warnings only today, so no baseline), reports kept 14 days; `contents: read`, no secrets. Dependabot's `github-actions` entry is back · planned v1.9.
- **What:** `.github/workflows/ci.yml`. On push and PR it runs both flavors' unit tests (github and play), an
  unsigned `assembleGithubRelease`, `bundlePlayRelease` and `lint` (with a baseline if needed). It
  also restores the `github-actions` entry in `.github/dependabot.yml`. No secrets: CI never signs.
- **Done when:** both flavors' tests run in CI, and CI is green on `main`. Step 8 gates the release
  on CI being green for the exact release commit.

## iOS — iPhone and iPad from this repo · **planned 2026-10-23**

**Decided 2026-10-23 (Robin).** The Android-only rule is lifted for `ios/` and a platform-neutral
`spec/`, the EAM360 Inspect Lite shape: two native apps, no shared code, one spec. Signing starts on
Robin's free personal Apple ID (iPad Pro M4 on the device, iPhone on the simulator); the EAM360
paid account may sign builds for colleagues later. The plan is [docs/ios/PLAN.md](docs/ios/PLAN.md);
it carries the umbrella CCRM-7 (iOS).

### CCRM-92 · Shared Spec — `spec/` holds the contract, payloads and vectors both apps test against
- **Status:** **Done 2026-10-23.** `spec/` is the **master** shared spec for all five clients
  (two repos by product family, Robin 2026-10-23, [docs/REPO-STRUCTURE.md](docs/REPO-STRUCTURE.md)).
  Seeded from CooldownMac's `contract/` at `2bfbdfd`: API contract and core fixtures verbatim,
  BEHAVIOR-SPEC minus the desktop layer (§9.3–§9.5, §11), which stays in the desktop repo. Android's
  two captured payloads moved to `spec/core/fixtures/captured/` and its tests read them from there;
  CI runs `spec/tools/check_no_code.sh`. The projection and history cases are the vectors.
  **Amended the same day** (Robin: "features differ by family"; Fable: split by cause of change):
  `spec/` = `spec/core/` (only server facts and fixture-backed numbers) + `spec/mobile/` (polling
  cadence, reset pings, conditions, surfaces for Android and iOS); alerts, cadence, gauge geometry
  and desktop surfaces left the core for the desktop layer. Running Android's parser over every shared fixture stays CCRM-37
  (Contract Tests); the desktop repo's pinned copy is that repo's step.
- **What:** one platform-neutral spec tree (Markdown and JSON) that every client tests against.
- **Done when:** Android's tests read the payloads from `spec/` and pass; the check passes.

### CCRM-93 · iOS Spike — prove the free-team facts on the iPad first
- **Status:** **Done 2026-10-23** — every check passed on the iPad Pro M4 (iPadOS 27.0.1), results in
  [docs/ios/SPIKE.md](docs/ios/SPIKE.md). Signed on the Sedin Technologies (EAM360) team instead of
  the free personal team (Robin's call); Live Activities turned out to work on the iPad too.
- **What:** a bare XcodeGen app plus widget extension, signed and installed on the iPad. Records:
  App Groups and a shared Keychain group between app and widget, home and lock-screen widgets, a
  development IPA export, Live Activity and Control Center control on iPadOS.
- **Done when:** each fact is recorded as pass or fail with evidence; a fail on App Groups goes back
  to Robin before anything else is built.

### CCRM-94 · iOS App — the app, widgets, lock-screen widgets, control, reset alerts, Live Activity
- **Parity pass 2026-11-04** (branch off the v2.0 tip, `ios-parity-audit-2026-11-04.md`): Remove asks first, a cleared rename restores the default name, the plan notice names its own provider, CCBG-53 (History Footnote) and CCBG-54 (Plan Copy Gap) fixed on iOS, About footer and the Control Center copy follow Weekly First; privacy manifests and the export-compliance key added for CCRM-95 (Dual Release) phase B. The remaining gaps wait on `design/2026-11-05-ios-parity-*.html`. **Second pass 2026-11-05** (parity wireframes rev B, approved for the night by Fable plus Astra on Robin's delegation, reversible): the account page (Name, Sign-in, Remove) and rename sheet, the status line and expiry lines, the fetch-error and expiring notices, Plan Fit and the iPad side-by-side History, the chart wash and overshoot fill, the credits card, the Weekly-first share card (iOS half; the Android half is listed in `spec/mobile/surfaces/app.md` §8 for the v2.0 Android session), the About rows, and the reviewer sample-data mode are built on the PR #23 branch. A Sign in again now replaces the account's credentials instead of adding an account.
- **Status:** **Built 2026-10-24; device check on the iPad mostly passed** (open: a reset alert on "Always", and the **2026-11-02 (Robin):** the iPad drops the pinned account — the sidebar (landscape) or the tabs (portrait) open on
  "All accounts" and show one account at a time; built on the v2.0 branch (RUNBOOK-v2.0 Step 7 log). **2026-11-02 (Robin, "Native everywhere"):** the main screen runs on the system's tabs — one SwiftUI `TabView`
  (`.sidebarAdaptable`): the Liquid Glass tab bar at the bottom on iPhone, at the top on iPad portrait, the native
  sidebar on iPad landscape; All first, then each account.
  lock-screen widget picker not reopening for a second widget) · CI builds the app and runs its app-hosted tests on
  a simulator from 0a6b6fb · **wireframes approved 2026-10-23** (rev B, `design/2026-10-23-ios-wireframes.html`: tabs on
  iPhone, Live Activity Duet with Weekly, Large widget, iPad pinned + selected) · **In progress:** `CooldownCore`
  (ios/Packages) built 2026-10-23 — models, both usage parsers, projection and pace, history, plan tag and
  formatting ported from CooldownMac's core at `2bfbdfd`; 52 tests green against `spec/core/fixtures` and the
  captured payloads, on CI's macOS job too. Networking and sign-in added the same day: the Claude and ChatGPT
  request shapes (User-Agent now names the platform, "(iOS)"), PKCE sign-in, the ChatGPT device-code flow and
  its copy, and the Keychain store in the shared group (device-only); 86 package tests on the Mac and in the
  iOS simulator, 4 app-hosted Keychain tests. The fetch repository followed: Android's `doFetch` rules for
  mobile (180 s floor, 429 backoff, renewal ahead of expiry and on 401, Free-plan parking, 6-hour stuck
  renewal), reset detection writing closed windows, history, and a per-account snapshot in the App Group for
  widgets; 100 package tests on the Mac and in the simulator. The screens followed, to wireframe rev B: iPhone
  tabs with the 5-hour, 7-day and credits cards (full chart, pace and projection lines), notices for sign-in,
  stale and Free plan, first launch, iPad pinned + selected (landscape sidebar, portrait tabs), Add account,
  Claude and ChatGPT sign-in sheets, Settings (accounts, theme, about) and History; a `-demo` mode draws the
  wireframe's states, and a UI test saves them in both orientations. The surfaces followed (2026-10-24): home
  widgets (Number, Countdown, Ring small and medium, Strip, Large overview), the lock-screen family (circular,
  rectangular, inline), the Control Center control, reset alerts scheduled ahead (5h If busy and Weekly Always by
  default, as on Android) with their Settings rows, the Live Activity Duet with Weekly and its Dynamic Island,
  with the Lock Screen Settings row, and background refresh. Widgets only read the App Group; all fetching
  stays in the app. A render test draws every face in every state. The ports from Android followed the same
  day: the per-account layout sheet (show, hide, reorder, behind More, reset; only the account's own cards count
  towards the last one), Density (Comfortable/Compact) and Chart height (Small/Medium/Large) in Appearance, the
  share card (preview sheet, shared as an image) and the Pulse launcher icon. The iPad device check (2026-10-24)
  found the Large / Extra Large Overview wasteful and the small Ring weak: **widgets rev C approved 2026-10-24**
  (`design/2026-10-24-ios-widgets.html`, layout by Fable; D1 the Ring widget goes, D2 the trend chart on the
  roomiest cards, D3 "+N more" past the cap) and built the same day — a small **Bars** face (5h and Weekly), and
  the Overview as account cards in five tiers across Medium, Large and Extra Large. Rest of the device check
  (lock-screen widgets, Live Activity, a reset alert) still open. Later the same day, from the device check: the
  Live Activity Duet crash fixed, weekly-only plans lead with Weekly everywhere, an iPad sidebar 5h/Weekly switch,
  the Claude mark at 82% on both apps, and Android's Appearance, Theme colour and account extras
  (`design/2026-10-24-ios-appearance-accounts.html`, approved 24 Oct: Used/Left, 12/24 h, Time down, Clock first,
  red past pace, theme and per-account accent colours, Details…, Clear usage history…, credits switches).
- **What:** universal SwiftUI app with a tested `CooldownCore` package; Claude and ChatGPT sign-in as
  on Android; WidgetKit home and lock-screen widgets; a Control Center control; reset alerts scheduled
  locally; a Live Activity last (iPad lock screen too, per CCRM-93 (iOS Spike)). No always-on notification: iOS has none.
- **Done when:** every surface matches its approved wireframe, tests and CI's macOS job are green,
  and the iPad device check passes.

### CCRM-95 · Dual Release — APK and IPA from one version
- **Status:** Planned · phase A with CCRM-94 (iOS App), phase B on the EAM360 account.
- **What:** phase A, the IPA is a local output installed on Robin's iPad only. Phase B, TestFlight
  or ad hoc on the EAM360 team; one GitHub release then carries both files under one version, never
  an iOS-only release (the Android update check reads `releases/latest`).
- **Done when:** RELEASING.md covers both platforms and a release ships both assets.

## Weekly first — the week is the budget · **decided 2026-11-02**

**Why now:** the weekly window is the only limit every plan of all three providers carries; the 5-hour
window is a gate that the top plans no longer have. Claude **Ultra** (the renamed Max 20x) dropped the
5-hour limit for verified accounts on 2026-10-30 and keeps a weekly all-models limit plus a weekly Fable
cap; ChatGPT **Pro** has had no 5-hour limit since 2026-07-12 (Plus got it back in late August);
Antigravity Pro and Ultra refresh every 5 hours *until* a weekly cap stops them. A 5-hour figure as the
headline answers "can I keep going this afternoon", while the weekly figure is the one that locks a user
out for days. This follows the ModelMesh rule that the short window is only a gate, never part of the
score. Robin's decisions, 2026-11-02, one question at a time:

1. **Headline: Weekly, with a 5h companion.** Every surface leads with the weekly window; the 5-hour
   window rides along small where it fits ("5h 34% · 2h 10m") and disappears when the account has none.
2. **Pace in words: band + daily allowance** — "Slow down · ≈11%/day to last". The signed number lives
   in the app card's detail only.
3. **Status-bar ring (and later the desktop menu-bar item): Weekly, and 5h takes over while it blocks**
   — 5h past 90% (the orange step), spent, or projected to hit 100% before its reset; back to
   Weekly when it resets. The rule is BEHAVIOR-SPEC §6.2's `sessionBinding`.
4. **"Use next" ranking across accounts: later**, its own item under CCRM-6 (Multi-Account).
5. **Even pace spans all 7 days** — no weekdays-only option for now.
6. **The Headline setting is per account**: Weekly (default) · 5-hour · Auto.

Logic lands in `spec/core/` first (formula, bands, the Auto rule, fixtures), then Android and iOS; the
desktop repo picks it up with its pinned core. Every visible change waits for an approved wireframe (§2).

### CCRM-96 · Weekly First — the weekly window heads every surface, 5h is the companion
- **Status:** **Building** (RUNBOOK-v2.0; Android logic and prefs in, Step 3; notification, status-bar gauge and widget defaults in, Step 4; iOS built, Step 6; Android app built, Step 5) · Decided 2026-11-02 · **Android wireframe rev A approved 2026-11-02**
  (`design/2026-11-02-weekly-first-pace.html`; the 5h card's line is the §3 projection, "on track
  for ~69%") · iOS faces to be drawn as rev B before iOS is built (Robin).
- **What:** a per-account **Headline** setting — **Weekly** (default) · **5-hour** · **Auto** — read by
  the pinned notification (both halves), the widgets' default window, the iOS Live Activity
  and lock-screen widgets, and the in-app card order. **Auto** = Weekly, except while 5h binds (BEHAVIOR-SPEC
  §6.2: past 90%, or projected (§3) to hit 100% before its reset, unless the week is spent). The status-bar ring always follows the Auto rule.
  An account with no 5h shows Weekly whatever the setting says. Widgets keep their own per-widget
  window choice. Replaces CCRM-54's "headline = `session` if present, else `weekly`".
  **5h first stays one switch away (Robin, 2026-11-02):** Headline 5-hour also restores the 5h card
  above Weekly in the app (a layout reordered in the sheet wins either way), and installs that had an
  account before the update see a one-time "Weekly now leads" notice with "Keep Weekly" / "Keep 5h
  first" (the latter sets every account's Headline to 5-hour). Drawn in
  `design/2026-11-02-vs-pace-display.html` §6, **approved 2026-11-02**.
- **Spec:** the Auto rule and the "no 5h → Weekly" fallback go into `spec/core/BEHAVIOR-SPEC.md` with
  fixtures; the setting is per-client presentation.
- **Done when:** wireframes for every surface and state (5h present/absent, Auto switched to 5h, spent,
  above pace, narrow widths) are approved, both apps match them, and the Fold 7 and iPad passes are clean.

### CCRM-97 · Pace Number — the ModelMesh Pace on weekly-length windows, worded as a band and a daily allowance
- **Status:** **Building** (RUNBOOK-v2.0; Android logic in, Step 3; notification pace words, Step 4; iOS built, Step 6; Android app built, Step 5) · Decided 2026-11-02 · spec and fixtures in (BEHAVIOR-SPEC §6.1–6.2) · Android
  wireframe rev A approved 2026-11-02; **iOS rev B approved 2026-11-02**
  (`design/2026-11-02-ios-weekly-first.html`, with its listed interpretations) · **pace-mark caption V1
  chosen 2026-11-02** (`design/2026-11-02-pace-line-label.html`): under the app and Summary bars, mode-aware
  (Used/Left: "60% pace mark · 10 under"; Vs pace, CCRM-100 (Vs Pace Display): "50% used · mark 60%"),
  the room drawn dashed, the notification's expanded line 2 "10 under the pace mark (60%) · resets Fri";
  the signed "Pace +21%" detail line is dropped, so the signed Pace is never printed.
- **What:** adopt the ModelMesh
  [Pace metric](https://github.com/robineam360/ModelMesh/blob/main/docs/pace-metric.md) —
  `pace = (r − q) / max(r, q) × 100`, `q` = % of quota left, `r` = % of time left — on the weekly window
  and the weekly model caps (Fable, Spark). Not on 5h: a 5-hour window swings too hard near its reset.
  Wording: the band ("On pace" within ±5, "Room to spare", "Use before reset" below −50, "Slow down",
  "Nearly out" above +50) plus the daily allowance (`q ÷ days left`, "≈11%/day to last"); the signed
  number appears in the app card's detail only. It **replaces** today's gap verdict ("12% above pace",
  used − elapsed, 3-point dead zone, BEHAVIOR-SPEC §5) so the app never shows two different "% pace"
  figures; the even-pace tick on bars and the chart's diagonal (§6) are geometry and stay.
- **Spec:** a new BEHAVIOR-SPEC section with the ModelMesh scenarios as fixtures (window start, exhausted,
  reset reached, band edges); §5's dead zone is rewritten to the ±5 band. CooldownMac follows from its
  pinned core.
- **Done when:** the spec section and fixtures are in, both apps pass them, the wording is on every surface
  per the approved wireframes, and no surface still shows the gap verdict.

### CCRM-98 · Summary Tab — every account's week on one page, and which one to use next
- **Status:** **Building** (RUNBOOK-v2.0; Android ranking and prefs in, Step 3; iOS built, Step 6; Android app built, Step 5) · Decided 2026-11-02 (Robin, with the CCRM-96 (Weekly First) rev A approval) · wireframe **2026-11-02 (Robin):** Appearance › Summary order — Your order (default), Most room first (the ranking), Resets **2026-11-02 (Robin):** the pace pip leaves line 3 (the bar already shows the pace); the words start the line.
  soonest, Most used — on both platforms, built on the v2.0 branch; the header names the choice.
  `design/2026-11-02-summary-tab.html` **approved 2026-11-02 with the Use next card dropped** (rev B:
  the ranked list's top row is the one to use next; nothing else marks it). Pulls the "Use next" ranking that
  CCRM-6 (Multi-Account) had deferred into this arc, at Robin's request.
- **Decisions:** (1) an **"All" tab first** in the account tabs (iPad: an "All accounts" row at the
  top of the sidebar); with 2+ accounts the app opens on it, and Settings › Appearance › "Open on the
  summary" (on by default) turns that off. (2) **Use next = the most unused quota for its time
  left**: rank eligible accounts by weekly Pace (BEHAVIOR-SPEC §6.1), lowest first, tie to the
  earlier reset; an account whose 5h binds (§6.2), whose week is spent or with no reading is not
  eligible and sorts after, with its reason. (3) A **Pace map**: one plot of every account against
  its own week (across = share of its week gone, up = % used, the even-pace diagonal), each account
  its accent dot with this week's trail.
- **What:** the ranked Weekly list (bar with neutral pace tick, band ·
  allowance · reset day, the 5h companion), the Pace map; one-line rows and numbered dots from six
  accounts; two columns on the Fold inner screen and iPad. Never a summed or combined figure.
- **Spec:** BEHAVIOR-MOBILE gains the ranking and the toggle, with `fixtures/summary/cases.json`.
- **Done when:** the wireframe is approved, both apps match it, and the ranking fixtures pass.

### CCRM-99 · Model Limits Toggle — hide an account's per-model weekly limits
- **Status:** **Building** (RUNBOOK-v2.0; Android pref in, Step 3; notification panel honours it, Step 4; iOS built, Step 6; Android app built, Step 5) · Asked by Robin 2026-11-02 · wireframe rev A `design/2026-11-02-model-limits-toggle.html`
  **approved 2026-11-02**.
- **What:** a per-account "Show model limits" switch (default on) on the account's page under
  Headline, listing what it hides ("Fable · 30% this week"). Off removes the model rows and the
  All/model chips from the 7-day card, and the model rows from the notification's expanded panel; iOS
  drops the 7-day card's model half. The limits are still parsed and stored, so switching back is
  instant and history is untouched. No group at all on a plan that reports none.
- **Spec:** BEHAVIOR-MOBILE gains `showModelLimits` per account; nothing in the core.

### CCRM-100 · Vs Pace Display — the big figure shows the distance from the pace mark
- **Status:** **Building** (RUNBOOK-v2.0; Android figure, caption and pref in, Step 3; notification and widget figures, Step 4; iOS built, Step 6; Android app built, Step 5) · Asked by Robin 2026-11-02 · option A chosen · wireframe
  `design/2026-11-02-vs-pace-display.html` **approved 2026-11-02**.
- **What:** a third value on CCRM-22 (Used or Left)'s global "Usage display": **Used · Left · Vs pace**.
  Vs pace shows `elapsed − used` in points, signed and floored so room is never overstated: "+10%" is
  room under the pace mark, "−20%" is over it. Every big figure follows it (notification, widgets, app
  cards, iPad sidebar, Summary rows); bars, colours and the pace tick still key on used percent, so the
  figure keeps the bar's colour. A spent window, a window with no reset clock and a missing reading fall
  back to the usage figure. The Huge number's caption reads "VS PACE" where Left mode reads "LEFT".
- **Why:** the bar already shows usage and the mark; the figure is free to show the one thing the bar
  makes you work out. The sign always agrees with the Pace band (Pace is this gap scaled by what's left).
- **Revision asked by Robin, 2026-11-02 (pending the shape-grammar wireframe):** "avoid the plus or minus and
  show it in green or red … A green percentage means the usage is behind the baseline by that percent — I have
  that space … Red means it's going beyond … Zero is the sweet spot." So the Vs pace figure becomes the
  unsigned distance coloured green under the mark, red over it, neutral at 0%; the fallbacks stay. This drops
  the approved "figure keeps the bar's colour" rule for Vs pace mode only. Core §6.3's signed number is
  unchanged (presentation only). Drawn in `design/2026-11-02-shape-grammar.html`; built after approval.

### CCRM-101 · Icon v3 — a launcher icon about the weekly limit, with all three providers' colours
- **Status:** **Built on the v2.0 branch** — Robin chose ChatGPT's "Shared pace" (`design/icon-v3/`, 2026-11-02), now the Android adaptive + monochrome icon, About and the iOS 1024; device check at Step 7. Earlier: asked by Robin 2026-11-02 (CCRM-55 (Antigravity Account) rev A review: "Can we ask ChatGPT to
  design a better app icon … with focus on hitting the weekly usage limit and theme of Claude, ChatGPT and
  Gemini being there"). Concepts requested from ChatGPT (Astra, through model-mesh's fenced transport); to be
  drawn as a wireframe with the current Pulse beside them, then Robin picks. **Wireframe first**; not in v2.0
  unless Robin says so — the Pulse ships until a concept is approved.
- **Constraints:** no provider logos (trademarks); professional, official colours (Claude #D97757, ChatGPT
  #10A37F/#19C39A, Gemini #4285F4/#8AB4F8); legible at 48 px, in Android's monochrome themed icon and under
  every mask; one art for Android and iOS. Rejected before: anything that reads as a flag, fun mascots.

- **Round 2 (Robin, 2026-11-02):** neither column concept; he asked for **at least ten ring-based designs**,
  the ring filled with all three colours somehow, echoing the notification's ring — named ideas: three
  concentric rings against one common pace line (one over pace, one on it, one well under), and a three-way
  split nodding to the providers' logos and usage. Formal and professional. Concepts from ChatGPT (Astra) and a
  Fable expert, drawn in `design/2026-11-02-icon-v3.html` rev B. Logo echoes stay abstract (trademarks).

### CCRM-103 · Hybrid Notification — Weekly as the bar, the 5h as a small ring
- **Status:** Idea from Robin 2026-11-02 ("a bar for 7-day weekly usage and also a small ring for 5-hour usage,
  just like how we show in the menu bar. That'll be cool to look at in the notification shade") · **wireframe
  first** (`design/2026-11-02-hybrid-notification.html`) · **in v2.0** (Robin, 2026-11-02, on rev A). Placement
  not final: Robin liked H3 (an 18 dp ring on the title row) and asked to see H4 first — a bigger hollow ring on
  the left with the 5h % inside it and its pace line, the right side all Weekly (rev B). The desktop session
  was asked, in Robin's words, to follow the same standard and hold its build until this is final.
  **Frozen 2026-11-02 (Robin, rev D of `design/2026-11-02-shape-grammar.html`)** — it grew into the shape
  grammar for every mobile surface: the 5h is always a hollow ring on the left, the 7-day windows always bars
  on the right, with no "5h" label; tabular sans figures with a small "%"; the dashed room on rings ≥ 28 dp;
  usage end mark E1 by default with an Appearance setting (Round / Line / Pace colour); tap a figure to see
  when the pace mark meets the usage (the figure's own line swaps for 3 s, core §6.3 `markTime`, not in the
  notification); a plan with no 5h keeps a greyed ring with a cross on the tile, Summary and iPad sidebar;
  the status bar shows the 5h ring (a red cross while out, greyed while the week is spent), or the Weekly bar
  for a plan with no 5h or an account that picks it in its ⋮ › Headline… sheet (Android only). **Building**,
  RUNBOOK-v2.0 Step 6d: Android data and tests done (`markTime` and its readout words, the `usageEndMark`
  and per-account `statusIcon` prefs, the status-glyph rule; spec/mobile §5 and fixtures); Android
  surfaces built (account tile, Summary rows, notification H4 and Duet, status-bar glyphs, the four widget
  faces, Appearance › Usage end mark, the Status-bar icon group, tabular figures, Vs pace unsigned and
  coloured); iOS built (CooldownCore `MarkTime`, readout and `UsageEndMark` on the same fixtures; the account
  tile, Summary rows, iPad sidebar, Settings row, home widgets, lock screen, Live Activity and Island). Device
  check at Step 7.
- **What:** the pinned notification keeps Weekly as its bar and figure and draws the 5h companion as a small
  ring gauge (the status-bar ring's geometry) instead of the "5h 34%" text; the Duet and the iOS Live Activity
  take the same idea if it fits. The desktop's hybrid menu-bar gauge is the reference.

### CCRM-102 · Spent Week Gate — a spent week greys the 5h on every account
- **Status:** Decided and approved 2026-11-02 (Robin, CCRM-55 (Antigravity Account) rev B, §3b of
  `design/2026-11-02-antigravity-account.html`) · **built** on the v2.0 branch: Android notification and widgets (5c6b2ef), Android app cards (26c1075), iOS (886d4dd, e11b87f); device check at Step 7.
- **What:** for Claude, ChatGPT and Gemini alike, while the Weekly window is spent (core §6.1, used ≥ 99.5)
  the 5h window is shown **disabled, not hidden and not zeroed**: its figure, bar and reset line at 45%
  opacity, without the pace caption or the "on track" projection, plus one full-opacity note "Weekly limit
  reached — 5h can't be used until Sat 4:51 pm". The notification's expanded panel 5h row takes the same note
  as its sub; a widget showing the 5h says "Weekly spent". Matches core §6.2, where a spent week outranks the
  session.
- **Why:** a fresh 5h beside a spent week reads as "I can use it now" — the Pro confusion CCRM-55 exists to
  explain, and it happens on every provider.

### CCRM-104 · Pace Line Parity — mobile adopts the Mac's 2026-11-06 pace line, signed Vs pace and map labels
- **Status:** **Built** · spec landed 2026-11-06 (core §6.3 "Printed form", `spec/core/fixtures/pace-distance/printed.json`)
  · wireframe `design/2026-11-06-mobile-pace-line-wireframe.html` **approved 2026-11-06 under Robin's delegation**
  (Fable drew it, Astra reviewed: concerns, four adopted, nothing parked) · Android built on main · iOS by the iOS
  session before the iPad pass · **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1207, signed Vs pace) and on the iPad, 2026-11-13 (RUNBOOK.md:1278-1280, 1294).
- **What:** Robin approved the Mac callout redesign on 2026-11-06 (CooldownDesktop CCM-198…204 (Panel), CCM-200
  (Readout), CCM-201 (Pace)) and asked mobile to follow it closely: "Ensure we align the spec with Desktop app as
  well and don't deviate too much." Mobile adopts (1) the signed Vs pace figure, "+19%" green under the mark,
  "−12%" red over it, "0%" plain, unsigned only inside the 5-hour ring — reversing CCRM-100 (Vs Pace Display)
  rev C everywhere else; (2) the short pace line "6d 23h behind · Wed 12:30 PM" / "13h 59m ahead · Thu 6:15 PM" /
  "On the mark · Sat 8:00 AM", the band words and "≈X%/day" leaving every line (alerts and press help only);
  (3) the Pace map's wedge labels "ahead of pace" / "behind pace", names on the dots with the collision rule;
  (4) a press on a figure shows the pace-mark caption. The strings live once, in core §6.3.
- **Robin, 2026-11-06 (via the desktop session):** the Vs pace figure rounds **toward zero** (core §6.3 maths
  change: within a point of the mark prints "0%" beside "On the mark"; "−7.8" prints "−7%"), and the Left-mode
  caption "40% pace mark · 10 to spare" is mobile's form for every family, now in core.
- **Deviations from the Mac:** only where the platform forces one, each listed on the wireframe with its reason
  and agreed with the CooldownDesktop session.

## v2.0 feedback — the Fold 7 batch · **approved 2026-11-10**

**Why:** Robin used the v2.0 candidate on his Galaxy Z Fold 7 and sent eight items; on 2026-11-10 he decided all
eight ship in v2.0, so v2.0 waits for their build and a second Fold 7 + iPad pass. One wireframe covers them:
`design/2026-11-10-v20-feedback-wireframes.html`, **approved rev B 2026-11-10** (Fable drew it, the seat polished
it, Astra reviewed: concerns, C1-2 and C1-4 adopted, C1-1 and C1-3 disputed — `reviews/v20-feedback-wireframes-findings.md`).
Core rules are in BEHAVIOR-SPEC §6.3 (promoted from its planned block at RUNBOOK Step 2, 2026-11-12); the surfaces
are described as built in `spec/mobile/surfaces/`. CCRM-107, CCRM-108 and CCRM-111 change `spec/core`, which CooldownDesktop pins:
they go to the desktop session as one frozen set. **Desktop's calls (2026-11-10, re-pinned core to 4b45df9):** adopts CCRM-107 (CCM-211), CCRM-108 (CCM-212),
CCRM-111's words (CCM-213) and CCRM-109 (CCM-214); adapts the callout to hover-to-show, click-to-open; holds
CCRM-110 for two calls of Robin's; CCRM-112 later in its Share epic; files its widget's "All" as CCM-216 after
CCRM-106; CCRM-105 not applicable. Robin's answers, 2026-11-10, one question at a time: the pace
line names the reset (B, not since/until); tags carry a person or briefcase glyph with the word; the snapshot is
rows then the map; "Weekly · All models" stays; collapsed Duet text is capped at large fonts. Item 9, the Android
sample mode, was added and approved the same day as CCRM-113 (Sample Port).

### CCRM-105 · Duet Stack — the two-account notification: two rings left, two stacked Weekly rows
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7 cover and inner shades, 2026-11-12 (RUNBOOK.md:1197-1198) and 2026-11-13 (RUNBOOK.md:1240-1244) · Android `abb323f`, `2a97300`, `6fa4ea8` (RUNBOOK A2; captures `design/research/2026-11-v20-build/A2/`) · wireframe approved 2026-11-10 (§1) · **in v2.0** · Android only (iOS has no ongoing notification) · the cover's and inner shade's real widths are checked on the Fold 7 in RUNBOOK Step 3.
- **What:** collapsed at 52 dp: two 36 dp 5h rings (First left, unsigned, each in its account colour), then two
  rows — mark 14 dp + name 12 sp with a right-aligned 11 sp state word, under it an 8 dp Weekly bar with tick and
  red slice; both bars share one edge and length; the figure 18 sp bold tabular in a fixed 42 dp slot, signed Vs
  pace. Narrow: the bar absorbs, the name ellipsizes to 24 dp, then the state word drops its tail. Expanded keeps
  the two headers with the figure 36 → 24 sp. Collapsed text is capped in dp at large font scales (Robin's exception
  to foundations §2). **Unverified:** the cover's and the inner shade's collapsed content widths for this layout.
- **Amended 2026-11-11:** the narrow shade is CCRM-114 (Narrow Duet), built in RUNBOOK Step A6 after A5.

### CCRM-106 · 7d Chip — the 7-day "All" chip and label read "7d"
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1199); the iPad check is not recorded · Android `bdbb90a`, `3b4ded6` (RUNBOOK A1; captures `design/research/2026-11-v20-build/A1/`) · iOS `7d479ba`, `2047cd9` (RUNBOOK I1; captures `design/research/2026-11-v20-build/I1/`; the classic `WeeklyCard`'s "7d" is in code but placed by no layout since CCRM-103 (Hybrid Notification)) · wireframe approved 2026-11-10 (§2) · **in v2.0** · both apps.
- **What:** "All · Fable · 5h" → "7d · Fable · 5h" on the tile chips and the classic 7-day card; model-cap names
  and "Weekly · All models" unchanged; the stored chip key is unchanged; screen readers say "7-day, all models".

### CCRM-107 · Day Grid — day columns and sevenths on every 7-day chart and the Pace map, hours on 5h charts
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1199); the iPad check is not recorded · Android `bdbb90a`, `3b4ded6` (RUNBOOK A1) · iOS `7d479ba`, `2047cd9` (RUNBOOK I1) · wireframe approved 2026-11-10 (§3) · core §6.3 "The day grid" · **in v2.0** · both apps.
- **What:** vertical lines at each window-relative day, horizontal lines at 1/7 steps so the crossings sit on the
  even-pace diagonal; labels start date, 2…6, reset date. 5h charts: five hourly columns and 1/5 steps. The map's
  axis reads "week start", 2…6, "reset"; "each account's own week" moves to the foot line. Every existing chart
  element stays.

### CCRM-108 · Reset Named — the pace line says "resets" before its clock
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1199-1200); the iOS lock screen, Live Activity and Island check is not recorded · Android `bdbb90a`, `3b4ded6` (RUNBOOK A1) · iOS `7d479ba`, `2047cd9` (RUNBOOK I1; every pace-line surface incl. lock screen, Live Activity, Island) · wireframe approved 2026-11-10 (§4, form B) · core §6.3 "The pace line names the reset" · **in v2.0** · both apps.
- **What:** "6d 23h behind · resets Wed 12:30 PM", "On the mark · resets Sat 8:00 AM". Robin had read the clock
  as the reset, and it is the reset, so the line now says so. Where it does not fit, a bare clock always means
  today (Robin, 2026-11-10, on desktop's proposal): another day "· resets Wed 12:30 PM" → "· Wed 12:30 PM" →
  "· Wed" → the floor; later today "· resets 11:00 PM" → "· 11:00 PM" → the floor. This replaces the shipped order
  that dropped the weekday first (so the Fold 7 cover will read "5h 45m behind · Sun", not "· 9:30 PM").
  Since/until (the mark instant) was drawn and not chosen.

### CCRM-109 · Quiet Accounts — the Pace map hides accounts under 1% weekly
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1200, "1 at 0%"); the iOS check is not recorded · Android `92b4244`, `e55cb5b` (RUNBOOK A3; captures `design/research/2026-11-v20-build/A3/`) · iOS `42ad02e`, `6158b37` (RUNBOOK I2; captures `design/research/2026-11-v20-build/I2/`) · wireframe approved 2026-11-10 (§5) · core §6.3 "Quiet accounts leave the map" (desktop adopted it as CCM-214, 2026-11-10; foot line: mobile keeps the count, desktop names the accounts in a sentence, Robin approved both) · **in v2.0** · both apps.
- **What:** an account whose Weekly figure prints "0%" (under 1: a window row truncates; Robin, 2026-11-10: match the row, so a
  row reading "1%" is always plotted) leaves the map; the foot line counts them ("2 at 0%", "· 1 no reading"); all at
  0% keeps the frame with "Nothing to plot yet". The list still shows every account.

### CCRM-110 · Account Tags — Personal/Work, a Summary filter, and a sort menu
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1201, 1206) and on the iPad, 2026-11-13 (RUNBOOK.md:1286-1289) · Android `e2570e5`, `4e0b730` (RUNBOOK A4; captures `design/research/2026-11-v20-build/A4/`), the Add-sheet sign-in rule `8916028` (A5) · iOS `a43afb4`, `e02aeea` (RUNBOOK I3, the optional tag) converted to Personal/Work in `cfcd998`, `b3421b8`, `11b3a23` (RUNBOOK I4; captures `design/research/2026-11-v20-build/I4/`) · fixture fix `d4d1598` · wireframe approved 2026-11-10 (§6), amended 2026-11-11 (Personal or Work only, chosen on the Add account sheet) · **in v2.0** · both apps.
- **What:** every account is **Personal** or **Work** (Robin, 2026-11-11: no "None"), chosen on the Add account sheet
  when the account is added and changed from the account's menu (Android "Tag…", iOS account page and long-press);
  accounts that exist at the upgrade, and the very first account, are Personal, silently. Settings shows it on every
  account as a neutral chip with a person or briefcase glyph and the word. Whenever the Summary exists (two or more
  accounts) an All · Personal · Work control sits beside its "Weekly" (remembered; a segment with no accounts
  disabled) and filters the list, the map and the snapshot. When the remembered group goes empty the filter falls
  back to All **and is stored as All**; tagging later never brings it back (BEHAVIOR-MOBILE §6; both clients test the
  same sequences in `spec/mobile/fixtures/tags/cases.json`). "your order" becomes a sort menu of the four orders
  (Appearance keeps its setting). The rev B optional-tag design (None, "untagged show only under All") is replaced
  by `design/2026-11-11-v20-narrow-duet-and-row-glyph-wireframes.html` §Adding and tagging (approved 2026-11-11).
- **Amended 2026-11-11:** Android builds this in RUNBOOK Step A4; iOS (I3 built the optional tag) converts in Step I4:
  `AccountTag` loses None, the Add sheet gains the control, a stored value that is not in force is rewritten to All.

### CCRM-111 · Map Layers — Figures · Trails · Projection chips, a callout, short dotted leaders
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1202, 1207); the iOS check is not recorded · Android `92b4244`, `e55cb5b` (RUNBOOK A3) · iOS `42ad02e`, `6158b37` (RUNBOOK I2) · wireframe approved 2026-11-10 (§7) · core §6.3 (the map's words, leaders, forecast, projection) · **in v2.0** · both apps · closes CCBG-79 (Leader Reads as Trail).
- **What:** three chips right on the map's title line (defaults off / on / off, remembered; Android 32 dp, iOS
  13 pt; wrap under the title at large text). Figures puts the figure after the name; Projection draws a dashed tail
  to a hollow ring at the projected % (red on the 100% line when it runs out); the last 24 h of each trail is
  heavier. A tap on a dot or name pins a callout (others dim to 35%; name, figure, pace line, "~74% at reset"; a
  second tap opens the account). Leaders are dotted and at most 48 dp; with nothing free the name is not drawn.

### CCRM-112 · Summary Snapshot — a share card for the whole Summary
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1202); the iPad check is not recorded · Android `e2570e5`, `4e0b730` (RUNBOOK A4) · iOS `a43afb4`, `e02aeea` (RUNBOOK I3), the glyph column `cfcd998`, `11b3a23` (RUNBOOK I4) · wireframe approved 2026-11-10 (§8) · **in v2.0** · both apps · iOS opens a sheet with a preview, Android a dialog; the same image.
- **What:** "Share snapshot" from the Summary (Android top-bar ⋮, iOS ellipsis menu), the same share dialog as
  CCRM-24 (Share Card). One card: header with the filter's name and the time, the rows in the screen's order and
  filter (one-line rows from six accounts), then the map with the on-screen layers — never the chips or a pinned
  callout. Names shown, e-mail addresses never.
- **Amended 2026-11-11 (CCRM-115 (Row Tag Glyph)):** the card's rows carry the tag glyph before the mark **only while
  the rows on it carry both tags**; under a filter, or with every row the same tag, the card is as drawn in rev B.

### CCRM-113 · Sample Port — Android gets the iPhone app's reviewer sample-data mode
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1202-1203) and on the iPad, 2026-11-13 (RUNBOOK.md:1296) · Android `8916028` (RUNBOOK A5; captures `design/research/2026-11-v20-build/A5/`) · iOS follow-up `a43afb4`, `e02aeea` (RUNBOOK I3: Product swapped for Lab · Gemini) and `11b3a23` (RUNBOOK I4: Lab is Work) · wireframe approved 2026-11-10 (§9 of the same file; Fable drew, Astra: concerns, four isolation rules adopted, `reviews/v20-sample-mode-findings.md`) · **in v2.0**, so it is in the AAB for Play's closed track · both apps.
- **Why:** Robin, 2026-11-10: "Port sample mode" — so Play's reviewer gets in with no credentials (Play App access,
  `release/play/CONSOLE-STEPS.md` step 12).
- **What:** "Try with sample data" under the first screen's "No Claude account yet" card and as the last row of Add
  account; three made-up accounts, one per provider (Teams · Claude, Personal · ChatGPT, Lab · Gemini); a violet
  "● Sample data — made-up accounts · Exit" banner on every tab, Settings and History; held in memory only, with
  settings in an in-memory copy, so nothing is saved, fetched or sent, and process death returns to the real app.
  The always-on notification, status-bar icon, reset pings and widgets **stay on the real accounts** (Robin: A).
  Isolation rules: real polling carries on into the real stores; only the app's screens read the settings copy; a
  sample edit binds to the sample store; the debug synthetic series pauses while the sample is open.
- **Amended 2026-11-11:** the sample's tags are fixed at entry on both platforms: Teams Work, Personal Personal, Lab
  Work (a Fable fit call; rev B §9 had Lab untagged); "Tag…" in the sample edits the in-memory copy only.
- **iOS follow-up (Robin: iOS follows):** the iOS sample swaps "Product" (Claude) for a Gemini account, so both
  stores' review notes describe the same three accounts.

### CCRM-114 · Narrow Duet — the two-account notification on a 360 dp phone's shade
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7 shades, 2026-11-12 (RUNBOOK.md:1203-1205) and 2026-11-13 (RUNBOOK.md:1240-1241) · Android `3ab1181`, `a6c3525` (RUNBOOK A6; captures `design/research/2026-11-v20-build/A6/`) · wireframe approved 2026-11-11 (`design/2026-11-11-v20-narrow-duet-and-row-glyph-wireframes.html` §N1, variant C) · **in v2.0** · Android only · One UI's 360 dp widths are checked in RUNBOOK Step 3.
- **Why:** Step A2 measured the AOSP shade giving a 360 dp phone **220 dp** of collapsed content (rev B drew 328): a word
  with no tail ("No reading", "Not started", "Sign in") squeezed the account name to ".." (finding F1); the pace line
  was cut mid-clock instead of dropping its weekday (finding F2, CCBG-80 (Fixed Pace Columns)).
- **What (F1, Robin: variant C):** under 256 dp of content (smallest width under 396 dp) a Duet row with no figure
  gives its "—" to the state word, which sits right-aligned in the 42 dp figure slot (the name line runs 50 dp
  further; the bar keeps its length); new ladder rung 5: a bare word that still leaves the name under 32 dp (or its own
  width) goes — "Held", "Out", "No reading", "Not started"; "Stale" leaves its fault-red dot; "Sign in" never goes.
  The cover (272 dp) and wider keep rev B's "—". TalkBack hears the full word whichever rung printed. Expanded: the
  ring's time line is sized in dp, "· Weekly" gives before the name (Fable fit calls, all at the page's
  recommendations).
- **Build note (F2, no decision):** the pace line's column widths come from the screen's smallest width, for both the
  single layout and the Duet: content = `Duet.contentDp(sw)` (sw − 140 below 600 dp, 352 above), expanded +40, column =
  (content − ring box − gaps − the figure's own width) × 0.965, sizes in dp from the system (Android 14 scales large
  text non-linearly), never wider than today's 142 / 141 / 186 until Step 3 measures the Fold 7.
- **Unverified until Step 3:** One UI's real widths at 360 dp (assumed to match AOSP's 220).

### CCRM-115 · Row Tag Glyph — the Personal/Work glyph before the logo on Summary rows
- **Status:** **Shipped in v2.0** (2026-11-19) · checked on the Fold 7, 2026-11-12 (RUNBOOK.md:1201) and on the iPad, 2026-11-13 (RUNBOOK.md:1286-1288) · Android `e2570e5`, `4e0b730` (RUNBOOK A4) · iOS `cfcd998`, `b3421b8`, `11b3a23` (RUNBOOK I4; captures `design/research/2026-11-v20-build/I4/`) · wireframe approved 2026-11-11 (same page, §Row glyph and §Adding and tagging) · **in v2.0** · both apps.
- **Why:** Robin, 2026-11-11: "Also on summary rows please (next to or better: before the account logos?)".
- **What:** a person (Personal) or briefcase (Work) glyph, neutral ink, before the provider mark on every Summary row,
  full (14 dp + 4) and one-line (12 dp + 4, between the rank disc and the name); the column leaves every row at once
  when a name would fall under its floor; the share snapshot draws it only while its rows carry both tags. The rule
  is in BEHAVIOR-MOBILE §6; it comes with CCRM-110 (Account Tags)'s Personal/Work-only model (no empty slot).
  Android builds it in Step A4, iOS in Step I4.

### CCRM-116 · Inner Panes — the iPhone Duo's inner screen gets a Usage | Pace layout of its own
- **Status:** **Built 2026-11-13** (iOS; in v2.0 on Robin's word of 2026-11-13) · checked on the iPhone Duo simulator (cover; inner wide and tall, flat and half open) and an iPad Pro 11" simulator (portrait, landscape); captures `design/research/2026-11-13-ccrm116/`; spec `spec/mobile/surfaces/app.md` "Inner panes" · **checked on the iPad Pro, 2026-11-13 (RUNBOOK.md:1282-1285); real-device check on a Duo not recorded** (the Duo's scroll position across a fold; the real fold region) · closes CCBG-90 (Inner Portrait Stretch) and CCBG-86 (Rail Marks Alike) · wireframe approved 2026-11-12 (`design/2026-11-12-iphone-duo-inner-screen.html`)
- **Build notes (2026-11-13):** the reserved division region measured **40 pt** (margins included) on the Duo simulator,
  wide and tall, not 32; the panes read it from the system. The rail-colour spike passed (the iOS 27 rail keeps an
  original-rendering icon's colour), so CCBG-86 is B + C — and on Robin's answer (2026-11-13) on the folded cover's rail
  too, not only the wide inner screen. The account-header glyph shipped on iOS; Android has no account header, so its
  match moved to CCRM-118 (Header Glyphs) on Robin's answers.
- **Judge (2026-11-13, one fresh Opus round, packet ccrm116-r1): concerns, no block.** Fixed: the phone page restored
  its row on every appearance (now once per view, and nothing is stored at the top); the pool tile could open on the
  inner screen (now folded, no tap); the rail tab's VoiceOver now says "Lab, Work account"; rail icons are cached.
  Left for the device pass: the fold-nudge reference (F2) and the scroll round trip across a real fold, three times.
- **Why:** Robin, 2026-11-12: use the inner screen and the half-open pose properly, as on the Galaxy Z Fold 7, not a bigger phone page.
- **What (approved):** one rule for the main page and History, no pt breakpoints: regular width → two panes, Usage and Pace;
  wider than tall side by side, taller than wide stacked; flat an even split, half open the divider on the fold; the same
  views in every pose, so a fold or a turn only moves frames. Tall: the title moves into the top bar (28 pt) and History
  stacks 5-hour over 7-day. Account tab: the tile splits into a Usage card and a Pace card; the fold toggle and chart-height
  setting apply only on the cover screen. Empty state: two groups, one per pane. Scroll position survives a fold by row id.
  iPad follows the same rule. The account page header gets the person / briefcase glyph before the provider mark (Android
  too, same build). CCBG-86: the wide inner screen's rail marks take the account's accent colour plus a small tag-glyph
  badge (B + C), after a spike that checks the iOS 27 rail keeps the colour; colour stripped → badge alone.
- **Not decided here:** the real reserved-region width (assumed 32 pt; measure in the build).

### CCRM-117 · Fold Panes — Android's Fold 7 gets Usage | Pace panes and a half-open pose
- **Status:** **Proposed, wireframe first** · Android · raised by Robin's question on CCRM-116 (Inner Panes), 2026-11-12 · after v2.0
- **Why:** Android reads no folding feature today; the Fold 7's inner screen is a MEDIUM-width page (≈ 750 dp).
- **What:** the same rule in dp for the 7.6″ inner screen and the half-open (tabletop) pose, with a wireframe before any
  build. The account-header glyph of CCRM-116 goes to Android through CCRM-118 (Header Glyphs), not here.

### CCRM-118 · Header Glyphs — the Summary header and Android's account tabs speak in glyphs
- **Status:** **Built 2026-11-13** · iOS and Android · v2.0.
  - Wireframe approved 2026-11-13 (`design/2026-11-13-ccrm118-header-glyphs.html`, Robin, question by question).
  - The desktop session saw the frozen page first: no conflict. Desktop has a Summary with the filter and sort, and
    is drawing icon versions from these glyphs.
  - Rule: BEHAVIOR-MOBILE §6 "The control" and "Tag marks"; fixture `spec/mobile/fixtures/tags/cases.json` → `marks`
    (core `TagMarks`, Android `TagMarks`).
  - Spec: `spec/mobile/surfaces/app.md` "Header glyphs".
  - Captures: `design/research/2026-11-13-ccrm118/` (Android Fold 7 inner screen: All, History, Tag marks with
    Personal off; iPhone 17e: All, account, Settings).
  - Real-device check: **Android done on the Fold 7, 2026-11-13** (the badge on the cover's top tabs and the inner screen's tabs and History strip at real density; the filter and sort glyphs; Tag marks in all four on/off states; TalkBack on the note **not checked**, Robin skipped it). Pending on the iPad: the sidebar on hardware, VoiceOver on the filter. The iPhone More list is not reachable on an iPad.
  - Judge (one fresh Opus round, packet ccrm118-r1): concerns, no block; all three fixed in this commit.
    - TalkBack now reads the Tag marks note after the rows.
    - The iOS History strip's badge figure goes `sub` on an unselected tab, as on Android.
    - CCBG-86's status names the shared account icon.
- **Why:** Robin, 2026-11-13: the Summary's "Work" segment read as greyed out (none of his accounts is tagged Work, so the
  empty group is dimmed by design), and glyphs read better than words; Android has no account header for CCRM-116's
  tag glyph.
- **Decided so far:** the filter is "All" (word, no count) · person N · briefcase N (glyphs, the words kept for TalkBack
  / VoiceOver); an empty group stays full ink with its 0, and a tap shows today's 3 s note (E1, no shared rule change);
  the closed sort button is always the current order's glyph (drag handle · ring 20 % · timer · ring 85 %), the words
  only in the menu, custom glyphs on both platforms; Android's account tabs (History's strip too) show the badged mark
  (provider mark in the accent with a person / briefcase badge, as iOS's rail) + the name.
- **Decided 2026-11-13 (after the pages above):** one account icon on every account tab — the provider mark in the
  account's accent with the person / briefcase badge as built on the Duo rail (B0; the tag stays never a colour) — on
  the iPhone tab bar and More list, the iPad sidebar, the Duo rails and tall bar, Android's main and History strips,
  iOS's History strip and account header; iPad portrait's top bar stays names only. The spike passed: the iPhone 17e
  tab bar and the iPad sidebar keep the icon's colour, light and dark (`design/research/2026-11-13-ccrm118/`). A new
  Appearance setting "Tag marks" (after Summary order, two or more accounts) turns the Personal and Work marks on or off,
  both on by default, everywhere the tag shows as a mark (tab icons, Summary rows, the iOS header, the snapshot), not
  the Settings chip or the filter; a hidden mark leaves a blank slot in a mixed list and a plain mark stays top-left.
  Android keeps its account tabs at the top with swipe (`design/2026-11-13-android-account-switcher.html`, Fable's
  review against Material 3); any Usage · History · Settings bottom bar is a later item, only if beta testers ask.
  Pages: `design/2026-11-13-tag-glyph-android-and-filter.html`, `-summary-header-glyphs.html`,
  `-tag-badge-styles.html`, `-tab-icon-tag-dot.html`, `-ccrm118-header-glyphs.html` (the one to build).

## v2.1 beta feedback — Robin's batch · **filed 2026-11-29**

**Why:** Robin's own feedback on the v2.0 beta (GitHub APK 27, TestFlight 2.0 (3)), five items on 2026-11-29. The
coordinator session files and wireframes; Product-account workers (one per platform step) build and test. Mobile only: desktop may
follow later on Robin's word (2026-11-29, "keep it on mobile side and later if it's good I'll do it on desktop").
The fifth item (iOS home widgets not refreshing) is CCBG-109 (Widget Refresh Stall). Every item below changes what
the user sees, so each waits for an approved wireframe (CLAUDE.md §2).

**Decisions for the build (2026-11-29; the wireframe's rev C page and Review record are the layout source):**
- Status-bar icon: always the top account shown; the "Status-bar icon shows" setting is removed (Robin: "just show the first account for simplicity sake as that's how desktop apps work").
- CCRM-122 (Third Account) is now group-based (Robin): the notification and the iOS Live Activity pick **All · Personal · Work** plus **How many 1 · 2 · 3**, ranked by **the Summary order** (Robin: "Follow Summary order"), so a usage-based order reorders them live. First/Second/Third pickers are gone. Own stored key per surface (Android `pinnedGroup`, iOS `liveActivityGroup`); count defaults, per platform: **Android** 2 if a Second was set and still exists, else 1; **iOS** 1 only if exactly one account was picked in v2.0, else 2 (an install that never picked showed two rows; settled once at the first launch of the build, an install with no account counting as fresh); fresh installs 1 on both; old picks not carried.
- The count limits both views: collapsed shows min(count, 2) rows with only #1's 5h ring; expanded min(count, 3) (Astra delta 4).
- Empty group: the group applies only while the group chips are shown, i.e. with two or more signed-in accounts (seat's call, 2026-11-29); with one account the stored group is ignored (kept, not rewritten) and the notification shows that account in the single layout, so an empty group only happens with 2+ accounts, where "Choose group" reaches visible chips. Then the notification shows "No Work accounts" with a labelled **Choose group** action that opens the notification group setting; the body tap keeps its target (Astra delta 2). iOS ends the Live Activity and starts it again the next time Cooldown runs once the group has accounts (Astra delta 3; test two accounts → empty group → a matching account again).
- Large fonts: no text cap; the condition strip never drops; sub lines yield Third's, then Second's, then First's, each with its ring time line (CCBG-112 (Ring Box Squeeze); a ringed header is never shorter than its 44 dp ring); then gaps to 4 dp.
- iOS Live Activity: three compact rows, 44 × 44 pt ring targets, 146 of 160 pt.
- CCRM-124 (Tap to All): a multi-account tap opens the Summary with **All selected** for that visit (the remembered filter is not rewritten); a 5h ring opens that account **in Cooldown**. **"Tapping a number opens" is removed** (Robin 2026-11-29: "drop it and make that on tap it opens only Cooldown"): every notification tap, single-account included, opens Cooldown; the manifest `<queries>` for the three provider packages and `Provider.appPackage`'s tap use go.
- Disputed, kept: the status-bar icon's account accent shows whose number it is (Astra said Android strips it; on the Fold 7 the colour survives in the status bar, only the QS tile strips it).

### CCRM-121 · No 5h Hidden — a plan with no 5-hour window shows no 5h anywhere
- **Status:** **Built** on Android and iOS (2026-11-29; device pass pending) · approved rev C 2026-11-29 (Robin: "rev C is approved") · wireframe `design/2026-11-29-beta-feedback-wireframes.html` (Fable drew A–C; Astra reviewed A: concerns, all five adopted or superseded; delta on C: concerns, three adopted, one disputed) · mobile only · **Android built 2026-11-29, `80fc647`**: Duet collapsed slot (Second keeps its ring until CCRM-122 (Third Account)), TalkBack copy, account tile, Summary row, Summary snapshot, Headline sheet, Reset pings, Countdown config · **iOS built 2026-11-29, `2948585` + `64bb67a`** (§1's iOS CHANGE rows: tile, Summary row, snapshot row, Overview T1–T3 and Mini, Live Activity rows, Headline section, 5h reset-alert row; row 10 needed nothing — the native sidebar has no ring; captures `design/research/2026-11-29-ccrm121/ios/`; build-check follow-up: "no 5h" is the plan's known capability — the reading's windows, else the last reading's stored `AccountState.hasFiveHour` — on every surface, so a known no-5h account stays ringless with no reading and a never-read one keeps its ring; the Summary row's inset is derived at layout time; device check pending)
- **Why:** Robin: "If 5h limit is not applicable, can we pls hide it everywhere than just showing a big X? … No
  exceptions." Today a no-5h account keeps the slot as a track with a cross (shape grammar, CCRM-103 (Hybrid
  Notification) B1) on the Duet's collapsed ring, and dims/omits it unevenly elsewhere.
- **What:** remove the slot, not just the cross, and let the layout close up: the always-on notification (single,
  Duet, status-bar glyph), the app's cards and Summary rows, the share cards, every Android and iOS widget face, the iOS
  lock-screen faces and the Live Activity rows, and any 5h-only setting or alert row for that account. The wireframe
  lists every surface and its no-5h layout.

### CCRM-122 · Third Account — a third account in the expanded notification; one 5h ring collapsed
- **Status:** **Built** on Android and iOS (2026-11-29; device pass pending) · approved rev C 2026-11-29 (Robin: "rev C is approved") · wireframe `design/2026-11-29-beta-feedback-wireframes.html` (Fable drew A–C; Astra reviewed A: concerns, all five adopted or superseded; delta on C: concerns, three adopted, one disputed) · Android notification; iOS Live Activity · **Android built 2026-11-29, `01cc29a` + `1636453` + `1800c20`**: group chips All · Personal · Work (own key `pinnedGroup`), the order line with "Change", How many 1 · 2 · 3 (`pinnedCount`, default 2 where v2.0's Second still resolves, else 1); ranked by the Summary's own `SummaryRank` code; collapsed two rows with First's ring only (chrome 98 / 50), expanded up to three headers (gaps 6 / 8 / 0) with the large-font yield order; status-bar icon always First; the empty group's "No Work accounts" with a "Choose group" action. Not built: the two suggested caption lines (§2a, green dashed); not done: emulator captures (no emulator or AVD on the build machine) and the required One UI large font / display size device check · **iOS built 2026-11-29, `6677881` + `08ba227` + `76b5686`** (§2d, §2e: Settings › Lock Screen's "Shows" picks replaced by Accounts All · Personal · Work, Order naming the Summary order with a way to Appearance, How many 1 · 2 · 3 — stored `liveActivityGroup` / `liveActivityCount`, count default 2 where two v2.0 picks are stored else 1, picks not carried; the group's accounts ranked by the Summary's own `SummaryRank.ordered` (CooldownCore `LockScreenPick`, `Face.rankEntry` shared with the Summary), re-ranked on every update; three compact rows, 146 of 160 pt; an empty group ends the Live Activity and it starts again once the group has accounts; the Summary order's caption "Also the order of the Lock Screen panel."; captures `design/research/2026-11-29-ccrm122/ios/`; device pass pending — row-boundary taps, the Live Activity ending and restarting, the dimmed segment in a Form row)
- **Why:** Robin: a third account "but it shows only on expanded view of the notification"; and "in collapse dual
  account view, only show the 5h ring of the first one", since the second's ring is one expand away.
- **What:** Android: a "Third · optional" account choice under Second; the expanded Duet gains a third header block
  (budget: ~140 dp used of the ~256 dp cap, a header is ~60); the collapsed view keeps two rows and only First's ring
  (Second's ring slot goes). iOS: the lock-screen Live Activity shows **three compact rows** inside the 160 pt cap
  (Robin 2026-11-29, over keeping two). Open in the wireframe: the status-bar "Whichever is higher" and the Dynamic
  Island with three.

### CCRM-123 · Widget Group Filter — an all-accounts widget picks All, Personal or Work
- **Status:** **Built** on Android and iOS (2026-11-29; device pass pending) · approved rev C 2026-11-29 (Robin: "rev C is approved") · wireframe `design/2026-11-29-beta-feedback-wireframes.html` (Fable drew A–C; Astra reviewed A: concerns, all five adopted or superseded; delta on C: concerns, three adopted, one disputed) · Android Strip, iOS Overview · **Android built 2026-11-29, `d71d0a6` + `446a164`**: the Strip config's "ACCOUNTS" row (All · Personal · Work chips, tag glyphs, chosen filled with ink, an empty group dimmed with the 3 s note), stored as `w<id>.group` (absent = All, so placed Strips are unchanged); the face filters before the four and "+N", draws the group glyph top-start and "Work · as of …" on 4×2, TalkBack "Work accounts"; an emptied group is the message "No Work accounts · tag one in Cooldown" (tap: Settings › Accounts), never All; glyphs and empty-group views set both ways on every render (reapply residue, as CCBG-83 (Duet Reapply Residue)); Robolectric captures `design/research/2026-11-29-ccrm123/android/` (no capture of the config screen; device check pending) · on widgets the group applies whatever the account count, unlike the notification and Live Activity (the widget's own config always shows the chips) · **iOS built 2026-11-29, `04931dc`** (§3c: the Overview is an `AppIntentConfiguration`, kind still `Overview` so placed widgets stay and read as All; one parameter Accounts — All (default) · Personal · Work, an entity so an untagged group says "No accounts yet"; the filter runs before the grid plan, a group of one on Medium is the Strip; the 10 pt group glyph in the container background, 11 pt from the top-leading corner, only when filtered; an emptied group shows "No Work accounts · Tag one in Cooldown", no fall back to All, and its tap opens Settings (`cooldown://settings/accounts`); captures `design/research/2026-11-29-ccrm123/ios/`; the edit sheet is system-drawn and not rendered; device pass pending — placed Overviews surviving the update, the sheet's subtitle and glyphs, the glyph inside the margin on iPhone and iPad)
- **Why:** Robin: "When selecting the widget with all accounts, give option to choose All or Personal or Work."
- **What:** Android: a filter row in the Strip's config activity. iOS: the Overview becomes configurable (it is static
  today). Uses CCRM-110 (Account Tags)'s groups; an empty group's state is decided in the wireframe.

### CCRM-124 · Tap to All — a multi-account notification opens the All tab; a 5h ring opens its account
- **Status:** **Built** on Android and iOS (2026-11-29; device pass pending) · approved rev C 2026-11-29 (Robin: "rev C is approved") · wireframe `design/2026-11-29-beta-feedback-wireframes.html` (Fable drew A–C; Astra reviewed A: concerns, all five adopted or superseded; delta on C: concerns, three adopted, one disputed) · Android notification (Duet and three); iOS Live Activity · **Android built 2026-11-29, `01cc29a` + `1636453` + `1800c20`**: anywhere opens the All tab with All selected for that visit (`summaryFilter` not rewritten); each 5h ring (48 × 52 dp collapsed, ≥ 48 × 60 dp expanded) opens the account drawn on it in Cooldown; "Tapping a number opens", its note, the manifest `<queries>` provider packages and `Provider.appPackage` removed — every tap opens Cooldown; Refresh refreshes every account · **iOS built 2026-11-29, `6677881` + `08ba227` + `76b5686`** (§4b: with two or three rows each ring is a `Link` to its account — 44 × 52 pt, 44 × 44 pt in the compact rows — and the rest of the panel opens `cooldown://summary`, the All tab with All selected for that visit, `summaryFilter` not rewritten; one row unchanged; Dynamic Island compact and minimal → All, expanded ring → First; device pass pending)
- **Why:** Robin: "tapping should take to the All tab unless I tap on the 5h rings which means I want to go to that
  specific account."
- **What:** replaces the Duet tap targets (notification.md §2.5: each row opens its own account). Anywhere but a ring
  opens the All tab (Summary, last filter); a ring opens that account, by "Tapping a number opens". iOS: `Link` per
  ring in the lock-screen Live Activity; the Dynamic Island's compact view has one target. The single-account
  notification is unchanged.

## Next — small, high value, ready to build

### CCRM-66 · Play Store Launch — a public Google Play listing beside the GitHub releases
- **Status:** **Prepared, not submitted — hold lifted 2026-12-04.** Reopened 2026-11-10 by Robin; since
  2026-11-17 Play is on **EAM360's organisation developer account**, with **no closed test** (an organisation
  account has none; `release/play/CONSOLE-STEPS.md:7-12`, `release/play/CHECKLIST.md:3`, RUNBOOK.md Step 8 Log
  2026-11-18). Release 26 (2.0) is prepared in the Console and was never submitted; it is stale, so the store
  release is to be prepared from build 28 or later. The hold on submission (2026-11-18, "Ask providers first")
  was lifted by Robin on 2026-12-04 (ROADMAP "Plan of record" decision and step 2). iOS stays on TestFlight
  (EAM360 publishes). Prepared in `release/play/`:
  `CONSOLE-STEPS.md` (Robin's ordered Console checklist with the dated policy check),
  `V2.0-ASSET-CHECK.md`; `CLOSED-TEST-PLAN.md` and `TESTER-INVITE.md` are retired. The reopening condition
  below was not met (no sanctioned provider route); **Robin accepted that risk on 2026-11-10**
  ("Proceed, risk accepted"), recorded in `CLOSED-TEST-PLAN.md` § Risks. **Reviewer access,
  decided by Robin 2026-11-10: "Port sample mode"** — the Android app gets the iOS sample-data mode,
  built with the v2.0 feedback items (item 9, wireframe first), and Play's App access answer is
  "Try with sample data" (`CONSOLE-STEPS.md` step 12). Earlier history follows.
  **2026-09-16 — Dropped, by Robin.** Not deferred — dropped. The ID stays filed and
  is never reused, per CLAUDE.md.
  **2026-09-27 — readiness split out.** Robin asked for v1.9 to make the app Play-*ready*. That is
  CCRM-86 (Play Readiness) and CCRM-87–91. v1.9 goes as far as a Console account and the
  internal-testing track (Robin's Q1). The *launch* stays here: it is gated on the provider check
  and it is Robin's decision. The reopening condition below is unchanged.
  **2026-11-04 — Play work deferred past v2.0, by Robin.** His words: "Till v2.0, let's focus on
  getting the app out to everyone via the Cooldown repo and TestFlight. After v2.0 is published,
  let's work to get our apps in the public GooglePlay and Apple App Store (and not now in v1.9 or
  v2.0)." So v1.9 ships as a GitHub release (APK) only: RUNBOOK Step 9 (Play Console, Q4) is out of
  scope and Step 8 no longer builds the AAB. The `play` flavor stays in the tree and in CI.
- **Why it was dropped:** Step 1's research (`design/research/2026-09-16-permission-emails.md`)
  established that Anthropic's own
  [legal and compliance page](https://code.claude.com/docs/en/legal-and-compliance) already
  prohibits what Cooldown's Claude path does — third-party apps may not offer Claude.ai login,
  and developers may not collect or store Claude.ai session tokens, with no read-only carve-out
  — and that Anthropic has enforced this server-side since April 2026. A Play listing would put
  the app in front of exactly the people who enforce it, and Convention 7 would have made a
  written refusal binding on the Claude side.
  Robin's judgement, stated 2026-09-16: **the app existing on GitHub is what matters; Play was a
  convenience, not a requirement.** Asking for permission would have converted today's ambiguity
  into a documented refusal while protecting nothing — a refusal creates no takedown right over
  the repo, and technical enforcement is available to Anthropic whether or not anyone asks. So
  the permission emails were never sent and the listing is off the table.
- **What was kept from the arc:** CCRM-68 (Honest Agent) — dropping the borrowed
  `claude-code/<version>` User-Agent, which was worth doing on its own merits and shipped in
  v1.7. The drafted emails stay in `design/research/2026-09-16-permission-emails.md` as the
  record of the reasoning, unsent.
- **What would reopen this:** Anthropic publishing a sanctioned route for a user reading their
  own usage (a registerable client, or a documented endpoint). Not a change of mind about the
  risk — a change in the facts.
- **Why:** sideloading reaches colleagues; a listing reaches everyone else, and it is the
  precondition for deciding CCRM-7 (iOS) on evidence rather than guesswork. The app is MIT
  and already carries the "Unofficial" notice, but open source settles neither of the two
  things that decide whether a listing survives: trademark (marks stay inside the app as
  nominative identifiers, never in the icon, title or feature graphic) and **authorisation**
  — the app signs in with Anthropic's Claude Code OAuth client id and OpenAI's Codex CLI
  client id, copied from their open-source CLIs. A public listing makes that visible, so we
  ask first and keep the record; a written objection removes that provider from the Play
  flavor or stops the arc (runbook Convention 7).
- **What changes in the code** (assessment 2026-09-11, from the manifest, gradle and README):
  1. `QUERY_ALL_PACKAGES` goes; a scoped `<queries>` for https `ACTION_VIEW` replaces it (the
     manifest comment already predicted this; Play rejects the permission without an approved
     use case). The browser picker (CCRM-46 (Picker Icons)) may under-report on some skins.
  2. Two product flavors, `github` and `play`, same `applicationId`. The Play flavor has no
     "Check for updates" row and no `releases/latest` link (Play forbids out-of-store update
     paths; the app never downloads an APK, but the row should not exist there). Visible
     Settings change → wireframe.
  3. The About card carries the Unofficial disclaimer in-app, both flavors → wireframe.
  4. `bundlePlayRelease` produces an AAB; `assembleGithubRelease` keeps producing the APK.
  5. **Signing:** the existing `ccooldown-release.jks` key is uploaded as the Play app-signing
     key (PEPK, "use an existing key"), so one signer covers both channels and users can move
     between them without losing accounts or history. A Play-generated key would make the two
     channels mutually non-updatable. One-way choice at the console.
  6. A privacy policy URL (GitHub Pages) and a Data safety form: tokens on-device in the
     Keystore, traffic only to the signed-in provider's endpoints, nothing to us, no SDKs.
  7. Package name `com.robin.claudeusage` stays — it shows in the store URL and cannot change
     without a new listing and broken updates.
- **Already fine:** targetSdk 36, minSdk 31, INTERNET + POST_NOTIFICATIONS only, no foreground
  service, WorkManager polling, encrypted credential storage, no analytics.
- **Console facts to plan around:** personal developer accounts must run a closed test with 20
  opted-in testers for 14 continuous days before production (**12 testers since Dec 2024**, read
  2026-11-10; see `release/play/CONSOLE-STEPS.md` § Policy check); the developer name and country
  are public on the listing; the title "Cooldown" has to be checked for availability.
- **Sequencing:** v1.7 (CCRM-65 (Accounts Redesign) and the open fixes) ships as the last
  GitHub-only release first, so the flavor work is the only thing in the next diff.
- **Where it lands:** `AndroidManifest.xml`, `app/build.gradle.kts`, `data/UpdateGate.kt`,
  `data/UpdateCheck.kt`, `SettingsScreen.kt` (`AboutCard`, the More tab), `RELEASING.md`
  (second channel), `release/play/` (listing copy and assets), `docs/privacy.md`.

### CCRM-70 · Plan Fit — is this plan the right size, read off eight weeks of facts
- **Status:** **Shipped v1.7 (2026-09-25).** **Verified on the Fold 7, 2026-09-17** — the block reads "This plan fits how you use it. Between 25% and 75% most weeks · capped 2 times / 5h cap hit 12 times" on the Team Premium account, in the chip-toggle pane and the inner screen's side-by-side pane. Built 2026-09-16 (`b6d592a`, `b827dc5`).
- **Why:** what survived of the spend meter after every route to a dollar figure closed (CCRM-69
  (Window Dollars)). The useful question was never "how much of my plan did I use" — the main
  screen already shows the current window, so a second percentage is decoration. It is **"is this
  plan the right size"**, judged over weeks, which nothing else on the phone answers and which
  claude.ai and the ChatGPT app do not show at all: they report the current window only. The phone
  is the sole holder of the history.
- **No estimate anywhere.** No price table, no per-token rate, no hours anchor, no money line. The
  ROADMAP appendix ruling stands unreversed.
- **It never names a tier to move to.** Translating a percentage onto another tier needs a cap
  ratio Anthropic does not publish — the 5x/20x multipliers describe the session throttle, not the
  weekly cap, and Opus caps move differently again. So the block reads the plan the user is *on*;
  the user makes the tier call with the reading in hand.
- **Logic:** last **8 closed weekly windows** on the current plan, minimum **4** before it says
  anything; a week the phone slept through is absent and the copy says "recorded". Bands per week:
  *capped* = `hitLimit` or peak ≥ 100 on the pool **or any per-model weekly cap**; *heavy* 75–99;
  *middle* 25–74; *light* < 25. First matching rule wins — capped ≥ ⌈N/3⌉ or capped+heavy ≥ ⌈2N/3⌉
  → "This plan runs out on you."; **all peaks 0 → "No use recorded on this account."**; light ≥
  ⌈3N/4⌉ and capped = 0 → "You use a small part of this plan."; otherwise → "This plan fits how you
  use it." (**Order corrected 2026-09-16 during implementation.** The design listed the "small
  part" rule ahead of the idle one, which makes idle unreachable: a 0% week is always in the LIGHT
  band, so an all-idle account trivially clears light ≥ ⌈3N/4⌉ with capped = 0 and would have read
  "You use a small part of this plan". The idle test is the more specific condition and now runs
  first. Nothing else changes, and it is what the approved wireframe already drew.) A third line reports 5h cap hits when the account has a 5h window and the count is non-zero:
  someone at 40% weekly who hits the session throttle twice a day is under-tiered in a way the
  weekly figure hides.
- **Two forward-only `SessionLog.record` tags, to be added regardless of the UI decision** — cheap
  now, impossible to backfill: `pl`, the plan label and tier at the time of the record, so a plan
  change is visible in the data rather than guessed; and `mc`, the name of any per-model weekly cap
  that hit 100 in that window — without it a Max user whose pool reads 40% while Opus is capped is
  told he is under-using a plan he is locked out of. Untagged existing records are treated as the
  plan first observed after the update.
- **Never red.** The block uses no warning colour: it is a reading, not an alarm, and "runs out on
  you" in red is an accusation.
- **Where:** History screen only, in the 7-day pane above `WeeklyView` (~104dp). Not the main
  screen — the reading changes once a week and informs a decision made twice a year, so above the
  fold it would be decoration on a screen CCRM-25 (Card Layout) already calls too long.
- **Failure modes covered:** holiday fortnight, single crunch week, plan change mid-history, account
  added days ago, phone off for a week, CCRM-14 (Clear History) wiping the log, Free plan (no
  weekly pane, block absent), plan unknown, ChatGPT's weekly-only shape (no 5h line ever).

### CCRM-71 · Account Order — drag accounts into the order you want
- **Status:** **Shipped v1.7 (2026-09-25).** **Verified on the Fold 7, 2026-09-17** — the Reorder sheet lists the three accounts with marks, plan chips and handles. Built 2026-09-16 (`b6d592a`). The index-keyed tab trap named below was real and is fixed: Main and History now store `profile.key`.
- **Why:** Robin asked to move accounts up and down. Order today is insertion order with no way to
  change it, and it drives the tab strip on Main and History plus the Accounts card in Settings.
- **A bottom sheet, not per-card menu items — a reversal, and the Fold 7 is the reason.** The first
  design put `Move up` / `Move down` in each card's ⋮ menu. On the inner screen `SettingsScreen`
  lays the cards out alternating left/right by index, so "move up" on card 2 sends it to the
  *top-right*: every move is a diagonal hop and "up" is a lie. The account order is **linear** — it
  is the tab order — and a single-column sheet shows that truth directly on both screens. The ⋮
  menu was the best *cheap* interaction, not the best one.
- **Interaction:** a `Reorder` text button beside `+ Add account` at the end of the list (list-level
  actions together, in thumb territory), hidden with one account. The sheet has 56dp rows —
  status dot, provider mark, label, plan chip, drag handle in a 48dp target — dragged **from the
  handle only**, so swiping the sheet shut cannot lift a row. Live: every drop applies immediately
  and the cards behind the scrim reorder as confirmation; `Done` only dismisses. No confirm, no
  undo toast; dragging back is the undo. TalkBack gets `Move up` / `Move down` custom actions,
  which are correct here because the sheet genuinely is one column.
- **Safe by construction:** everything else keys off stable identity, not position — the pinned
  First/Second halves and the status-ring choice resolve by key, notification IDs and alarm request
  codes use `Profile.slot` (allocated once, never reused), accents are keyed per account.
- **The one real trap:** Main and History must key the selected tab on `profile.key`, **not on an
  index**, or a reorder silently changes which account the user is looking at.
- **Side-effects, judged too minor to surface in the UI and recorded here instead:** the
  notification panel's overflow fault-strips follow registry order (`notify/Conditions.kt:80-94`),
  as does app-shortcut order, and `registry.first()` is the fallback for an unresolved key.
- **Where:** `data/ProfileRegistry.kt` (a pure `Companion.move(state, key, toIndex)` beside
  `rename`/`remove`, bumping `rev`), `SettingsScreen.kt` (the button and the sheet), `MainActivity.kt`
  and the History screen (tab selection by key).

### CCRM-69 · Window Dollars — read the dollar fields Anthropic already sends
- **Status:** **Closed, not viable — confirmed on Robin's own account 2026-09-16.** The probe was
  run on his live Team Standard account and both windows answered
  `"limit_dollars":null,"used_dollars":null,"remaining_dollars":null`, exactly as the public record
  predicted. The lead below was researched the same day it was filed and did not survive.
- **Worth more than the dead fields — the payload has grown since 2026-07-27.** The same probe
  captured `locked_reason` on every window, a **`seven_day_breakdown`** key (null, but *named* — a
  per-model breakdown may be coming), and a row of codenamed slots: `seven_day_oauth_apps`,
  `seven_day_cowork`, `seven_day_omelette`, `nimbus_quill` (which carries a real window shape),
  `cinder_cove`, `copper_kite`, `harbor_lantern`, `amber_ladder`, `juniper_tide`, `cedar_ember`.
  Saved as `app/src/test/resources/claude-usage-2026-09.json` with a parser test, so this growth
  cannot silently derail the parse. **`seven_day_breakdown` is the one to watch.** Kept filed, per CLAUDE.md, because the ID is never reused and the negative
  result is worth more than the idea was.
- **The finding that closed it:** `limit_dollars` / `used_dollars` / `remaining_dollars` have
  **never been observed non-null by anyone, on any plan.** Five independent open-source clients
  that parse this exact endpoint — `jens-duttke/usage-monitor-for-claude`, `cortexkit/anthropic-auth`,
  `2lab-ai/llmux`, `uwuclxdy/clauth`, `CrocSwap/claude-meter` — show null across captures from
  April to September 2026 and at least nine distinct real accounts, **including a Team seat with
  extra usage enabled and exhausted**. `clauth`'s source states it plainly: *"The wire shape is
  undetermined (Claude Code's own client ignores these) … Empty on every current account."*
  `claude-meter` dates the fields' appearance to around 2026-04-30 and records them as "null for
  subscription users". Anthropic has never documented them. Robin's own hypothesis — that they are
  the credits spent above the plan limit — is also ruled out, structurally: that money is already
  reported in the same payload under `spend` and `extra_usage`, which do populate. These three are
  a schema slot Anthropic has not wired up.
- **Also checked, and decisive for the wider goal:** ClaudeCodeUsage/ClaudeCodeUsage (a VS Code
  extension, MIT, actively maintained) is where Robin saw dollar figures. It computes them in
  `src/pricing.ts` from a hardcoded per-token rate table multiplied by token counts read out of
  `~/.claude/projects/**/*.jsonl` — Claude Code's own local conversation logs. Its own README calls
  them estimates. It calls this same OAuth usage endpoint for the percentages, exactly as we do,
  and its response types do not model the three dollar fields at all. So the dollars in that tool
  are local-log arithmetic, not an Anthropic figure, and they cannot be reproduced on a phone.
- **Why this exists:** Robin asked for a spend meter showing what his plan usage would have cost
  on the API, having seen dollar figures in Claude Code. The CLI can do that because it *made*
  the requests — it holds the token counts and prices them locally. A phone never sees a request,
  only a percentage, so a priced estimate would have to multiply a published hours-per-week
  anchor by an invented tokens-per-hour constant: roughly ±2x, three guesses deep. He was right to
  baulk at that.
- **The lead:** Anthropic's own payload already carries `limit_dollars`, `used_dollars` and
  `remaining_dollars` on both `five_hour` and `seven_day`. They are **not read anywhere** in this
  app, and they were `null` in the only captured payload we have — `UsageParserTest.realPayload`,
  **captured 2026-07-27**. Anthropic built those fields for something. If they are populated now,
  this feature is a parser change and a card, with no estimate, no anchor table, no per-hour rate
  and no appendix reversal — the real figure, the way Claude Code shows it.
- **The measurement, still worth 30 seconds:** Settings → More → About → tap the version line seven
  times → Debug → Endpoint probe, host `api.anthropic.com`, path `/api/oauth/usage`, on a paid
  account. The public record says it will be null; only Robin's own account settles his own account.
  Record the result and the date here.
- **If populated:** parse the three fields in `Models.kt` `windowFrom()` (which currently pulls
  only `utilization` and `resets_at`), carry them on the window model, and design a card around a
  fact. `HistoryStore` should start persisting them so a dollars-over-time view becomes possible.
- **If still null:** the priced estimate is not built. Fall back to CCRM-70 (Plan Value) —
  arithmetic on `SessionLog`'s year of weekly peaks against the plan price — or to nothing. The
  appendix ruling at the end of this file stands unreversed, and the hours-vs-messages problem
  that made Robin baulk disappears with it.
- **Scope, decided 2026-09-16:** **Claude only for now.** ChatGPT is looked at later, based on how
  this goes. OpenAI publishes its limits in messages rather than hours and its payload has no
  per-window dollar field at all, so it would need a second anchor and a second rate — exactly the
  complexity that made this feel not worth building.
- **Where:** `data/Models.kt` (`windowFrom`, the `Window` model), `data/HistoryStore.kt`,
  `SettingsScreen.kt` if a card follows. Design argument and the estimate fallback:
  `design/research/2026-09-16-spend-meter-ideation.md`.

### CCRM-68 · Honest Agent — stop borrowing the Claude Code User-Agent
- **Status:** **Shipped v1.7 (2026-09-25).** **Shipped and verified on the Fold 7, 2026-09-16.** With the honest
  `Cooldown/<version> (Android)` User-Agent the Claude accounts polled normally — live 4% session
  and 42% weekly readings, charts populated, no 429 and no throttling of any kind. **The
  "aggressively rate-limited bucket" claim is now not merely untested but contradicted**: the
  request is served fine without the CLI's name. The permission emails it was meant to precede were
  never sent, since CCRM-66 (Play Store Launch) was dropped — but the change stands on its own.
- **Why:** `ApiClient.USER_AGENT` is `claude-code/2.1.214`, sent on every call to
  `api.anthropic.com/api/oauth/usage`. README.md:37-45 calls this impersonating the official CLI,
  and it is the single hardest thing in the repo to defend to Anthropic or to a store reviewer.
  It is also a one-line change. See `design/research/2026-09-16-permission-emails.md`.
- **The stated justification has never been tested.** README.md claims that without the CLI's
  identity "the request is routed to an aggressively rate-limited bucket". That sentence entered
  the repo in the initial commit as received wisdom; no alternate-User-Agent probe against
  `/api/oauth/usage` exists anywhere in git history, ROADMAP.md, BUGS.md or `design/research/`.
  What *was* measured is two **different** endpoints: the token endpoint at `platform.claude.com`
  (a real WAF gate, in the opposite direction — `ApiClient.kt:180-188`, verified 2026-07-20) and
  `/v1/messages` (probed across four User-Agents, no gate at all — ROADMAP.md CCRM-17 (Window
  Pings)). So the change costs an unverified assumption, not a proven mitigation.
- **How:** swap `USER_AGENT` to the honest `Cooldown/<version> (Android)` string the ChatGPT path
  already sends, then **watch real polls for a day or two** — error rate, 429s, latency — before
  concluding anything. Either outcome is a win: no throttling and the last indefensible thing is
  gone, or throttling appears and we finally have the measurement that has been missing since the
  first commit, plus the option to revert knowingly.
- **Also:** correct README.md:37-45, which states the rate-limit claim with more confidence than
  the evidence supports, and drop "shared privately, not on any store" if that stops being true.
- **Where:** `data/ApiClient.kt` (`USER_AGENT`, and the comments at :14-17 and :131 that repeat
  the claim), `data/source/ClaudeSource.kt:13`, README.md.

### CCRM-67 · Pin Service — the always-on notification becomes a foreground service
- **Status:** **Shipped v1.7 (2026-09-25).** **Built and verified on the Fold 7, 2026-09-16.** `dumpsys` reports `PinnedService`
  `isForeground=true`, `types=0x40000000` (SPECIAL_USE), `startForegroundCount=1`, and the pin posts
  with `NO_CLEAR|FOREGROUND_SERVICE`. It stayed alive across an airplane-mode cycle. Ships in v1.7.
- **Why:** Fixes CCBG-28 (Pin Sinks) — the pin is currently user-dismissible (setOngoing ignored on targetSdk 34+), ranked below silent notifications, and stops refreshing when backgrounded because refreshes depend on WorkManager surviving Doze and OEM sleep. A foreground service earns a guaranteed shade position (foreground section, top), is genuinely persistent, and keeps a live process so refreshes no longer depend on WorkManager.
- **The service runs if and only if the pin is enabled,** and owns the poll cadence while it runs. WorkManager periodic polling stays as the backstop for when the pin is off, since alerts and reset pings still need polling then.
- **No visual change:** The notification layout — both the single and the CCRM-62 (Duet Notification) layouts — is untouched. This is why the change needed no wireframe under working-agreement rule 2.
- **FGS type decision, recorded as risk:** The foreground service type is `specialUse`, chosen over `dataSync`. `dataSync` is pre-approved at Play review but Android 15+ caps it at 6 hours per 24, after which the system kills the service and the pin dies until the app is reopened — which is the very bug being fixed, on a slower clock. `specialUse` has no runtime cap but requires a written justification in the Play Console that reviewers actually read. **Open risk against CCRM-66 (Play Store Launch):** if Play review pushes back, the plan is to fall back to `dataSync` plus a restart-on-cap watchdog. Record this decision here because it is a launch-blocking unknown.
- **Where:** `notify/PinnedService.kt` (new), `notify/PinnedBootReceiver.kt` (new — the boot restart, which hands off to a WorkManager one-shot because Android 15 bars a `specialUse` FGS from starting directly in a `BOOT_COMPLETED` receiver), `notify/PinnedNotification.kt` (the drawing split out into a `buildNotification` the service and `update` share; `update` keeps its signature, so its existing call sites are untouched), `AndroidManifest.xml` (the FGS permissions, the service declaration with `android:foregroundServiceType` and its `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`, and the boot receiver).

### CCRM-63 · Token Import Removal — one way to sign in to Claude, on the phone
- **Status:** Done (2026-09-11) — asked for by Robin the same day ("like ChatGPT, one way to sign
  in and that's on device"); seen on the Fold 7: the "Use a computer token instead" link is gone
  from every Claude card, signed-in and not.
- **What left:** the collapsible paste / Scan QR section under each Claude card and its "How do I
  get my token?" link; the in-app token guide screen (`TokenGuideScreen`, `Screen.GUIDE`, macOS /
  Windows / Linux tabs and QR one-liners); `UsageRepository.validateAndSave`,
  `CredentialStore.parsePasted` / `PastedToken` and the clipboard sanitiser; the ZXing barcode
  dependency (`com.journeyapps:zxing-android-embedded`, and with it the camera permission it
  merged in — the release APK is ~550 KB smaller). Docs: the three README backup `<details>`,
  the User Guide's section 3 (its page) and the token screenshots it used.
- **Why now:** "Sign in on this phone" has carried every account since v0.12 and CCRM-56 (Provider
  Identity) made it the front door; the paste path was the only place a desktop token — and the
  desktop's rotation problems (the "Token refresh failed (HTTP 429)" row in Troubleshooting) —
  could enter. It was also the only source of the Claude plan chip, which is why CCRM-64 (Claude
  Plan Tag) lands with it.
- **Kept:** the debug tail's Endpoint probe and raw-response viewer; `nativeSignIn` /
  `refreshExpiryEstimated` flags (existing installs that pasted a token years ago still read them).
- **Where:** `SettingsScreen.kt`, `MainActivity.kt`, `data/UsageRepository.kt`,
  `data/CredentialStore.kt`, `app/build.gradle.kts`, `README.md`, `release/USER-GUIDE.md`,
  `release/docs/src/guide.html`.

### CCRM-64 · Claude Plan Tag — Free / Pro / Max / Team Standard / Team Premium on the card
- **Status:** Done (2026-09-11) — seen on the Fold 7: "Free", "Team Standard", "Team Premium" beside
  the three Claude cards' Active chips, "Plus" on ChatGPT as before.
- **Why:** Robin asked why the ChatGPT card carries a Plus tag and the Claude cards nothing. The
  Claude plan used to come from a pasted desktop token's `subscriptionType`; a phone sign-in's
  token response has no plan field at all, so every account signed in since v0.12 had none.
- **What:** `ApiClient.fetchProfile` reads `/api/oauth/profile` (same headers as the usage call;
  probed 2026-09-11 for a Free, a Team Standard and a Team premium seat) and `ClaudePlan` (pure,
  `ClaudePlanTest`) reduces it: `organization_type` claude_free → **Free**, claude_pro → **Pro**,
  claude_max → **Max** (with the `rate_limit_tier` multiplier, "Max 5x"), claude_team → **Team
  Standard** for `seat_tier` team_standard, **Team Premium** for any other named seat (`team_tier_1`
  is what the premium seat reported), claude_enterprise → **Enterprise**; an unknown type shows its
  own name. `UsageRepository.refreshClaudePlan` runs after a successful fetch when the plan is
  unknown or a day old, and on the CCBG-27 (Free Plan 403) path. The multiplier is shown for Max
  only — a Team premium seat also reports a `_5x` tier and "Team Premium 5x" would read as a third
  plan.
- **Where:** `data/source/ClaudePlan.kt` (new), `data/ApiClient.kt`, `data/UsageRepository.kt`,
  `data/UsageCache.kt` (`planCheckedAt`), `SettingsScreen.kt` (`PlanChip` call).

### CCRM-39 · Ring Widget — small face, one window as a pace-marked ring
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) — every home-screen widget leaves in v1.6; placed widgets disappear when the update installs.
- **Status:** Done (2026-08-13) · verified on the Fold 7, 2026-08-19
- **Provenance:** the Mac's CCRM-18 [Desktop] small face + CCM-49 [Desktop] pace marks,
  via `ANDROID-WIDGET-HANDOVER.md`; wireframe approved 2026-08-13 (rev 2 — the stale
  pill overlays the ring's bottom edge) in `design/widget-wireframes.html`.
- **What:** 2×2 provider ("Ring" in the picker), one profile + one window from the
  config flow. Ring hero with everything inside it: profile caps-label (only when both
  profiles are signed in), truncated percent, compact countdown ("soon" under 5 min),
  exact reset clock. Pace marks per CCM-49: neutral tick at `elapsedPercent`, full-red
  segment from tick to fill tip gated by `percent > elapsed + PACE_DEAD_ZONE` — the
  identical comparison the chart wash makes, so the surfaces can't disagree.
- **Where:** `ui/RingGeometry.kt` (pure math, `RingGeometryTest`) + `ui/RingRenderer.kt`
  (bitmap painter) + `widget/RingWidget.kt` + `widget/WidgetFace.kt` (state table +
  copy, `WidgetFaceTest`). `RingRenderer` is the shared ring surface —
  `PinnedNotification.drawGauge` and `UsageIcon`'s ring should migrate onto it when next
  touched, which is the CCRM-3 (Unified Theming) phase-3 extraction done for rings.
- **Cadence:** redraw on every poll + a 15-minute redraw-only WorkManager tick
  (`WidgetRedrawWorker`, self-cancelling) + a one-shot redraw at the reset moment when
  it's <20 min out. No minute alarms — "soon" is what makes that honest.
- The Mac's `needsAppUpdate` state is deliberately omitted: Glance renders in the app
  process from the same APK, so snapshot-vs-binary skew can't happen here.

### CCRM-40 · Mini-Rings Widget — medium face, every window as battery-style rings
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) — every home-screen widget leaves in v1.6; placed widgets disappear when the update installs.
- **Status:** Done (2026-08-13) · verified on the Fold 7, 2026-08-19
- **Provenance/wireframe:** same record as CCRM-39 (Ring Widget).
- **What:** 4×2 provider ("Mini-rings"), one profile, ignores the configured window.
  Header (profile · "Updated Xm ago" · ↻), then payload-ordered columns — session,
  weekly, model caps — **capped at four** so the fixed windows always survive. Each
  ring carries its own tick: session against the 5-hour clock, weekly **and every
  model cap** against the 7-day clock — 41% reading calm next to 84% reading hot in
  one glance is the whole feature. No prose reset line; density is the point.
- **Where:** `widget/MiniRingsWidget.kt`, sharing `RingRenderer`/`WidgetFace`.

### CCRM-41 · Pace Widget — large face, the pace story with an on-face 5h/7d toggle
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) — every home-screen widget leaves in v1.6; placed widgets disappear when the update installs.
- **Status:** Done (2026-08-13) · verified on the Fold 7, 2026-08-19
- **Provenance/wireframe:** same record as CCRM-39 (Ring Widget). Supersedes
  CCRM-13 (Chart Widget), which stays as the historical sketch.
- **What:** 4×3 provider ("Pace chart"). Header window title + a segmented 5h/7d
  toggle **on the face itself** (`ToggleWindowAction` writes the same `w<id>.window`
  key the config screen writes — persists, beats the configured window by *being* it,
  and works with the app swiped away). Huge truncated percent; countdown + exact reset
  stacked right; the CCRM-12 (Trend Chart)/CCRM-20 (Wide Chart) chart as a bitmap;
  verdict sentence (amber when above pace; a refused projection prints why); footer
  freshness + ↻.
- **Extraction decision (CCRM-13's "solve it once"):** `widget/ChartBitmap.kt` shares
  the semantic layer by construction — `SparkGeometry` coordinates, `evenPacePercent` +
  `PACE_DEAD_ZONE` wash gate, `Palette.barColor` ladder, `Fmt` stamps — and declines
  pixel-level unification with `UsageSparkline`, whose text/gesture stack is
  Compose-bound (TextMeasurer, scrub, callout). What can drift is cosmetics; what
  can't drift is shared. Recorded here so it isn't re-litigated.

### CCRM-42 · App Icon — the reset-ring identity
- **Status:** Done (2026-08-13) · verified on the Fold 7, 2026-08-19
- **Provenance:** the Mac's CCM-42 [Desktop] icon; `AppIcon.svg` is the master.
  Preview approved 2026-08-13 (`design/icon-preview.html`, deleted after sign-off per
  the design-folder rule).
- **What:** adaptive icon — background = the dark `#242B38→#12161E` gradient
  (`ic_launcher_background.xml`), foreground = track + orange-gradient arc (260° from
  12 o'clock, round caps) at the Mac's ~68% optical weight in the 66dp safe zone,
  plus a dedicated monochrome layer (track 35% alpha, arc solid — "more solid = the
  live part" survives launcher tinting). About-screen `drawable/ic_launcher.xml`
  redrawn to match; the old terracotta `#D97757` icon background colour is retired
  (`values/colors.xml` deleted with it). Status-bar/QS glyphs unchanged — they're
  usage gauges, not the logo.

### CCRM-43 · Bar Pace Marks — pace marks on the bars, and three red toggles
- **2026-09-09:** Widget arm removed by CCRM-61 (Settings Diet); the in-app and notification red toggles merge into one in RUNBOOK.md Step 2.
- **Status:** Done and **verified on the Fold 7 outer screen, 2026-08-13**, dark theme,
  both accounts — including the red, which Work's 5-hour window crossed into during the
  pass. What was seen:
  - **Under pace / no mark:** tick at 97% hard against the bar's end and not clipped;
    credits unmarked; a window with no reset clock unmarked. Personal stayed below pace
    throughout and drew no red anywhere — the negative control.
  - **Dead zone:** 61% against 59% elapsed drew the tick alone, and the card's own
    sentence read "On even pace" beside it. The two can't disagree; they share the gate.
  - **Over pace:** at 66% against 61% elapsed (+5) the in-app bar drew red from the pace
    line to the fill's edge — straight vertical split, tick on the boundary, red covering
    the fill's rounded tip — while the card said "4 points above even pace" in amber and
    the chart washed. One verdict, three elements, no drift. The pinned notification
    (switched to Work for the sighting) showed the same at 68% on its 8 dp bar, so
    dropping the `fitXY` stretch worked.
  - **Rings:** the ring and mini-rings faces showed the red arc *beginning on the tick
    with no fill-coloured nub past its tip* — the D7 cap fix, which was invisible before
    this change and is now seen correct.
  - **Owed items closed 2026-08-19:** the light theme, the inner screen, and the three
    toggles flipped against a live red were all verified in the follow-up device pass.
    One thing that stays worth watching: on the 8 dp collapsed notification bar the
    tick is the least legible of the surfaces — present, but only just.
- **Provenance/wireframe:** the Mac's CCM-50 [Panel] bars + CCM-51 [Pace] toggle, via
  `ANDROID-PACE-BARS-HANDOVER.md` (which lives outside this repo — copy it in if this
  line should cite something durable). Wireframe rev B approved 2026-08-13 in
  `design/bar-pace-marks-wireframe.html`, **kept until the on-device pass** as the
  comparison target for it, then deleted per the design-folder rule.
- **What:** the neutral even-pace tick and the red over-pace segment — already shipped
  on the rings in CCRM-39 (Ring Widget) / CCRM-40 (Mini-Rings Widget) — on every bar
  surface: the in-app usage screen, both bar widgets, and the pinned notification
  (collapsed bar and expanded panel). Session measures against 5 hours; the 7-day
  window **and every per-model cap** against 7 days. Credits rows are never marked:
  money has no clock.
- **Geometry:** `ui/BarGeometry.kt`, pure and JVM-tested like `RingGeometry`, sharing
  the one `PACE_DEAD_ZONE` gate (`percent > elapsed + 3.0`, strict) with the chart wash,
  the pace sentence and the rings. `ui/BarRenderer.kt` paints it for the bitmap
  surfaces; the in-app bars draw the same numbers with a Compose overlay.
- **Two deliberate divergences from CCM-50** (decisions of 2026-08-13, worth sending
  back to the Mac repo): the segment has **no minimum width**, so it begins exactly on
  the pace line instead of being inflated to `h` and dragged back behind the tick; and
  the fill→red boundary is a **straight vertical edge**, not a capsule end — the red is
  clipped to the fill's own rounded rect, so it covers the fill's tip and meets the
  base colour on a hard line. `RingRenderer` gained a butt-capped trim pass so the
  rings obey the same rule; before it, their red bulged ~0.35×stroke behind the tick.
- **Also:** the collapsed notification bar stopped being `fitXY`-stretched from a
  `w = h × 80` render — at that aspect the tick squeezed to ~0.19 h and the new vertical
  boundary skewed. It now renders at the same nominal 340 dp the panel assumes.
- **Three toggles, not one** (decision of 2026-08-13, where the Mac ships a single
  control): Settings → Appearance, group "Show red past the pace mark", footnote "Off
  keeps the even-pace tick without the colour.", then **On widgets** / **In-app bars** /
  **Pinned notification**. All default ON, decoded tolerantly (absent → ON). The
  surfaces are read at very different distances, so the appetite for red differs per
  surface. Each gates *only* the red: the tick always draws, and the 80/90/100 severity
  ladder is untouched — this is about pace, not severity.
- **Where:** `ui/BarGeometry.kt`, `ui/BarRenderer.kt`, `ui/RingRenderer.kt`,
  `MainActivity.kt`, `SettingsScreen.kt`, `data/UsageCache.kt`,
  `notify/PinnedNotification.kt`, `widget/UsageWidget.kt`, `widget/BarWidget.kt`,
  `widget/RingWidget.kt`, `widget/MiniRingsWidget.kt`, `widget/FaceBits.kt`.
  Tests: `ui/BarGeometryTest.kt`. Fixtures: every wireframe state, both bar heights,
  the narrow 150 dp case and the red-off states in `DebugFacesActivity` — which also
  discharges the CCRM-15 (Above-Pace Verification) residual for bars.
- The notification's "gauge" style ring still has no pace mark: it predates
  `RingRenderer` and is the standing follow-up noted in `RingRenderer.kt`.

### CCRM-46 · Picker Icons — browser icons in the sign-in "Open with" dialog
- **Status:** Done and **verified on the Fold 7, 2026-08-18** (release-signed build —
  Brave and Samsung Internet rows drew their launcher icons). Wireframe approved
  2026-08-18 during the release-planning review; ID allocated retroactively the same day
  so the commit has a name.
- **What:** each row in the app's own browser picker (sign-in and the CCRM-26
  (Quick Links) usage-dashboard button) shows the browser's launcher icon at 32 dp
  before the label — recognition beats reading when several browsers are installed.
  A browser whose icon fails to load keeps a 32 dp spacer so labels stay aligned.
- **Where:** `SettingsScreen.kt` — `BrowserChoice` gains an `ImageBitmap?`, loaded in
  `installedBrowsers()` via a hand-rolled `Drawable.asIconBitmap()` (core-ktx's
  `toBitmap()` is not a declared dependency).

### CCRM-48 · Status-Bar Gauge — both windows, pace-marked, in the small icon
- **2026-09-09:** Partially superseded by CCRM-61 (Settings Diet) — the Pie half is removed; the Ring rails gauge stays.
- **Status:** Done and **verified on the Fold 7, 2026-08-21** (release-signed install
  over the live app; both rings, both pace cuts and the min-fill floor observed on the
  status bar and the QS tile, in both tint directions).
- **Provenance:** the Mac menu-bar gauge (CCooldownMac `GaugeRenderer.swift`
  `renderMulti`/`drawPaceMark`), ported to the always-on notification's status-bar
  icon. Wireframe `design/status-bar-gauge-wireframe.html`, rev B approved 2026-08-21
  with "make the rings as big as possible so the pace mark is clear on both windows".
- **What:** a new **Twin** status-bar icon style — both windows as concentric rings
  (7-day outer at 23/24 of the square, 5-hour inner at 14.5/24, 2.6 dp stroke), each
  carrying a pace mark, no numbers. The mark is the Mac's cleared-gap tick taken to
  its limit: the icon is a tinted alpha mask, so fill and tick are the same ink and a
  drawn tick would vanish on the fill — the mark is a slot **erased through** the
  band (PorterDuff.CLEAR) at `elapsedPercent`, with nothing redrawn inside. Fill past
  the cut = burning faster than even pace. The cut was also added to the existing
  Ring style; Pie / Battery / Number are untouched. The severity ladder cannot exist
  on this surface (the tint strips colour), so ≥100% is shape instead: a notch opens
  at 12 o'clock, making a closed ring read as closed rather than merely long. Honesty
  rules as everywhere: no reset clock → no cut (`RingGeometry.showTick`), no data →
  bare track, never a fake 0%.
- **Where:** `ui/UsageIcon.kt` (`TWIN`, `windowRing`, `eraseSlot`),
  `notify/PinnedNotification.kt` (`drawStatusIcon` now carries the elapsed/weekly
  values), `tile/UsageTileService.kt` (the QS tile shares the bitmap, so it follows
  the same style), `SettingsScreen.kt` (fifth chip; the four existing chips and the
  `ring` default are unchanged, so nobody's icon redraws without them choosing it).
- **Out of scope, deliberately:** the Mac's third per-model element (a later
  revision if wanted), and its "clock hand" variant — illegible at 11–14 dp.

### CCRM-49 · Glyph Legibility — one ring, in colour, at the size it is really drawn
- **2026-09-09:** Chooser superseded by CCRM-61 (Settings Diet) — Ring is the only status-bar glyph from v1.6.
- **Status:** Done and **verified on the Fold 7, 2026-08-21** — dark bar same day,
  light bar in the CCBG-13 (Light Status Bar) verification pass (light accent fill and
  the darker light-mode pace partner sampled exact).
- **Why:** CCRM-48 (Status-Bar Gauge) shipped and could not be read. The cause was a
  wrong assumption about the canvas, found by measuring: the bitmap is 24 dp but the
  status bar fits it into a **~15 dp slot, by width**, so it lands at ~14 dp. Two
  concentric rings therefore arrived as 13.5 dp and 8.5 dp with a 0.9 dp pace cut.
- **Two facts established by an on-device probe** (a 48 × 24 dp bitmap carrying a
  measuring frame, pure RGB stripes and an asymmetric ring), both of which overturned
  an assumption in CCRM-48:
  - **A wide bitmap buys nothing.** 48 × 24 dp rendered at 39 × 20 px = 14.9 × 7.6 dp:
    aspect honoured, same width as the square, half the height. The slot is
    width-constrained, so **square is optimal** and the Mac's side-by-side menu-bar
    layout does not port to Android at all.
  - **Colour survives in the status bar** — pure `#FF0000`/`#00FF00`/`#0000FF` were
    sampled back exactly — **but is stripped in the Quick Settings tile**, which
    flattens to one tint. CCRM-48's "the severity ladder cannot exist here" was true
    of the tile and false of the status bar.
- **What:** the status-bar icon is **one window, one ring, as large as the square
  allows** (22.4 dp across at a 4 dp stroke), with three deliberately different
  treatments: **used** in the severity colour (the very same `Palette.barColor` value
  the notification's gauge uses, so the two can never disagree), **remaining** in a
  mid neutral, and the **pace mark** as a cool `#5BC8FF` line — a hue chosen because
  it can never collide with the warm ladder, keeping the mark "where am I in the
  window" rather than "how bad is it".
- **Colour is an enhancement, never the carrier.** The mark is still a slot *erased*
  through the band, deliberately wider than the line it holds, so a surface that
  flattens the bitmap still shows a gap. `UsageIcon.draw` takes `fillArgb`: the
  notification passes a colour, the tile passes null and keeps the alpha-mask
  rendering. ≥100% keeps its 12 o'clock notch for the same reason.
- **The Twin style is withdrawn** — measured unreadable, and there is no point keeping
  a chip that loses to the default. `UsageCache.pinnedIconStyle()` migrates a stored
  `"twin"` back to `"ring"` so nobody lands on no selection.
- **Where:** `ui/UsageIcon.kt`, `notify/PinnedNotification.kt`,
  `tile/UsageTileService.kt`, `SettingsScreen.kt`, `data/UsageCache.kt`. Wireframe
  `design/status-bar-glyph-legibility-wireframe.html` (rev C, as built), which mocks
  at 14 dp and rasterises to the real 37 px rather than zooming vectors — the mistake
  that let CCRM-48 through.
- **Known limitation:** the 7-day window is not on this glyph. A *level* for it can
  only come out of the 5-hour ring's size, which is what CCRM-48 proved unreadable. A
  *state* marker (a dot in the ring's hollow, shown only past 80%) would be nearly
  free and is unbuilt — needs a wireframe first.

### CCRM-50 · Weekly Flag — the 7-day window as a pace-state dot in the ring's hollow
- **2026-09-09:** Superseded by CCRM-62 (Duet Notification), decided 2026-09-09 — the status-bar ring loses its weekly hub dot and gains a First / Second / higher-of-two account picker (built in RUNBOOK.md Step 3).
- **Status:** Done and **verified on the Fold 7, 2026-08-21** — with live data doing the
  arguing: the weekly sat at 16% used but "6 points above even pace", and the yellow dot
  was flagging it in the status bar while a level-threshold dot would have stayed silent.
  Theme partner verified by switching to Blue (spring-green line) and back; tile verified
  showing the mono collapse (full-alpha disc for the yellow rung).
- **Why:** CCRM-49 (Glyph Legibility) left the 7-day window off the status-bar glyph
  because a second *level* can only be bought out of the 5-hour ring's size — the exact
  thing measured unreadable. A **state** needs far fewer pixels, and the ring's hollow
  is empty space already paid for.
- **What:** a 7.5 dp dot (≈4.4 dp on screen) dead-centre in the ring, keyed on **pace,
  not level** — review's call, and the right one: a weekly that crosses 80 on day 6 is
  beyond correcting, while "above pace on day 2" is actionable. The rungs are the app's
  existing pace verdicts, drawn (`RingGeometry.weeklyFlag`, sharing `PACE_DEAD_ZONE`):
  **no dot** below even pace (good news is silence) · **grey** on even pace (±3, the
  sentence's own band) · **yellow** above even pace · **red** at a truncated 100 —
  level, not pace, so it fires even with no reset clock. Orange deliberately absent:
  indistinguishable from yellow at 4.4 dp, and the Amber theme's accent *is* the yellow
  rung already. Honesty: no weekly reading → no dot; no reset clock → no pace verdict,
  never a guessed one (only red possible).
- **Pace line themed too:** each `ThemeOption` now carries a **pace partner**
  (`paceLight`/`paceDark`, read via `Palette.paceColor`) — cyan-blue for warm/neutral
  themes, spring green for Blue/Indigo, violet for Cyan/Teal. Always cool, never a true
  complement: past 80 the fill is the fixed warm ladder whatever the theme, so a warm
  line dies exactly where the glyph matters (demonstrated in the wireframe). "Material
  You" resolves through `byName` to Claude Orange on this surface, so its partner
  follows the same path. Also recorded: the ring fill already followed the theme —
  `Palette.barColor` returns the accent below 80; no change was needed there.
- **Monochrome surfaces** (QS tile, tinting OEMs) collapse the rungs to alpha: grey →
  a 45% disc, yellow/red → full. Which rung is lost; "the weekly needs a look" is kept.
- **Where:** `ui/RingGeometry.kt` (`WeeklyFlag`, pure + tested in `RingGeometryTest`),
  `ui/UsageIcon.kt`, `ui/Palette.kt` (partner colours), `notify/PinnedNotification.kt`,
  `tile/UsageTileService.kt`, `SettingsScreen.kt` (caption). Wireframe
  `design/weekly-flag-dot-wireframe.html` — rev A (usage-threshold) superseded by
  rev B (pace-relative) after review; rev C records the as-built decisions.
- **Accepted knowingly:** steady use rides "on even pace", so the grey dot is often
  present. Grey is deliberately the quietest mark; if it proves noisy the fix is a
  band strictly below the line, not a wider ladder.

### CCRM-20 · Wide Chart — one profile at full width, and a chart you can touch
- **Status:** Done (2026-08-04) · successor to CCRM-12
- **Verified on the Fold 7's inner screen** (1968×2184 @ 420dpi = **750×832dp**, which
  confirms the ~750dp figure this file has been asserting, and that MEDIUM is the right
  class for it). Chart went from ~335dp to **~655dp** wide — the 2× the table below
  predicted. Tap, tap-to-clear, and long-press scrub all confirmed against real history;
  the pager hand-off confirmed by swiping the chart and landing on Work.
- **Why the wide layout is wrong today:** unfolding the Fold makes the chart *smaller*.
  `ProfileTabs` early-returns to `ProfilePanes` at any `twoPane` width
  ([MainActivity.kt:281](app/src/main/java/com/robin/claudeusage/MainActivity.kt#L281)),
  which splits the window into two scrolling profile columns. Measure both screens:

  | | chart width |
  |---|---|
  | Cover (~410dp): column − 20dp padding ×2 − card 16dp ×2 | ~338dp |
  | Inner (~750dp): pane 375dp − 20dp padding ×2 − card 16dp ×2 | ~335dp |

  You pay the fold and the thing you actually read doesn't grow at all. That's true
  regardless of the use-case argument, and it's the real defect.
- **Decision: one profile, full width, swipe for the other.** This reverses the note at
  [MainActivity.kt:279](app/src/main/java/com/robin/claudeusage/MainActivity.kt#L279) —
  "both accounts at once is the whole point of the app". It isn't, in practice: the
  question you open the app with is "how much have I got left *right now*", about the one
  account you're about to spend. Both-at-once is a comparison you rarely make, and paying
  for it in halved chart width on the only screen wide enough to draw a good chart is the
  wrong trade. A compact both-accounts summary strip was considered and rejected as a
  half-measure; the tab strip already says which profile you're on, and a swipe reaches
  the other. **Both accounts at once still exists on the home screen** — that's what the
  widgets are for, and they're the surface where the glance actually happens.
- **What one column buys:** ~678dp of chart on the inner screen, 2× today.
- **Approach:**
  1. Delete the `twoPane` branch in `ProfileTabs` and the `ProfilePanes` composable with
     it. Tabs + `HorizontalPager` then serve every width. `WidthClass.twoPane` stays —
     `HistoryScreen` still uses it.
  2. New `ChartColumnMaxWidth = 760.dp` in `ui/Adaptive.kt`, passed to the pager's
     `ContentColumn`. Deliberately unconditional: on a phone it never binds, so there's no
     branch to reason about. It **overrides the `ContentMaxWidth = 640` reasoning**
     ([Adaptive.kt:56](app/src/main/java/com/robin/claudeusage/ui/Adaptive.kt#L56)) for
     MAIN only — that cap protects bars and prose from stretching, and here the chart is
     the payload. The doc comment has to say so, or the next reader will "fix" it back.
  3. Size the chart to the window instead of a hardcoded 192dp
     ([MainActivity.kt:627](app/src/main/java/com/robin/claudeusage/MainActivity.kt#L627)):
     `(width * 0.35f).coerceIn(180.dp, 300.dp).coerceAtMost(windowHeight * 0.45f)`.
     678×192 is 3.5:1 and reads as letterboxed. `ProvideWidthClass` already sits in a
     `BoxWithConstraints`, so it can publish `LocalWindowHeight` beside the width for
     free — and that height clamp is what stops a **landscape phone** (also MEDIUM width,
     but ~400dp tall) getting a chart taller than its window.
- **Touch: tap to inspect, long-press to scrub.** The chart has no `pointerInput` at all
  today. Tap selects the nearest sample and shows a callout; tapping it again clears it.
  - **Load-bearing refactor:** every coordinate lives inside the `Canvas` lambda, so a hit
    test can't ask "which sample is at x=340?". Extract `plotRight`/`plotTop`/`plotBottom`/
    `x(t)`/`y(pct)`/`nearestSample(px)` into a plain `SparkGeometry(size, density,
    windowStartMs, windowEndMs)`. The draw pass builds it from `size`; the gesture handler
    builds it from a size captured via `onSizeChanged`. Same function of the same inputs,
    so they cannot disagree — and `nearestSample` becomes unit-testable with no Compose UI.
  - **Snap to real samples, never interpolate.** The chart exists to make polling gaps
    visible ([Sparkline.kt:33](app/src/main/java/com/robin/claudeusage/ui/Sparkline.kt#L33));
    a readout that invented a value inside a gap would undo the feature.
  - **Why the scrub is long-press-gated.** A plain horizontal drag would fight the
    `HorizontalPager` for the pointer on the cover screen.
    `detectDragGesturesAfterLongPress` claims the pointer only after the press, so
    ordinary swipes still page. Haptic tick on engage, so the mode change announces
    itself. Two separate `pointerInput` modifiers, drag registered first.
  - **Do not use `detectTapGestures` here** — found on device, 2026-08-04. It calls
    `down.consume()` unconditionally, and an ancestor sees pointer events only *after*
    its descendants, so that single consume stopped the `HorizontalPager` ever starting:
    swiping across the chart did nothing while swiping across the usage bar 20dp above
    it paged to the other profile. Gating the scrub behind a long press was meant to
    protect paging, and the tap handler broke it anyway. Replaced with a hand-rolled
    `awaitEachGesture` + `waitForUpOrCancellation()` that never consumes the down; a
    null return means the pager (or the vertical scroll, or our own scrub) claimed the
    gesture, and a real up within touch slop is the tap.
  - **`longPressFired` flag.** `onDragStart` selects a point but consumes nothing, so a
    long press *released without moving* looked exactly like a tap to the handler above
    and toggled the fresh selection straight back off — haptic, then nothing. The flag
    is cleared on down, set at the long-press timeout, and read on release, which is a
    deterministic order.
  - **Selection stores the sample's timestamp, not its index**, so it survives a poll
    appending a new sample rather than silently sliding to a different point.
  - **Callout** drawn in-canvas like the existing labels: ring on the selected dot, a
    crosshair visually distinct from the "now" hairline, and a two-line pill —
    `14:32` / `47% · +6 vs pace`. The pace delta is the number worth paying a tap for:
    it's the one thing the static chart can't tell you at an *arbitrary* point. Pill
    clamps inside the plot and flips side near the right edge; suppress the "now" label on
    collision, as
    [Sparkline.kt:218](app/src/main/java/com/robin/claudeusage/ui/Sparkline.kt#L218)
    already does for the projection label.
  - **Semantics:** the Canvas has no `contentDescription`. Add a one-line summary of
    latest %, pace and projection while we're in the file.
- **Testing:** `SparkGeometry` gets unit tests (nearest-sample snapping, edge clamping).
  The tap/long-press detector interaction and the pager hand-off are device checks, not
  unit-testable. **CCRM-15's debug synthetic above-pace series earns its keep here** —
  it's the only way to see the callout against the amber overshoot fill, since every
  window on both accounts currently sits below pace.
- **Not in scope, deliberately:** `HistoryScreen` keeps its 5-hour | 7-day side-by-side
  ([HistoryScreen.kt:119](app/src/main/java/com/robin/claudeusage/HistoryScreen.kt#L119)) —
  that's two *different* bar charts using the width, not one chart halved. Settings keeps
  `hasTwoColumns`. A two-column MAIN layout at ≥1100dp (real tablet, where each column
  would still be ≥500dp) is a later question — at 750dp it would put us straight back to
  ~345dp columns, which is the bug being fixed.

### CCRM-1 · Credits Display — show usage credits used / total available
- **Status:** Done (2026-07-27)
- **Why:** Percentages answer "how close am I to the limit"; credits answer "how much
  have I actually spent". They're **currency, not a token count** — Claude Code renders
  the same thing as `Usage credits · $9.57 of $50.00` with a bar.
- **Spike result:** the fields were in the payload all along, just never parsed — the
  spike was worth running, since the roadmap's guess at *which* fields was wrong. The
  response carries the figures **twice**:
  - `spend` — `used`/`limit` as `{amount_minor, currency, exponent}`, plus a rounded
    integer `percent`, a `severity`, and an `enabled` flag. Richer; preferred.
  - `extra_usage` — `{monthly_limit, used_credits, currency, decimal_places}`, the same
    numbers in minor units with one shared exponent. Kept as a fallback.
- **Shipped:** `SpendCredits` in `data/Models.kt` (+ `UsageData.credits`), parsed by
  `UsageParser.creditsFrom()` preferring `spend`; `Fmt.money()` in `ui/Palette.kt`;
  its own card on the main screen directly below the 7-day card.
- **Card layout** — deliberately the same shape as the 5-hour card: `Usage credits`
  and `$5.99 / $100.00` on the left, `6% used` bold on the right, themed bar under
  them, remaining-balance line below. The middle amount takes the row's weight so it
  ellipsizes on narrow screens rather than pushing the percentage off.
- **Percentage** is computed from the minor units and **rounded, not truncated** —
  $5.99 of $100 reads 6%, where the window bars' `toInt()` would say 5%. The server's
  own `spend.percent` agrees (6).
- **Visibility rule:** render whenever `limit > 0`. A spent-out balance still shows a
  full bar, with the trailing line switching to red; only accounts with no credit
  budget at all hide the section.
- **Toggles:** `creditsVisible(profile)` (per-profile, default on) and
  `creditsOnWidgets()` (global, default **off**) in `UsageCache`, both under a
  **Usage credits** settings section. Widgets need both — hiding a profile's credits
  hides them everywhere.
- **Widgets:** a `Credits · $5.99 / $100.00 — 6%` bar in the **large** `UsageWidget`
  bucket only. Medium and small are already full; a fourth bar there would clip.
  `LabeledBar` gained an optional `valueText` so credits can pass the rounded figure.
- **Tests:** `UsageParserTest` pins the parse, the rounding, over-limit clamping, and
  the rendered strings against the captured 2026-07-27 payload, both payload shapes,
  and the no-credits case. Needed a real `org.json` on the test classpath (Android's
  is a stub in unit tests).
- **Also shipped:** `BarWidget` offers **Usage credits (pay-as-you-go)** at placement,
  rendering the rounded percentage, the bar, and `$5.99 / $100.00 · $94.01 left`. Not
  gated on `creditsOnWidgets` — that switch is about crowding layouts that show
  something else, and this content was chosen explicitly.
- **Not done:** the pinned notification still shows windows only — it's already tight
  on space (see CCRM-3).
- **Known gap:** `spend.enabled` / `extra_usage.is_enabled` are parsed past, not acted
  on — filed as [CCBG-3](BUGS.md).

### CCRM-2 · Notification Tap Target — configurable persistent-notification tap action
- **Status:** Done (2026-07-27)
- **Why:** One tap should go where the user wants — straight into Claude, or into this
  app for the full breakdown.
- **Shipped:** `pinnedTapTarget` pref ("app" default / "claude") in `UsageCache`;
  `PinnedNotification.tapIntent()` builds the `contentIntent` from it and falls back to
  our own `MainActivity` whenever the Claude app can't be resolved. Chip selector under
  **Settings → Pinned notification**, with an inline note when Claude isn't installed.
  No manifest change needed — `QUERY_ALL_PACKAGES` is already declared for the browser
  picker, so `getLaunchIntentForPackage` works on API 30+.
- **Package id:** `com.anthropic.claude`, confirmed against the Play Store listing
  (`play.google.com/store/apps/details?id=com.anthropic.claude`).

### CCRM-16 · Sign-in Expiry Accuracy — correct the token-family expiry when renewal dies early
- **Status:** Built (2026-08-12) · wireframe approved same day
- **Shipped:**
  - `data/SignInExpiry.kt` — the expiry-line decision as a pure function
    (`Estimated` / `Exact` / `RenewalDead` / `None`), keyed on `REAUTH_NEEDED`,
    which already covers both death signals: a direct 400–403 on refresh, and the
    `firstRefreshFailAt` streak crossing `STUCK_REFRESH_MS` (both escalate to that
    state in `UsageRepository`). 11 cases in `SignInExpiryTest` (108 total, 0
    failures) pin the four states, the 48h materially-early split
    (`MATERIALLY_EARLY_MS` — phrasing only, the date is dropped either way), the
    nearest-day rounding, an unstamped sign-in, a death timestamp *before* the
    sign-in (a stale streak must not render a huge interval), a missing estimate
    date, and that a death **after** the estimate passed still renders the dead
    line — the old `refreshExpiresAt > now` gate would have hidden it silently.
  - Account card: `RenewalDead` replaces the date line, in the error colour —
    "Renewal stopped working 9 days after sign-in — earlier than the ~30-day
    estimate. Re-sign in below." / "…~30 days after sign-in — the sign-in likely
    reached its age limit…". The death moment is the fail-streak start, falling
    back to the failure's own timestamp.
  - Debug section: `Sign-in age: Personal 12d (est. ~30d) · Work 5d (exact)` —
    the instrument that finally reads the real family lifetime the first time one
    dies of old age rather than revocation.
- **Deliberately not shipped:** persisting the observed interval as the new
  estimate for subsequent sign-ins — per the entry's own rule, only worth doing
  once the early death has been seen more than once; one revocation isn't a
  lifetime. Pasted-token (exact-date) accounts keep their behaviour unchanged;
  this item is scoped to the estimate.
- **Device verification:** the healthy lines and the debug age row are checkable
  any time; the `RenewalDead` states can't be produced on demand — they'll be
  seen the first time a real family dies (which is also when the debug row pays
  out). Unit tests are the primary pin here, deliberately.
- **Was:** Planned · small
- **Why:** For a native sign-in we don't know when the refresh-token family actually
  expires — the token response omits it, so we display sign-in time + a flat 30-day
  guess (`OAuthSignIn.ESTIMATED_FAMILY_MS`,
  [OAuthSignIn.kt:39](app/src/main/java/com/robin/claudeusage/data/OAuthSignIn.kt#L39)).
  If Anthropic shortens family lifetime, the account card keeps showing a confident
  "expires around <date>" weeks after renewal has already started failing. The estimate
  is only ever revised downward on a *pasted* token; a native slot deliberately keeps
  its clock through rotation ([UsageRepository.kt:300](app/src/main/java/com/robin/claudeusage/data/UsageRepository.kt#L300)),
  so nothing corrects it.
- **Trigger for filing:** Claude Code desktop now periodically re-verifies identity for
  resumable sessions (passkey prompt, seen 2026-07-30). That's session-level and does
  **not** touch our phone-minted family — the widget was unaffected — but it signals
  session lifetimes tightening for the same `client_id`, so the 30-day guess is worth
  making self-correcting before it silently goes wrong.
- **Approach:** treat a `REAUTH_NEEDED` (or a `firstRefreshFailAt` streak crossing
  `STUCK_REFRESH_MS`) that lands materially before the estimate as evidence the estimate
  is wrong: stop rendering "expires around" as a date and say renewal has stopped
  working, with the observed sign-in→death interval. Persisting that interval as the new
  estimate for subsequent sign-ins would make the app learn the real cap — worth doing
  only if we see it happen more than once, since one revocation isn't a lifetime.
- **Also:** the ~30-day figure has never been verified against an actual expiry. A
  debug line showing the age of the current family (sign-in → now) would tell us the
  real number the first time a family dies of old age rather than revocation.
- **Not in scope:** anything about passkeys at authorize time. Sign-in runs in a Custom
  Tab, so a WebAuthn challenge on `claude.com/cai/oauth/authorize` is handled by the
  browser and its credential provider, not by us — no app change needed, as long as the
  user's passkey is reachable from the phone. Only revisit if the authorize page starts
  requiring a factor a Custom Tab can't satisfy; then the fallback is the existing
  copy-the-desktop-sign-in path (README §"If the phone can't complete the sign-in").

### CCRM-4 · Widget Quick-Edit — reconfigure a placed widget by long-press
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) together with the widgets it reconfigured.
- **Status:** Done (2026-08-12) · wireframe approved same day · verified on the
  Fold 7, 2026-08-19 · was the prerequisite for CCRM-3 phase 2, now cleared
- **Shipped:**
  - `android:widgetFeatures="reconfigurable"` in both `usage_widget_info.xml` and
    `bar_widget_info.xml` — minSdk 31, so no version gating.
  - `WidgetPrefs.has(appWidgetId)` — the getters fall back to Personal/`session`, so
    they can't tell "unset" from the defaults; presence of the stored profile key is
    both the add-vs-reconfigure test and the "has an override" probe CCRM-3
    (Unified Theming) will need for its per-instance overrides.
  - `ConfigScreen` seeds its state from `WidgetPrefs` instead of hardcoding it; when
    reconfiguring the title reads **Widget settings** and the button **Save changes**
    (add flow unchanged: "Widget setup" / "Add widget").
  - **Use my defaults** (reconfigure only, semantics decided at wireframe review):
    calls `WidgetPrefs.remove()`, re-renders, closes — the instance truly drops its
    override, so it will follow the CCRM-3 Settings-held defaults automatically once
    those exist. Today it falls back to Personal + 5-hour.
  - Cancel/back on a reconfigure leaves the widget untouched for free — the seeded
    `RESULT_CANCELED` only deletes a widget on the add flow.
  - **Leak fixed while in there:** `WidgetPrefs.remove()` had no callers and neither
    receiver overrode `onDeleted`, so per-id prefs outlived their widget — and
    launchers recycle ids, which would have pre-filled a *new* widget's config with a
    dead one's settings. Both receivers now clean up.
  - The brittle `className?.endsWith("BarWidgetReceiver")` provider check became a
    `ComponentName` comparison.
- **Device-verified 2026-08-19** (nothing here was unit-testable — it's all launcher
  interaction): the long-press reconfigure entry point appearing, the pre-fill,
  save/re-render, cancel harmlessness, "Use my defaults", and the
  delete-then-recycle id case, all confirmed on the Fold 7.
- **Moved up from *Later* on 2026-07-30.** CCRM-3 phase 2 gives each widget a layout, a
  background and an accent. A cosmetic setting you can only change by deleting the widget
  and adding it again is worse than not shipping it, so this now leads that work rather
  than trailing it.
- **Why:** Reconfiguring a placed widget shouldn't mean removing and re-adding it.
- **Approach:** Wire the widget's long-press/reconfigure entry point to relaunch
  `widget/WidgetConfigActivity.kt` pre-filled with that instance's current settings
  (Personal ↔ Work, the bar kind, and the CCRM-3 layout/background/accent). Half the work
  is already done and unused: `WidgetPrefs` is keyed by `appWidgetId`, but `ConfigScreen`
  ignores it and hardcodes its initial state
  ([WidgetConfigActivity.kt:102](app/src/main/java/com/robin/claudeusage/widget/WidgetConfigActivity.kt#L102)),
  so the screen needs to read back rather than gain storage. Uses the standard
  `APPWIDGET_CONFIGURE` "reconfigure existing widget" flow, which also needs
  `android:widgetFeatures="reconfigurable"` in both `usage_widget_info.xml` and
  `bar_widget_info.xml`.
- **Also:** the confirm button reads "Add widget" unconditionally — it needs to say
  "Save changes" when reconfiguring, and the screen wants a "use my defaults" escape back
  to the CCRM-3 defaults.
- **Was:** "Depends on CCRM-3 for the theme control." Inverted — CCRM-3 depends on this.

---

<!--
CCRM-21 … CCRM-38 came out of a 2026-08-04 review of OpenQuota
(github.com/deviffyy/OpenQuota, MIT, Tauri 2 + Rust + Svelte) — a desktop tray app for
Windows/Linux/macOS that aggregates ten AI coding providers. Its Claude payload mapping is
a near-sibling of ours (same `five_hour` / `seven_day` / `limits[]` / `extra_usage`), so the
transferable value is *product surface and behaviour*, not data access. Read the "Not
portable" note at the end of this file before mining it again.

**Dropped from that review deliberately:** its whole multi-provider premise (Codex, Cursor,
Copilot, Antigravity, OpenCode, Devin, Grok, OpenRouter, Z.ai). Claude Cooldown is a Claude
app. Even setting intent aside, six of those read local CLI credential files that don't
exist on a phone, and the two that *would* port (OpenRouter and Z.ai, both plain pasted API
keys) would still make this a different product. Not filed, not an open question.
-->

### CCRM-21 · Pace Alerts — warn on the projection, not just the absolute percent
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) — pace alerts, their channel and `Projection`'s pace ladder are deleted; the in-app pace sentence (`Projection.estimate`) stays.
- **Status:** Done (2026-08-07) · wireframe approved same day
- **Shipped:** ladder and transition rules as pure functions in `data/Projection.kt`
  (`paceSeverity`, `paceSatisfied`, `paceStep`), evaluated per window per profile from
  `Alerts.checkPace` on every poll; new `pace_alerts` channel; Settings → Alerts block
  with a master switch (default on) and the three milestone toggles. All five guards
  below implemented and pinned by 12 cases in `PaceTest` (97 tests, 0 failures) —
  primed-never-fires, drift-vs-real-reset via `Projection.sameWindow`, hysteresis
  re-arm, young-window suppression (1% of period min 60s, and under 5% used), and
  delivery-failure rollback. One notification id per window, so an escalation replaces
  in place; the most severe newly-fired milestone is the headline. Milestone maths:
  Will Run Out = projection crosses 100% before the reset; Cutting It Close =
  projected ≥85% at reset (`PACE_CLOSE_AT_RESET`); Almost Out = under 10% of quota
  left (`PACE_ALMOST_OUT_USED`). A null projection (not enough signal) can never be
  CLOSE or RUNNING_OUT — no projection, no verdict about the future.
- **Deliberately not shipped:** `alwaysShowPacing` — a display preference, not an
  alerting one; it belongs with CCRM-22 (Used or Left)'s display-token batch. Flagged
  at wireframe review and approved out.
- **Settings block seen on hardware** (2026-08-07, Fold 7 inner screen, two-column
  settings): renders per the approved wireframe — master on with the three milestone
  rows, and the master-off state dims all three and disables their switches. **Still
  unobserved: a real milestone notification.** CCRM-15 (Above-Pace Verification)'s
  synthetic above-pace series is the way to fire one on demand; until that exists the
  first Will Run Out in the wild is the check.
- **Was:** Planned · medium · **highest-value item from the OpenQuota review**
- **Why:** Our alerts only fire on absolute thresholds — `sessionAlertThresholds` 80/95,
  weekly 90, model caps 90 ([UsageCache.kt:134](app/src/main/java/com/robin/claudeusage/data/UsageCache.kt#L134)).
  That tells you where you *are*, never where you're *heading*. Burning a 5-hour window in
  40 minutes is the situation worth interrupting someone for, and at 35% used we say
  nothing. We already compute the whole projection for CCRM-12's chart and
  `Projection` — the number exists and never leaves the screen.
- **Three milestones, separately toggleable** (OpenQuota's `Milestone`, and its copy is
  good):
  - **Almost Out** — under 10% of the window remaining.
  - **Cutting It Close** — projected to finish *near* the limit.
  - **Will Run Out** — projected past 100% before the reset.
- **Severity ladder:** `Untracked` → `Healthy` → `Close` → `RunningOut` → `Spent`, from
  `used / elapsedFraction` — the same maths our chart's even-pace diagonal already draws,
  which is why the chart and the alerts will agree for free.
- **Copy the state machine, not just the thresholds.** `src-tauri/src/pacing.rs` has five
  guards that each exist because of a way this feature gets annoying, and re-deriving them
  from scratch would mean re-learning them from the user's notification shade:
  1. **A `primed` flag** — the first observation of a window never alerts. Otherwise
     enabling the feature (or a reboot, or any process death) fires the full backlog for a
     window that was already at 95% and which the user already knows about.
  2. **Dedupe keyed on `resets_at`**, cleared when the reset genuinely advances — the same
     lesson as [CCBG-4](BUGS.md), so it must go through `Projection.sameWindow` rather than
     comparing timestamps, or drift will re-fire it every poll.
  3. **Hysteresis** — a milestone re-arms only when severity actually *drops* past it, so a
     window hovering on a boundary doesn't alternate.
  4. **Young-window suppression** — no projection until 1% of the period (min 60s) has
     elapsed, and none at all under 5% used. A 5-hour window at 2% after four minutes
     projects to 150% and means nothing.
  5. **Rollback on delivery failure** — if the notification doesn't post, un-fire the
     milestone so it retries rather than being silently lost.
- **Also:** an `alwaysShowPacing` pref (their `always_show_pacing`) for whether the pace
  readout shows always or only once it's saying something.
- **Lands in:** `alerts/Alerts.kt` beside the existing threshold evaluation, with the
  ladder and the transition rules in `data/Projection.kt` as pure functions so they're
  unit-testable the way `PingSchedule` is.
- **Keep the absolute thresholds.** These are a second, orthogonal signal — "close to the
  wall" vs "moving too fast" — exactly the split CCRM-12 made deliberately across two
  visual channels. Don't replace one with the other.

### CCRM-22 · Used or Left — one global "consumed vs remaining" preference
- **Status:** Done (2026-08-19) · wireframe rev B approved same day
  (`design/display-tokens-wireframe.html`, kept until the on-device pass) · needs
  on-device verification
- **Shipped:** `usageDisplay` pref ("used" default / "left") in `UsageCache`;
  `Fmt.usageInt`/`usageShort`/`usageWorded` in `ui/Palette.kt` as the one place a
  percentage becomes text — used truncates, left **floors the exact remainder**
  (99.7% used reads 0% left, never the 1% you don't have), over-limit clamps left
  at 0. **Rev B rule, decided at review: every numeric readout flips — nothing is
  exempt.** Cards and SubBars ("53% left"), widget bar labels, the QS tile, the
  Pace widget stat line and the chart callout flip worded; ring/mini-ring bores,
  the gauge ring text, the number-tile plate and the status-bar "number" digits
  flip bare (the ring face's countdown line gains a "left ·" prefix as its
  disambiguator; the `big` notification style gains a 10sp "LEFT" caption under
  the number, GONE in Used mode). Fills, `setProgress`, pace ticks, the ≥100% "!!"
  glyph and `Palette.barColor` stay keyed on used everywhere. Chart axis, guide,
  "now" and projection labels stay used — absolute positions. Credits complement
  the **rounded** display percent (6% used ↔ 94% left; CCRM-3's rounding split
  preserved). Chips under Settings → Appearance re-post the pinned notification
  and refresh widgets on flip. 9 cases in `UsageDisplayTest` (198 total, 0
  failures) pin the floor rule, both boundaries, the clamp, and the copy.
- **Was:** Planned · small
- **Why:** The app only ever says "47% used". Half the people who look at this want "53%
  left", and it's the same number. OpenQuota ships `UsageDisplay::{Used, Left}` and
  defaults to **Left**, which is worth noting — they think remaining is the more natural
  reading of a quota, and they may be right.
- **Approach:** one token, read by every render site rather than reimplemented per surface:
  the main screen bars, the credits card, both widgets, the pinned notification, the tile,
  and the chart's callout. Belongs in `ui/Palette.kt`/`Fmt` next to the 24-hour setting.
  Default **Used**, so nobody's existing reading flips under them.
- **Watch:** the warning colours stay keyed on *used* percent regardless of the display
  mode, or a red bar will sit next to "8% left" and read as backwards.

### CCRM-23 · Reset Display — countdown or clock time, on every surface
- **Status:** Done (2026-08-19) · wireframe approved same day, **Option A:
  primary-first** (`design/display-tokens-wireframe.html`) · needs on-device
  verification
- **Shipped:** global `resetDisplay` token ("countdown" default / "clock") in
  `UsageCache`, migrated by a read-time fallback from the old `tileSubtitle` key —
  the tile keeps its behaviour and stops owning the preference. Option A rule from
  review: **the chosen form leads; surfaces with a second slot keep the other form
  there** (the countdown reads better, the clock can't go stale). Applied: in-app
  `ResetRow` and widget `ResetSubText` swap slot order; the Ring face's
  always-present line takes the chosen form with the other on the layout-gated
  line; the Pace widget swaps its stacked pair; the collapsed notification and the
  QS tile (single-slot) carry the chosen form only; the expanded notification
  header and the panel's 7-day line show both, chosen first (the panel line gains
  the countdown it never had — the one addition to a default rendering).
  `Fmt.relIn` collapses to **"resets soon" inside five minutes** on every surface,
  aligned with `widgetCountdown`. **Deliberately exempt:** the mini-rings face
  keeps its countdown in both modes — its 9sp slot can't carry a day, and a bare
  clock on a 7-day ring wouldn't say which day. Chips moved from the Quick
  Settings tile section to Appearance → "Reset time". 3 cases in
  `ResetDisplayTest` (201 total, 0 failures) pin the soon-collapse boundary.
- **Was:** Planned · small · pairs with CCRM-22
- **Why:** We already built this and scoped it to one surface — `tileSubtitle`, countdown
  vs clock, from CCRM-11. The reasoning there (the countdown reads better; the clock can't
  go stale) applies to the whole app, and the widgets and notification currently have no
  say.
- **Approach:** generalise `tileSubtitle` into a global `resetDisplay` token; the tile keeps
  reading it and stops owning it. Mostly deletion.
- **Steal one detail:** OpenQuota's countdown collapses to "Resets soon" under five
  minutes instead of counting down the last seconds — a widget that refreshes every 15
  minutes has no business rendering "resets in 43s".

### CCRM-26 · Quick Links — the Anthropic status page and the usage dashboard
- **Status:** Done (2026-08-13) · wireframe approved same day
- **Shipped:** two text buttons on each *signed-in* account card (none when signed out —
  nothing to verify), below a new divider after the Re-sign in/Clear row: "Anthropic
  status" opens `status.anthropic.com` in the default browser, "Usage dashboard" opens
  `claude.ai/settings/usage` through the same per-profile browser picker sign-in uses,
  so it lands in the browser holding *that* account's Claude session. Main screen gets
  "Check Anthropic status" directly under the red `Status:` line, same
  `lastStatus != "OK"` gate — including the no-data-yet state, where it matters most.
  Both URLs are compile-time https constants; `openInBrowser` moved out of `private`
  so MainActivity shares the one launch path, now guarded by `allowedLinkUrl`
  (https/http only, silent no-op otherwise) and pinned by 5 cases in `QuickLinksTest`.
  Text-only buttons — no `material-icons-extended`.
- **Why:** When the app shows a network error the first question is "is it me or is it
  them", and we make the user leave the app to find out. OpenQuota puts two links on every
  provider card: `status.anthropic.com` and `claude.ai/settings/usage`.
- **Approach:** two buttons on the account card, and surface the status link *specifically*
  in the network-error state (see CCRM-27) rather than only in a settings list. Scheme-check
  before launching an intent, as their `ProviderLink::visible()` does — https/http only.
- **Also useful:** `claude.ai/settings/usage` is the authority our numbers are derived from,
  so a "check the real dashboard" escape hatch is worth having whenever someone disputes a
  reading.

### CCRM-38 · Plan Tier — show the rate-limit multiplier, not just the plan
- **Status:** Done (2026-08-13)
- **Shipped:** the account card's plan chip now composes in the multiplier — "Max 20x" —
  via a pure render-time parse (`Fmt.tierMultiplier`, pinned by 9 cases in
  `TierMultiplierTest`; "05x" → "5x", a 1x tier renders, anything unrecognised → null and
  the chip falls back to the bare plan). The raw tier string is stored as-is
  (`UsageCache.tier`), read tolerantly off the token JSON on both the sign-in and
  pasted-token paths (`rate_limit_tier` / `rateLimitTier`); the renewal path deliberately
  does not touch it. The verify-first question gets its instrument: sign-in now records
  the token response's key names (never values), shown as a line in the Settings debug
  section, so the next real sign-in settles whether the tier field is in our response.
- **Why:** We store and display `subscriptionType` — "pro", "max"
  ([UsageRepository.kt:228](app/src/main/java/com/robin/claudeusage/data/UsageRepository.kt#L228),
  shown on the account card at [SettingsScreen.kt:604](app/src/main/java/com/robin/claudeusage/SettingsScreen.kt#L604)).
  We never read `rate_limit_tier`. A Max 5x and a Max 20x have very different windows and
  currently render identically, which makes the label almost decorative.
- **Approach:** OpenQuota composes the two into **"Pro 5x"** by pulling the `5x` out of a
  tier string like `default_5x` — split on non-alphanumerics, take the part ending in `x`
  whose stem parses as an integer. Two lines of parsing.
- **Verify first:** we haven't confirmed `rate_limit_tier` is present in *our* token
  response (we read `subscriptionType` off the same object). Check before designing the
  label, and fall back to the bare plan when it's absent.

### CCRM-29 · Display Mode — light/dark override, and a "follow system" time format
- **Status:** Done (2026-08-19) · wireframe approved same day
  (`design/display-tokens-wireframe.html`) · needs on-device verification
- **Shipped:** two three-way prefs in `UsageCache` — `themeMode`
  ("system"/"light"/"dark") and `timeFormat` ("system"/"12"/"24") — as chip rows
  leading Settings → Appearance, replacing the 24-hour switch. **Theme:** the
  resolved dark flag rides a new `LocalAppDark` (`ui/ThemeMode.kt`, pure
  `resolveDark`/`resolve24h` pinned by `ThemeModeTest` — garbage values fail
  towards the system, per the tolerant-decode house rule); every in-app dark read
  (`barFill`, the bar tick alphas, `Sparkline`'s 0.07/0.10 · 0.18/0.20 · 0.30/0.34
  opacity pairs, History bars, the theme swatches, note cards) goes through
  `appDark()`, so a forced mode drives the chart opacities the roadmap warned
  about — and a `SideEffect` sets `isAppearanceLightStatusBars` from the resolved
  mode, keeping CCBG-13 (Light Status Bar) correct when forced.
  `WidgetConfigActivity` resolves identically; **widgets and the notification
  deliberately keep following the system** — their backdrop isn't ours.
  **Time format:** `use24hTime()` keeps its Boolean shape and resolves internally
  (system → `DateFormat.is24HourFormat`), so its ~40 read sites are untouched.
  Migration per the entry's own rule: an install that ever touched the old
  boolean keeps that explicit choice via a read-time fallback; only installs
  without the old key get System. 203 tests, 0 failures.
- **Was:** Planned · small
- **Two independent gaps, both one-liners:**
  - **Theme mode.** We read `isSystemInDarkTheme()` with no override
    ([MainActivity.kt:170](app/src/main/java/com/robin/claudeusage/MainActivity.kt#L170)).
    OpenQuota has `ThemePreference::{System, Light, Dark}`. Note the chart's dark-mode
    opacities are chosen per-mode (CCRM-12), so a forced mode has to drive *that* decision
    too, not just the Material colour scheme — the light-mode 7% wash over near-black is
    invisible, which is the whole reason those separate opacities exist.
  - **Time format.** `use24hTime` is a boolean defaulting to **false**, so a phone in a
    24-hour locale shows 12-hour time until the user finds the switch. OpenQuota's
    `TimeFormatPreference::{System, TwelveHour, TwentyFourHour}` defaults to System.
    Android gives us `DateFormat.is24HourFormat(context)` for the System case.
- **Migration:** existing installs keep their explicit boolean; only fresh installs get
  System. Silently switching someone's clock format on upgrade is worse than the default
  being wrong.

### CCRM-28 · Auto Update Check — check in the background, and let a version be dismissed
- **2026-09-09:** Partially superseded by CCRM-61 (Settings Diet) — the update notification and its "Skip this version" action are removed; the background check, the Updates card and the pinned-panel update strip stay.
- **Status:** Done (2026-08-13) · wireframe approved same day
- **Shipped:** the check rides `UsagePollWorker` — no scheduler of its own — behind a
  pure gate in `data/UpdateGate.kt` (`autoCheckUpdates` on and 6h past the last
  *successful* check; a failure never advances the anchor, so the next poll retries).
  A found release posts notification id 40 on the new `update_alerts` channel
  (IMPORTANCE_LOW, silent) at most **once per version ever** — a swipe counts as seen —
  with a "Skip this version" action (`notify/UpdateSkipReceiver`) that silences exactly
  that version; a newer one still notifies. `lastNotifiedVersion` records only when the
  post succeeded (the pace-alert rollback pattern). Tap opens the release page only if
  its URL is https on github.com, else the hardcoded releases page — nothing ever
  downloads or installs. New **Updates** settings section above About with the
  auto-check toggle, the manual "Check for updates" button (moved out of the About
  card), and the last-checked/failed outcome lines; the manual dialog names a skipped
  version. Decision table, notes trimming, gate, and URL fallback pinned by 20 cases
  in `UpdateGateTest` (117 tests, 0 failures).
- **Was:** Planned · small
- **Why:** Our update check is a button someone has to think to press
  ([SettingsScreen.kt:1206](app/src/main/java/com/robin/claudeusage/SettingsScreen.kt#L1206)).
  CCRM-8 established that this checker is **the only channel we have for reaching installed
  clients** — the app is sideload-only, so there's no store to notify anyone. A channel that
  only opens when the user volunteers is close to no channel.
- **Approach** (OpenQuota's `updateSchedule.ts`, which is small and sensible):
  - `autoCheckUpdates` toggle, default on.
  - A startup delay (~10s) so a launch is never blocked on a network call.
  - A 6-hour interval, with `lastUpdateCheckAt` persisted so a restart doesn't re-check —
    the remaining delay is computed from the last *successful* check.
  - `dismissedUpdateVersion`, so declining an update silences that version only and the
    next one still gets through.
- **Ride the existing WorkManager poll** (`work/Polling.kt`) rather than adding a scheduler;
  this wants none of CCRM-17's exactness.
- **Do not auto-install.** Their signed auto-updater has no sideload-safe equivalent, and
  silently swapping an APK is not something this app should do. Notify and link the release.

### CCRM-27 · Error Taxonomy — typed failures, each with the fix rather than the symptom
- **Status:** Done (2026-08-19) · wireframe `design/error-and-estimates-wireframe.html`,
  built under the same-day "finish this" blanket instruction (recommended options
  taken; judge at the on-device pass) · needs on-device verification
- **Shipped:** `data/ErrorKind.kt` — six kinds (auth · rateLimited · network ·
  server · invalidResponse · internal), each carrying a remediation-phrased title,
  a widget-length short label, and a severity (only auth/internal render red).
  Produced in `doFetch`/`authFailure` and persisted as `lastStatusKind` beside
  `lastStatus` (`Snapshot` gains the field; pre-upgrade statuses are mapped once by
  `ErrorKind.fromStatus`, pinned string-by-string in `ErrorKindTest`). The main
  screen's bare red "Status:" line became `ErrorNotice` — a tinted row with the
  fix-naming title, the raw status as a small monospace evidence line (rate-limited
  appends the real next-try time from `backoffUntil`), and one action per kind:
  Open Settings (auth), Check Anthropic status (network/server — CCRM-26
  (Quick Links) kept, now scoped), Check for updates (invalidResponse). Widget
  captions (`FooterRow`, `FaceBits.pillText`) and the CCRM-44 (One Surface) stale
  strip show the short label instead of the raw string. **Kept, per the entry's own
  warning:** the last-good snapshot still renders beside the error — `saveFailure`
  never touches `rawJson`. 207 tests, 0 failures.
- **Was:** Planned · small-to-medium
- **Why:** We keep the failure as a bare string and print it: `Status: ${snapshot.lastStatus}`
  ([MainActivity.kt:541](app/src/main/java/com/robin/claudeusage/MainActivity.kt#L541)).
  That's an HTTP code or an exception name in front of someone who wants to know what to do
  next.
- **Approach:** a sealed error kind on the fetch result — OpenQuota's set is
  `authentication` / `permission` / `rateLimited` / `network` / `invalidResponse` /
  `credentialStorage` / `storage` / `internal` (their `localData` has no analogue here) —
  each mapped to copy that **names the fix**. Read their `ClaudeError` variants directly:
  every one is phrased as an instruction, and the difference in tone from ours is the point
  of the exercise.
- **Plus structured notice rows:** an in-card notice with an info/warning tone, instead of a
  status line, so the remediation sits where the broken thing is. Their
  `detectionNoticeDismissed` pattern also covers dismissible first-run guidance.
- **Already right, keep it:** we retain the last-good snapshot and show the error *beside*
  it rather than replacing the data — the same call OpenQuota makes explicitly ("a refresh
  error can coexist with a retained last-good snapshot"). Don't regress that while
  refactoring the error path.

### CCRM-30 · Estimate Honesty — mark inferred numbers as inferred
- **Status:** Done (2026-08-19) · wireframe `design/error-and-estimates-wireframe.html`,
  built under the same-day "finish this" blanket instruction · needs on-device
  verification
- **Shipped:** `ui/Estimates.kt` — `EstimateLine` (muted trailing ⓘ; tapping the
  line toggles a one-sentence `ProvenanceNote` beneath) applied to the three
  inferred figures: the pace/projection sentence in `TrendBlock` ("a least-squares
  fit anchored on the latest reading — it shifts as new polls land"), the ~30-day
  sign-in expiry line ("Anthropic doesn't report the real expiry…"), and the
  credits percentage — whose note says it is *finer* than the server's rounded
  figure, not a hedge, exactly as this entry asked. `SignInExpiry.Line.Exact`
  stays plain: marking a measurement would hedge it. Chart canvas labels
  unchanged (the "~" already carries them); widgets and the notification get
  nothing (too tight). **One substitution from the wireframe sketch, recorded
  there:** Compose text has no dotted underline and a solid one reads as a link,
  so the marker is the ⓘ glyph — same tap interaction.
- **Was:** Planned · small
- **Why:** Every metric in OpenQuota carries an `estimated` flag and an optional
  `sourceNote`, and the UI renders both — so a number the app *inferred* never wears the
  same confidence as a number the server *reported*. We currently render several inferences
  in the same weight as measured values:
  - the projection and burn rate (`Projection`, CCRM-12);
  - the ~30-day refresh-family expiry, which is a flat guess and has never been observed
    (`OAuthSignIn.ESTIMATED_FAMILY_MS` — this is precisely CCRM-16's complaint, and the two
    items should be built together);
  - the credits percentage, which we compute from minor units rather than take from
    `spend.percent` (CCRM-1) — that one is *more* accurate than the server's, so the note
    should say so rather than hedge.
- **Approach:** a flag plus a one-line provenance string on the model, surfaced as a subtle
  marker in the app and expanded in a long-press or an info row. Widgets and the
  notification are too tight — they get nothing.

### CCRM-32 · Reduce Motion — honour the system animation setting
- **Status:** Done (2026-08-13)
- **Why:** An accessibility floor we don't currently meet. Users who set animations off at
  the OS level mean it.
- **Approach:** read `Settings.Global.ANIMATOR_DURATION_SCALE` (0 means off) and collapse
  animation durations to zero rather than swapping to a different easing — OpenQuota's
  `springMotion(reducedMotion)` does exactly this, and keeping the same curve means only one
  visual behaviour to reason about. Affects the pager, the chart's entry animation, and the
  bar fills.
- **Shipped:** `Motion` in `ui/Adaptive.kt` — pure `reduced`/`collapse` verdicts plus the
  one `ANIMATOR_DURATION_SCALE` read — and a `reduceMotion()` composable that re-reads it
  every composition, never cached, so flipping the setting mid-session takes effect on the
  next press. Wired to the one Compose-driven animation the audit actually found: the tab
  press's `animateScrollToPage`, which becomes `scrollToPage` (the same page turn at zero
  duration). The chart has no entry animation and the bar fills don't animate — a full
  `animateFloatAsState`/`tween`/`spring` sweep confirmed there was nothing else to collapse,
  and adding animations just to reduce them would be backwards. The pager's finger-driven
  swipe settle stays: direct manipulation isn't the motion this setting removes, and the
  framework governs its own animators by the same scale already. Verdicts pinned by
  `MotionTest` (garbage scales fail towards stillness; the unset 1f default keeps motion).

### CCRM-33 · App Shortcuts — launcher long-press entries
- **Status:** Done (2026-08-19) · design record
  `design/diagnostics-shortcuts-wireframe.html`, built under the same-day
  "finish this" blanket instruction · needs on-device verification (launcher
  interaction — nothing here is unit-testable)
- **Shipped:** `Shortcuts.kt` — dynamic shortcuts via `ShortcutManagerCompat`
  (dynamic, not static XML, exactly because labels follow
  `UsageCache.profileLabel`): one per profile reusing the `"profile"` extra
  every other entry point already sends, plus **Refresh now**, which opens
  MainActivity with a `refresh` extra that triggers a manual poll of every
  account. Republished on every app launch and on a profile rename. Icons are
  the launcher mark / refresh glyph; per-profile glyphs are a cosmetic
  follow-up if wanted. Publishing is wrapped defensively — some launchers
  ration slots and throw, and a shortcut must never be a crash source.
- **Was:** Planned · small
- **Why:** OpenQuota's global keyboard shortcut has no Android equivalent, but the intent —
  reach the number without navigating — maps cleanly onto launcher shortcuts.
- **Approach:** static/dynamic shortcuts for **Personal**, **Work** and **Refresh now**,
  deep-linking into the right pager page. Complements the Quick Settings tile (CCRM-11)
  rather than duplicating it: the tile is for the shade, shortcuts are for the home screen.
- **Note:** shortcut labels should follow the user's renamed profile labels
  (`UsageCache.profileLabel`), which means they're dynamic shortcuts, not static XML.

### CCRM-34 · Diagnostics Log — widen the ping log into a general app log
- **Reversed 2026-09-16, by Robin:** the Diagnostics section (the app log) now sits **behind the
  same 7-tap version unlock as Debug**, so the More tab opens on About rather than on a wall of log
  lines. The original reasoning — that for a sideload-only app with an email feedback channel
  "share your log" is the diagnosis path and must not hide behind a ritual — was sound and is
  simply outweighed by not wanting the log as the first thing on the tab. **The cost is accepted
  and worth remembering: helping someone debug now starts with "tap the version seven times".**
- **Status:** **Shipped v1.7 (2026-09-25).** Done (2026-08-19) · design record
  `design/diagnostics-shortcuts-wireframe.html`, built under the same-day
  "finish this" blanket instruction · needs on-device verification
- **Shipped:** `diag/AppLog.kt` — levelled (Error/Warn/Info/Debug, tolerant
  decode), categorised (`poll · alerts · auth · ping`), a single lock across the
  background writers, 256KB → keep-last-600-lines trim, same pullable
  external-files location (`app-log.txt`). Minimum level is the user-facing
  `logLevel` pref, default Info. `PingLog` became a thin shim (category "ping",
  INFO) so the ping machinery kept its call sites. New call sites: poll outcomes
  in `UsagePollWorker` (success at Debug — routine stays out of Info), alert
  posts and permission blocks in `Alerts.notify`, token-renewal outcomes in
  `refreshAccessToken` as **status codes only**. The card moved out of the debug
  unlock into a visible Settings → Diagnostics section, with Info/Debug chips
  and a Share button (`ACTION_SEND` plain text, last 400 lines — no
  FileProvider). **Hard rule honoured and stated in the object's contract: never
  tokens, authorization headers, or the `code_verifier`.** Pure pieces (level
  gate, decode, line shape, trim) pinned by `AppLogTest`.
- **Was:** Planned · small
- **Why:** CCRM-17 just built `ping/PingLog.kt` with a pullable in-app view, and it earned
  its keep immediately. Everything else the app does in the background — polls, widget
  updates, alert delivery, token renewals — is invisible unless it's attached to logcat.
  For a sideload-only app with an email feedback channel, "paste your log" is the only
  realistic way to diagnose someone else's phone.
- **Approach:** generalise `PingLog` into a levelled ring-buffer log with a category string
  (OpenQuota's `LogLevel::{Error, Warn, Info, Debug}` is a *user-facing setting*, which is
  the right call — default Info, Debug only when someone is chasing something). Keep the
  existing pull-to-view UI and add share/export.
- **Hard rule:** never log tokens, authorization headers, or the `code_verifier`. The v0.14
  history scrub is the precedent — this is a public repo and logs get pasted into emails.

### CCRM-36 · Repo Hygiene — the `.github/` directory we don't have
- **Status:** Done (2026-08-13)
- **Shipped:** the full `.github/` set, docs only. `SECURITY.md` routes reports through
  GitHub private vulnerability reporting with the explicit "no real credentials, OAuth
  tokens, or authorization headers in a report" rule (the v0.14 scrub named as the
  precedent). `CONTRIBUTING.md` surfaces the rules that lived only in CLAUDE.md and the
  CCRM-8 (Mac Menu-Bar) entry — do-not-fork-for-another-client, wireframe-before-UI,
  tracker-ID naming, Android-only and Claude-only scope, and how to run the tests.
  Issue forms in `ISSUE_TEMPLATE/`: `bug_report.yml` requires app version and phone
  model/skin (the skin-dependent `big` notification style is why), `feature_request.yml`
  points at this file's appendix of ruled-out ideas, and `config.yml` adds the private
  security-advisory and email-feedback contact links. `PULL_REQUEST_TEMPLATE.md` asks
  which CCRM/CCBG item the change serves and whether a wireframe was approved before
  building. `dependabot.yml` watches gradle and github-actions, both weekly.
- **Why:** The repo is public and has no `.github/` at all. OpenQuota's set is the standard
  one and costs an afternoon:
  - **`SECURITY.md`** pointing at GitHub private vulnerability reporting, with an explicit
    "do not include real credentials or tokens in a report". **This is the one not to skip**
    — given what this app holds and the v0.14 scrub, the failure mode is someone opening a
    public issue containing a working OAuth token.
  - **`CONTRIBUTING.md`** — including the "do not fork this repo to start another client"
    rule that currently only exists inside CCRM-8.
  - Structured **issue templates** (bug / feature) and a **PR template**.
  - **`dependabot.yml`** for Gradle and Actions.
- **Note:** issue templates should ask for the app version and the phone/skin, since CCRM-3
  phase 1 already flagged the `big` notification style as skin-dependent.

### CCRM-6 · Multi-Account — more than two accounts
- **Status:** **In progress — built 2026-08-21, wireframe approved the same day. The Fold 7
  pass is largely confirmed across two runs, the second with a real third account signed in;
  the four-account tab strip and the alert-collision case are still unobserved.**
  Moved up from *Later* on 2026-08-19 because the user needs a **third Claude account**
  tracked, making it the first item after the batch of
  CCBG-13 (Light Status Bar), CCRM-22 (Used or Left), CCRM-23 (Reset Display), CCRM-29
  (Display Mode), CCRM-27 (Error Taxonomy), CCRM-30 (Estimate Honesty), CCRM-34
  (Diagnostics Log) and CCRM-33 (App Shortcuts).
- **Pace metric (open, 2026-10-29):** evaluate the ModelMesh
  [Pace metric](https://github.com/robineam360/ModelMesh/blob/main/docs/pace-metric.md)
  for the gauge and for ranking accounts. Compare it with the shared contract first
  (CooldownMac `contract/BEHAVIOR-SPEC.md` §3.1 severity, §5 dead zone, §6 even-pace line);
  any change lands in the contract, then in both apps. One source — don't copy the spec here.
  **2026-11-02:** the gauge half is CCRM-97 (Pace Number); ranking accounts ("Use next") stays
  here, deferred by Robin until the number has lived on devices.
- **Why:** `Profile` was a hard-coded `PERSONAL`/`WORK` enum, wired through credentials,
  cache keys, notification IDs, widgets and alerts. Users with 3+ accounts (multiple work
  orgs, side projects) couldn't be served — and the driver was real, not hypothetical.
- **The fork is settled: a proper registry**, not a cheap third enum slot. It costs more now
  and is the version that doesn't get rebuilt when account four arrives — the reading CCBG-1
  (History Retention)'s note on history ownership already pointed at.
- **How it landed.** `Profile` became a value type — `data class Profile(key, slot, label)`
  ([Profile.kt](app/src/main/java/com/robin/claudeusage/data/Profile.kt)) — owned by the new
  [ProfileRegistry](app/src/main/java/com/robin/claudeusage/data/ProfileRegistry.kt) on its
  own `"profiles"` prefs file. The three fields are deliberately different kinds of thing:
  - **`key`** namespaces every store (`"personal"`, `"work"`, `"p2"`…). Never reused.
  - **`slot`** is the integer identity Android surfaces need — notification-ID offset,
    PendingIntent and alarm request codes, tile binding — allocated from a persisted
    monotonic counter and **never reused**, so a stale placed widget or tile can never
    inherit a new account's data. **Slots 0 and 1 stay pinned to `personal`/`work`**:
    existing installs have widgets, alarms and posted notifications keyed off those ints.
  - **`label`** is the user's 16-character name, and therefore *not* identity — `Profile`
    equality is the key alone, so a rename can't turn `pinnedProfile == p` false.
- **No data migration.** Persistence was already profile-count-agnostic: every store
  namespaces by `profile.key` and there is no Room/DataStore/proto schema anywhere.
  `CredentialStore.k()` and `UsageCache.k()` keep the legacy unprefixed-Personal exception,
  restated as `profile.key == Profile.LEGACY_KEY`. The seed migration emits both slots
  unconditionally, carrying the old `customLabel` values across, and is gated on a stored
  flag rather than on presence — gated on presence, a deliberately removed Personal would
  resurrect on the next launch.
- **`notifId` is now `kind + slot * 100`.** Kinds top out at 31 (`PACE_WEEKLY_KIND`), so the
  ×100 stride is safe for any slot, and slots 0/1 reproduce the pre-CCRM-6 IDs exactly — no
  notification churn on upgrade. It replaces a `+100 only for WORK` test under which every
  third account silently overwrote Personal's notifications.
- **Unconfigured accounts lose their tab** (settled on the wireframe): `ProfileTabs` and
  `HistoryScreen` read `configuredProfiles()`, so one account shows no tab strip at all and
  a new one appears the moment its token lands. Signing in stays in Settings. Both strips
  stay a fixed `TabRow` up to three accounts and become scrollable at four — three tabs get
  ~133 dp on a 400 dp screen and a 16-character label needs ~110, but four would get 82 dp
  on the cover screen and every label would truncate. One rule at both widths, so the strip
  doesn't change shape when the phone unfolds.
- **`Conditions.panelFor` folds every other account**, not exactly one: each one's
  re-auth/stale/expiry strips carry its label and its folded events merge into the same
  newest-first sort. CCRM-44 (One Surface)'s ordering contract is untouched — faults ·
  events · warnings · update last — and `MAX_STRIPS` **stays 3**: the shown account's own
  faults come first so it can never be crowded out of its own panel, and the panel's height
  is finite however many accounts exist.
- **Rename folded into the account card**, behind a ⋮ overflow alongside **Remove account**,
  and the separate "Profile names" section was deleted — names are registry-owned, so it had
  become a second editor for the same field with no way to grow a row for an account that
  doesn't exist yet. ⋮ also keeps Remove well away from **Clear**: Clear signs out and keeps
  the history (CCBG-1), Remove destroys it, and side by side that is a fat-finger disaster.
- **Two documented caps.** A **fifth account works on every surface except a Quick Settings
  tile** — a tile is a statically declared `<service>` and Android will not let the list be
  driven at runtime, so there is a fixed pool of four bound to *slots* 0–3. The two original
  class names (`PersonalTileService`/`WorkTileService`) are kept and rebound, because
  renaming a declared service breaks tiles the user has already placed; `Slot2TileService`
  and `Slot3TileService` are new, and a tile whose slot has no account reports
  `Tile.STATE_UNAVAILABLE`. `android:label` is static and cannot follow a rename, so the two
  new picker entries read "Claude account 3"/"Claude account 4" while the placed tile shows
  the live label. Separately, **launcher shortcuts are capped** at
  `ShortcutManagerCompat.getMaxShortcutCountPerActivity` (typically 5): accounts fill the
  list in order and "Refresh now" always keeps the last slot. Today's unbounded
  `entries.map` silently overflowed at four accounts.
- **Removal is the only destructive path**, and its ordering is load-bearing: cancel the
  ping and verify alarms → cancel the slot's whole notification ID range → clear credentials
  → clear the cache keys → delete the two JSONL files → *only then* drop it from the registry
  → repoint `pinnedProfile` and any `WidgetPrefs` entry → republish shortcuts → redraw the
  widgets and the pinned panel. Everything above the registry step needs to resolve the key.
  Behind a confirmation naming exactly what goes, including the year-long session log.
  Because slots are never reused there is no window in which a surface can read a *new*
  account's numbers; the worst case is a surface showing nothing, which is correct.
- **Wireframe:** `design/multi-account-wireframe.html` (approved 2026-08-21), with all six
  decisions recorded at the foot of it. Keep until the device pass is signed off.
- **Tests:** `ProfileRegistryTest` — 25 cases covering seed idempotence and the slot-0/1
  pinning, `nextSlot` never reissuing after a remove, rename/lookup/fallback, the JSON
  round-trip and its stale-counter clamp, and `notifId` colliding for no kind in use across
  four slots while reproducing today's IDs for slots 0 and 1.
- **Device pass, Fold 7 cover screen, 2026-08-21 — four of seven steps confirmed** on a
  release-signed build installed over the live 2-account install (labels **Pro**/**Teams**):
  - **Upgrade — pass.** Both accounts intact, both custom labels carried across by the seed
    migration, identical usage (5-hour 34%, 7-day 24%) and an unbroken 12-point weekly
    curve, the pinned notification still posted at id 9100, no crash. Window pings (CCRM-17)
    are ToS-disabled (`pingEnabled` returns a hard `false`), so "armed pings still armed"
    was vacuous on this build — nothing to observe, not something that passed.
  - **Accounts screen — pass.** Two cards unchanged bar the ⋮; **+ Add account** below them;
    the "Profile names" section gone, with POLLING following directly. ⋮ opens
    Rename… / Remove account, the latter in the error colour.
  - **Add + rename — pass.** The third card appeared as "Account 3 · Not signed in", the
    per-account **Account 3 alerts** toggle appeared in the notifications list (proving that
    loop is registry-driven), and ⋮ → Rename… rendered as wireframed — 9/16 counter, and
    the "clear the field to go back to *Account 3*" line naming the real restore value.
    Renamed to "Side project" and the label propagated.
  - **Pinned "Show profile" chips — pass at four.** `Pro · Teams · Side project` on line one
    and `Account 4` wrapped onto line two: the `FlowRow` change works and nothing is clipped
    out of reach, which the old non-wrapping `Row` did. The new copy — "all alerts, from
    every account, fold into this panel" — reads correctly, in the **Huge number** style.
  - **Quick Settings tiles — pass.** All four services declared and queryable with the exact
    picker labels "Claude Personal" / "Claude Work" / "Claude account 3" / "Claude
    account 4", the two original class names preserved.
  - **Removal — pass, including the slot invariant.** The confirmation rendered exactly as
    wireframed and named **Pro** as the fallback. Removing the fourth account logged
    `[account][p3] removed — slot 3 retired, data deleted`; adding another and removing it
    logged `[account][p4] removed — slot 4 retired`. **Slot 3 was not reissued** — the
    on-device confirmation that a stale widget or tile cannot inherit a new account's data,
    and that the fifth-slot account correctly gets no QS tile. No crash either time.
- **Second device pass with a real third account signed in, same evening** (the user signed
  it in; the three accounts are now labelled **Personal**, **Work** and **Product**, keys
  `personal`/`work`/`p2`):
  - **Third tab and its data — pass.** Three tabs in a **fixed `TabRow`** at 411 dp, all
    labels legible at full width, confirming the fixed-up-to-three half of the strip rule.
    The Product tab shows its own fetched 5-hour and 7-day figures, its own window
    boundaries (19–26 Aug against Personal's 21–28), and its own **per-model Fable cap** —
    so the `limits[]` walk works on a registry-minted account.
  - **Storage key — pass.** With the diagnostics log at Debug, a manual refresh logged
    `[poll][personal] manual → OK`, `[poll][work] manual → OK` and **`[poll][p2] manual →
    OK`** — one sweep covering all three, and direct confirmation that the third account's
    key is `p2`, hence `usage-history-p2.jsonl` and `usage-sessions-p2.jsonl`. Automatic
    polls show the same three keys.
  - **History screen — pass.** Three tabs, and Product's tab shows only its own session log
    (one window) against Personal's thirteen, so the per-account file split is real.
  - **Pinned panel folding another account — pass, in the Huge number style.** With the
    panel switched to Product, the headline carried **Product's** own 5-hour figure, reset
    and bar, its 7-day bar and its Fable bar — while the strip between them was
    **another account's** folded pace event. That is the generalised `panelFor` working:
    under the old code "the other profile" was a single arbitrary pick, and it is now every
    other account merged newest-first.
  - **Quick Settings tiles — pass, all four runtime states.** The two pre-existing placed
    tiles kept working after being rebound from enum constants to slots 0/1 —
    `Personal 44%` and `Work 0% · not started`. Adding the two new entries gave
    **`Product 20% · resets in 3h 30m`** on `Slot2TileService` (live label, not the static
    "Claude account 3") and **`Claude account 4 · no account`** on `Slot3TileService` —
    the `STATE_UNAVAILABLE` state, greyed and inert, because slot 3 was retired earlier in
    the pass. The picker listed all four with the exact static labels, the two placed ones
    greyed out.
  - **Shortcuts — pass.** Exactly four dynamic shortcuts: three accounts plus "Refresh now".
    (This device reports `maxShortcutsPerActivity: 15`, so the cap did not bind here — the
    ordering rule is verified, the truncation branch is not.)
  - **Zero crashes** across both passes.
- **Filed off this pass: CCBG-16 (Stale Strip Label)** — a folded event strip keeps the
  account name it fired under, so the panel read `Personal · 5-hour window` above a
  `Pro: 7-day window will run out early` strip. Pre-dates CCRM-6 (the frozen-text store came
  in with CCRM-44 (One Surface)), but CCRM-6 made renaming one tap and gave accounts default
  names people will change, so a near-unreachable state is now easy to hit. Cosmetic.
- **Still unverified, with reasons:**
  - **The `ScrollableTabRow` switch at four accounts.** Needs a fourth real token. Both tab
    strips are still unobserved above three, so this stays a CCRM-15 (Above-Pace
    Verification) risk — the single most important thing to look at next.
  - **An alert on the third account posting standalone without cancelling Personal's** (the
    old ID collision). Not producible on demand: every alert kind needs a real trigger, and
    Product sat at 17–20% of a 5-hour window against 80/90/95 thresholds, with staleness
    six hours away and no expiry inside the seven-day horizon. What *is* established is the
    premise the fix rests on — `Slot2TileService` rendering Product's data proves
    `Product.slot == 2` on device, which is exactly the input `notifId` multiplies — plus
    the unit test covering every kind in use across four slots and slots 0/1 reproducing
    today's IDs.
  - **`MAX_STRIPS` overflow and the "+ n more" line at three accounts.** Only one condition
    was live across all three, so the cap was never approached.
  - **Signing out of Work only.** Skipped at the user's direction: Work is a live account and
    the test costs a re-sign-in.
  - **The widget config picker and widget repointing.** No widgets are placed on this device
    (confirmed by `dumpsys appwidget` and by the user), so there was nothing to observe —
    which also makes step 1's "placed widgets still point at the right account" vacuous here
    rather than passed. The picker's list source (`configuredProfiles()`) is exercised live
    by the tab strip and History, and its `FlowRow` by the pinned chips at four, but the
    screen itself was not opened.
  - **The inner screen's two-column accounts layout.** The phone stayed folded; the inner
    display is powered off then, so it captures black over adb.
- Worth completing before CCRM-7 so iOS inherits the flexible model instead of the 2-slot one.

---

## Needs design — decide the shape before building

### CCRM-125 · Plan Changes — an upgrade or downgrade is recorded and marked in History
- **Status:** **Filed 2026-12-02** (Robin) · needs a wireframe and a shared-core decision with Desktop before building
  (plan tags, readouts and History are shared, so talk to the Desktop session first) · Robin plans a ChatGPT Pro → Plus
  downgrade in about a month (around 2027-01-02); that is the real-world test.
- **Why:** usage is a percentage of the *current* plan's limit. A downgrade makes the same work read higher (Plus's
  limits are several times smaller than Pro's), an upgrade lower. Today the plan pill just changes on the next check
  (ChatGPT's `plan_type` in every usage reply, Claude's `/api/oauth/profile`, Gemini's `paidTier`) and nothing else
  knows: History shows an unexplained step, and that week's pace line, projection and Pace map position mix two plans'
  percentages.
- **Scope to design:**
  - Record each plan change per account (time, old label, new label) when a check reads a different plan; never from
    a sign-in or a first read.
  - Mark it in History and on the account's charts (a labelled marker such as "Pro 100 → Plus"). The old points stay as
    measured; no payload gives the limits, so they cannot be rescaled.
  - The week of the change: the projection and rate use only points read after the change; the pace readout says what
    it is based on.
  - A 5h window appearing or going with the plan already follows CCRM-121 (No 5h Hidden); check it on the real switch.
  - States: upgrade, downgrade, a change back within the week, a change while signed out, Team ↔ personal, Free.
- **Bug check on the real switch:** a weekly reset at the change, a sign-in that stops working, the 5h window
  appearing, the Summary ranking jumping.

### CCRM-119 · Share Tint — a model cap drawn inside the Weekly bar instead of its own row
- **Status:** **Parked, after v2.0** (Robin 2026-11-13) · mobile (iOS and Android); Desktop told once the design is
  frozen · first wireframe by Fable (high): `design/2026-11-13-model-share-tint.html`, decisions D1–D8 open
- **Why:** Robin, 2026-11-13: Claude's Settings › Usage draws Fable's use inside "Weekly limit · All models" as a lighter
  leading segment (Fable 55% of a cap that is "up to 50% of your weekly limit" → about 27.5% of the bar), so the separate
  Fable row could go. An option off the existing "Show model limits" switch; the row's pace line, projection and readout
  are knowingly lost when it is on.
- **Open (D1, Robin):** the share is in no payload, and it is **not one constant**: it has to be known per cap. Fable is
  50% of the Weekly limit; a cap such as Argon that is its own limit, not part of the Weekly usage, cannot be combined at
  all. Work out where each cap's share (or "not nested") comes from before any other decision on the page.

### CCRM-120 · Unofficial Note — a grey "Unofficial integration" box on every sign-in
- **Status:** **Built** for v2.0 (2026-11-19) · Android and iOS · wireframe `design/2026-11-19-unofficial-integration-note.html`,
  placement A approved by Robin 2026-11-19 ("Approve A"); variant B (a tick box) not built
- **Why:** the provider-terms research (`design/research/2026-11-19-mobile-apps-claude-antigravity.md`) settled that all
  three providers ship in every build, the stores included, with a generic note at sign-in that names no bans or terms.
- **What:** the note (title "Unofficial integration", a body naming Anthropic, OpenAI or Google) at the top of each sign-in:
  iOS between the sheet title and the steps; Android above the first button in the Claude and Gemini cards (their paste
  steps keep it) and under the ChatGPT sheet's title. ChatGPT only on Starting and Waiting. The Add account footnote opens
  with "Unofficial integration." (iOS) or is a new line under the divider (Android). Copy shared through
  `spec/mobile/fixtures/unofficial-note/cases.json`; spec `spec/mobile/surfaces/app.md` §6.2, §7.1–§7.4.
### CCRM-85 · Crash Capture — a crash's trace stays on the phone until the user shares it
- **Status:** **Shipped v1.9 (2026-11-05).** **Verified on the Fold 7 2026-10-01** (RUNBOOK v1.9 Step 7): Crash now → the system recorded APP CRASH (EXCEPTION) → the card on relaunch → the shared text carries no token, email or message; backing out keeps the card, picking an app ends it, Not now keeps it gone across a restart. **Built 2026-09-30** (RUNBOOK Step 4), ships v1.9; Step 7 forces a crash on the Fold 7.
  Wireframe rev B approved by Robin 2026-09-30 (`design/2026-09-28-v19-play-ready.mockup.html` §1 and
  §3). A fresh Opus judge's findings are adopted: a report is capped at 8,000 characters so eight fit
  one share intent, a failed share never crashes, the handler goes in at `attachBaseContext`, and every
  process start files the last crash, so a background crash loop keeps each trace. Option decided 2026-09-25 (Fable recommended, Astra
  reviewed: `concerns`, all adopted below). Decisions from the review (Robin, one question at a time):
  - **Position:** one app-wide card under the top bar, above the account tabs, outside the pager.
    At compact height (< 480 dp) it moves into the open page's scrolling column instead.
  - **Look:** neutral `surfaceContainer` card, grey outlined "!", "Not now" · "Share report". The
    title says "Cooldown crashed today at 9:41", or "stopped responding" for an ANR.
  - **Share** uses the chooser's `IntentSender` callback, so the card goes only once a target is
    picked (backing out keeps it). N reports: "Share sends all N, newest first".
  - **No trace kept:** Share stays. **Card whitelist:** `REASON_CRASH`, `REASON_CRASH_NATIVE`,
    `REASON_ANR` and the Java handler only; every other exit reason is logged only. The
    watermark starts at install or upgrade, so there is no card for pre-v1.9 exits.
  - **Crash reports card** in Diagnostics, **behind the 7-tap unlock** (Robin kept the 2026-09-16
    rule over Astra's concern): count, 30-day retention, Share and Delete; hidden when empty.
  - **Crash now:** the last Debug card, both flavors, with a confirm dialog. Its exception message
    carries a canary (a fake token and an email). The unit tests plant canaries in every retained
    field and in sample ANR and native traces; Step 7 checks the saved file and the shared text.
- **Why:** the app has no crash reporting. A tester asked whether Crashlytics was on; it is not,
  so CCBG-31 (Alert Crash) reached us as a chat message with no trace and had to be reproduced
  from logcat.
- **Decided against:** Firebase Crashlytics, Sentry/GlitchTip and ACRA's HTTP sender. Each sends
  data off the phone automatically, which breaks the "no servers, no analytics, no third-party
  network calls" promise in README, `.github/SECURITY.md` and the user guide, and would need a
  privacy policy and a third-party account. Turning any of them on later is Robin's call.
  ACRA's mail sender was close, but its default fields include SharedPreferences, which is a bad
  default for an app that holds OAuth tokens.
- **What:** built in, no dependency, no account:
  1. an `Application` class that installs a default uncaught-exception handler. It writes a
     scrubbed `last-crash.txt` to private, no-backup storage with an atomic write, as a bounded
     best-effort step that takes no AppLog lock, then hands the crash to the previous handler in
     `finally`, so the system dialog and process death are unchanged;
  2. `diag/CrashReport.kt`, pure and tested: the class, the frames up to a cap, and the version, SDK
     and model. **Exception messages are left out by default**, because OAuth tokens need no
     `Bearer` prefix to turn up in free text. Every capture and share path goes through one
     scrubber;
  3. `diag/ExitReasons.kt`: `ApplicationExitInfo` on launch as a supplement, for ANRs, native
     crashes and system kills. Reasons are classified, entries already caught by the Java
     handler are dropped as duplicates, a missing trace is tolerated, and the watermark moves
     only once an entry has been processed;
  4. a small next-launch card, *"Cooldown crashed on <date> · Share report / Not now"*, that
     shares the report through the existing Diagnostics share path. It tracks seen and dismissed
     separately and keeps reports for a bounded time. **It needs a wireframe first**;
  5. one sentence in the README and user guide: *a crash report stays on your phone until you
     share it.*
- **Done when:** a forced crash on the Fold 7 is captured, the card appears after the restart, a
  dismissed card stays gone, and the shared report contains no token, email or exception message.

### CCRM-65 · Accounts Redesign — a shorter, cleaner account card
- **Status:** **Shipped v1.7 (2026-09-25).** **Verified on the Fold 7, 2026-09-17** — compact cards, the amber ≤3-day expiry line, the three action cells, the ChatGPT variant and the two-column inner layout all as approved (rev D, 2026-09-11). Wireframe
  `design/accounts-redesign-wireframe.html`, drafted and revised the same day the brief was filed,
  after Robin pulled the work forward from "the update after this one".
- **Decided 2026-09-11, one question at a time:**
  - **Header:** mark · label · 8dp status dot (green = active, red = renewal stopped; TalkBack reads
    "Active" / "Needs re-auth") · plan chip · ⋮. The "Active" pill goes; the token tail moves to
    Details. Dot sits right after the label (rev D — rev C had it right-aligned and was rejected).
  - **Status line, relative only:** "Checked just now · renews in 1h 9m"; no renews clause when
    renewal has stopped. The clock time lives in Details.
  - **Conditional line** only when something is wrong: the CCBG-27 (Free Plan 403) plan notice
    ("Free plan: Claude doesn't report usage — upgrade to Pro, Max or Team to see numbers."),
    renewal stopped, rate-limited, and a new amber "Sign-in expires in 2d 14h — re-sign in to keep
    polling going." at **≤ 3 days** (Robin picked 3 over the notification's 7).
  - **Actions:** three equal cells, 20dp stroke icon over an 11sp label — Re-sign in · Clear ·
    Dashboard (ChatGPT: Sign in with a code · Clear · Settings). Icon-only and outlined-pill
    variants rejected. ChatGPT's Refresh button folds into the ↻ on the status line.
  - **Details** is the first item of the ⋮ menu (chosen over a status-line chevron), opening a
    dialog: last checked, last auto-renewed, expiry estimate with the provenance note, added, token
    tail.
  - **Removed:** Anthropic status / OpenAI status links (the main-screen error notice keeps them),
    the divider, the four always-on lines.
  - Measured 161dp per collapsed card, down from ~330; four accounts ≈ 1.1 screens from 2.5.
  - Rode along: the ChatGPT mark in the wireframe scaled 1.35x to match Claude's, as CCBG-23 (Mark
    Size Mismatch) already does in the app.
- **Brief, in Robin's words (2026-09-11):** "The Accounts tab in settings is just too long. Remove the
  Anthropic status link as well (along with the computer token option — done in CCRM-63 (Token
  Import Removal)) and put the usage dashboard on the same line as the Re-sign in / Clear buttons.
  Make all these three actions clear with an icon. See how else you can make this page look neat,
  clean and compact while still giving the info we need — a redesign of this page."
- **What the card carries today** (Fold 7 capture 2026-09-11, `design/research/2026-09-11-free-plan/accounts-tab.png`):
  mark · label · Active chip · plan chip · token tail · ⋮; "Last checked" + refresh icon; up to five
  status lines (plan notice, auto-renews, last auto-renewed, sign-in expires around, added); Re-sign
  in / Clear; a divider; Anthropic status / Usage dashboard. Four accounts run to about 2.5 screens.
- **Design questions for the wireframe:** which of the five status lines survive (the expiry
  estimate and "Added" are the candidates to fold behind a tap); whether Re-sign in / Clear /
  Dashboard become three icon buttons on one row with labels beneath, or a row of icon-only
  buttons with the label in a tooltip; where the CCBG-27 (Free Plan 403) plan line sits; the
  two-column inner-screen layout; ChatGPT's card (three actions today: Sign in with a code /
  Refresh / Clear, plus OpenAI status / ChatGPT settings) follows the same grammar.
- **Where it will land:** `SettingsScreen.kt` (`TokenCard`, `ChatGptAccountBody`, `QuickLinksRow`),
  `data/QuickLinks.kt` (status link becomes error-notice-only, per provider).

### CCRM-51 · Rails Gauge — the Mac's Rails instrument on the status-bar icon
- **2026-09-09:** Partially superseded by CCRM-61 (Settings Diet) — the Pie half is removed unverified; the Ring rails gauge stays.
- **Status:** **Verified on the Fold 7, 2026-09-17** — the Ring rails gauge in the status bar at 39%: orange usage arc, ink needle, in colour. Built 2026-08-26 (wireframe rev J). *Earlier note kept:* **NOT yet verified on the Fold 7** — no device was reachable
  when it was built, so this is not done until it has been looked at. First states to check:
  **no data** (the hairline alone), the **empty** rung on a light bar, and **100%** (the
  spent post over a closed red ring).
- **Why:** CCooldownMac shipped the **Rails** gauge (CCM-59/CCM-60 [Menu Bar]) and handed
  over the spec plus four follow-ups. Rails reads usage as a *length against marks* rather
  than a filled band, so the port puts both apps on one grammar — as CCRM-49 (Glyph
  Legibility) and CCRM-50 (Weekly Flag) already shared the ladder and the weekly flag.
- **Scope:** the status-bar / notification small icon only, in both round styles — **Ring**
  and **Pie**, reusing the existing `pinnedIconStyle()` setting rather than adding a
  preference (also the Mac's K2 decision, reached independently). Pie previously carried **no
  pace mark at all**, so this makes the chip a look rather than a choice between an
  informative icon and an uninformative one. **Bars unchanged** — both specs agree they keep
  the pace post — so the expanded panel is untouched. Battery and Number untouched. The
  rails *bar* cannot go in the status bar: CCRM-49's probe established the slot fits bitmaps
  by width, so a 22 × 4 bar would render at about 15 × 2.7 dp.
- **What it draws**, in order — extent · usage · red slice · hub · needle · spent post:
  - **Hairline** tracing the extent (ring) or a **faint 18% disc** (pie), at Ring's own
    11.2 dp footprint. The Mac's Ø/2−1 inset was rejected: a style chip should not cost 13%
    of the glyph.
  - **Usage** in the severity-ladder colour — the very same `Palette.barColor` value the
    notification's own gauge uses, so glyph and gauge can never disagree. 9% floor so 1%
    still reads as "started".
  - **A clock-hand needle** at the pace position, **pinned at the hub** — 1.79 dp at 85%
    with a 4.48 dp cleared halo (the Mac's J2 weights). This replaced the Mac's radial band
    tick, which at **7.6 px** was the weakest mark on the glyph. Their needle runs from the
    *centre*, but our hollow holds the weekly dot, firing their own degrade rule; pinning it
    at the dot keeps both features and makes the dot read as the pin a hand turns on.
  - **The 12 o'clock post only at a truncated 100**, as the sole "spent" cue. Chosen over an
    erased notch: a post is a cleared halo *with* an ink line in it, so a gap **and** a mark
    survive the QS tile's tinting. Drawn last, so when the needle lands near 12 the spent cue
    wins the overlap.
  - **Marks are neutral ink** — "time has no severity". This reverts CCRM-50's themed cool
    pace line here: the fill already carries the colour, so a coloured mark spends the glyph's
    one colour budget twice. `Palette.paceColor` and the partner table are retained,
    undrawn, as the shared contract the Mac still consumes.
  - **Red slice over the severity fill** — deliberately the opposite of the Mac's "never two
    alarms on one gauge": severity and pace answer different questions. **This meant no
    renderer change at all**: `RingRenderer`/`BarRenderer` already drew the pace-red
    regardless of severity, so what was filed as a defect became the specification.
- **7-day dot: four rungs, and a tightened contract.** **empty → grey → yellow → red**, one
  shape step then three colour steps, so the ladder survives the tile.
  - `EMPTY` (no usage) and `SPENT` (truncated ≥ 100) key on level alone and need no clock;
    `ABOVE`/`WITHIN` split on the shared `PACE_DEAD_ZONE`, so the dot flips at the exact poll
    the pace sentence does.
  - **`WITHIN` is wider than CCRM-50's `ON_PACE`** — it covers below pace too, where CCRM-50
    drew nothing. That made "no dot" mean either *healthy* or *no reading*; **"no dot" now
    means exactly one thing: no weekly reading.**
  - Which fixed a real flaw: a week with usage but **no reset clock** used to draw nothing,
    which under this ladder would have falsely claimed "no reading". It rests on `WITHIN` —
    there is usage so not empty, pace unjudgeable so never `ABOVE`.
  - **Why `EMPTY` is an outline, not a black dot** (recorded because it will be re-proposed):
    on a dark bar black ink reads as a hole and vanishes on true-black AMOLED — but the
    disqualifier is the **QS tile**, which tints every non-transparent pixel one colour, so a
    filled dot arrives fully inked and **becomes the `SPENT` rung**. "You have used nothing"
    would render as "your week is gone". An outline survives because it is a *shape*.
- **The honesty contract, now testable:** no reading → the extent alone, never 0%; **no usage
  → no needle even with a known clock** (a mark on an unused gauge measures nothing and reads
  as "just opened"); no clock → no needle and no red. The first two render **byte-identically**
  — the wireframe rasterises both and compares all 37 × 37 pixels in-page.
- **Alphas lifted for the 37 px canvas:** hairline 50% (Mac 35%), spent post 70% (Mac 55%),
  needle 85% (the Mac's own). Not a disagreement about the design — a smaller canvas. The
  hairline's weight matters most in the one state where it is the entire glyph.
- **Where:** `ui/UsageIcon.kt` (drawing), `ui/RingGeometry.kt` (`WeeklyFlag`, pure and
  unit-tested in `RingGeometryTest`), `ui/Palette.kt` (retained-contract note),
  `notify/PinnedNotification.kt` and `tile/UsageTileService.kt` (call sites; the notification's
  red toggle now reaches the glyph), `SettingsScreen.kt` (caption). Wireframe
  `design/rails-gauge-wireframe.html` (rev J, as built) — mocks at the true 14.1 dp and
  **rasterises to the real 37 px**, the discipline CCRM-49 established after CCRM-48 shipped
  unreadable. Findings flowed back to the Mac in `MAC-GAUGE-HANDOVER.md` ("Round two").

### CCRM-44 · One Surface — every alert folds into the pinned notification
- **2026-09-09:** Superseded in part by CCRM-61 (Settings Diet) — the folded event strips and their machinery are removed; the live condition strips (sign-in, stale, expiry, update) stay in the pinned panel.
- **Status:** **Done — built 2026-08-18, verified on the Fold 7 (pass completed
  2026-08-19)** (release-signed build, Huge number style — the user's own): with the
  panel switched to Teams (live re-auth state), the collapsed row showed "● Sign-in
  stopped working" in place of the reset line and the expanded panel stacked all three
  condition strips (re-auth red, stale red, expiry accent) above the 7-day bar, with
  **zero** standalone notifications from the app. The states still unobserved on
  2026-08-18 — event strips, the "+ n more" overflow line, and the update strip — were
  confirmed in the 2026-08-19 pass. Ships in the next release.
- **Revised same day, on device feedback:** the approved "other profile posts
  standalone" rule survived first contact for about an hour — the Teams re-auth
  posting beside a Pro panel was exactly the clutter the feature exists to remove.
  Now `Conditions.foldedInto` is simply "pinned on", and the panel carries **both**
  profiles: the unshown profile's condition strips are prefixed with its name (event
  titles already carry it), merged newest-first with the rest. Only the shown
  profile's staleness dims the headline number. Wireframe state 4 updated to match.
- **How it landed:** `UsageCache.FoldedEvent` store (per-profile JSON pref, replace by
  kind, pruned on read); `Conditions.panelFor` orders faults · events newest-first ·
  warnings · update and caps at `MAX_STRIPS = 3` with an overflow count; new `reauth`
  and `update` conditions (update reads the new `latestKnownVersion`, persists until
  the installed version catches up — resolving CCBG-12 (Status Icon Swap)'s
  once-per-version timeout tension — and respects "skip this version", though skip
  itself is only reachable on the pinned-off standalone notice); every `Alerts` post
  site branches on `Conditions.foldedInto` (dedup state advances identically either
  way, so unfolding never replays); `UpdateNotification.maybePost` early-outs when
  pinned is on without setting `lastNotifiedVersion`, so unfolding still gets the one
  post; reset strips live a fixed 30 min, other events follow `alertLifetime`; the
  always-on toggle's subtitle states the silence contract. Wireframe:
  `design/fold-all-alerts-wireframe.html` (approved 2026-08-18), kept until the
  event-strip states are seen on device.
- While the always-on notification is on and showing a profile, that profile posts **no
  other notification** — every alert becomes a strip in the pinned panel, on demand and
  silent by the user's explicit choice (decided 2026-08-18: the silence is the point, not
  a cost). Extends CCBG-12 (Status Icon Swap)'s `notify/Conditions.kt` from two conditions
  to the full set: re-auth and update-available become conditions; usage warnings, pace
  alerts and reset pings become timed event strips reusing `alertLifetime`. Pinned off, or
  the panel not showing that profile → alerts post standalone exactly as today
  (`Conditions.foldedInto` rule). Stack order red conditions · events newest-first · amber
  conditions · update; 3 strips max plus a "+ n more" line. The update strip persists
  until the installed version catches up, resolving CCBG-12's "once per version, ever"
  timeout tension for pinned-on users. The CCBG-12 group summary stays as the
  pinned-off safety net.

### CCRM-45 · Tracker Icon — replace the ring identity (formerly Mascot Icon)
- **Status:** **Done — hourglass (option B) built and verified on the Fold 7,
  2026-08-18** (release-signed install: app-drawer tile and the Settings → About
  rendition both match the wireframe). Ships in the next release; still unobserved:
  the themed/monochrome icon under a Material You launcher theme, and the status-bar
  16 px case (needs the pinned-off two-alert state). Wireframe history:
  round 3 approved — `design/tracker-icon-m3-wireframe.html` (Material 3 tonal
  treatment: palette seeded from Claude Orange, radial-gradient background,
  circle container, multi-tone sand). Round 2 (flat marks,
  `design/tracker-icon-wireframe.html`) judged too plain by the user. Round 1
  (mascot direction:
  `design/mascot-icon-wireframe.html`) was dropped by the user on review; the request
  for Anthropic's actual mascot artwork was declined — a publicly distributed repo
  can't carry their trademarked mark while the About screen says "not affiliated".
- New direction: the icon says **usage tracker**, the colour says Claude — a darker
  burnt orange (#A34A22) squircle so it stands apart from the Claude app's tile. Not a
  plain line bar, and still never readable as a percentage at 16 px (the constraint
  that killed the CCRM-42 (App Icon) arc). Options: signal steps (three ascending
  rounded bars), hourglass, dial with ticks, four-window ring (four equal segments —
  the four 5-hour windows a day holds). Foreground/monochrome layers plus the
  background colour resource change; the pinned notification's live meter icon is
  untouched. Third revision of CCRM-42.

### CCRM-47 · Crab Easter Egg — the mascot hiding in the app and the pinned panel
- **Status:** Planned, for fun — filed 2026-08-18, deliberately not scheduled.
- **What:** a crab mascot as an easter egg — somewhere in the app (candidate: the
  About screen after the same 7-tap ritual that unlocks debug, or riding the empty
  "Starts when a message is sent" state) and as a rare cameo on the always-on
  notification's expanded panel (e.g. peeking over the 7-day bar when every window
  sits at 0%). Needs a wireframe per working agreement 2 before building, including
  where it appears, how rarely, and how it stays out of the way of real data.
- **Constraint, settled during CCRM-45 (Tracker Icon):** not Anthropic's actual
  mascot artwork — this repo is publicly distributed and the About screen says "not
  affiliated", so shipping their trademarked asset is out. Same species, our own
  drawing: the original **plush crab** already designed and kept in
  `design/mascot-icon-wireframe.html` (option A2 — round body, mitten claws up,
  happy face) is the ready-made candidate.
- An easter egg is the right home for the mascot energy that lost the icon decision:
  the launcher identity stayed a tracker (hourglass), the personality goes here.

### CCRM-17 · Window Pings — start a 5-hour window on a schedule
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) — the dormant ping code, its alarms, permissions and channel are deleted; the ToS posture stands.
- **Status:** **Cannot run** (2026-11-19): Claude sign-in now asks for `user:profile` only, so
  the token has no `user:inference` and a ping would get 403. This is deliberate, for the store
  posture (`design/research/2026-11-19-mobile-apps-claude-antigravity.md`). Before that:
  **Disabled in-app** (2026-08-18) — ToS posture (see the Posture paragraph
  below): an automated inference call from a third-party client risks the *user's*
  account, so `UsageCache.pingEnabled` is hard-wired to `false` and the Settings
  section is hidden. Code retained dormant; a stored per-profile pref survives so a
  user's choice is restored if Anthropic ever sanctions third-party clients. The
  outstanding Doze test below is moot while disabled.
  - Previously: **Built and the premise is confirmed** (2026-07-31) · opt-in, off by
    default · one device test outstanding (a real 4am alarm in Doze)

- **HOW THE SERVER PICKS A WINDOW — measured, and this is what the feature rests on.**
  Two on-device observations on Personal:

  | Ping | Previous window ended | Gap | Resulting window |
  |---|---|---|---|
  | 2026-07-30 20:08 | 19:59 | 9 min | `[19:59 → 00:59]` |
  | 2026-07-31 07:09 | 00:59 | 6h 10m | `[07:00 → 12:00]` |

  So: **ping soon after a window expires and it chains** — backdated to that expiry.
  **Ping after a real idle gap and you get a fresh window, anchored at your message
  truncated down to the hour.** That is exactly what this feature needs: a 04:00 ping
  after an idle night yields `[04:00 → 09:00]`, and each renewal fires at the previous
  expiry and continues the chain — 09:00–14:00, 14:00–19:00, 19:00–24:00.
  - The competing hypothesis was a **fixed 5-hour grid** you can't move, which would
    have made pinging a no-op: you'd get those boundaries whether you pinged or not.
    It predicted `[05:59 → 10:59]` for the second test and is refuted.
  - **Correction to an earlier note here:** a single Work reading of `09:20:00` was read
    as "boundaries follow your message, so they never land on the hour". That was
    under-determined — it was almost certainly a *chained* window. Fresh windows do
    truncate to the hour.
  - **This relaxes the exact-alarm requirement.** Hour truncation means a ping at 04:03
    still yields `[04:00 → 09:00]`, so punctuality buys tolerance in *minutes*, not
    seconds. Exact alarms are still worth having — crossing an hour boundary costs a
    full hour — but the earlier "3 minutes late costs you all day" framing was wrong.
- **Shipped:**
  - `ApiClient.sendPing()` — `POST /v1/messages`, Haiku, `max_tokens 1`, body `"hi"`.
    No UA rule (the endpoint has no UA gate) and no Claude Code system preamble.
  - `data/PingSchedule.kt` — all the scheduling rules as pure, framework-free logic so
    they're testable: skip/ping/stop, the next alarm time, the cutoff, the renewal
    bound, and `windowMoved()`. 16 tests in `PingScheduleTest`.
  - `ping/PingScheduler.kt` — `AlarmManager.setExactAndAllowWhileIdle`, one alarm per
    profile, degrading to inexact (and saying so in the UI) when the permission is
    absent. `ping/PingAlarmReceiver.kt` re-decides at fire time, then re-arms;
    `PingBootReceiver` re-arms after a reboot.
  - `UsageRepository.sendWindowPing()` — sends, then **re-reads usage to verify a window
    actually opened**. A 200 that didn't move `resets_at` is reported as a failure.
  - `UsageCache` ping prefs, per profile, `pingEnabled` defaulting to **false**.
  - `Alerts.notifyPingFailed` on its own `ping_alerts` channel, `IMPORTANCE_HIGH`.
    Silent on success.
  - Settings → **Window pings**: account chips, master switch, first-ping time,
    renewals (None/1/2/3), never-ping-after, the planned slots, the live real boundary,
    an exact-alarm warning with a grant button, the last outcome, and **Test ping now**.
  - `UsagePollWorker` re-arms the chain after every poll, since `resets_at` only
    changes when we poll.
- **Design decisions worth keeping:**
  - **Per profile, off by default on both.** A ping spends real quota on an automated
    request, so enabling it on a Team account stays the user's explicit act.
  - **The chain follows the observed `resets_at`, never anchor + 5h.** A session the
    user starts at 03:00 owns 03:00–08:00; the 04:00 ping is skipped and the next is
    armed for 08:00, not the configured 09:00. Fixed wall-clock alarms would stay an
    hour out of phase all day.
  - **Lateness is surfaced, not hidden** — "fired 6m late" — because the window really
    did shift by that much.
  - **A failed attempt does not consume a renewal**; it retries at 1/3/8 minutes and
    then notifies.
  - **`windowMoved` needs a minute of movement**, not inequality. `resets_at` drifts
    ~1.3s with nothing happening (CCBG-4), so an exact test would call drift a success
    and the feature's own safety check would be the thing lying.
- **Verified on-device 2026-07-31:** a ping opens a window from cold, and the boundary
  truncates to the hour (both in the table above).
- **Still to verify:** that a 4am alarm actually fires on time in Doze on the Fold 7,
  and that the deferred verification (CCBG-5) reports success once rather than
  spuriously. Needs an unattended overnight run — see the ping log below.
- **Fixed along the way:** [CCBG-5](BUGS.md) — verification ran inline, so a working
  ping reported failure and then entered the *send*-retry backoff, firing roughly four
  pings where one was wanted. Send and verify are now separate alarms.
- **Not done:** no widget or tile surface for pings, and no battery-optimization
  exemption prompt — `setExactAndAllowWhileIdle` should be enough, so that only gets
  added if real drift shows up.
- **Why:** The 5-hour window starts on your first message, so its boundaries are an
  accident of when you happened to start working. Pinging on a schedule makes them a
  choice: 4am–9am, 9am–2pm, 2pm–7pm, 7pm–midnight is four windows covering 20h, all
  aligned to the user's day instead of to whenever they first opened a terminal.
  An unused window costs nothing against the 7-day budget, so an early ping is close
  to free.
- **Mechanism:** reading usage does not start a window — only a billed inference call
  does. So a ping is `POST https://api.anthropic.com/v1/messages` with the same bearer
  we already hold, `anthropic-beta: oauth-2025-04-20`, `anthropic-version: 2023-06-01`,
  cheapest model, `max_tokens: 1`, body `"hi"`. `OAuthSignIn.SCOPE` already requests
  `user:inference` ([OAuthSignIn.kt:35](app/src/main/java/com/robin/claudeusage/data/OAuthSignIn.kt#L35)),
  so no re-sign-in is needed.

- **Spike part 1 — the edge gate (DONE, 2026-07-30, tokenless):** `/v1/messages` has
  **no User-Agent gate**, unlike the token endpoint. Fixed-bogus-bearer probes across
  `claude-code/2.1.214`, `okhttp/5.4.0`, curl-default and empty UAs *all* returned an
  identical clean `401 authentication_error` — `"OAuth access token is invalid."` —
  i.e. every shape reached real auth validation rather than the opaque
  `429 rate_limit_error` WAF block that cost us five rounds in v0.12. Presence or
  absence of `anthropic-beta` made no difference, nor did adding the Claude Code
  system preamble. An `x-api-key` control returned a *different* error
  (`"invalid x-api-key"`), confirming the OAuth bearer path is distinct and live.
  **Consequence:** `ApiClient` needs no third UA rule — a ping can go out on OkHttp's
  default UA, and the two-opposite-UAs comment at the top of the file stays a
  two-endpoint story.
- **Spike part 2 — the token half (DONE, 2026-07-30, WORK/Team account):** a real ping
  returned **HTTP 200**.
  1. **`user:inference` IS honoured for a third-party caller.** No 403 — unlike the
     `setup-token` route, which 403'd on `user:profile` (v0.11 notes). Response was a
     normal `message` object, `stop_reason: max_tokens`.
  2. **The Claude Code system preamble is NOT required.** The plain body succeeded on
     the first attempt, so the `"You are Claude Code…"` system block never had to be
     tried. Don't send it.
  3. **Cost is invisible.** 8 input tokens, 1 output; `percent` read 55 both before and
     after, i.e. below the reporting granularity. An early ping really is ~free.
  4. **UA is irrelevant here** (see part 1) — the ping went out on curl's default UA,
     standing in for the app's `okhttp/<ver>`.
  - **Still unobserved:** a window was already open (55%, `resets_at` 09:20 UTC), so
    "ping with nothing open actually starts one" wasn't directly demonstrated. Everything
    else points to yes — it's the documented model and the app's own `"Starts when a
    message is sent"` copy — but it's inference, not observation. Confirm on a cold
    morning before shipping.
- **Windows do NOT round to the hour** — `resets_at` came back `09:20:00`, so boundaries
  follow the first message, not the clock. Good news for the 4/9/2/7 plan (a 04:00 ping
  really can yield an 09:00 boundary) but it means **the slots are only as clean as the
  alarm is punctual**: fire at 04:03 and you own 04:03–09:03 forever after. Two
  consequences: exact alarms are mandatory (below), and the UI must display the *actual*
  boundaries from `resets_at` rather than the idealised times the user configured —
  otherwise the app lies to them by a few minutes, all day.
  - Granularity is not fully pinned: `:20:00` is consistent with truncation to the
    minute, or to 5/10/20 minutes. One sample can't separate those. Worth a second
    reading whenever a window starts naturally.

- **Schedule model — chain off `resets_at`, don't use fixed wall-clock alarms.**
  Fixed 4/9/2/7 alarms desynchronise the first time the user works off-grid: a session
  started at 3am owns 3–8am, the 4am ping lands *inside* it and does nothing, and every
  later slot is an hour out of phase for the rest of the day. Instead:
  - **Anchor** at a user-set first-ping time (4am).
  - **Guard:** before pinging, check for an open window via `session.resetsAt`
    ([Models.kt:9](app/src/main/java/com/robin/claudeusage/data/Models.kt#L9)). If one is
    open, skip the ping and re-arm for its actual `resetsAt`.
  - **Chain:** after each successful ping, re-arm at the *observed* `resetsAt`, never
    at anchor + 5h.
  - **Stop:** at a user-set renewal count (1–3, the user's "renew or not") or a
    wall-clock cutoff (midnight). Both, probably — whichever comes first.
  This yields exactly the 4/9/2/7 slots on a clean day and self-corrects on a messy one.
- **Scheduling primitive:** `work/Polling.kt`'s WorkManager is inexact and drifts in
  Doze — fine for refreshing a widget, wrong here, because a renewal that fires 20
  minutes late leaves a 20-minute hole in the coverage the feature exists to provide.
  Needs `AlarmManager.setExactAndAllowWhileIdle` + `SCHEDULE_EXACT_ALARM`/
  `USE_EXACT_ALARM` (API 31+), plus a battery-optimization exemption prompt for
  reliability. `USE_EXACT_ALARM`'s Play policy restrictions don't bite us — the app is
  GitHub-sideload only.
- **Verify, don't assume.** After each ping, refresh usage and confirm `resetsAt`
  actually moved. A silent 4am failure is the worst outcome in the feature: the user
  wakes at 8am *believing* they have a fresh window and doesn't. Notify on failure,
  stay silent on success. Retry with short backoff if the device was offline.
  - **The "moved" test must be tolerance-based** — an exact comparison would report
    success even when the ping did nothing. `resets_at` is recomputed server-side and
    drifts ~1.3s between polls with no change at all (see
    [CCBG-4](BUGS.md)), so require a move on the order of minutes, not milliseconds.
    A real new window jumps ~5h; anything under a minute is noise. Getting this
    backwards would make the feature's own self-check the thing that lies.
  - Same tolerance applies to the pre-ping "is a window already open?" guard.
- **Make it legible:** record ping-started windows in `SessionLog` so history can
  distinguish them from organic ones. Otherwise the history bars quietly fill with
  0%-used windows and stop meaning anything.
- **Posture:** this moves the app from *reading* telemetry to *consuming* subscription
  inference from a third-party client — a step further than the Feb-2026 ToS
  clarification the v0.7 legal check already put us on the wrong side of (which is why
  we're sideload-only and never Play Store). Same account, same quota, same call the
  user's own client makes; but it should ship **opt-in and off by default**, with the
  toggle stating plainly what it sends and on whose quota. Not a silent background
  behaviour.
- **Naming:** "Ping" reads like a connectivity check. Prefer **Start window** or
  **Reserve window**.

### CCRM-3 · Unified Theming — one theming system for widgets & notifications
- **2026-09-09:** Phase 1 superseded by CCRM-61 (Settings Diet) — one pinned style (Huge number) and one glyph (Ring) remain; phase 2 is moot with the widgets gone.
- **Status:** Phase 1 done (2026-07-27) · phase 2 designed (2026-07-30) · phase 3 needs design
- **Phase 1 shipped — notification styles.** `pinnedStyle` pref, chip selector under
  **Settings → Pinned notification**, four options, default unchanged (`gauge`) so
  nobody's notification moves under them:
  - `gauge` — the original ring.
  - `number` — `drawNumberTile()` puts a solid plate in the large-icon slot with the
    digits at 58% of the bitmap (44% at three digits so `100%` still fits). Roughly
    twice the old number for no platform risk.
  - `progress` — no bitmap: `setProgress()` plus the percentage leading the title.
  - `big` — `notif_big_number{,_expanded}.xml` under `DecoratedCustomViewStyle`, 32sp
    collapsed / 44sp expanded. **32, not the 40 first sketched:** the collapsed content
    area is short and taller text clips on some skins. The bar is a drawn bitmap rather
    than a tinted `ProgressBar`, which sidesteps the RemoteViews tint API differences.
    This is the one style that wants testing on more than one phone.
  - Rejected: a giant-number *expanded-only* panel. It spent the most space on the
    7-day window, which matters less than the 5-hour one.
- **Combines the old "widget themes", "5h widget", and "bigger notification" items.**
  They were three overlapping asks; building theming three separate times is how we'd
  end up with three inconsistent looks. Define **one** set of tokens, then have every
  surface draw from it.
- **Two axes, deliberately separate — the design decision of 2026-07-30.** The four
  phase-1 options are not themes, they are **layouts**: `gauge`/`number`/`progress`/`big`
  change what is drawn, not what colour it is. "Transparent" is the opposite — a **token**
  with no layout consequence. Keeping them in one undifferentiated list is exactly how we
  arrive at the settings zoo this item used to worry about. So:
  - **Tokens** — accent, bar shape, background mode, text contrast, text scale. One set,
    app-wide, in `ui/Palette.kt`. Every surface reads them; none defines its own.
  - **Layouts** — what a surface draws. Scope differs per surface: **global** for the
    notification (there is only one), **per widget instance** for widgets (two widgets may
    legitimately differ — a transparent number on one page, solid bars on another),
    **fixed** for the in-app screen.
- **The in-app screen gets tokens only — no per-card configuration.** Decided 2026-07-30.
  ***Reversed 2026-09-17*** by CCRM-72 (Main Screen Redesign): the widgets this screen was the reference rendering for left in v1.6, and per-account card order, visibility and a density token are now built there.
  It is the one surface with the room and the full context, so it should be the *reference*
  rendering of the token set rather than another thing to style. Its real complaint is
  length, not looks — two 192dp charts stand between the 5-hour bar and the credits card —
  and that is density, not theming. Not filed: if the scroll ever becomes the top
  complaint, one "trend charts: always / when they project / off" chip is the whole fix.
- **Settings scope, capped up front:** widgets get **four** controls — layout, background,
  accent, and which elements show (profile name / refresh icon / "updated 4m ago" footer).
  Nothing else. Settings holds the **defaults** a newly placed widget inherits; `WidgetPrefs`
  holds per-instance overrides; one **"apply to all N widgets"** action exists because
  changing the accent must not mean long-pressing every widget in turn.
- **Previews are schematic on purpose.** A Glance composable cannot be rendered inside the
  config activity, so any preview is a second renderer that will drift from the first.
  Better an obvious diagram than a subtly wrong mockup.
- **Approach — build order:**
  1. **Tokens.** Extend `ui/Palette.kt` into a theme model (accent, bar shape, background
     mode, text contrast, text scale). Model only — no UI, no behaviour change. Mirror the
     token names into `BEHAVIOR-SPEC.md` (the shared contract — see CCRM-8) so a second
     client inherits the same vocabulary instead of inventing one.
  2. **Prerequisite: CCRM-4**, before any cosmetic option exists. Shipping a look you can
     only change by deleting and re-adding the widget is the worst possible discoverability
     for a cosmetic feature. **This inverts the old dependency** — CCRM-4 gates phase 2,
     not the reverse.
  3. **Phase 2a — "huge number" widget layout** *(ship first: cheapest, and it proves the
     split).* A port of `notif_big_number.xml` to `widget/BarWidget.kt` — weighted left
     column (label / bar / reset) with the percentage trailing, bold and large. `BarWidget`
     is already this content; the percentage just moves out of `HeaderRow`. Needs **no
     bitmap**: Glance's `LinearProgressIndicator` takes a `ColorProvider`, which is the very
     thing whose RemoteViews inconsistency forced the notification to draw its bar by hand.
     No new provider, no new drawing code.
     - **`BarWidget` must leave `SizeMode.Single`.** Today a 4×1 and a 2×1 render
       identically; a big number has to know its width. Move to `SizeMode.Responsive` with
       width buckets (~30sp narrow / 38sp medium / 46sp wide).
     - **No spans in a Glance `Text`,** so `drawNumberTile()`'s superscript `%` at 0.42× is
       unavailable. Use a bottom-aligned `Row` of two `Text`s instead.
     - **Three digits step down 0.77×** — the same ratio `drawNumberTile()` already uses
       (0.60 → 0.46), for the same reason.
     - **The number takes the warning colour** along with the bar. Unlike the chart, which
       deliberately splits two different risk signals across two channels (CCRM-12), this is
       one signal with no channel to conflict with — and a 7dp bar is a weak place to say
       "97%".
     - **The percentage still truncates**, per
       `BEHAVIOR-SPEC` §2 (see CCRM-8). Considered unifying it with the
       credits card's rounding and **rejected 2026-07-30**: truncation never overstates, so
       a window at 99.7% must read 99 rather than claim a limit the user has not reached —
       and at 46sp that matters more, not less. The visible consequence is that windows and
       credits can differ by a point on the same screen; that is the intended trade.
     - Narrow buckets drop the trailing clock time first, keeping the countdown.
  4. **Phase 2b — background token.** Solid / translucent / none, across both widget
     providers. **The translucent middle option is the one most people actually want:**
     `Color.Transparent` is one line, but `GlanceTheme.colors.onSurface` is chosen by system
     dark mode, not by the wallpaper behind that particular widget, so light text on a light
     wallpaper reads as a bug. Hence the paired text-contrast control (auto / light / dark).
  5. **Phase 2c — Settings → Widgets.** The defaults block plus "apply to all N".
  6. **Phase 3 — ring layout.** Large centre percentage in a circular fill ring, as a
     **layout option on the existing providers, not a third provider** — another entry in
     the launcher's widget picker is a real cost, and only earns it if the ring needs its own
     square default size. Glance has no Canvas, so this one *does* need a bitmap: extract the
     drawing so CCRM-13 shares that extraction rather than repeating it. Cap dimensions and
     cache per size bucket — a RemoteViews transaction has a size limit.
     **Overridden 2026-08-13 by explicit user decision:** the Mac-parity faces ship as
     dedicated providers — CCRM-39 (Ring Widget), CCRM-40 (Mini-Rings Widget), CCRM-41
     (Pace Widget). The ring drawing extraction this phase wanted now exists as
     `ui/RingRenderer.kt`; what remains of phase 3 is only migrating
     `PinnedNotification.drawGauge` / `UsageIcon` onto it, and the layout-*option* idea
     stays open for the existing bar providers only.
- **Verification:** every layout wants looking at on real hardware before it is called done
  (CCRM-15 exists because a state shipped unobserved), then a figure in `release/docs`.
- **Open questions:** does the mascot asset need licensing sign-off before it ships inside a
  widget ring — phase 3 only, nothing earlier needs it. *(Resolved: "how many themes is
  enough" — the four-control cap above.)*

### CCRM-25 · Card Layout — reorder cards, hide rows, and move the rest behind "more"
- **Status:** **Shipped v1.7 (2026-09-25).** **Verified on the Fold 7, 2026-09-17** (built under CCRM-72 (Main Screen Redesign)). **Building under CCRM-72 (Main Screen Redesign), 2026-09-17** — the CCRM-3 (Unified Theming) in-app ruling it waited on is reversed there; the layout sheet, the never-blank invariant and the per-account store are specified in that entry. Wireframe rev E approved 2026-09-17.
- **Why:** The main screen is a fixed vertical list and its real complaint is length — CCRM-3
  says so directly: "Its real complaint is length, not looks — two 192dp charts stand between
  the 5-hour bar and the credits card — and that is density, not theming." That entry then
  deferred the fix to a hypothetical single chip ("trend charts: always / when they project /
  off"). OpenQuota's answer is better and more general.
- **What OpenQuota does:** every metric carries three independent properties — `enabled`
  (show at all), a `MetricSection` of `AlwaysVisible` or `OnDemand` (above or behind a
  "more" disclosure), and a position in a drag-to-reorder list. Its normalization then
  guarantees **at least one enabled metric stays always-visible**, so the screen can never be
  configured into blankness. That invariant is the part people forget to build.
- **The decision this needs:** CCRM-3 ruled that "the in-app screen gets tokens only — no
  per-card configuration", on the grounds that it should be the *reference* rendering of the
  token set. **This item argues that ruling was about the wrong axis.** Visibility and order
  are not styling: they don't create a second look to keep consistent, and they're the direct
  fix for the density complaint CCRM-3 itself raised and punted. If that reading is rejected,
  the fallback is CCRM-3's one-chip version and this item closes.
- **If it proceeds:**
  - Order and visibility per profile, since Personal and Work are used differently.
  - Their `MAX_PINS_PER_PROVIDER = 2` maps onto **which readings reach the pinned
    notification and the tile** — both surfaces are space-starved and currently hardcode
    their content (CCRM-1 notes the notification is "already tight on space").
  - Bundle `DensityPreference::{Default, Compact}` — a compact mode is a one-token answer to
    the same complaint and doesn't need the reorder UI to ship first.
- **Interacts with CCRM-6 (Multi-Account) — resolved 2026-08-21:** the registry exists, so
  "build it on the two-slot model and migrate later" is moot. "Per profile" now means per
  registered account, and any ordering/visibility token has to be stored per `profile.key`
  and read through `registry.all()` from the start. It also raises the stakes on the pinned
  notification and the tile: `MAX_PINS_PER_PROVIDER` was a two-account question, and four
  accounts' worth of readings competing for the same space-starved surfaces is a harder one.

### CCRM-31 · Combined Total — one aggregate reading across every account
- **Status:** Needs design · medium · **wireframe rev B on review
  (`design/combined-total-wireframe.html`, 2026-08-27) — Q2–Q5 open**
- **Decided 2026-08-27 — spent-only, and the CCBG-6 gate is designed out rather than argued
  past.** Rev A carried a combined denominator (`53% of $190.00` in the ring centre, a
  `$90.22 left` footer), both leaning on the monthly cap standing in for a credit balance
  the API does not give us. **Both lines are gone.** `spend.used` is present and real and is
  the question this item was filed to answer; `spend.balance` is not, so nothing is claimed
  from it. The **share ring is unaffected** — it never needed a denominator, which is why it
  is a share rather than a gauge — and two states stop existing, since nothing is measured
  against a cap. Per-account caps stay on each profile's credits card, where they are scoped
  to the account that set them. This supersedes the CCBG-6 (Credits Denominator) gate below.
- **Note (CCRM-6 (Multi-Account), 2026-08-21):** "both accounts" below is now "every
  account". The ring's slice count comes from `configuredProfiles()`, not from two, and
  `MINIMUM_SPEND_SLICE_SHARE` earns its keep at four slices rather than being nearly
  redundant at two.
- **Why:** Nothing in the app answers "how much have I spent in total". Personal and Work are
  always shown separately — and CCRM-20 deliberately went further, giving each profile the
  full width and pointing at the widgets for both-at-once. That decision was about *windows*,
  which genuinely aren't comparable across accounts. **Money is.**
- **What OpenQuota does:** a donut ring with one slice per provider, a period switcher (Today
  / Yesterday / 30 days) and a metric switcher (cost / cost-per-million-tokens / tokens),
  with a `MINIMUM_SPEND_SLICE_SHARE = 0.025` floor so a tiny slice stays visible rather than
  collapsing to a hairline.
- **What ports:** the ring and the slice-floor, over `SpendCredits` (CCRM-1) — two slices,
  Personal and Work, against the combined limit. **Not** the period or metric switchers:
  those are driven by local token logs we don't have (see the not-portable note below), and
  our credits figure is a running monthly total, not a per-day series.
- **Open questions:**
  - Where does it live — its own card at the top of each profile, a third pager page, or the
    History screen? A third pager page reopens the CCRM-20 question about what the pager is
    for, so probably not.
  - What happens when only one account has a credit budget, or the two are in different
    currencies. `SpendCredits` carries `currency` per account and we have never seen anything
    but USD — so the honest behaviour is to refuse to sum across currencies and show them
    separately, not to assume.
  - ~~**Gated on [CCBG-6](BUGS.md).**~~ **Resolved 2026-08-27** by the spent-only decision
    above: with no combined denominator there is no aggregate of denominators to be wrong.
- ~~**Shares the ring drawing** with CCRM-3 phase 3 and CCRM-13.~~ **Stale.** CCRM-39 (Ring
  Widget) already landed the extraction — `ui/RingRenderer.kt` is the shared bitmap ring. A
  multi-slice donut is *different geometry*, not a parameter of a single-value ring, and this
  one is drawn in Compose on a live screen rather than rasterised for Glance. CCRM-31 reuses
  RingRenderer's stroke and gap conventions and adds `ui/ShareRingGeometry.kt`; it neither
  inherits nor owes the Canvas-to-bitmap extraction.

### CCRM-52 · Spend Meter — spend per day, week and month, from the cumulative counter
- **Status:** Needs design · medium · filed 2026-08-27
- **Why:** Asked for directly — a day/week/month usage dashboard "like a network usage or
  power usage app gives me". The framing is the right one: `spend.used` is a **cumulative
  counter**, so differencing it across polls gives spend-per-bucket exactly the way a power
  app turns a meter reading into a daily bar. Nothing in the app shows spend *over time*;
  CCRM-1 (Credits Display) shows the running total and CCRM-31 (Combined Total) shows how
  it splits between accounts, but both are a single instant.
- **Token counts are not this item, and never will be.** The same request asked about
  *tokens*. The payload has **no token field anywhere** — `limits[]` carries `percent`,
  `resets_at`, `severity` and a model display name; `spend` carries currency. OpenQuota's
  token dashboard reads Claude Code's own JSONL logs out of `~/.claude` and prices them
  against a bundled LiteLLM snapshot; a phone has neither the logs nor the install. The
  appendix already rules this out — see *Everything downstream of local Claude Code JSONL
  logs*. **This item is money over time, which the appendix does not rule out:** it rules
  out token counts and *priced* estimates, not differencing the API's own money figure.
- **What ports from the existing surfaces:** the History screen already owns day/week bars,
  the profile tab strip and a 5-hour/7-day toggle, so spend wants to be a **third mode
  there**, not a fourth screen. Needs no `spend.balance`, so CCBG-6 (Credits Denominator)
  does not gate it.
- **The five constraints that shape the design** — every one of them is a state to draw
  before any code, per working agreement 2:
  1. **Forward-only, no backfill.** `HistoryStore` records percent and prunes at 8 days
     (`MAX_AGE_MS`), so there is nothing to reconstruct. Day view is useful in a week,
     week view in a month, month view in a quarter.
  2. **The counter resets monthly.** A *decrease* in `usedMinor` means a new billing month.
     The delta across that boundary must be attributed to **nothing** rather than guessed,
     or the reset renders as a spike.
  3. **Bucket edges are only as sharp as the poll cadence.** Phone off or dozing overnight
     puts a 14-hour gap in one bucket. Range **sums stay exact**; day attribution is fuzzy
     at the edges, and the surface has to say so — the same disclosure duty as CCRM-30
     (Estimate Honesty).
  4. **Most days read $0.00 for most people.** Credits only tick once a plan window has
     actually run out. A dashboard that is usually empty is the real product risk, and the
     empty state is the first thing to wireframe, not the last.
  5. **The current month is already on the card.** `spend.used` *is* this month. The new
     information is past months and the day/week shape — so the month view has to justify
     itself against a figure the user can already see.
- **Do this part first, whatever happens to the dashboard:** extend `HistoryStore.record`
  to persist `credits.usedMinor` + `currency` + `exponent` alongside the percentages, and
  give spend its **own retention** — the 8-day prune is right for a 7-day window curve and
  fatally wrong for a month view. Cheap now, and the series cannot be created retroactively
  later, which is the whole reason to start. Interacts with CCRM-14 (Clear History), whose
  clear must reach the new store, and with CCBG-1 (History Retention) on ownership.
- **Open questions:** whether month buckets are calendar months or billing months (the
  counter resets on the billing boundary, which we only observe indirectly, by the decrease);
  whether the combined-across-accounts series is in scope or strictly per-account like the
  rest of History; and whether a bar chart or a stepped line reads better for a quantity that
  is mostly zero.

---

## Later — larger, still on the path

### CCRM-12 · Trend Chart — make the trend chart readable
- **Status:** Done (2026-07-29)
- **Why:** The sparkline was 44dp of bare line — no scale, no plot points, no marker
  for the present. You couldn't read a value off it or tell where "now" was.
- **Shipped** (`ui/Sparkline.kt`, 96dp canvas):
  - a dot on every real fetch, so polling gaps show instead of being smoothed away;
  - a hairline and larger marker on the newest sample, directly labelled;
  - an **even-pace diagonal** from (start, 0%) to (reset, 100%) — above it means
    usage is outrunning the window;
  - dashed guides at 80/90/100% in the alert colours from `Palette.barColor`, so the
    chart and the notification thresholds agree, labelled in a right-hand gutter;
  - a 14% area fill under the observed curve;
  - the projection as a dashed tail to a hollow, labelled endpoint;
  - an x axis with window start, `now`, and reset — clock time for an hours-long
    window, **dates** for a days-long one (a 7-day window starts and ends on the same
    weekday, so `Fmt.dayTime` printed the same label twice; `Fmt.dayMonth` added);
  - burn rate appended to the caption (`· 0.4%/h`).
- **No more silent absence:** when a gate fails the block says which — "Not enough
  history in this window yet to chart a pace" or "Usage hasn't moved enough yet to
  project a pace". Silence was indistinguishable from a bug, which is exactly how
  CCBG-2 stayed hidden.
- **Follow-up shipped the same day — pace made the point of the chart:**
  - Both charts **192dp**, and the 5-hour one always draws, even flat. A chart that
    appears and disappears moves everything below it; a stable position is worth more
    than avoiding an empty state.
  - The even-pace diagonal is now the **limit line**, not decoration: 2.5dp at 0.85
    alpha with long dashes, in the 80% warning yellow so it reads as the same class of
    object as the threshold guides. Legend moved to the top-left — the one corner
    neither the curve nor the diagonal occupies, since both start bottom-left — with a
    bottom-right fallback for the rare heavy-usage-very-early case.
  - **The area fill splits at the diagonal:** usage colour below, warning colour above.
    The overshoot wedge shows *when* the crossing happened and by how much, which
    recolouring the whole curve would flatten into a single verdict — and which would
    also contradict the usage bar right above the chart, coloured by absolute percent.
  - Above the diagonal carries a faint wash. **Dark mode gets its own opacities**
    (wash .07→.10, overshoot .30→.34, below-fill .18→.20): 7% red over near-black is
    invisible. Nothing here is an automatic light-mode flip.
  - Curve colour still means **absolute usage**, from the same `barFill` as the bar
    above it. The chart carries two different risk signals — how close to the wall
    (guides) and whether you'll reach it (diagonal) — and they don't share a channel.
  - Pace readout replaces the retired **Days elapsed** bar: `N points below even
    pace` / `On even pace` / `N points above even pace`, the last in the warning
    colour and bold. A **±3 point dead zone** (`PACE_DEAD_ZONE`) stops the verdict and
    its colour flipping every poll while usage sits on the line.
- **Days elapsed retired** from the app card, the large `UsageWidget`, and
  `BarWidget`'s options. `daysElapsedWindow` became `Palette.elapsedPercent(window,
  windowLengthMs)`, generalised off 7 days so the 5-hour chart gets the same readout.
  Widgets already placed as `"days"` fall through to the 7-day bar, which is what the
  figure was derived from.

### CCRM-14 · Clear History — let the user clear usage history
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): the ⋮ reads Details… · Clear usage history… · Rename… · Accent colour… · Remove account; the dialog names both stores and the account, and Cancel closes it with nothing cleared; the destructive branch was not run (no account named expendable) and rests on the unit test · **Built 2026-09-25** (RUNBOOK.md Step 5; device pass at Step 7): the ⋮ item, `ClearHistoryDialog` and `UsageRepository.clearHistory` (both stores, then `Surfaces.refresh`); shown on a signed-out card too, since Clear keeps history · was Planned · **in the v1.8 arc** · placement decided 2026-09-25 (Robin): "Clear usage history…" in the Accounts-tab card ⋮ beside Details and Remove, confirmed in the `RemoveAccountDialog` shape naming both stores; calls `HistoryStore.clear` + `SessionLog.clear` + `Surfaces.refresh`. **Wireframe rev D approved 2026-09-25** (§9b): the ⋮ reads Details… · Clear usage history… · Rename… · Accent colour… · Remove account; the dialog "Clear usage history?" names "8 days of trend history" and "a year of session and weekly history" for that account only, says the account, its sign-in and settings stay, and confirms with "Clear history"
- **Why:** CCBG-1 decoupled history from the credential lifecycle, which was right — but
  it left *nothing* able to clear it. `HistoryStore.clear()` and `SessionLog.clear()` are
  both callerless. Someone genuinely switching the account behind a profile slot has no
  way to start clean, and their new account inherits the old one's trend line.
- **Approach:** an explicit, confirmed action rather than a side effect of anything else —
  "Clear usage history" under the account card or Settings → Usage history, with a
  confirmation naming what goes (the 8-day sample history *and* the year-long session log,
  which must be cleared together or the bars and the sparkline disagree).
- **Deliberately not:** wiring it back into "Clear credentials". That's what CCBG-1 was.
- **Overlaps CCRM-6 (Multi-Account), 2026-08-21 — but does not close.** Account removal gave
  `HistoryStore.clear()` and `SessionLog.clear()` their **first callers**, and the
  "switching the account behind a profile slot" case above is now served by remove-then-add:
  the new account gets a fresh key and slot, so it cannot inherit the old one's trend line.
  What is still missing is clearing history *without* dropping the account — the same
  confirmed action, on a card that stays. That is what this entry is now for.

### CCRM-15 · Above-Pace Verification — verify the above-pace chart state on a device
- **Status:** **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): Above pace, At 100% and No data drive every placed face; the ribbon shows on faces ≥160 dp tall, the dot on the shorter; the Main banner turns it off and the faces return to real data; a reboot resets it to Off (`am kill` cannot take the process while the pinned notification's foreground service runs — not a defect, and not force-stop) · **Observed 2026-08-04** · synthetic series **Built 2026-09-25** (RUNBOOK.md Step 5; device pass at Step 7): `data/SyntheticSeries` applied at the two read seams every surface draws from, `UsageCache.snapshot` and `HistoryStore.points` (the notification and the widgets read the cache directly, so the repository alone would have missed them); alerts, reset checks and the fetch read `realSnapshot`, so a synthetic 100% never fires a real alert; sign-in state stays real; the series is anchored when switched on; the History screen's closed-window bars (SessionLog) stay real; `SyntheticSeriesTest` proves no store changes · **collapsed notification, rev E (2026-09-25; Fable, checked by Astra):** the collapsed row was too short for rev D's band (the 32 sp figure clipped), so collapsed views drop it — the single row ends its title line with a 7 dp #B388FF dot, the Duet puts a 6 dp one on its First half beside the condition dot (`Duet.labelClampDp` counts 11 dp per dot), both read "Synthetic data" to TalkBack; the builder's content text is prefixed "Synthetic data · " for surfaces that never draw the custom views; expanded views keep the band, and the expanded Duet draws no condition strip under synthetic (band + strip overrun its cap). Emulator (API 36): dot and TalkBack label seen on the single row; the Duet is unit-tested only. Seen there with synthetic Off too, so not rev E's: the collapsed row's third (reset/strip) line clips on the Pixel skin — check the Fold 7 at Step 7 · synthetic-series override was planned **in the v1.8 arc** (RUNBOOK.md Step 5; rule R8 of the v1.8 section, 2026-09-25): a Debug-section chip row "Synthetic series: Off / Above pace / At 100% / No data" in the **release** build behind the 7-tap unlock; a process-wide in-memory holder `data/SyntheticSeries`, applied where `UsageRepository` hands out a snapshot so chart, bars, rings, the notification and the widgets render one series; never written to a store (unit-tested); marked wherever it shows — a SYNTHETIC DATA banner on Main that is also the off switch, a strip on the notification, a marker on every widget face (**rev D, 2026-09-25**: the violet "SYNTHETIC" ribbon on faces 160 dp tall or more, a 7 dp violet dot on the shorter ones; the notification carries a full-width "SYNTHETIC DATA" band above its row; the Main banner reads "SYNTHETIC DATA · tap to turn off"); resets to Off with the process. The harness half moves to CCRM-84 (Faces Gallery)
- **Why:** The pace chart's warning half — the amber overshoot fill, the wash over the
  above-pace region, and the bold warning-coloured readout — had **never rendered on real
  hardware**. Every window on every account sat below pace, so it had only ever been seen
  in a wireframe. It shipped in v1.1 unobserved.
- **It crossed on its own, exactly as this entry guessed it might.** Caught while
  verifying CCRM-20 on the Fold's inner screen: the **Work** 5-hour window was at 32% with
  pace at 24%, and every warning element rendered — the wash over the above-pace region,
  the amber overshoot fill from the point the curve crossed the diagonal, and CCRM-20's tap
  callout picking up the warning colour for `32% · +8 vs pace`. Captured as
  `release/screenshots/chart-above-pace-work-fold-inner.png`.
- **No defect found in it.** A label collision was filed off this screenshot and
  retracted the same day — the two labels are separated by construction, see
  [CCBG-7](BUGS.md). Worth recording that the state came up *clean*, since the entry was
  written on the assumption that an unobserved state is probably hiding something.
- **The one blemish**, well under bug threshold: a 100% projection's `~100%` label is
  drawn across the pace diagonal and its own dashes. A surface-coloured backing, like
  CCRM-20's callout uses, would settle it. Not filed.
- **Still worth building: the debug-only synthetic above-pace series.** This sighting was
  luck, and it's *not* repeatable — the window resets and Work drops back below pace. The
  override remains the only way to inspect the state on demand, which matters for any
  future change to the warning colours, and for re-capturing the guide shot on a device
  whose window isn't obliging.
- **Then:** the guide still illustrates only the below-pace case, and the capture above is
  usable for the swap as-is.
- **The bar and ring half is now observed too** (2026-08-13, CCRM-43 (Bar Pace Marks)).
  Work's 5-hour window crossed during that day's device pass and every over-pace element
  rendered on real hardware: the in-app bar's red segment, the same on the pinned
  notification, and the red arc on both ring faces — the last of which exposed and then
  confirmed the fix for a cap defect nobody could see while no window was over pace.
  Like the chart sighting above, this one came up **clean**, and like it, it was luck
  rather than a repeatable test.
- **The harness that would make it repeatable** (same change):
  `DebugFacesActivity` renders every above-pace bar and ring state — the dead zone, both
  sides of the strict boundary, each red-off variant — through the real renderers, with
  no obliging window required. **But it is a debug-build activity, and the debug build
  can't be installed beside a release-signed one** (same `applicationId`, different
  signature), so on the phone that actually has the app it stays out of reach. Uninstall,
  a second device, or an emulator is the price today; an `applicationIdSuffix` on the
  debug build type would remove it, and was declined on 2026-08-13 in favour of waiting
  for a natural crossing. The *chart* half is still uncovered either way: its warning
  half needs the synthetic series, not a fixture.

### CCRM-13 · Chart Widget — standalone chart widget
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) together with CCRM-41 (Pace Widget), which delivered it.
- **Status:** Done (2026-08-13) — **delivered as CCRM-41 (Pace Widget)**, which is a
  superset (on-face 5h/7d toggle, pace sentence, state table). The text below stays as
  the historical sketch; the extraction question it raises is answered in CCRM-41's
  entry (semantic layer shared via `SparkGeometry`; pixel-level unification declined).
- **Why:** The trend chart answers "will I run out before the reset" better than any
  bar, and that's worth having on the home screen without opening the app.
- **Approach:** A new widget rendering `UsageSparkline`'s content, with the window
  (5-hour ↔ 7-day) and profile chosen at placement, like `BarWidget`. Glance has no
  Canvas, so the chart has to be drawn to a bitmap and shown via `Image` — the same
  approach `PinnedNotification` already uses for its panel, so the drawing code wants
  extracting from the Compose Canvas into something both can call.
- **Depends on:** CCRM-4 would let a placed instance be reconfigured without
  re-adding it.
- **Shares its extraction with CCRM-3 phase 3.** The ring layout needs the same
  Canvas-to-bitmap escape hatch for the same reason. Whichever ships first should do the
  extraction properly — one drawing surface both can call — rather than solving it twice.

### CCRM-11 · Tile Reset Time — Quick Settings tile shows the 5-hour reset
- **2026-09-09:** Removed by CCRM-61 (Settings Diet) together with the Quick Settings tile.
- **Status:** Done (2026-07-27)
- **Why:** The tile spent its one subtitle line on the 7-day percentage. The 5-hour
  reset is the number that changes what you do next.
- **Shipped:** `tileSubtitle` pref — `countdown` ("resets in 2h 14m", default) or
  `clock` ("resets 4:12 PM"), chips under **Settings → Quick Settings tile**. The
  countdown reads better; the clock can't go stale, because the tile only recomputes
  in `onStartListening()` and a shade left open freezes the countdown. `Fmt.timeOnly()`
  added for the day-less rendering, honouring the 24-hour setting.
- **Dynamic icon:** the tile icon is now drawn per-reading and fills as the window
  burns, in whichever status-bar icon style is set. The drawing moved to
  `ui/UsageIcon.kt`, shared with `PinnedNotification`.
- **No theme colour on the tile:** Android tints QS tile icons itself, exactly as it
  does status-bar icons, so the icon is an alpha mask — level shows through fill only.
  The theme and warning colours can't reach it. Left to the system default.
- **Also fixed:** the `startActivityAndCollapse(Intent)` lint error — the deprecated
  overload is still the only option below API 34 and minSdk is 31, so it's suppressed
  with a note rather than removed.

### CCRM-5 · Per-Profile Notification — Work section as its own pinned notification
- **2026-09-09:** Re-scoped into CCRM-62 (Duet Notification) — the always-on notification carries two accounts instead of a second notification.
- **Status:** Planned
- **Why:** Today only Personal can be pinned. Heavy Work users want both windows live
  at a glance.
- **Approach:** `notify/PinnedNotification.kt` and `Alerts.kt` already ID-namespace
  Work (`+100`); extend the pinned notification to run one instance per enabled
  profile, each with its own channel/icon/style so they're distinguishable in the
  status bar. Add per-profile "pin this" toggles in settings.
- **Rewritten by CCRM-6 (Multi-Account), 2026-08-21.** "Only Personal can be pinned" is now
  "only one account at a time can be pinned" — the picker lists every registered account.
  The ID namespacing this leaned on is no longer `+100` for Work but `kind + slot * 100` for
  any slot, so a per-account pinned notification has a collision-free ID scheme waiting for
  it. The per-profile toggles become a per-account list rather than a second checkbox, and
  the feature now has to answer a question two accounts hid: **how many pinned
  notifications is too many**. Note also that CCRM-44 (One Surface) already carries every
  account's condition strips inside the single panel, prefixed with their labels, which is
  most of what "both windows live at a glance" was asking for — so the case for this needs
  re-making before it is built.

### CCRM-24 · Share Card — share a usage snapshot as an image
- **Status:** **Weekly first built on Android 2026-11-06** (parity wireframes rev B §6, the iOS half's approved design; Robin: "Yes, build Android from it"): rows ordered by the Headline rule, a 24 sp lead figure, the trend follows the lead, the ring stays the 5h, a spent week leads red and dims the 5h row and the ring; renders in `design/research/2026-11-06-share-card-weekly-first/`; not yet seen on a device (the v2.0 Fold 7 pass) · **Shipped v1.8 (2026-09-27).** **Verified on the Fold 7 2026-09-26** (RUNBOOK.md Step 7 re-run over USB, release build of 20328c3; captures in `design/research/2026-09-26-v18-device-pass/` 20–52): the preview renders ring, bars with pace and resets, the full 5h trend and the wordmark (`49-usb-inner-share-preview.png`); Share opens the system chooser; not sent · **Built 2026-09-25** (RUNBOOK.md Step 6) — not yet seen on a device; the Step 7 pass shares one from the Fold 7. Renders: [design/2026-09-25-share-card-renders.html](design/2026-09-25-share-card-renders.html). Calls made at the build (Fable, checked by Astra): Share works in synthetic mode and the card carries the widgets' violet "● SYNTHETIC" ribbon, keyed to the drawn snapshot's own provenance; the ⋮ shows whenever the open account has a reading ("Main screen layout" still needs ≥2 cards); the PNG is square and full-bleed (the preview rounds it). The trend is the full chart (guides, pace diagonal, axis, dots, now line, projection) at 120 dp rather than rev D's sparkline — Fable and Astra split, **Robin chose the full chart**. Planned · medium · **in the v1.8 arc** (Robin, 2026-09-25: wireframe now, build last, ships in v1.8 only if ready — the release does not wait). **Wireframe rev D approved 2026-09-25 — build** (RUNBOOK.md Step 6). **Scope: only the account open when Share is tapped** (Robin, against the all-accounts recommendation): an 88 dp ring with the figure, the name and "as of 6:29 PM, Thu Sep 25", the 5h and Weekly bars with pace readouts and absolute resets, that account's 5h trend, a small COOLDOWN wordmark. Gate lifted by CCRM-83 (Ring Renderer); `share/ShareCard.kt` at 4× (1440 px wide) from `RingRenderer`, `BarRenderer` and a `ChartBitmap` read from `530781f`; render-then-preview, then `ACTION_SEND` with `FLAG_GRANT_READ_URI_PERMISSION` on a `FileProvider` cache-path URI (`cacheDir/share/`, earlier files deleted before each render, the folder emptied on app start; nothing written outside app cache); entry in the Main ⋮ menu ("Share snapshot"). Privacy rules below unchanged
- **Why:** People screenshot this app today. A composed card is better than a crop of a
  screenshot, and unlike on desktop, sharing is a first-class Android surface — this feature
  is a better fit here than in the app it's being copied from.
- **What OpenQuota does:** `src/lib/shareCard.ts` is 757 deliberate lines — a 360pt-wide card
  rendered at **4× scale**, with the quota bars, their pace labels, a trend sparkline and the
  spend ring, all drawn from the same palette as the live UI.
- **Approach:** draw to a bitmap, write to cache, hand out a `content://` URI via
  `FileProvider` and `ACTION_SEND`. **This is the third caller for the same extraction**
  CCRM-13 and CCRM-3 phase 3 both need (Glance has no Canvas; `PinnedNotification` already
  works this way) — three callers is enough to justify doing it properly once rather than
  three times.
- **Privacy, decided up front:** the card must not carry the account's email, the plan tier,
  or anything identifying beyond the profile's own label — the user is about to post it. A
  render-then-preview step before the share sheet, so nothing leaves without being seen.
- **Nice detail worth keeping:** the 4× scale. A card that looks crisp in a chat thread has to
  be drawn well above display density.

### CCRM-37 · Contract Tests — fail the build when copy or colour drifts
- **Status:** Planned · medium
- **Why:** The sharpest idea in the OpenQuota repo, and it lands on a problem we already
  named. CCRM-8 asks for exactly this discipline across clients — "when a core bug is found,
  add a failing fixture to `contract/` first so both clients go red until fixed" — and
  CCRM-15 exists *because a visual state shipped unobserved*. Right now nothing mechanical
  stops Android drifting from `BEHAVIOR-SPEC`.
- **What OpenQuota does — three distinct kinds:**
  - `verify-provider-registry-contract.js` greps named source files and **fails CI if an
    identifier is hardcoded outside the registry**. Our analogue is the threshold and
    breakpoint constants: `Palette.barColor`'s 80/90/100, the alert thresholds, and
    `PACE_DEAD_ZONE` should exist in exactly one place, and a test should prove it.
  - `uiLanguage.test.ts` asserts against **raw component source** that the type scale, the
    warning colour on the critical marker, and specific Settings labels haven't changed. Ugly
    and effective: it catches the class of change that compiles, renders, and is wrong.
  - `visual-parity.test.ts` renders each icon and asserts its **exact brand fill**.
- **What we'd build:** unit tests pinning the `BEHAVIOR-SPEC` §2 and §5 numbers (the
  truncate-never-round rule for windows, the rounding rule for credits — CCRM-3 phase 2a
  settled that they deliberately disagree, which is exactly the kind of decision that gets
  "fixed" by a future reader), plus the dark-mode chart opacities from CCRM-12, which are
  currently four magic numbers with a comment.
- **Then the bigger prize:** run the Android parser against the Mac repo's `contract/fixtures/`
  instead of its own captured payload. CCRM-8 flags this as not done and notes it "would make
  parser drift between clients impossible to miss".

### CCRM-35 · Layout Reset — undo a customization mistake
- **Status:** **Shipped v1.7 (2026-09-25).** **Verified on the Fold 7, 2026-09-17** (built under CCRM-72 (Main Screen Redesign)). **Building under CCRM-72 (Main Screen Redesign), 2026-09-17** — the *Reset layout* button on the layout sheet, confirmed in the `RemoveAccountDialog` shape. Wireframe rev E approved 2026-09-17.
- **Why:** Any reorder/hide UI needs a way back, and "put it back how it was" is not something
  a user can reconstruct by hand once they've dragged six things.
- **Approach:** OpenQuota's `reset_provider()` restores one account's layout to defaults while
  **preserving its enabled and detected state** — the reset is scoped to layout, not identity,
  which is the distinction that makes it safe. Then `customizationHistory.ts` snapshots the
  previous layout so the reset itself can be undone, gated behind a confirmation sheet.
- **Fits an existing pattern:** CCRM-14 already specifies a confirmed destructive action for
  clearing history. Same component, and worth building it once for both.

---

## Bookends — major efforts, gated on the above

### CCRM-7 · iOS — an iOS version of the app
- **Status:** **Planned, unparked 2026-10-23** — Robin lifted the Android-only rule; built in this
  repo under `ios/` per [docs/ios/PLAN.md](docs/ios/PLAN.md), split into CCRM-92 (Shared Spec),
  CCRM-93 (iOS Spike), CCRM-94 (iOS App) and CCRM-95 (Dual Release). Distribution is still the
  limit: personal iPad first, colleagues only through the EAM360 paid account. *(Earlier: behind
  CCRM-8 (Mac), reordered 2026-07-30 · gated → v2.0.)*
- **No longer the next platform.** Mac goes first. iOS is held up by **distribution, not
  readiness** — the full argument lives in CCRM-8 and isn't repeated here, but the short
  version is that sideloading is a first-class path on Android and a dead end on Apple's
  phone, so the same app reaches far fewer people for far more work. Nothing about the
  design below is in doubt; only its position in the queue changed.
- **What would move it back up:** a distribution route that doesn't depend on App Store
  review — most plausibly the EU's alternative-distribution regime, or Anthropic
  sanctioning third-party clients so review stops being a coin toss.
- **Why / when:** Build only after most of the above has settled, so we port a stable
  design rather than a moving one. Targeted for v2.0.
- **Approach:** New iOS app. Port the model/repository layer conceptually; reuse the
  API/OAuth learnings. WidgetKit for widgets; iOS Live Activities / notifications are
  the closest analog to the Android pinned notification (there's no true always-on
  persistent notification, so expect a design adaptation here).

### CCRM-8 · Mac Menu-Bar — desktop Mac menu-bar app
- **Status:** Planned · **next platform** · **new repo** — decided 2026-07-30
- **2026-10-23:** the desktop repo now also takes Linux and Windows, and the shared spec's master
  moved to this repo's `spec/` — CCRM-92 (Shared Spec), [docs/REPO-STRUCTURE.md](docs/REPO-STRUCTURE.md).
- **Reordered ahead of CCRM-7.** Mac now comes before iOS. iOS is parked on
  distribution, not on readiness: sideloading is a first-class path on Android and a
  dead end on Apple's phone (App Store review would read the Claude Code OAuth
  impersonation as unauthorised use of a third-party service; TestFlight external
  testing needs Beta App Review; ad-hoc caps at 100 devices/year with annually
  expiring profiles; a free-account sideload re-signs every 7 days). The Mac has no
  such gate — a notarised direct download works — and it has real background
  execution, so threshold alerts and polling behave properly. Same audience, a
  fraction of the friction.
- **Product shape:** menu-bar-first, mirroring the Android widget/app split.
  - **Menu-bar icon** — the always-visible gauge, the Mac's answer to the Android
    home-screen widget and the pinned notification. Fills as the 5-hour window burns.
  - **Click/hover preview** — a popover with the 5-hour, 7-day and per-model bars plus
    countdowns. The glanceable layer.
  - **Full window on open** — details, history, charts and settings, same information
    architecture as the Android app.
- **New repo, not this one.** The decisive reason is the release stream:
  [UpdateCheck.kt:25](app/src/main/java/com/robin/claudeusage/data/UpdateCheck.kt#L25)
  polls `releases/latest`, which GitHub resolves **repo-wide** regardless of tag
  naming. Publish a Mac release here and it becomes "latest" for every installed
  Android client; `normalize()` only strips a leading `v`, so a `mac-v0.1` tag splits
  to a non-numeric first component, compares as 0, and every phone silently reports
  "you're up to date" forever — while the update checker is the only channel we have
  for telling people to update. Already-shipped v1.1 clients cannot be patched out of
  this. Secondary reasons: no shared build tooling (Gradle/JDK vs Xcode/SwiftPM), two
  signing stories, and a public README/docs set framed entirely around Android.
- **Shared code is deliberately *not* the plan.** Only ~510 of 6,770 lines are
  Android-free, and they are Kotlin against OkHttp/`org.json` — unusable from Swift.
  Real sharing would mean a KMP core (Ktor + kotlinx.serialization + an expect/actual
  settings layer), i.e. rewriting the most empirically fragile code we own — the
  byte-identical authorize-URL encoding and the usage parser — on a shipped app. Poor
  trade, and the menu bar needs Swift regardless.
- **Shared *contract* instead — written 2026-07-30, lives in the Mac repo under
  `contract/`.** Platform-neutral spec and test data, deliberately **not** kept here:
  this repo stays Android-only. Three parts: `API-CONTRACT.md` (endpoints, the
  two-opposite-User-Agents rule, PKCE details, token semantics, backoff),
  `BEHAVIOR-SPEC.md` (thresholds, colour breakpoints, projection maths, history
  bucketing, alert dedupe), and `fixtures/` (captured payloads with expected parse
  results, plus projection and history cases, all language-neutral JSON). A new client
  implements against the fixtures rather than rediscovering the schema. **Do not fork
  this repo to start another client** — start clean and copy the contract in.
  - If a third client ever appears, split `contract/` into its own repo and submodule
    it into each. With two clients and one developer that was over-engineering.
  - The Android client does **not** currently run against these fixtures — its own
    `UsageParserTest` still holds the captured payload separately. Wiring Android to
    the shared fixtures would make parser drift between clients impossible to miss;
    worth doing if the two ever disagree.
- **Platform mapping:** Keychain for tokens (replaces `EncryptedSharedPreferences`),
  `ASWebAuthenticationSession` for the OAuth browser trip, `NSBackgroundActivityScheduler`
  or a `launchd` agent for polling (replaces WorkManager),
  `NSStatusItem` + `NSPopover` for the menu bar, `UNUserNotificationCenter` for alerts.
  **The WAF risk is resolved (2026-07-31):** an explicit `CCooldown/1.0` UA on the token
  endpoint is accepted — a real code exchange returned 200 on the Work/Team account and
  the Mac app has been polling since. Useful new fact for both clients: the gate is not
  an allow-list of known libraries, it rejects *recognisable* shapes (`claude-code`,
  browser-like, `curl`) and empty. Recorded in API-CONTRACT §2.
- **Sync discipline once there are two clients:** keep `CCRM`/`CCBG` here as the single
  ID space; label every issue `layer:core` (must reach both) or `layer:platform` (stays
  local); when a core bug is found, **add a failing fixture to `contract/` first** so
  both clients go red until fixed. Android at v1.1 is the reference implementation —
  where behaviour is disputed, it is correct until the spec is deliberately changed.
- **Parity is bandwidth-bound, not architecture-bound.** Android leads; Mac follows and
  may lag. Say so publicly rather than implying parity we won't sustain.

### CCRM-18 · Mac Desktop Widget — a WidgetKit widget on the macOS desktop
- **Status:** Planned · gated on CCRM-8's menu bar working · **Mac repo**
- **Why:** macOS 14+ lets a widget be dragged out of Notification Center onto the
  desktop. That's the closest Mac analogue to the Android home-screen widget, and the
  original point of the project — usage visible without opening anything.
- **Why it's attractive here and wasn't on iOS:** WidgetKit widgets normally live on an
  opportunistic timeline budget (~40-70 reloads/day), which is what made the iOS story
  weak (CCRM-7). On the Mac that constraint doesn't bind: the menu-bar app is **always
  running**, so it writes each fresh reading into a shared container and calls
  `WidgetCenter.shared.reloadAllTimelines()`. The widget is then exactly as fresh as the
  app's own polling, with no dependence on its own budget.
- **Approach:** a WidgetKit extension target in the Mac app. Needs three things that
  don't exist yet, which is why it's gated:
  1. A real `.app` bundle (a bare SwiftPM executable can't host an extension).
  2. An **App Group** container so the app and the widget share the last reading —
     the widget must never fetch or hold a token itself.
  3. **Consistent code signing** across app and extension. The self-signed local
     certificate CCRM-8 needs anyway (to stop the Keychain re-prompting on every
     rebuild) covers this.
- **Sizes:** small (one window's ring + reset), medium (5-hour + 7-day bars), large
  (both windows, per-model caps, credits) — mirroring the Android widget buckets so the
  layouts can be reasoned about once. Reuse `BEHAVIOR-SPEC` §5 breakpoints; desktop
  widgets get a tinted/monochrome treatment in some modes, so don't rely on colour
  alone to carry the warning.
- **Not a replacement for the menu bar.** The menu-bar item is the always-visible
  surface; the widget is a second, larger one. Ship it after the menu bar is solid.

### CCRM-19 · Mac Surface Themes — glass / plain / character, beyond the accent colour
- **Status:** Backlog · **Mac repo** · gated on the main window existing
- **Why:** The 12 accents (BEHAVIOR-SPEC §5) only change one hue. On the Mac the
  *material* of the popover and window is a bigger part of how the app feels than the
  accent is, and it's the one place a Mac client should look like a Mac app rather than a
  port. Three candidates, in ascending order of effort:
  1. **Glass** — the macOS 26 material. Verified present in the MacOSX26.5 SDK:
     `NSGlassEffectView`, `NSGlassEffectContainerView`, `NSGlassEffectViewStyle`
     (`Regular` / `Clear`), plus SwiftUI's `GlassButtonStyle`. **Constraint:** the package
     targets macOS 14, and glass is 26+, so this has to sit behind
     `if #available(macOS 26, *)` with a graceful fall back to the current material —
     or the minimum gets bumped, which is a bigger decision than a theme.
  2. **Plain** — a flat opaque background, no vibrancy or blur. Not just a taste option:
     translucency over a busy wallpaper is the main legibility complaint about menu-bar
     popovers, and a solid panel is the accessible answer. Pairs with
     `NSWorkspace.accessibilityDisplayShouldReduceTransparency`, which should force this
     theme regardless of the setting.
  3. **Character** — a Claude-flavoured skin: mascot glyph in the popover header, warmer
     terracotta surfaces, softer corners.
- **Trademark constraint on the character theme — decide before building.** Shipping
  Anthropic's actual mascot artwork means redistributing their asset from a public repo,
  which is a step beyond the "unofficial client" position the project already occupies
  (see the README's risk notice). Two safe versions: *original* art that evokes the
  aesthetic without copying the asset, or artwork the user draws themselves. Either is
  fine; lifting the official file is the thing to avoid. Personal-use-only lowers the
  practical risk but doesn't change what a public repo is doing.
- **Approach:** extend `DisplaySettings` with a `surfaceTheme` alongside `accent`, and
  resolve material in the view layer only — `CCooldownCore` must stay free of AppKit, so
  the theme is a token the core carries and the view interprets, exactly as `accent`
  works now.
- **Gated on the main window** because a theme picker needs somewhere to live, and
  because judging three materials on the popover alone would be judging them on the
  smallest surface.
- **Android note:** glass has no Android counterpart, and Material You already covers
  dynamic colour there. This one is deliberately platform-specific — it does **not** go
  into the shared `BEHAVIOR-SPEC`, unlike the accent palette.

---

## Someday / Maybe

### CCRM-9 · News Feed — Claude news in the unused space (free sources only)
- **Status:** Idea — needs a free, stable source
- **Context:** Personal and Work each have ~half a page free below the refresh button.
  The old plan was a Twitter/X feed (see CCRM-10) — dropped as paid/fragile. The
  *goal* still stands: surface Claude-related news there.
- **Approach — only if a free, durable source exists:** e.g. Anthropic's news/blog
  **RSS/Atom** feed, or a GitHub releases feed — things with a stable contract that
  won't break every few weeks or require payment. Setting to toggle on/off and pick
  the source. **Do not build against anything that needs a paid API or scraping.**
  Until such a source is confirmed, this stays an idea.

---

## Dropped

### CCRM-10 · X Feed — Twitter/X feed in unused space
- **Status:** Dropped
- **Why:** Reading a public X timeline reliably now needs a paid API tier, and
  scrape-based approaches break constantly. Not worth coupling the app's stability to
  it. Superseded by CCRM-9 (free-source news only).

---

## Appendix — what does *not* port from OpenQuota

Written 2026-08-04 with CCRM-21 … CCRM-38, so the same ground isn't re-covered. OpenQuota
(github.com/deviffyy/OpenQuota) is a desktop app that reads the developer's own machine. Most
of what looks enviable in it depends on that, and no amount of Android work recovers it.

**Everything downstream of local Claude Code JSONL logs.** OpenQuota scans `~/.claude` (and
`CLAUDE_CONFIG_DIR`) for the CLI's own usage records. A phone has no Claude Code install and
no logs, so all of this is structurally unavailable, not merely unbuilt:
- Today / Yesterday / Last-30-days **token counts**, and the daily series behind them.
- **Estimated spend in dollars** for a subscription account — their headline number.
  *Re-examined 2026-09-16 and the ruling holds, so the next person who admires a desktop tool
  finds the answer already written: `limit_dollars`/`used_dollars`/`remaining_dollars` on the
  window objects are null across five independent clients and nine accounts (April–September
  2026), Claude Code's own client ignores them, and ClaudeCodeUsage — the VS Code extension whose
  dollar figures prompted the question — computes them from a hardcoded per-token table times
  token counts read out of `~/.claude/projects/**/*.jsonl`. See CCRM-69 (Window Dollars).*
- The **per-model token breakdown** with variants, and its `unknownModels` reporting.
- The whole **`pricing/`** subsystem: bundled LiteLLM and models.dev snapshots, refetched
  daily, with a compact codec and defaulting rules (cache-write defaults to the input rate,
  cache-read to a tenth of it). Impressive and irrelevant to us.

*Re-crawled 2026-09-16, because the question came round a third time — this is the short answer
to "but how does OpenQuota show a cost donut?".* Its cost for Claude and Codex is
`tokens × price-per-million` in `src-tauri/src/pricing/rates.rs`, over token counts walked out of
`~/.claude/projects/**/*.jsonl` and `~/.codex/sessions/`, priced from LiteLLM, models.dev and its
own hand-maintained supplement. Three things worth remembering: even **Cursor's** remote CSV export
returns *token counts*, not dollars, so that figure is estimated too; the `costUSD` already present
in some Claude Code log lines was computed by the CLI's own bundled table when it wrote the line,
never billed by Anthropic; and OpenQuota labels the lot honestly — the tooltip under the donut says
*"Estimated locally, so it may be off"*. **Two providers really do hand it billing-true dollars:**
GitHub Copilot org billing (`/orgs/{org}/settings/billing/usage/summary`, but the token comes from
the local `gh` config — desktop-only) and **OpenRouter** (`/api/v1/key` returns real
`usage_daily`/`weekly`/`monthly`, authenticated by a static API key a phone *could* hold). That
OpenRouter case is the single genuine counterexample to "a phone can never show real spend" — and
it is ruled out permanently by CLAUDE.md anyway. **None of Claude, ChatGPT or Antigravity has such
a path.** See also CCRM-69 (Window Dollars).

Our history is percent-over-time from polling (`HistoryStore`, `SessionLog`), which answers a
different question and is the only question a phone client *can* answer. **Do not read
"estimated spend" in their README as something we're missing** — the one money figure we can
show, we already show (`SpendCredits`, CCRM-1), and we get it from the API rather than by
pricing tokens ourselves.

**Desktop-platform features with no Android counterpart:** launch at login, the tray and
menu-bar rendering (`MenuBarStyle::{Text, Bars}`), the global keyboard shortcut (nearest
analogue filed as CCRM-33 (App Shortcuts)), the single-instance contract, webview memory
trimming, XDG autostart, and cryptographically signed auto-installing updates (deliberately
not wanted — see CCRM-28 (Auto Update Check)).

**Their multi-account discovery mechanism** — scanning for separate `CLAUDE_CONFIG_DIR` homes
— is inapplicable. The *model* is still a useful reference for CCRM-6 (Multi-Account):
accounts as their own cards, hidden when the login disappears, and their customization
restored intact when it returns.

**Already covered, checked line by line — no gap:** cache-first render then background
refresh; retaining the last-good snapshot *and* showing the error; per-account rate-limit
backoff (`bumpBackoff`); renameable account labels (`profileLabel`, their "rename account
cards"); model-scoped weekly caps — **our `limits[]` walk is strictly more general than
theirs**, which hardcodes a lookup for `display_name == "Fable"`; the trend chart (CCRM-12
(Trend Chart) is richer than their `UsageTrend.svelte`); notification tap-to-open (CCRM-2
(Notification Tap Target)); and the pace projection maths, where our `Projection` and their
`pacing.rs` independently agree on `used / elapsedFraction`.

### Addendum 2026-09-06 — the multi-provider re-read

The appendix above was written to explain why *nothing* from OpenQuota's other providers
ported. The multi-provider arc (CCRM-53 (Provider Model) to CCRM-57 (Provider Plumbing))
reverses the *scope* decision, not the analysis: it was re-checked against a fresh crawl of
OpenQuota's source (commit `0b21b35`, MIT-licensed, v0.5.0) and of the official `openai/codex`
and `google-gemini/gemini-cli` repos, by four sub-agents whose reports the roadmap items
summarise. What follows is what still does not port, and the handful of things that do.

**Still structurally unavailable on a phone, for the same reason as before — OpenQuota reads
the machine it runs on:**
- Every **credential** OpenQuota holds is *read from disk or the OS keychain*, never minted:
  `~/.codex/auth.json` (and a macOS Keychain item "Codex Auth") for ChatGPT; the Keychain
  item `service=gemini, account=antigravity` for Google. It never runs an authorization flow
  for either — it only *refreshes* tokens the real CLI/IDE created. We do the opposite (the
  phone mints its own family), which is why our ChatGPT path is the Codex **device-code
  flow** the CLI ships and OpenQuota never needed.
- The **Codex token history** (Today / Yesterday / 30 days / model breakdown / estimated
  cost) walks `~/.codex/sessions/**/*.jsonl` — the CLI's own transcripts — exactly like the
  Claude JSONL case above. No server equivalent exists.
- **Antigravity's richest source** is the IDE's local language server: process discovery
  via `ps` / `lsof` / `/proc`, a CSRF token read out of the process's own argv, TLS
  verification off, Connect-RPC to `127.0.0.1`. Phone-impossible by construction. Only the
  *cloud* fallback (`cloudcode-pa.googleapis.com` `v1internal:*`) is reachable from a phone,
  and it is the degraded one — confirmed 2026-09-08 by measurement, not just structural
  reasoning: a real Gemini task moved Antigravity's own local usage view but never moved this
  cloud endpoint's numbers at all — see CCRM-55 (Antigravity Account). *Superseded
  2026-11-02:* with a versioned `antigravity/cli/<v>` User-Agent the cloud endpoint returns the
  real numbers, and CCRM-55 (Antigravity Account) is Planned again.
- **Auto-detecting installed tools**, drag-reorderable provider cards, a fixed 320 px popup,
  the tray composite — desktop shapes.
- The **nine other providers** (Cursor, Copilot, Devin, Grok, OpenCode, OpenRouter, Z.ai,
  Kimi, MiniMax). Out of scope permanently, not deferred: three named services, by decision.
- **`rate-limit-reset-credits/consume`** — OpenQuota can *spend* a ChatGPT reset credit. A
  write, in a read-only app. Never.

**What ports, as pattern rather than code:**
- **Classify windows by duration, not by slot** (`codex/mapper.rs`): 18000 s → session,
  604800 s → weekly, positional only as a last resort. Adopted in CCRM-53 (Provider Model).
- The four Antigravity bucket ids (`gemini-5h`, `gemini-weekly`, `3p-5h`, `3p-weekly`), the
  `remainingFraction` inversion, and **worst-of-pool** when per-model rows have to collapse
  into a pool. Recorded in CCRM-55 (Antigravity Account).
- Per-provider brand colours — Claude `#DE7356`, OpenAI `#10A37F`, Google `#4285F4` — as the
  starting point for CCRM-56 (Provider Identity)'s tokens (ours keep `#D97757` for Claude,
  the theme value that already ships).
- **Hide what is not signed in** on the dashboard (grey it only in the configuration
  screen) — the rule CCRM-6 (Multi-Account) already applies to tabs; CCRM-56 (Provider Identity) applies it to
  the Add-account sheet in the *other* direction (greyed, with the reason) for the one
  provider we cannot sign into yet.
- Their `QuotaWindow` carries `estimated` and `source_note` flags — the idea CCRM-30
  (Estimate Honesty) already implements. Reassuring, not new.

**Explicitly rejected, having looked:** their magic plan renames (`prolite → "Pro 5x"`,
`pro → "Pro 20x"`, no source given) — we show `plan_type` as is until a multiplier is
verified, per CCRM-38 (Plan Tier); a **cross-provider combined percentage** — different
pools, different plans, meaningless as one number; a per-provider *layer* in the UI —
accounts stay the unit.

**Licence note:** OpenQuota is MIT. We read it as a reference and copy *patterns*; if a line
of its code is ever copied, its copyright notice comes with it.
