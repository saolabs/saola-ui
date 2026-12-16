import XCTest
import SwiftUI
@testable import SaolaUI

final class TokensTests: XCTestCase {
    func testTokensAndContrastExist() {
        XCTAssertEqual(SUISpace.md, 16)
        XCTAssertEqual(SUIShape.radius("md"), 12)
        XCTAssertEqual(SUITypography.role("bodyMedium").size, 14)
        XCTAssertEqual(SUITypography.role("bodyMedium").lineHeight, 20)
        _ = SUIColorScheme.light
        _ = SUIColorScheme.dark
        _ = SUIColorScheme.contrast
    }
}
