# Pre-release review — iOS changes since v2.0 (2026-12-05)

Scope: `git diff 37bc83f..HEAD -- ios/` on `claude/review-ios` at 8c5b39b (28 files). The batch: CCRM-121 (No 5h Hidden),
CCRM-122 (Third Account), CCRM-123 (Widget Group Filter), CCRM-124 (Tap to All) and CCBG-109 (Widget Refresh Stall).
Read against `design/2026-11-29-beta-feedback-wireframes.html` rev C and the tracker entries. Independent review: the
reviewer did not write this code. No file other than this report was changed.

`swift test --package-path ios/Packages/CooldownCore`: 248 tests in 22 suites passed (plus the XCTest suites, 0 failures).
The app test target (`ios/AppTests`) was not run: it needs Xcode and a simulator.

No High finding. Two Medium, the rest Low.

## Findings

| # | Severity | Where | Input or state | Wrong result | Fix idea |
|---|---|---|---|---|---|
| 1 | Medium | `ios/App/UI/MainScreens.swift:28-31`, `ios/App/Model/AppModel.swift:221`, `ios/Packages/CooldownCore/Sources/CooldownCore/UsageRepository.swift:397` | The user opens the app, which starts the opening fetch in `.task(id: phase)`, then leaves within about a second or pulls down Control Center or Notification Center (phase goes `.inactive`). | SwiftUI cancels a `.task(id:)` when its id changes. Since CCBG-109 (Widget Refresh Stall) `refresh` and `SerialGate` pass that cancellation on to the fetch. The request is cut off and writes nothing (`.superseded`). The background-task assertion meant to let the fetch finish is never used. In v2.0 the cancellation did not reach the fetch, so the fetch finished. A quick glance at the app no longer refreshes anything. Confirmed by reading; the effect on a device is not seen yet. | Start the opening refresh in an unstructured `Task` that the phase change does not cancel, and keep cancellation for the assertion's expiry and the background task only. |
| 2 | Medium (not confirmed) | `ios/Widget/WidgetFetch.swift:36-38`, `ios/Widget/Widgets.swift:45,54` | Several widgets are placed, say Overview, Strip, Number and a lock-screen widget. Each timeline runs on its own 30-minute policy, and each finds the accounts due once the 180 s floor has passed. | Each success in the extension calls `WidgetCenter.shared.reloadAllTimelines()`, so every placed widget reloads again. Reload requests made by the extension count against each widget's daily budget. Four staggered widgets could cost each one several extra reloads an hour. A spent budget stops the timelines late in the day, which is the stall CCBG-109 set out to fix. | Drop the reload-all and rely on the policy, or reload only the other kinds, and only when a snapshot really changed. Check the reload counts on a device over a day. |
| 3 | Low (not confirmed) | `ios/Packages/CooldownCore/Sources/CooldownCore/FetchLock.swift:52-64`, `UsageRepository.swift:283` | A widget fetch renews a token that starts just inside the budget (5 s reserve) and the token endpoint takes more than about 7 s. | `WidgetRefresh.run` returns after budget plus grace, and the timeline returns. The shielded renewal still holds the `flock` in the App Group. If iOS suspends the extension now, it kills it (0xdead10cc). If the renewal reply had not been saved yet, the rotated refresh token is lost and the account needs signing in again. | Keep the timeline waiting until the renewal ends; the renewal is already bounded by its URL timeout. Or give the token request a timeout shorter than the reserve. |
| 4 | Low (not confirmed) | `ios/App/Model/AppModel.swift:211-216` | The app is sent to the background during a fetch, and its background time runs out while a renewal is on the wire. | The expiration handler cancels the work and ends the assertion at once, but the renewal is shielded from cancellation and still holds the lock. The app is then suspended holding the lock: the same 0xdead10cc kill and possible lost token as #3. The code comment accepts the kill. | Begin the fetch's assertion only around lock-holding work, and do not start a renewal when `backgroundTimeRemaining` is short. |
| 5 | Low | `ios/App/Model/AppModel.swift:349,361` | A sign-in or sign-in-again finishes and its first fetch runs. For example, the user pastes the code and switches back to Safari straight away. | These two `repo.refresh` calls take the App Group lock with no background-task assertion. The comment at `AppModel.swift:203-208` says the app is killed if it is suspended while holding the lock. The rotated token can be lost as in #3. | Route both through the same assertion wrapper as `refresh(manual:)`. |
| 6 | Low | `ios/App/Model/Surfaces.swift:89-101` | The Live Activity is running. The user switches the Lock Screen group to one whose accounts have no window running (CCRM-122 (Third Account)). Or the account it shows is removed and no other account is eligible. | `plan` returns `.rows([])`, and `sync` treats that as "every window has reset". It shows the final frame "Teams · 5h reset — Usage is back at 0%. The last window peaked at …%" for 5 minutes, although nothing reset. On a plan with no 5h the frame still says "5h reset", against CCRM-121 (No 5h Hidden). | Show the final frame only when a shown row's reset really passed; otherwise end it at once. Name the window that reset. |
| 7 | Low | `ios/App/UI/MainScreens.swift:148-152` | A sign-in sheet is up, for example Claude's paste-the-code sheet while the user is in Safari. The user comes back by tapping an Overview whose group is empty (`cooldown://settings/accounts`, CCRM-123 (Widget Group Filter)). | `sheet` is a single value, so `sheet = .settings` swaps the sign-in sheet for Settings. The code being typed and the sheet's state are lost, and the user must start the sign-in again. An `account` or `summary` link in the same state changes the tab behind the sheet, unseen. | Ignore the Settings request, or queue it, while a sign-in sheet is up. |
| 8 | Low (not confirmed) | `ios/Packages/CooldownCore/Sources/CooldownCore/UsageRepository.swift:108-115`, `ios/App/Model/AppModel.swift:312-321` | An account is removed in the app while a widget fetch for that account is running in the extension. | `forget` does not take the cross-process lock. The extension's fetch finishes afterwards: it writes state, snapshot and history for the removed key, and a renewal saves its Keychain item again. That leaves a live refresh token on the phone for an account the user removed. The orphan files are never read. | Take `FetchLock` in `forget`, and in the fetch re-check that the key is still in `AccountsStore` before saving. |
| 9 | Low | `ios/AppTests`, `ios/Packages/CooldownCore/Tests` | The batch's tests. | No test fails the regression in #1: nothing covers a refresh cancelled by the caller in the app. No test drives `FaceProvider.timeline` or `WidgetFetch.refreshIfDue` with real stores, so the reload-all in #2 and the due filtering over the App Group are not tested. No test pins a three-row `ContentState` against ActivityKit's 4 KB limit. The tests that do exist assert the batch's rules correctly; none was found asserting the wrong thing. | Add an app test that cancels `refresh` and expects the fetch to finish. Add a size check on an encoded three-row state with long labels. |

