import SwiftUI
import SaolaKit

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

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let style = palette(colors)
        let shape = RoundedRectangle(cornerRadius: SUIShape.radius("md") * theme.radiusScale, style: .continuous)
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
                    shape.fill(style.bg)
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
        .suiLayout(layout)
    }
}

public struct SUILink<Label: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let to: String
    public let params: SaolaValue
    public let external: Bool
    public let underline: String
    public let disabled: Bool
    public let onClick: (() -> Void)?
    public let layout: SUILayoutProps
    private let labelBuilder: () -> Label

    public init(
        to: String,
        params: SaolaValue = .null,
        external: Bool = false,
        underline: String = "hover",
        disabled: Bool = false,
        layout: SUILayoutProps = .default,
        onClick: (() -> Void)? = nil,
        @ViewBuilder content: @escaping () -> Label
    ) {
        self.to = to
        self.params = params
        self.external = external
        self.underline = underline
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
        self.labelBuilder = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: {
            guard !disabled else { return }
            onClick?()
            if external {
                SaolaRouter.open(to)
            } else {
                SaolaRouter.go(to, params)
            }
        }) {
            labelBuilder()
                .foregroundStyle(disabled ? colors.onSurface.opacity(0.45) : colors.primary)
                .underline(underline == "always")
                .frame(minHeight: SUISpace.minTarget / 2.0)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .suiLayout(layout)
    }
}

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
                .background(Circle().fill(bg))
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

public struct SUIChip: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let label: String
    public let icon: String
    public let selected: Bool
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", selected: Bool = false, disabled: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.selected = selected
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 8)
        let lead = selected ? "check" : icon
        Button(action: { if !disabled { onClick() } }) {
            HStack(spacing: 8) {
                if !lead.isEmpty { SUIIcon(name: lead, size: 18, color: "inherit") }
                Text(label).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).lineLimit(1)
            }
            .padding(.leading, lead.isEmpty ? 16 : 8)
            .padding(.trailing, 16)
            .frame(height: 32)
            .foregroundStyle(selected ? colors.onSecondaryContainer : colors.onSurface)
            .background(selected ? colors.secondaryContainer : Color.clear, in: shape)
            .overlay { if !selected { shape.stroke(colors.outlineVariant, lineWidth: 1) } }
            .contentShape(shape)
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .accessibilityAddTraits(selected ? .isSelected : [])
        .suiLayout(layout)
    }
}

public struct SUIFab: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let size: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(icon: String, label: String = "", size: String = "md", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.icon = icon
        self.label = label
        self.size = size
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let side: CGFloat = size == "sm" ? 40 : size == "lg" ? 96 : 56
        let radius: CGFloat = size == "sm" ? 12 : size == "lg" ? 28 : 16
        Button(action: onClick) {
            HStack(spacing: 12) {
                SUIIcon(name: icon, size: 24, color: "inherit")
                if !label.isEmpty { Text(label).font(SUIFont.font(size: 16, weight: 500, scale: theme.fontScale)) }
            }
            .padding(.leading, label.isEmpty ? 0 : 16)
            .padding(.trailing, label.isEmpty ? 0 : 20)
            .frame(minWidth: side, minHeight: side)
            .foregroundStyle(colors.onPrimaryContainer)
            .background(RoundedRectangle(cornerRadius: radius).fill(colors.primaryContainer).shadow(color: .black.opacity(0.18), radius: 4, y: 3))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label.isEmpty ? icon : label)
        .suiLayout(layout)
    }
}
