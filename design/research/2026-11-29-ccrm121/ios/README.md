# CCRM-121 (No 5h Hidden) — iOS captures

The changed iOS faces of `design/2026-11-29-beta-feedback-wireframes.html` §1 (rev C), dark and light, rendered by
`NoFiveHourTests.renders` (`ios/AppTests/NoFiveHourTests.swift`) with `SHOT_DIR` set (`TEST_RUNNER_SHOT_DIR` through
`xcodebuild test -only-testing:CooldownTests/NoFiveHourTests`). ChatGPT is the no-5h plan; Teams and Personal have a 5h.

| File | Wireframe | What it shows |
|---|---|---|
| `ccrm121-tile-no5h-*` | §1b, row 6 | the account tile with no ring: the Weekly bar spans the card |
| `ccrm121-tile-5h-*` | §1b | an account with a 5h, unchanged, for comparison |
| `ccrm121-summary-mixed-*` | §1c, row 8 | ChatGPT's row has no ring and closes up; the ringed rows are untouched |
| `ccrm121-summary-flush-*` | §1c | only no-5h rows: the list is flush |
| `ccrm121-snapshot-*` | §1c, row 11 | the Summary snapshot: no 32 pt ring on ChatGPT's row |
| `ccrm121-ov-large-regular-*` | §1d, row 20 | Overview T3 Regular tiles: ChatGPT's tile has no ring; title, figure and bar span the cell |
| `ccrm121-ov-large-no5h-*` | §1d, row 20 | Overview T1 Full, one no-5h account |
| `ccrm121-ov-medium-mixed-*`, `ccrm121-ov-medium-three-*` | §1d, row 22 | Overview Mini rows: no slot, ChatGPT's mark leads and its bar is longer |
| `ccrm121-la-two-*` | §1d, row 25 | Live Activity, two rows: no slot, ChatGPT's label and bar start at the leading edge |

Not captured: §1e (row 15, the account page's Headline section, and row 16, the "5h" reset-alert row) are SwiftUI
`List` rows, which `ImageRenderer` cannot draw; their rule (`NoFiveHour.planHasFive`) is unit-tested in the same file.
Row 10 (iPad sidebar) has no ring on iOS since the native sidebar (2026-11-02), so nothing changed there.
