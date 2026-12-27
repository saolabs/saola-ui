import SwiftUI
import XCTest
@testable import SaolaUI

@MainActor
final class ScaffoldTests: XCTestCase {
    /// Thanh đáy có được vẽ không khi vùng an toàn phía dưới cao `inset` (thanh Home 34pt, bàn phím khoảng 300pt).
    private func showsBottomBar(inset: CGFloat, width: CGFloat = 390) -> Bool {
        var shown = false
        let view = SUIScaffold(bottomBar: { let _ = shown = true; Color.red.frame(height: 60) }) { Color.white }
            .safeAreaInset(edge: .bottom, spacing: 0) { Color.clear.frame(height: inset) }
            .frame(width: width, height: 844)
        _ = ImageRenderer(content: view).cgImage
        return shown
    }

    /// Bàn phím mở thì phủ lên thanh đáy như web; thanh không được theo bàn phím lên che nội dung.
    func testBanPhimMoThiAnThanhDay() {
        XCTAssertTrue(showsBottomBar(inset: 0))
        XCTAssertTrue(showsBottomBar(inset: 34))
        XCTAssertFalse(showsBottomBar(inset: 300))
        XCTAssertFalse(showsBottomBar(inset: 0, width: 1000))
    }
}
