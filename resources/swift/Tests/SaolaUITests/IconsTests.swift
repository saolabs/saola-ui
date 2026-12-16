import XCTest
import SwiftUI
@testable import SaolaUI

final class IconsTests: XCTestCase {
    func testCatalogHasSpecIcons() {
        XCTAssertNotNil(SUIIconCatalog.paths["home"])
        XCTAssertNotNil(SUIIconCatalog.paths["book"])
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
}
