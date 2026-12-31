import XCTest
import SwiftUI
import SaolaNative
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

    /// `<Theme surface="neutral">`: nền xám ánh xanh cố định (b ≥ r), không ám màu seed; màu nhấn vẫn theo seed.
    func testNeutralSurfaceDropsTheSeedTintOnly() throws {
        let tinted = try XCTUnwrap(SUIColorScheme.seeded("#e5482a", mode: 0))
        let neutral = SUIThemeContext(seed: "#e5482a", mode: .light, surface: "neutral").colors(systemScheme: .light)
        func rgb(_ c: Color) -> [Double] {
            let r = c.resolve(in: EnvironmentValues())
            return [Double(r.red), Double(r.green), Double(r.blue)]
        }
        let s = rgb(neutral.surface)
        XCTAssertGreaterThanOrEqual(s[2], s[0])
        XCTAssertNotEqual(rgb(tinted.surface)[0], rgb(tinted.surface)[2], accuracy: 0.002)
        XCTAssertEqual(rgb(neutral.primary), rgb(tinted.primary))
    }

    /// `<Theme :colors>`: đổi nền trang, cột bên và rail của dự án; thẻ/menu, khoá không truyền và bảng tương phản cao giữ nguyên.
    func testProjectColorsPaintOnlyTheirAreas() {
        let colors: SaolaValue = .object(["surface": "#fff", "sidebar": "#f7f9fc", "rail": "sai", "dark": .object(["rail": "#010203"])])
        func scheme(_ mode: SUIMode, _ colors: SaolaValue = .null) -> SUIColorScheme { SUIThemeContext(mode: mode, surface: "neutral", colors: colors).colors(systemScheme: .light) }
        func hex(_ c: Color) -> String {
            let r = c.resolve(in: EnvironmentValues())
            return [r.red, r.green, r.blue].map { String(format: "%02x", Int(($0 * 255).rounded())) }.joined()
        }
        let light = scheme(.light, colors), dark = scheme(.dark, colors)
        XCTAssertEqual([light.surface, light.sidebar, light.rail, light.surfaceContainerLow].map(hex), ["ffffff", "f7f9fc", "ffffff", "ffffff"])
        XCTAssertEqual([dark.surface, dark.sidebar, dark.rail].map(hex), ["0b1120", "0f172a", "010203"])
        XCTAssertEqual(hex(scheme(.contrast, colors).sidebar), hex(scheme(.contrast).sidebar))
    }

    func testWarmOrangeSeedStaysVividNotBrown() throws {
        let seeded = try XCTUnwrap(SUIColorScheme.seeded("#f04e00", mode: 0))
        let r = seeded.primary.resolve(in: EnvironmentValues())
        XCTAssertGreaterThan(Double(r.red), 0.85)
        XCTAssertLessThan(Double(r.green), 0.42)
        XCTAssertLessThan(Double(r.blue), 0.15)
    }
}
