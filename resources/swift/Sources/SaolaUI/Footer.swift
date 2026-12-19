import SwiftUI
import SaolaNative

public struct SUIFooter<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let note: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(note: String = "", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.note = note
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(alignment: .leading, spacing: 16) {
            content()
            if !note.isEmpty { Text(note).font(SUIFont.font(size: 13, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant) }
        }
            .padding(.horizontal, 24).padding(.vertical, 32)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(colors.surfaceContainerLow)
            .overlay(alignment: .top) { colors.outlineVariant.frame(height: 1) }
            .suiLayout(layout)
    }
}
