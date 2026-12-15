import XCTest
import SwiftUI
@testable import SaolaUI

final class SaolaUITests: XCTestCase {
    func testTokensAndContrastExist() {
        XCTAssertEqual(SUISpace.md, 16)
        XCTAssertEqual(SUIShape.radius("md"), 12)
        XCTAssertEqual(SUITypography.role("bodyMedium").size, 14)
        XCTAssertEqual(SUITypography.role("bodyMedium").lineHeight, 20)
        XCTAssertEqual(SUIIconCatalog.paths.count, 26)
        _ = SUIColorScheme.light
        _ = SUIColorScheme.dark
        _ = SUIColorScheme.contrast
    }

    func testAllIconsParseToNonEmptyPaths() {
        for (name, paths) in SUIIconCatalog.paths {
            XCTAssertFalse(paths.isEmpty, "Icon \(name) has no path entries")
            for d in paths {
                let parsed = SUISvgPathParser.parse(d)
                XCTAssertFalse(parsed.isEmpty, "Icon \(name) failed to parse SVG path \(d)")
            }
        }
    }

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
}
