# CCRM-122 (Third Account) and CCRM-124 (Tap to All) — iOS captures

The changed iOS faces of `design/2026-11-29-beta-feedback-wireframes.html` rev C §2d, §2e and §4b, rendered by
`ThirdAccountTests.renderPanel` and `ThirdAccountTests.renderSettings` (`ios/AppTests/ThirdAccountTests.swift`) with
`SHOT_DIR` set (`TEST_RUNNER_SHOT_DIR` through `xcodebuild test -only-testing:CooldownTests`). The sample is §2a′'s:
Teams and Gemini Work, Personal and ChatGPT Personal; ChatGPT has no 5h.

| File | Wireframe | What it shows |
|---|---|---|
| `ccrm122-la-one` | §2e, How many 1 | one account: today's single panel, on First (Gemini under "most used") |
| `ccrm122-la-two` | §2e, a group of two | today's two rows, unchanged |
| `ccrm122-la-three` | §2d, §2e | All · most used · 3: Gemini, Teams, Personal in the compact rows (ring 32, 14 pt name, 12 pt words, 7 pt bar, 28 pt figure in a 62 pt column) |
| `ccrm122-la-three-no5h` | §2d, §4b | ChatGPT (no 5h) in the middle: no ring, no Link, the row closes up |
| `ccrm122-la-three-states` | §2d states | sign-in ("—", orange words) · week spent (100% red, full bar) · stale ("as of", dimmed) |
| `ccrm122-la-three-narrow` | §2d, NARROWEST | ≈343 pt (iPhone SE class), a long name: the words step down, then the name ellipsizes |
| `ccrm122-la-three-ipad` | §2d | ≈400 pt (iPad lock screen estimate): the same rows, the words keep their reset |
| `ccrm122-settings-default-*` | §2e | an install on today's default: All, your order, 2 |
| `ccrm122-settings-work-used-3-*` | §2e | Work, "Summary order: most used", 3 |
| `ccrm122-settings-dimmed-note-*` | §2e | no Work accounts: the segment at 38%, the 3 s note under the row |
| `ccrm122-settings-group-empty-*` | §2a″, §2e | stored Work, now empty: chosen and dimmed; the footer says why (no Live Activity runs) |

The Live Activity is always drawn dark, so its renders have no light twin. Not captured: the empty group has no Live
Activity to draw (the settings capture shows its state; the end and restart are unit-tested, one → empty → one); the
Settings section is a SwiftUI `List`, which `ImageRenderer` cannot draw, so the same rows (`LockScreenRows`) are drawn
in a card with a stand-in switch; the tap targets are `Link`s and `widgetURL`s, verified by unit test
(`LockPanel.bodyURL`, `DeepLink.route`, `AppModel.open`) — the row-boundary taps on a real lock screen are the
wireframe's required device check.
