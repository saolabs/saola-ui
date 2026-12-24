import SwiftUI
import SaolaNative

public struct SUITabs<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    private let content: () -> Content
    public let layout: SUILayoutProps

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public init(layout: SUILayoutProps = .default) where Content == EmptyView {
        self.init(layout: layout, content: { EmptyView() })
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 0) { content() }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .overlay(alignment: .bottom) { colors.outlineVariant.frame(height: 1) }
        .suiLayout(layout)
    }
}
