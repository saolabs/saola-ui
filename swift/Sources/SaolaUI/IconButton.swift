import SwiftUI
import SaolaNative

public struct SUIIconButton: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let variant: String
    public let size: String
    public let selected: Bool
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(
        icon: String,
        label: String,
        variant: String = "standard",
        size: String = "md",
        selected: Bool = false,
        disabled: Bool = false,
        layout: SUILayoutProps = .default,
        onClick: @escaping () -> Void = {}
    ) {
        self.icon = icon
        self.label = label
        self.variant = variant
        self.size = size
        self.selected = selected
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let d: CGFloat = size == "sm" ? SUISpace.controlSm : (size == "lg" ? SUISpace.controlLg : SUISpace.controlMd)
        let (bg, fg): (Color, Color) = {
            switch variant {
            case "filled": return (colors.primary, colors.onPrimary)
            case "tonal": return (colors.secondaryContainer, colors.onSecondaryContainer)
            case "glass": return (colors.surface.opacity(0.68), selected ? colors.primary : colors.onSurface)
            default: return (.clear, selected ? colors.primary : colors.onSurfaceVariant)
            }
        }()
        Button(action: { if !disabled { onClick() } }) {
            SUIIcon(name: icon, size: size == "sm" ? 18 : 24, color: "inherit")
                .foregroundStyle(fg)
                .frame(width: d, height: d)
                .modifier(SUIIconGlassSurface(isGlass: variant == "glass", isFilled: variant == "filled", isOutlined: variant == "outlined", bg: bg, fill: theme.fill(colors), border: colors.outline, glassBorder: colors.outlineVariant.opacity(0.65)))
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .accessibilityLabel(label)
        .help(label)
        .suiLayout(layout)
    }
}

private struct SUIIconGlassSurface: ViewModifier {
    let isGlass: Bool
    let isFilled: Bool
    let isOutlined: Bool
    let bg: Color
    let fill: AnyShapeStyle
    let border: Color
    let glassBorder: Color

    func body(content: Content) -> some View {
        if isGlass {
            if #available(iOS 26.0, macOS 26.0, *) {
                content.glassEffect(.regular.interactive(), in: Circle())
            } else {
                content
                    .background(.ultraThinMaterial, in: Circle())
                    .background(Circle().fill(bg))
                    .overlay { Circle().strokeBorder(glassBorder, lineWidth: 1) }
                    .shadow(color: .black.opacity(0.1), radius: 6, y: 2)
            }
        } else {
            content
                .background(Circle().fill(isFilled ? fill : AnyShapeStyle(bg)))
                .overlay {
                    if isOutlined { Circle().strokeBorder(border, lineWidth: 1) }
                }
        }
    }
}