## Checked and found sound

- **Upgrade from TestFlight 2.0 (3), stored data.** `AccountState.hasFiveHour` is optional, and a state written before it
  decodes (tested). `Row.noFive` is optional, so a Live Activity running across the update decodes. `liveActivity.keys`
  is only read now, never written or removed, so a downgrade finds it.
- **Upgrade, the count and the group.** `liveActivityGroup` absent reads as All, and nothing is written at read. The
  count is settled once at the first launch of this build. An install with accounts gets 2, or 1 when exactly one v2.0
  pick is stored. A fresh install gets 1. A chosen count is never touched (tested with the sample's settings copy).
- **Upgrade, by design.** The v2.0 picks are not carried (ROADMAP, "Decisions for the build"). A 2.0 (3) user who
  hand-picked, say, their third and fourth accounts will see the top two in the Summary order, with no notice. This is
  the approved behaviour, not a defect, but it will be visible.
- **Placed widgets.** Number, Countdown, Strip and Bars keep `AccountWindowWidgetIntent` unchanged, so their account
  and window choices stay. Only the Overview changed: `StaticConfiguration` became `AppIntentConfiguration` with the same
  kind "Overview". Its parameter is optional, nil reads as All, and `defaultResult` answers All. Whether WidgetKit keeps a
  placed static widget through that change has to be seen on a device (below).
- **CCBG-109 (Widget Refresh Stall), the Keychain.** `CredentialStore` overrides `loadResult`, so the real store maps
  `errSecInteractionNotAllowed` to `.denied` and other statuses to `.failed`. Only `errSecItemNotFound` is `.absent`. A
  transient status writes nothing, and the account stays due (tested). Items are `AfterFirstUnlock` in the shared
  access group, which the extension can read.
- **CCBG-109, the lock and the gates.** `flock` on `fetch.lock` in the App Group is exclusive between the app and the
  extension, and between two open files in one process. The kernel drops it when the holder dies. Inside the lock the
  fetch re-reads state and token, so a waiter sees the other process's success (`.tooSoon`) and its rotated token
  (tested). `isDue` keeps the widget at the app's 180 s floor and out of 429 backoff, and skips accounts that need
  signing in again. One deadline covers the whole widget run, and no renewal starts within 5 s of it (tested).
- **CCBG-109, scheduling.** A timeline fetches before it loads faces, skips previews, and asks again after 30 minutes.
  Faces read the snapshots directly, so a widget fetch shows at once. The app still schedules a 15-minute
  `BGAppRefreshTask` on going to the background, and its background task honours cancellation. The widget gets the
  Gemini client secret through the same xcconfig as the app.
- **Live Activity, account counts.** 0 accounts gives no rows. 1 account ignores the stored group and shows the single
  panel. 2 or more apply the group: an empty named group gives `.groupEmpty`, which ends a running activity at once and
  starts none. Ineligible accounts are dropped before the count is taken. 4 or more are capped at 3 (`counts.last`). A
  restart needs the app in the foreground (`Activity.request`), which matches "starts again the next time Cooldown runs".
- **Live Activity, height.** Three compact rows are 146 pt of the 160 pt cap. Every row has a fixed 34 pt frame and fixed
  point fonts, so large Dynamic Type cannot push the panel past the cap; text clips instead.
- **Live Activity, stale date and the Island.** The stale date is the earliest future reset across every row's Weekly
  and 5h. The Island draws the first row only. Compact and minimal views have one URL: All with two or more shown rows,
  the account with one. The expanded Island's ring is a Link only with two or more.
- **Deep links.** `cooldown://account/<key>`, `cooldown://summary` and `cooldown://settings/accounts` parse, and anything
  else is ignored. `summary` with fewer than two accounts opens the first account. The one-time All view does not rewrite
  `summaryFilter`, and it ends on leaving the tab or the app, or on choosing a segment (tested).
- **CCRM-121 (No 5h Hidden), states.** One rule (`NoFiveHour.capability`) feeds the tile, the Summary and snapshot rows,
  the Overview tile and Mini, the Live Activity, the Headline control and the "5h" reset-alert row. An unread account
  keeps its ring with "—". A known no-5h account with no reading stays without one. A credits-only reading leaves the
  last known answer. No 5h alert is scheduled for a plan with no 5h, because `face.reset` is nil there.
- **States in the Live Activity.** Signed out shows "Sign in again" and is eligible. In error with no snapshot it is not
  eligible. At 100% it shows "Out until …". A no-5h row has no ring and no Link.
- **Rendering safety.** `PaceLine.variants` always returns at least one form, so `CompactLockRow.nameLine` cannot index
  an empty array.

## Not checked: needs a device

- Whether WidgetKit keeps an Overview placed under 2.0 (3) (static) after it becomes intent-configured with the same kind,
  and what its edit sheet shows.
- How often WidgetKit grants timelines over a day with several widgets, and whether the extension's reload-all counts
  against their budget (#2).
- Whether iOS kills the app or the extension (0xdead10cc) for a `flock` held at suspension (#3, #4, #5).
- The opening-fetch cancellation in #1: Console logs on open-then-leave and on pulling down Control Center.
- The ring Links and the body URL on the Lock Screen and in the expanded Island; the three-row panel at the largest
  accessibility text size.
- The encoded size of a three-row `ContentState` with long labels. By reading it is about 2.5 KB, under ActivityKit's
  4 KB, but nothing measures it.
- A widget timeline before first unlock, and a Live Activity across the app update from 2.0 (3).
