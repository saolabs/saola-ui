import SwiftUI
import SaolaNative

public struct SUINavItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let active: Bool
    public let badge: String
    public let compact: Bool
    public let to: String
    public let params: SaolaValue
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(icon: String, label: String, active: Bool = false, badge: String = "", compact: Bool = false, to: String = "", params: SaolaValue = .null, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.icon = icon
        self.label = label
        self.active = active
        self.badge = badge
        self.compact = compact
        self.to = to
        self.params = params
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: {
            onClick()
            // mục điều hướng là tab: thay màn hiện tại, không chồng lịch sử (web: thẻ <a>)
            if !to.isEmpty { SaolaRouter.replace(to, params) }
        }) {
            VStack(spacing: 2) {
                SUIIcon(name: icon, size: 24, color: "inherit")
                    .frame(width: compact ? 40 : 56, height: 24)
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
                if !compact {
                    Text(label)
                        .font(SUIFont.font(size: 12, weight: active ? 700 : 500, scale: theme.fontScale))
                        .lineLimit(1)
                }
            }
            .foregroundStyle(active ? colors.onSecondaryContainer : colors.onSurfaceVariant)
            .padding(.vertical, compact ? 8 : 4)
            .padding(.horizontal, compact ? 0 : 8)
            .frame(minWidth: compact ? 40 : 64, maxWidth: compact ? 40 : .infinity)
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
