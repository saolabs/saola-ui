import SwiftUI
import SaolaNative

public struct SUIStat: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let value: String
    public let hint: String
    public let icon: String
    public let tone: String
    public let layout: SUILayoutProps

    public init(label: String, value: String, hint: String = "", icon: String = "", tone: String = "neutral", layout: SUILayoutProps = .default) {
        self.label = label
        self.value = value
        self.hint = hint
        self.icon = icon
        self.tone = tone
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(alignment: .leading, spacing: 4) {
            HStack(spacing: 6) {
                if !icon.isEmpty { SUIIcon(name: icon, size: 16, color: "inherit") }
                Text(label).font(SUIFont.font(size: 13, weight: 400, scale: theme.fontScale))
            }
            .foregroundStyle(colors.onSurfaceVariant)
            Text(value).font(SUIFont.font(size: 24, weight: 700, scale: theme.fontScale, tabular: true)).foregroundStyle(colors.onSurface)
            if !hint.isEmpty {
                Text(hint).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
                    .foregroundStyle(tone == "success" ? colors.success : tone == "error" ? colors.error : colors.onSurfaceVariant)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .overlay(RoundedRectangle(cornerRadius: 12).strokeBorder(colors.outlineVariant))
        .accessibilityElement(children: .combine)
        .suiLayout(layout)
    }
}
