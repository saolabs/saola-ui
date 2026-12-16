import SwiftUI
import SaolaNative

public struct SUINavItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let active: Bool
    public let badge: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(icon: String, label: String, active: Bool = false, badge: String = "", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.icon = icon
        self.label = label
        self.active = active
        self.badge = badge
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            VStack(spacing: 2) {
                SUIIcon(name: icon, size: 24, color: "inherit")
                    .frame(width: 56, height: 24)
                    .overlay(alignment: .topTrailing) {
                        if !badge.isEmpty {
                            Text(badge)
                                .font(SUIFont.font(size: 11, weight: 500, scale: 1))
                                .padding(.horizontal, 4)
                                .frame(minWidth: 16, minHeight: 16)
                                .background(Capsule().fill(colors.error))
                                .foregroundStyle(colors.onError)
                                .offset(x: -10)
                        }
                    }
                Text(label)
                    .font(SUIFont.font(size: 12, weight: active ? 700 : 500, scale: theme.fontScale))
                    .lineLimit(1)
            }
            .foregroundStyle(active ? colors.onSecondaryContainer : colors.onSurfaceVariant)
            .padding(.vertical, 4)
            .padding(.horizontal, 8)
            .frame(minWidth: 64, maxWidth: .infinity)
            // nền active phủ cả icon lẫn chữ
            .background(Capsule().fill(active ? colors.secondaryContainer : Color.clear))
            .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
        .accessibilityAddTraits(active ? .isSelected : [])
        .suiLayout(layout)
    }
}
