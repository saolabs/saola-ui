import SwiftUI
import XCTest
@testable import SaolaUI

@MainActor
final class MenuTests: XCTestCase {
    /// Mục menu hệ thống chỉ nhận `Image`: icon nào của danh mục cũng phải ra ảnh, tên lạ thì mục chỉ còn chữ.
    func testIconCuaMucMenuRaAnh() {
        for name in SUIIconCatalog.paths.keys { XCTAssertNotNil(SUIIcon.image(name), name) }
        XCTAssertNil(SUIIcon.image(""))
        XCTAssertNil(SUIIcon.image("khong-co"))
    }

    /// `collapse` chỉ bỏ nhãn ở màn hẹp, khi nút có icon; chưa biết bề ngang (0) thì giữ nhãn.
    func testCollapseChiBoNhanOManHep() {
        func iconOnly(_ width: CGFloat, collapse: Bool = true, icon: String = "gauge") -> Bool {
            SUIMenu(icon: icon, label: "Model mặc định", caret: true, collapse: collapse) { EmptyView() }.iconOnly(width: width)
        }
        XCTAssertTrue(iconOnly(390))
        XCTAssertTrue(iconOnly(480))
        XCTAssertFalse(iconOnly(481))
        XCTAssertFalse(iconOnly(0))
        XCTAssertFalse(iconOnly(390, collapse: false))
        XCTAssertFalse(iconOnly(390, icon: "more-vertical"))
    }
}
