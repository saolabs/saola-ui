import SwiftUI
import SaolaNative

public struct SUINavRail<Header: View, Footer: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let layout: SUILayoutProps
    public let compact: Bool
    private let header: () -> Header
    private let footer: () -> Footer
    private let content: () -> Content

    public init(
        compact: Bool = false,
        layout: SUILayoutProps = .default,
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.compact = compact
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
        .frame(width: compact ? 56 : 80)
        .frame(maxHeight: .infinity)
        .background(colors.surface.ignoresSafeArea())
        .overlay(alignment: .trailing) { Rectangle().fill(colors.outlineVariant.opacity(0.5)).frame(width: 1).ignoresSafeArea() }
        .suiLayout(layout)
    }
}
