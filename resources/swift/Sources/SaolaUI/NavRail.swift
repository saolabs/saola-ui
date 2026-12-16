import SwiftUI
import SaolaNative

public struct SUINavRail<Header: View, Footer: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let layout: SUILayoutProps
    private let header: () -> Header
    private let footer: () -> Footer
    private let content: () -> Content

    public init(
        layout: SUILayoutProps = .default,
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.layout = layout
        self.header = header
        self.footer = footer
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(spacing: 12) {
            VStack(spacing: 8) { header() }
            VStack(spacing: 12) { content() }
            Spacer(minLength: 0)
            VStack(spacing: 8) { footer() }
        }
        .padding(.vertical, 12)
        .frame(width: 80)
        .frame(maxHeight: .infinity)
        .background(colors.surfaceContainer.ignoresSafeArea())
        .suiLayout(layout)
    }
}
