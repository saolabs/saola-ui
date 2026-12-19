import SwiftUI
import SaolaNative

public struct SUITableCell<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let text: String
    public let align: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(text: String = "", align: String = "start", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.text = text
        self.align = align
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 8) {
            if !text.isEmpty { Text(text).monospacedDigit() }
            content()
        }
            .padding(.horizontal, 16).padding(.vertical, 8)
            .frame(maxWidth: .infinity, alignment: align == "end" ? .trailing : .leading)
            .suiLayout(layout)
    }
}
