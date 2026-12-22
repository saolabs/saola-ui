import SwiftUI
import SaolaNative

public struct SUIButton<Label: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let variant: String
    public let size: String
    public let disabled: Bool
    public let loading: Bool
    public let icon: String
    public let trailingIcon: String
    public let fullWidth: Bool
    public let press: String
    public let onClick: () -> Void
    public let layout: SUILayoutProps
    private let labelBuilder: () -> Label

    public init(
        variant: String = "filled",
        size: String = "md",
        disabled: Bool = false,
        loading: Bool = false,
        icon: String = "",
        trailingIcon: String = "",
        fullWidth: Bool = false,
        type: String = "button",
        press: String = "inherit",
        layout: SUILayoutProps = .default,
        onClick: @escaping () -> Void = {},
        @ViewBuilder content: @escaping () -> Label
    ) {
        self.variant = variant
        self.size = size
        self.disabled = disabled
        self.loading = loading
        self.icon = icon
        self.trailingIcon = trailingIcon
        self.fullWidth = fullWidth
        self.press = press
        self.layout = layout
        self.onClick = onClick
        self.labelBuilder = content
    }

    private var controlHeight: CGFloat {
        let base: CGFloat
        switch size {
        case "sm": base = SUISpace.controlSm
        case "lg": base = SUISpace.controlLg
        default: base = SUISpace.controlMd
        }
        return max(28, base + theme.densityDelta)
    }

    private var hPad: CGFloat {
        switch size {
        case "sm": return 12
        case "lg": return 20
        default: return 16
        }
    }

    private func palette(_ colors: SUIColorScheme) -> (bg: Color, fg: Color, border: Color?, shadowLevel: Int, isGlass: Bool) {
        switch variant {
        case "tonal":
            return (colors.secondaryContainer, colors.onSecondaryContainer, nil, 0, false)
        case "outlined":
            return (.clear, colors.primary, colors.outline, 0, false)
        case "text":
            return (.clear, colors.primary, nil, 0, false)
        case "elevated":
            return (colors.surfaceContainerLow, colors.primary, nil, 1, false)
        case "glass":
            return (colors.surface.opacity(0.78), colors.onSurface, colors.outlineVariant.opacity(0.65), 1, true)
        default: // filled
            return (colors.primary, colors.onPrimary, nil, 0, false)
        }
    }

    private var rigidLayout: SUILayoutProps {
        var props = layout
        props.shrink = 0
        return props
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let style = palette(colors)
        // spec `shape.radius.full` như web: viên thuốc ở mọi cỡ và mọi style
        let shape = Capsule(style: .continuous)
        let sh = SUIElevation.layers(style.shadowLevel)
        let isBlocked = disabled || loading

        Button(action: {
            if !isBlocked { onClick() }
        }) {
            HStack(spacing: SUISpace.xs * 1.5) {
                if !icon.isEmpty {
                    SUIIcon(name: icon, size: 18, color: "inherit")
                }
                if loading {
                    ProgressView()
                        .controlSize(.small)
                        .tint(style.fg)
                } else {
                    labelBuilder()
                        .font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale))
                }
                if !trailingIcon.isEmpty {
                    SUIIcon(name: trailingIcon, size: 18, color: "inherit")
                }
            }
            .foregroundStyle(style.fg)
            .padding(.horizontal, hPad)
            .frame(height: controlHeight)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .background {
                if style.isGlass {
                    ZStack {
                        shape.fill(.ultraThinMaterial)
                        shape.fill(style.bg)
                    }
                } else {
                    shape.fill(variant == "filled" ? theme.fill(colors) : AnyShapeStyle(style.bg))
                }
            }
            .clipShape(shape)
            .overlay {
                if let b = style.border {
                    shape.strokeBorder(b, lineWidth: 1)
                }
            }
            .shadow(color: colors.shadow.opacity(sh.key.alpha), radius: sh.key.blur, x: 0, y: sh.key.y)
            .frame(minHeight: SUISpace.minTarget)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(isBlocked)
        .opacity(isBlocked ? 0.52 : 1.0)
        // Như `.sui-btn` trên web: `flex-shrink: 0`, chữ không xuống dòng và không bị cắt trong hàng
        .suiLayout(rigidLayout)
    }
}
