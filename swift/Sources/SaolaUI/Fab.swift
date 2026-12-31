import SwiftUI
import SaolaNative

public struct SUIFab: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let size: String
    public let variant: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(icon: String, label: String = "", size: String = "md", variant: String = "filled", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.icon = icon
        self.label = label
        self.size = size
        self.variant = variant
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let side: CGFloat = size == "sm" ? 40 : size == "lg" ? 96 : 56
        let radius: CGFloat = size == "sm" ? 12 : size == "lg" ? 28 : 16
        let isGlass = variant == "glass"
        Button(action: onClick) {
            HStack(spacing: 12) {
                SUIIcon(name: icon, size: 24, color: "inherit")
                if !label.isEmpty { Text(label).font(SUIFont.font(size: 16, weight: 500, scale: theme.fontScale)) }
            }
            .padding(.leading, label.isEmpty ? 0 : 16)
            .padding(.trailing, label.isEmpty ? 0 : 20)
            .frame(minWidth: side, minHeight: side)
            .foregroundStyle(isGlass ? colors.onSurface : colors.onPrimaryContainer)
            .modifier(SUIFabSurface(isGlass: isGlass, radius: radius, bg: colors.primaryContainer, glassBg: colors.surface.opacity(0.72), glassBorder: colors.outlineVariant.opacity(0.65)))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label.isEmpty ? icon : label)
        .suiLayout(layout)
    }
}

private struct SUIFabSurface: ViewModifier {
    let isGlass: Bool
    let radius: CGFloat
    let bg: Color
    let glassBg: Color
    let glassBorder: Color

    func body(content: Content) -> some View {
        if isGlass {
            if #available(iOS 26.0, macOS 26.0, *) {
                content.glassEffect(.regular.interactive(), in: Capsule())
            } else {
                content
                    .background(.ultraThinMaterial, in: Capsule())
                    .background(Capsule().fill(glassBg))
                    .overlay { Capsule().strokeBorder(glassBorder, lineWidth: 1) }
                    .shadow(color: .black.opacity(0.14), radius: 10, y: 4)
            }
        } else {
            content.background(RoundedRectangle(cornerRadius: radius).fill(bg).shadow(color: .black.opacity(0.18), radius: 4, y: 3))
        }
    }
}
