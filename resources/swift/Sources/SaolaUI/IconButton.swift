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
            default: return (.clear, selected ? colors.primary : colors.onSurfaceVariant)
            }
        }()
        Button(action: { if !disabled { onClick() } }) {
            SUIIcon(name: icon, size: size == "sm" ? 18 : 24, color: "inherit")
                .foregroundStyle(fg)
                .frame(width: d, height: d)
                .background(Circle().fill(variant == "filled" ? theme.fill(colors) : AnyShapeStyle(bg)))
                .overlay {
                    if variant == "outlined" { Circle().strokeBorder(colors.outline, lineWidth: 1) }
                }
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
