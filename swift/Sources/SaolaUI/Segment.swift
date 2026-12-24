import SwiftUI
import SaolaNative

public struct SUISegment<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 4) { content() }
            .padding(4)
            .frame(maxWidth: .infinity)
            .frame(height: 40)
            .background(colors.surfaceContainerHigh, in: Capsule())
            .suiLayout(layout)
    }
}
