import SwiftUI
import SaolaNative

public struct SUITabItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let icon: String
    public let selected: Bool
    public let count: String
    public let onClick: () -> Void
    public let layout: SUILayoutProps

    public init(label: String, icon: String = "", selected: Bool = false, count: String = "", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.selected = selected
        self.count = count
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            HStack(spacing: 8) {
                if !icon.isEmpty { SUIIcon(name: icon, size: 18, color: "inherit") }
                Text(label).font(SUIFont.font(size: 14, weight: 600, scale: theme.fontScale)).lineLimit(1)
                if !count.isEmpty {
                    Text(count)
                        .font(SUIFont.font(size: 11, weight: 600, scale: theme.fontScale))
                        .foregroundStyle(colors.onSurfaceVariant)
                        .padding(.horizontal, 6).padding(.vertical, 2)
                        .background(colors.surfaceContainerHighest, in: Capsule())
                }
            }
            .foregroundStyle(selected ? colors.primary : colors.onSurfaceVariant)
            .padding(.horizontal, 16)
            .frame(minHeight: 48)
            .overlay(alignment: .bottom) { if selected { colors.primary.frame(height: 2) } }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(selected ? .isSelected : [])
        .suiLayout(layout)
    }
}
