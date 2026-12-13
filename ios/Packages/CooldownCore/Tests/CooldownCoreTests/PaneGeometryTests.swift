import CoreGraphics
@testable import CooldownCore
import XCTest

/// CCRM-116 (Inner Panes): the pane rule, pinned to the wireframe's measured postures
/// (design/2026-11-12-iphone-duo-inner-screen.html §2 "Postures, measured").
final class PaneGeometryTests: XCTestCase {
    func testWideFlatIsAnEvenSplitSideBySide() {
        // Wide inner screen: content x 20–847 (827 wide), y 60–657 (597 high).
        let s = PaneGeometry.split(size: CGSize(width: 827, height: 597))
        XCTAssertEqual(s.axis, .sideBySide)
        XCTAssertFalse(s.onFold)
        XCTAssertEqual(s.first.width, 405.5)
        XCTAssertEqual(s.second.minX, 421.5)
        XCTAssertEqual(s.second.width, 405.5)
        XCTAssertEqual(s.first.height, 597)
    }

    func testWideHalfOpenPutsTheDividerOnTheFold() {
        // Fold band 32 pt at window x 459.5–491.5 → content x 439.5–471.5.
        let s = PaneGeometry.split(size: CGSize(width: 827, height: 597), fold: CGRect(x: 439.5, y: -60, width: 32, height: 669))
        XCTAssertTrue(s.onFold)
        XCTAssertEqual(s.first.width, 439.5)
        XCTAssertEqual(s.second.minX, 471.5)
        XCTAssertEqual(s.second.width, 355.5)
    }

    func testTallFlatStacks() {
        // Tall inner screen: content y 86–856 (770 high), 629 wide.
        let s = PaneGeometry.split(size: CGSize(width: 629, height: 770))
        XCTAssertEqual(s.axis, .stacked)
        XCTAssertEqual(s.first.height, 377)
        XCTAssertEqual(s.second.minY, 393)
        XCTAssertEqual(s.second.height, 377)
        XCTAssertEqual(s.first.width, 629)
    }

    func testTallHalfOpenUsesTheFold() {
        // Fold band at window y 459.5–491.5 → content y 373.5–405.5.
        let s = PaneGeometry.split(size: CGSize(width: 629, height: 770), fold: CGRect(x: -20, y: 373.5, width: 669, height: 32))
        XCTAssertTrue(s.onFold)
        XCTAssertEqual(s.first.height, 373.5)
        XCTAssertEqual(s.second.minY, 405.5)
        XCTAssertEqual(s.second.height, 364.5)
    }

    func testAFoldAlongTheWrongAxisOrOffTheAreaIsIgnored() {
        let size = CGSize(width: 827, height: 597)
        // A horizontal band cannot divide side-by-side panes.
        XCTAssertFalse(PaneGeometry.split(size: size, fold: CGRect(x: 0, y: 280, width: 827, height: 32)).onFold)
        // A band that would leave a sliver falls back to the even split.
        XCTAssertFalse(PaneGeometry.split(size: size, fold: CGRect(x: 40, y: 0, width: 32, height: 597)).onFold)
        XCTAssertFalse(PaneGeometry.split(size: size, fold: CGRect(x: 900, y: 0, width: 32, height: 597)).onFold)
    }

    func testFlatToHalfOpenMovesTheDividerOnlyALittle() {
        // §3b: "Flat vs half open: the divider moves ≤ 12 pt" (tall), ≤ 34 pt overall (§4).
        let size = CGSize(width: 629, height: 770)
        let flat = PaneGeometry.split(size: size)
        let open = PaneGeometry.split(size: size, fold: CGRect(x: 0, y: 373.5, width: 629, height: 32))
        XCTAssertLessThanOrEqual(abs(flat.second.minY - open.second.minY), 34)
        XCTAssertEqual(flat.axis, open.axis)
    }

    func testIPadFollowsTheSameRule() {
        XCTAssertEqual(PaneGeometry.axis(for: CGSize(width: 780, height: 1100)), .stacked)   // portrait
        XCTAssertEqual(PaneGeometry.axis(for: CGSize(width: 860, height: 760)), .sideBySide) // landscape detail column
    }

