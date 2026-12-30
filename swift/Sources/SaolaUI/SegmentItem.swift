import SwiftUI
import SaolaNative

public struct SUISegmentItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let icon: String
    public let selected: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", selected: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.selected = selected
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            HStack(spacing: 6) {
                if !icon.isEmpty { SUIIcon(name: icon, size: 18, color: "inherit") }
                Text(label).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).lineLimit(1)
            }
            .padding(.horizontal, 4)
            .foregroundStyle(selected ? colors.onSurface : colors.onSurfaceVariant)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Capsule().fill(selected ? colors.surfaceContainerLowest : Color.clear).shadow(color: selected ? .black.opacity(0.12) : .clear, radius: 2, y: 1))
            .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(selected ? .isSelected : [])
        .suiLayout(layout)
    }
}
