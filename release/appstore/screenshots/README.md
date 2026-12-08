# App Store screenshots — raw simulator captures, demo data

Serves `release/STORE-READINESS-2026-12.md` §2, items A2 and A3. Copy that goes with them: `release/appstore/listing.md`.
No code changed; no captions, frames or overlays (Robin decides later). All accounts are the made-up demo set
(Teams, Personal, Lab; the map scenario adds ChatGPT, Gemini, Atlas) — no e-mail, no real account, no token.

## Spec used

Apple, "Screenshot specifications" (App Store Connect help), read 2026-12-08:
<https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/>

- iPhone, large display (the 6.9" class): portrait 1260×2736, 1290×2796 or 1320×2868.
- iPad 13": portrait 2064×2752 or 2048×2732.
- PNG/JPEG, no alpha or transparency, 1–10 per size.

| Set | Device (simulator, iOS 27.2) | Pixels | Alpha |
|---|---|---|---|
| `iphone/` | iPhone 18 Pro Max | 1320×2868 | removed (`sips -g hasAlpha` = no) |
| `ipad/` | iPad Pro 13-inch (M5) | 2064×2752 | removed (`sips -g hasAlpha` = no) |

simctl writes PNGs with an alpha channel; it was flattened onto white with a CoreGraphics redraw (no resampling).
Light appearance throughout. Status bar overridden to 9:41, full battery, 4 cellular and 3 Wi-Fi bars, cleared afterwards.

## How each shot was made

Build: `xcodegen generate --spec ios/project.yml`, then
`xcodebuild -project ios/Cooldown.xcodeproj -scheme Cooldown -destination 'generic/platform=iOS Simulator' -derivedDataPath /tmp/cd-shots-dd build CODE_SIGNING_ALLOWED=NO`.
Per shot: `xcrun simctl launch <udid> com.robinrichardrajan.cooldown <args>`, wait until the first frame has drawn,
`xcrun simctl io <udid> screenshot <file>`. UDIDs: iPhone 18 Pro Max `D9C1DFCF-6379-45D4-A6E4-082ADE40F97A`,
iPad Pro 13-inch (M5) `A639B01A-0AAE-4FF2-BCF0-E6C612269EF4`.

| File | Launch arguments |
|---|---|
| `01-summary.png` | `-demo standard -tab __all__` (Summary, three accounts, pace lines) |
| `02-account.png` | `-demo standard` (Teams: Weekly + Opus bars, 5h ring, pace line, trend chart) |
| `03-pace-map.png` | `-demo map` (Summary opens on All; six accounts and the Pace map) |
| `04-history.png` | `-demo standard -screen history` |
| `07-settings.png` | `-demo standard -screen settings` (Accounts with Work/Personal tags) |

Numbering keeps the spec's slots, so 05 and 06 are absent.

## Skipped

- **05 Home Screen widgets** and **06 Lock Screen with the Live Activity**: placing a widget or starting an Activity on the
  simulator's Home/Lock Screen needs UI gestures (widget gallery, long-press, Activity start from the app) that simctl
  cannot drive reliably from the command line, and demo mode does not seed the App Group the widgets read. Not faked.
  Capture them on a device or by hand in the simulator.

## Defects seen (captured, not worked around)

- **iPad, Summary / account / pace map / history:** the content is not laid out to fill the tall portrait screen. A large
  empty band (about a third of the height) sits between the top cards and the chart/Pace-map card, which is pinned to
  the bottom (`ipad/01`, `02`, `03`; `04` has the same gap between its 5-hour and 7-day sections). Reads as unfinished
  for a store shot.
- **iPad, all shots:** a thin grey arc in the bottom-right corner of every frame (the display-corner outline from the
  simulator capture, not app content), and the status bar carries the iPad's "Cooldown" app-name label beside the date.
- **iPad, `02-account.png`:** the 5h line "Resets in 2h 40m · runs out ~6:29 PM" is red, and its small clock glyph at the
  left renders tiny and slightly clipped.
- **iPad, `07-settings.png`:** Settings opens as a small centred sheet cut off at "Reset alerts / Teams"; the sheet's
  scroll content is not visible beyond that.
- **iPhone, `01-summary.png`:** the Pace-map card runs under the floating tab bar, so the "Checked …" line is partly hidden
  behind it at the bottom of the frame.
- **iPhone `03-pace-map.png`:** the demo's account names "ChatGPT" and "Gemini" are provider names used as account labels;
  fine as demo data, but check it against the store-review wording.
- **Environment, not app:** the simulators' first boot hit "Data Migration Failed" and the app took 10–30 s to draw its
  first frame on this loaded Mac; frames were captured only after it had drawn.