    func testASinglePaneNeverCrossesTheFold() {
        let size = CGSize(width: 827, height: 597)
        let fold = CGRect(x: 439.5, y: 0, width: 32, height: 597)
        XCTAssertEqual(PaneGeometry.single(size: size, fold: fold), PaneGeometry.split(size: size, fold: fold).first)
        let flat = PaneGeometry.single(size: size)
        XCTAssertEqual(flat.midX, size.width / 2)
        XCTAssertEqual(flat.width, 405.5)
    }

    // MARK: CCBG-124 (Portrait Pane Gap): the first pane fits its content, stacked and flat
    // (design/2026-12-12-ipad-fit-list-wireframe.html rev B §7, the table in item 2).

    private func assertFitted(_ w: Double, _ h: Double, fold: CGRect? = nil, content: Double,
                              first: Double, secondY: Double, second: Double, onFold: Bool = false,
                              file: StaticString = #filePath, line: UInt = #line) {
        let s = PaneGeometry.split(size: CGSize(width: w, height: h), fold: fold, firstContent: content)
        XCTAssertEqual(s.axis, .stacked, file: file, line: line)
        XCTAssertEqual(s.onFold, onFold, file: file, line: line)
        XCTAssertEqual(s.first.minY, 0, file: file, line: line)
        XCTAssertEqual(s.first.width, w, file: file, line: line)
        XCTAssertEqual(s.first.height, first, file: file, line: line)
        XCTAssertEqual(s.second.minY, secondY, file: file, line: line)
        XCTAssertEqual(s.second.height, second, file: file, line: line)
        XCTAssertEqual(s.second.maxY, h, file: file, line: line)
    }

    func testStockElevenThreeRowsFits() {
        assertFitted(794, 1087, content: 402.5, first: 402.5, secondY: 418.5, second: 668.5)
    }

    func testFiveRowsAreCappedAtTodaysHalf() {
        assertFitted(794, 1087, content: 597.5, first: 535.5, secondY: 551.5, second: 535.5)
        let today = PaneGeometry.split(size: CGSize(width: 794, height: 1087))
        XCTAssertEqual(PaneGeometry.split(size: CGSize(width: 794, height: 1087), firstContent: 597.5), today)
    }

    func testAccountPageFits() {
        assertFitted(794, 1087, content: 214, first: 214, secondY: 230, second: 857)
    }

    func testTheFloorIs120() {
        assertFitted(794, 1087, content: 80, first: 120, secondY: 136, second: 951)
    }

    func testRobinsIPadThreeRows() {
        assertFitted(930, 1281, content: 402.5, first: 402.5, secondY: 418.5, second: 862.5)
    }

    func testDuoFlatAccountPage() {
        assertFitted(629, 770, content: 214, first: 214, secondY: 230, second: 540)
    }

    func testDuoHalfOpenTheFoldWins() {
        assertFitted(629, 770, fold: CGRect(x: 0, y: 370, width: 629, height: 40), content: 214,
                     first: 370, secondY: 410, second: 360, onFold: true)
    }

    func testAHalfUnder120TheCapWinsOverTheFloor() {
        assertFitted(180, 200, content: 150, first: 92, secondY: 108, second: 92)
    }

    func testSideBySideIgnoresTheContent() {
        let size = CGSize(width: 1087, height: 794)
        let s = PaneGeometry.split(size: size, firstContent: 402.5)
        XCTAssertEqual(s, PaneGeometry.split(size: size))
        XCTAssertEqual(s.axis, .sideBySide)
        XCTAssertEqual(s.first.width, 535.5)
        XCTAssertEqual(s.second.minX, 551.5)
        XCTAssertEqual(s.second.width, 535.5)
    }

    func testNilContentIsTodaysSplit() {
        let size = CGSize(width: 794, height: 1087)
        XCTAssertEqual(PaneGeometry.split(size: size, firstContent: nil), PaneGeometry.split(size: size))
        XCTAssertEqual(PaneGeometry.split(size: size).first.height, 535.5)
    }
}
