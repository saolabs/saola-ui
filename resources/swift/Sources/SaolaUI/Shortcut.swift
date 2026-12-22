import SwiftUI
import SaolaNative

public struct SUIShortcut: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let tone: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(icon: String, label: String, tone: String = "default", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.icon = icon
        self.label = label
        self.tone = tone
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let plain = tone == "plain"
        let fill = plain ? Color.clear : tone == "accent" ? colors.primaryContainer : (tone == "muted" ? colors.surfaceContainer : colors.surfaceContainerLowest)
        Button(action: onClick) {
            VStack(spacing: 8) {
                SUIIcon(name: icon, size: 20, color: "inherit")
                    .foregroundStyle(tone == "accent" ? colors.primary : plain ? colors.onSurfaceVariant : colors.onSurface)
                    .frame(width: 44, height: plain ? 28 : 44)
                    .background(Circle().fill(fill))
                    .overlay { Circle().strokeBorder(plain ? Color.clear : colors.outlineVariant, style: StrokeStyle(lineWidth: 1, dash: tone == "muted" ? [3, 3] : [])) }
                Text(label)
                    .font(SUIFont.font(size: 12, weight: 500, scale: theme.fontScale))
                    .foregroundStyle(colors.onSurfaceVariant)
                    .lineLimit(1)
            }
            .frame(width: 80)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
        .suiLayout(layout)
    }
}
