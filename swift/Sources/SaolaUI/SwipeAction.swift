import SwiftUI
import SaolaNative

public struct SUISwipeAction: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(\.suiSwipeClose) private var close

    public let label: String
    public let icon: String
    public let tone: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", tone: String = "primary", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.tone = tone
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (bg, fg) = tone == "danger" ? (colors.error, colors.onError) : tone == "neutral" ? (colors.secondary, colors.onSecondary) : (colors.primary, colors.onPrimary)
        Button(action: { onClick(); close() }) {
            VStack(spacing: 4) {
                if !icon.isEmpty { SUIIcon(name: icon, size: 20, color: "inherit") }
                Text(label).font(SUIFont.font(size: 12, weight: 500, scale: theme.fontScale)).lineLimit(1)
            }
            .foregroundStyle(fg)
            .padding(.horizontal, 12)
            .frame(minWidth: 72, maxHeight: .infinity)
            .background(bg)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .suiLayout(layout)
    }
}

// MARK: - ReorderList / ReorderItem (U9): kéo tay nắm để đổi chỗ, thả thì báo thứ tự mới
