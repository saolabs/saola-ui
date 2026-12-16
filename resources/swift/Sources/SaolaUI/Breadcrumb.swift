import SwiftUI
import SaolaNative

public struct SUIBreadcrumb: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let current: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, current: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.current = current
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 4) {
            Button(action: { if !current { onClick() } }) {
                Text(label).font(SUIFont.font(size: 14, weight: current ? 600 : 400, scale: theme.fontScale))
                    .foregroundStyle(current ? colors.onSurface : colors.primary)
            }
            .buttonStyle(.plain)
            if !current { SUIIcon(name: "chevron-right", size: 16, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
        }
        .suiLayout(layout)
    }
}
