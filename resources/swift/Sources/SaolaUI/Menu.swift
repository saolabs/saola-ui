import SwiftUI

/// Menu của hệ thống. ponytail: mục trong menu iOS chỉ hiện chữ (Menu không vẽ icon tự vẽ); cần icon thì ánh xạ sang SF Symbols.
public struct SUIMenu<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let icon: String
    public let label: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(icon: String = "more-vertical", label: String = "", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.icon = icon
        self.label = label
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Menu {
            content()
        } label: {
            if label.isEmpty {
                SUIIcon(name: icon, size: 24, color: "inherit").foregroundStyle(colors.onSurfaceVariant).frame(width: 48, height: 48)
            } else {
                Text(label).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).foregroundStyle(colors.primary)
                    .padding(.horizontal, 16).frame(minHeight: 40)
            }
        }
        .menuStyle(.button)
        .buttonStyle(.plain)
        .accessibilityLabel(label.isEmpty ? "Thêm" : label)
        .suiLayout(layout)
    }
}
