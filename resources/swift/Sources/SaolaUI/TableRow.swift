import SwiftUI
import SaolaNative

public struct SUITableRow<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let header: Bool
    public let selected: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void
    private let content: () -> Content

    public init(header: Bool = false, selected: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.header = header
        self.selected = selected
        self.layout = layout
        self.onClick = onClick
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 0) { content() }
            .font(SUIFont.font(size: 14, weight: header ? 600 : 400, scale: theme.fontScale))
            .foregroundStyle(header ? colors.onSurfaceVariant : colors.onSurface)
            .frame(maxWidth: .infinity, minHeight: header ? 40 : 48)
            .background(selected ? colors.secondaryContainer : Color.clear)
            // vạch dưới mỗi hàng; hàng cuối trùng viền bảng
            .overlay(alignment: .bottom) { colors.outlineVariant.frame(height: 1) }
            .contentShape(Rectangle())
            .onTapGesture(perform: onClick)
            .suiLayout(layout)
    }
}
