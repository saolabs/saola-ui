import XCTest
import SwiftUI
@testable import SaolaUI

final class LayoutPropsTests: XCTestCase {
    func testTwoPassFlexLayoutWithGrowAndClamp() {
        let children = [
            SUILayoutChildInput(props: SUILayoutProps(width: "80")) { _, _ in CGSize(width: 80, height: 24) },
            SUILayoutChildInput(props: SUILayoutProps(maxWidth: 100, grow: 1)) { _, _ in CGSize(width: 20, height: 24) },
            SUILayoutChildInput(props: SUILayoutProps(grow: 1)) { _, _ in CGSize(width: 20, height: 24) },
        ]
        let sol = SUILayoutSolver.solve(
            axis: .horizontal,
            availableMain: 400,
            availableCross: 48,
            padding: SUIEdgeInsets.uniform(8),
            gap: 8,
            align: .center,
            justify: .start,
            children: children
        )
        // innerMain = 384; gaps = 16; fixed = 80; basis for children 1&2 = 20+20 = 40;
        // Wait: children 1&2 width = hug so basis = 20 each. Used = 80 + 20 + 20 + 16 = 136, rem = 248.
        // Equal grow: child 1 gets min(20 + 124, 100) = 100 (consumed 80 from rem -> rem = 168),
        // Next pass: child 2 gets 20 + 168 = 188.
        XCTAssertEqual(sol.frames[0].width, 80, accuracy: 0.5)
        XCTAssertEqual(sol.frames[1].width, 100, accuracy: 0.5)
        XCTAssertEqual(sol.frames[2].width, 188, accuracy: 0.5)
    }

    func testShrunkTextInRowGrowsTallerThanTheProposedHeight() {
        // Chữ rộng 200 cao 20 một dòng; hẹp hơn thì hai dòng, trừ khi bị đề xuất chiều cao một dòng
        let text = SUILayoutChildInput(props: SUILayoutProps()) { w, h in
            let width = min(w ?? 200, 200)
            return CGSize(width: width, height: width < 200 ? min(h ?? 40, 40) : 20)
        }
        let sol = SUILayoutSolver.solve(
            axis: .horizontal, availableMain: 120, availableCross: 20, padding: SUIEdgeInsets(),
            gap: 0, align: .center, justify: .start, children: [text]
        )
        XCTAssertEqual(sol.frames[0].height, 40, accuracy: 0.5)
    }

    func testRowIsNeverShorterThanItsContent() {
        let text = SUILayoutChildInput(props: SUILayoutProps()) { _, _ in CGSize(width: 100, height: 40) }
        let sol = SUILayoutSolver.solve(
            axis: .horizontal, availableMain: 120, availableCross: 0, padding: SUIEdgeInsets(),
            gap: 0, align: .center, justify: .start, children: [text]
        )
        XCTAssertEqual(sol.totalSize.height, 40, accuracy: 0.5)
    }

    func testColumnNeverShrinksItemsBelowTheirContent() {
        let item = SUILayoutChildInput(props: SUILayoutProps()) { _, _ in CGSize(width: 80, height: 50) }
        let sol = SUILayoutSolver.solve(
            axis: .vertical, availableMain: 60, availableCross: 80, padding: SUIEdgeInsets(),
            gap: 0, align: .start, justify: .start, children: [item, item, item]
        )
        XCTAssertEqual(sol.frames[1].minY, 50, accuracy: 0.5)
        XCTAssertEqual(sol.totalSize.height, 150, accuracy: 0.5)
    }

    func testStretchRowReportsTallestContent() {
        let tall = SUILayoutChildInput(props: SUILayoutProps()) { _, h in CGSize(width: 40, height: h.map { max($0, 150) } ?? 150) }
        let sol = SUILayoutSolver.solve(
            axis: .horizontal, availableMain: 200, availableCross: 60, padding: SUIEdgeInsets(),
            gap: 0, align: .stretch, justify: .start, children: [tall]
        )
        XCTAssertEqual(sol.totalSize.height, 150, accuracy: 0.5)
    }

    func testTwoPassFlexLayoutWeightedShrinkAndMinClamp() {
        let children = [
            SUILayoutChildInput(props: SUILayoutProps(width: "200", minWidth: 160, shrink: 1)) { _, _ in CGSize(width: 200, height: 30) },
            SUILayoutChildInput(props: SUILayoutProps(width: "200", shrink: 1)) { _, _ in CGSize(width: 200, height: 30) },
        ]
        let sol = SUILayoutSolver.solve(
            axis: .horizontal,
            availableMain: 300,
            availableCross: 40,
            padding: SUIEdgeInsets(),
            gap: 0,
            align: .start,
            justify: .start,
            children: children
        )
        // Deficit = 100; equally weighted: each would cut 50 -> child 0 hits min 160 (cut 40),
        // remaining deficit 60 goes to child 1 -> 200 - 60 = 140.
        XCTAssertEqual(sol.frames[0].width, 160, accuracy: 0.5)
        XCTAssertEqual(sol.frames[1].width, 140, accuracy: 0.5)
    }

    func testHiddenOrderAndJustifyModes() {
        let children = [
            SUILayoutChildInput(props: SUILayoutProps(width: "40", hidden: true)) { _, _ in CGSize(width: 40, height: 20) },
            SUILayoutChildInput(props: SUILayoutProps(width: "40", order: 2)) { _, _ in CGSize(width: 40, height: 20) },
            SUILayoutChildInput(props: SUILayoutProps(width: "40", order: 1)) { _, _ in CGSize(width: 40, height: 20) },
        ]
        let sol = SUILayoutSolver.solve(
            axis: .horizontal,
            availableMain: 200,
            availableCross: 40,
            padding: SUIEdgeInsets(),
            gap: 0,
            align: .center,
            justify: .between,
            children: children
        )
        XCTAssertEqual(sol.frames[0], .zero)
        XCTAssertEqual(sol.frames[2].minX, 0, accuracy: 0.5)
        XCTAssertEqual(sol.frames[1].minX, 160, accuracy: 0.5)
        XCTAssertEqual(sol.frames[2].minY, 10, accuracy: 0.5)
    }

    func testAColumnHugsItsContentUnlessSomethingGrows() {
        XCTAssertTrue(SUIFlexLayout.hugsContent(axis: .vertical, justify: .start, children: [.default]))
        XCTAssertFalse(SUIFlexLayout.hugsContent(axis: .vertical, justify: .center, children: [.default]))
        XCTAssertFalse(SUIFlexLayout.hugsContent(axis: .vertical, justify: .start, children: [SUILayoutProps(grow: 1)]))
    }
}
