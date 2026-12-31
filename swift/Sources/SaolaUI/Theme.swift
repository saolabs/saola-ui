import SwiftUI
import SaolaNative

public struct SUIThemeContext: Sendable {
    public var mode: SUIMode
    public var density: SUIDensity
    public var style: SUIStyle
    public var fontScale: CGFloat
    public var radiusScale: CGFloat
    public var motion: String
    public var press: SUIPressMode
    /// `neutral`: vai trung tính không ám màu seed (nền trắng/xám); Theme lồng không đặt thì kế thừa.
    public let surface: String
    /// Dải màu 135° cho nút đặc (`""`: dùng màu primary); Theme lồng không đặt thì kế thừa.
    public let gradient: String
    /// Nền riêng của dự án (`surface`, `sidebar`, `rail`, và `dark` cho nền tối); Theme lồng không đặt thì kế thừa.
    public let overrides: SaolaValue
    /// Nền của nút đặc.
    public func fill(_ colors: SUIColorScheme) -> AnyShapeStyle {
        let parts = gradient.split(separator: ",").map { $0.split(separator: " ") }
        let stops: [Gradient.Stop] = parts.enumerated().compactMap { i, p in
            guard let hex = p.first, let c = SUIOklch.fromHex(String(hex)) else { return nil }
            let at = p.count > 1 ? Double(p[1].dropLast()).map { $0 / 100 } : nil
            return .init(color: SUIOklch.color(c.l, c.c, c.h), location: at ?? Double(i) / Double(max(parts.count - 1, 1)))
        }
        return stops.count < 2 ? AnyShapeStyle(colors.primary) : AnyShapeStyle(LinearGradient(stops: stops, startPoint: .topLeading, endPoint: .bottomTrailing))
    }
    /// Seed của bảng màu (`nil` = bảng sinh sẵn); Theme lồng không đặt `seed` thì kế thừa.
    public let seed: String?
    /// Bảng màu của ba chế độ (light, dark, contrast), tính một lần khi tạo context.
    private let schemes: (light: SUIColorScheme, dark: SUIColorScheme, contrast: SUIColorScheme)

    public init(
        seed: String? = nil,
        mode: SUIMode = .system,
        density: SUIDensity = .comfortable,
        style: SUIStyle = .saola,
        fontScale: CGFloat = 1.0,
        radiusScale: CGFloat = 1.0,
        motion: String = "normal",
        press: SUIPressMode = .fade,
        surface: String = "tinted",
        gradient: String = "",
        colors: SaolaValue = .null
    ) {
        self.mode = mode
        self.density = density
        self.style = style
        self.fontScale = fontScale
        self.radiusScale = radiusScale
        self.motion = motion
        self.press = press
        self.seed = seed
        self.surface = surface
        self.gradient = gradient
        self.overrides = colors
        // seed khác seed mặc định: bảng suy từ seed (cùng công thức với web); seed hỏng thì giữ bảng sinh sẵn
        var s = (light: SUIColorScheme.light, dark: SUIColorScheme.dark, contrast: SUIColorScheme.contrast)
        if let seed, seed.lowercased() != suiDefaultSeed,
           let l = SUIColorScheme.seeded(seed, mode: 0), let d = SUIColorScheme.seeded(seed, mode: 1), let c = SUIColorScheme.seeded(seed, mode: 2) {
            s = (l, d, c)
        }
        if surface == "neutral" {
            s = (s.light.neutralized(mode: 0), s.dark.neutralized(mode: 1), s.contrast.neutralized(mode: 2))
        }
        self.schemes = (s.light.painted(colors), s.dark.painted(colors["dark"]), s.contrast)
    }

    public func colors(systemScheme: ColorScheme) -> SUIColorScheme {
        let (light, dark, contrast) = schemes
        switch mode {
        case .light: return light
        case .dark: return dark
        case .contrast: return contrast
        case .system: return systemScheme == .dark ? dark : light
        }
    }

    public func color(_ role: String, systemScheme: ColorScheme) -> Color {
        if role == "inherit" { return .primary }
        if role.hasPrefix("#") || role.hasPrefix("rgb") {
            return SUIColorParse.parse(role) ?? colors(systemScheme: systemScheme).onSurface
        }
        return colors(systemScheme: systemScheme).role(role)
    }

    public var densityDelta: CGFloat {
        density == .compact ? -4 : 0
    }

    public var effectivePress: SUIPressMode {
        if press != .inherit { return press }
        return .fade
    }
}

extension SUIColorScheme {
    /// Bảng màu với nền riêng của dự án; khoá không truyền hoặc không phải mã hex thì giữ màu của bảng.
    func painted(_ colors: SaolaValue) -> SUIColorScheme {
        var scheme = self
        for (key, role) in [("surface", \SUIColorScheme.surface), ("sidebar", \.sidebar), ("rail", \.rail)] {
            if case .string(let hex) = colors[key], let color = SUIColorParse.parse(hex) { scheme[keyPath: role] = color }
        }
        return scheme
    }
}

private struct SUIThemeKey: EnvironmentKey {
    static let defaultValue = SUIThemeContext()
}

private struct SUIThemeNestedKey: EnvironmentKey {
    static let defaultValue = false
}

public extension EnvironmentValues {
    var suiTheme: SUIThemeContext {
        get { self[SUIThemeKey.self] }
        set { self[SUIThemeKey.self] = newValue }
    }

