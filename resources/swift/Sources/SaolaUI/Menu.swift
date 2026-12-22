import SwiftUI

/// Menu của hệ thống. ponytail: mục trong menu iOS chỉ hiện chữ (Menu không vẽ icon tự vẽ); cần icon thì ánh xạ sang SF Symbols.
public struct SUIMenu<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let icon: String
    public let label: String
    public let caret: Bool
    public let placement: String
    public let ariaLabel: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(icon: String = "more-vertical", label: String = "", caret: Bool = false, placement: String = "bottom", ariaLabel: String = "", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.icon = icon
        self.label = label
        self.caret = caret
        self.placement = placement
        self.ariaLabel = ariaLabel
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
                HStack(spacing: 4) {
                    if icon != "more-vertical" { SUIIcon(name: icon, size: 18, color: "inherit") }
                    Text(label).font(SUIFont.font(size: 14, weight: 600, scale: theme.fontScale)).lineLimit(1).truncationMode(.tail)
                    if caret { SUIIcon(name: "chevron-down", size: 15, color: "inherit") }
                }
                .foregroundStyle(colors.onSurfaceVariant)
                .padding(.horizontal, 4).padding(.vertical, 4)
            }
        }
        .menuStyle(.button)
        .buttonStyle(.plain)
        .accessibilityLabel(!ariaLabel.isEmpty ? ariaLabel : label.isEmpty ? "Thêm" : label)
        .suiLayout(layout)
        // nút có chữ lấy đủ bề ngang trước khoảng trống; chỉ cắt `…` khi hàng thật sự chật
        .layoutPriority(label.isEmpty ? 0 : 1)
    }
}
