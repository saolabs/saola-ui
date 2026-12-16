import SwiftUI
import SaolaNative

public struct SUISectionHeader: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let chevron: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(title: String, subtitle: String = "", chevron: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.chevron = chevron
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 2) {
                    Text(title).font(SUIFont.font(size: 22, weight: 700, scale: theme.fontScale))
                    if chevron { SUIIcon(name: "chevron-right", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
                }
                .foregroundStyle(colors.onSurface)
                if !subtitle.isEmpty {
                    Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                }
            }
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(.isHeader)
        .suiLayout(layout)
    }
}
