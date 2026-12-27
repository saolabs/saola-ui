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

    /// Chiều cao phần nội dung khi thanh bên (đang ẩn ở màn hẹp) cao `sidebar` trong khung cao 400pt.
    private func contentHeight(sidebar: CGFloat, width: CGFloat) -> CGFloat {
        var height: CGFloat = 0
        let view = SUIScaffold(sidebar: { Color.blue.frame(height: sidebar) }) {
            GeometryReader { geo in let _ = height = geo.size.height; Color.white }
        }
        .frame(width: width, height: 400)
        _ = ImageRenderer(content: view).cgImage
        return height
    }

    /// Thanh bên dài hơn màn hình không kéo giãn nội dung: ô chat phải nằm trên bàn phím.
    func testThanhBenDaiKhongKeoGianNoiDung() {
        for width in [390, 1000] as [CGFloat] {
            XCTAssertEqual(contentHeight(sidebar: 100, width: width), 400)
            XCTAssertEqual(contentHeight(sidebar: 2000, width: width), 400)
        }
    }
}
