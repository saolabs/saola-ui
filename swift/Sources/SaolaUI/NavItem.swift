import SwiftUI
import SaolaNative

public struct SUINavItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(\.suiFloatingNav) private var floating
    @Environment(\.suiNativeTabCollect) private var nativeCollect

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
        let slotId = icon + "|" + label
        // mục điều hướng là tab: thay màn hiện tại, không chồng lịch sử (web: thẻ <a>)
        let select: @MainActor () -> Void = {
            onClick()
            if !to.isEmpty { SaolaRouter.replace(to, params) }
        }
        if nativeCollect {
            return AnyView(
                Color.clear
                    .frame(width: 0, height: 0)
                    .preference(
                        key: SUINavSlotKey.self,
                        value: [SUINavSlot(id: slotId, icon: icon, label: label, badge: badge, frame: .zero, active: active, select: select)]
                    )
            )
        }
        return AnyView(Button(action: select) {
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
            .foregroundStyle(floating ? (active ? colors.primary : colors.onSurface) : (active ? colors.onSecondaryContainer : colors.onSurfaceVariant))
            .padding(.vertical, compact ? 8 : 4)
            .padding(.horizontal, compact ? 0 : 8)
            .frame(minWidth: compact ? 40 : 64, maxWidth: compact ? 40 : .infinity)
            // nền active phủ cả icon lẫn chữ
            // trong thanh nổi, viên chọn do thanh vẽ (để kéo được)
            .background(Capsule().fill(active && !floating ? colors.secondaryContainer : Color.clear))
            .contentShape(Capsule())
            .background {
                if floating {
                    GeometryReader { g in
                        Color.clear.preference(
                            key: SUINavSlotKey.self,
                            value: [SUINavSlot(id: slotId, icon: icon, label: label, badge: badge, frame: g.frame(in: .named("suiNavBar")), active: active, select: select)]
                        )
                    }
                }
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
        .accessibilityAddTraits(active ? .isSelected : [])
        .suiLayout(layout))
    }
}