    /// Đã nằm trong một `SUITheme`: chỉ Theme ngoài cùng quyết định sáng/tối của cửa sổ (thanh tiêu đề, thanh trạng thái).
    fileprivate var suiThemeNested: Bool {
        get { self[SUIThemeNestedKey.self] }
        set { self[SUIThemeNestedKey.self] = newValue }
    }
}

public struct SUITheme<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var parentTheme
    @Environment(\.suiThemeNested) private var nested

    public let seed: String?
    public let mode: SUIMode?
    public let density: SUIDensity?
    public let style: SUIStyle?
    public let fontScale: CGFloat?
    public let radiusScale: CGFloat?
    public let motion: String?
    public let press: SUIPressMode?
    public let surface: String?
    public let gradient: String?
    public let colors: SaolaValue
    private let content: () -> Content

    public init(
        seed: String? = nil,
        mode: String? = nil,
        density: String? = nil,
        style: String? = nil,
        fontScale: Double? = nil,
        radiusScale: Double? = nil,
        motion: String? = nil,
        press: String? = nil,
        surface: String? = nil,
        gradient: String? = nil,
        colors: SaolaValue = .null,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.seed = seed
        self.mode = mode.flatMap { SUIMode(rawValue: $0) }
        self.density = density.flatMap { SUIDensity(rawValue: $0) }
        self.style = style.flatMap { SUIStyle(rawValue: $0) }
        self.fontScale = fontScale.map { CGFloat($0) }
        self.radiusScale = radiusScale.map { CGFloat($0) }
        self.motion = motion
        self.press = press.flatMap { SUIPressMode(rawValue: $0) }
        self.surface = surface
        self.gradient = gradient
        self.colors = colors
        self.content = content
    }

    private var resolved: SUIThemeContext {
        SUIThemeContext(
            seed: seed ?? parentTheme.seed,
            mode: mode ?? parentTheme.mode,
            density: density ?? parentTheme.density,
            style: style ?? parentTheme.style,
            fontScale: fontScale ?? parentTheme.fontScale,
            radiusScale: radiusScale ?? parentTheme.radiusScale,
            motion: motion ?? parentTheme.motion,
            press: press ?? parentTheme.press,
            surface: surface ?? parentTheme.surface,
            gradient: gradient ?? parentTheme.gradient,
            colors: colors == .null ? parentTheme.overrides : colors
        )
    }

    private var explicitColorScheme: ColorScheme? {
        switch resolved.mode {
        case .light, .contrast: return .light
        case .dark: return .dark
        case .system: return nil
        }
    }

    public var body: some View {
        let ctx = resolved
        let colors = ctx.colors(systemScheme: explicitColorScheme ?? systemScheme)
        content()
            .environment(\.suiTheme, ctx)
            .environment(\.suiThemeNested, true)
            .foregroundStyle(colors.onSurface)
            .background(colors.surface)
            // Theme ngoài cùng là nền của cả màn hình (như nền trang web), kể cả dưới thanh điều hướng
            .saolaPageBackground(nested ? nil : colors.surface)
            #if os(macOS)
            // Theme ngoài cùng tô thanh tiêu đề theo màu của nó (chỉ khi trang này hiện); Theme lồng chỉ đổi màu vùng của nó.
            // Không dùng preferredColorScheme/NSWindow.appearance: trên macOS cửa sổ và các màn khác kẹt ở dark sau khi rời trang.
            .modifier(SUIWindowToolbar(enabled: !nested && explicitColorScheme != nil, background: colors.surface, scheme: explicitColorScheme))
            #else
            .preferredColorScheme(explicitColorScheme)
            #endif
    }
}


#if os(macOS)
private struct SUIWindowToolbar: ViewModifier {
    let enabled: Bool
    let background: Color
    let scheme: ColorScheme?

    func body(content: Content) -> some View {
        if enabled {
            content
                .toolbarBackground(background, for: .windowToolbar)
                .toolbarBackground(.visible, for: .windowToolbar)
                .toolbarColorScheme(scheme, for: .windowToolbar)
                // chữ tiêu đề cửa sổ không theo toolbarColorScheme trên macOS: chữ đen trên nền tối, nên ẩn đi
                .modifier(HideWindowTitle(enabled: scheme == .dark))
        } else {
            content
        }
    }

    private struct HideWindowTitle: ViewModifier {
        let enabled: Bool

        func body(content: Content) -> some View {
            if enabled, #available(macOS 15, *) {
                content.toolbar(removing: .title)
            } else {
                content
            }
        }
    }
}
#endif

public enum SUIColorParse {
    public static func parse(_ raw: String) -> Color? {
        let s = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        if s.hasPrefix("#") {
            var hex = String(s.dropFirst())
            if hex.count == 3 { hex = hex.map { "\($0)\($0)" }.joined() }
            if hex.count == 6, let val = UInt64(hex, radix: 16) {
                let r = Double((val >> 16) & 0xff) / 255.0
                let g = Double((val >> 8) & 0xff) / 255.0
                let b = Double(val & 0xff) / 255.0
                return Color(red: r, green: g, blue: b)
            }
            if hex.count == 8, let val = UInt64(hex, radix: 16) {
                let r = Double((val >> 24) & 0xff) / 255.0
                let g = Double((val >> 16) & 0xff) / 255.0
                let b = Double((val >> 8) & 0xff) / 255.0
                let a = Double(val & 0xff) / 255.0
                return Color(red: r, green: g, blue: b, opacity: a)
            }
        }
        return nil
    }
}
