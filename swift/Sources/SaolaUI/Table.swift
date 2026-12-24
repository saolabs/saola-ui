import SwiftUI
import SaolaNative

public struct SUITable<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(label: String = "", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.label = label
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 12)
        VStack(spacing: 0) { content() }
            .frame(maxWidth: .infinity)
            .clipShape(shape)
            .overlay(shape.strokeBorder(colors.outlineVariant))
            .accessibilityElement(children: .contain)
            .accessibilityLabel(label)
            .suiLayout(layout)
    }
}
