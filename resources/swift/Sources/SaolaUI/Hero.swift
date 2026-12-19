import SwiftUI
import SaolaNative

public struct SUIHero<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let subtitle: String
    public let eyebrow: String
    public let align: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(title: String, subtitle: String = "", eyebrow: String = "", align: String = "center", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.title = title
        self.subtitle = subtitle
        self.eyebrow = eyebrow
        self.align = align
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let start = align == "start"
        VStack(alignment: start ? .leading : .center, spacing: 12) {
            if !eyebrow.isEmpty { Text(eyebrow).font(SUIFont.font(size: 14, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.primary) }
            Text(title).font(SUIFont.font(size: 32, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurface).accessibilityAddTraits(.isHeader)
            if !subtitle.isEmpty { Text(subtitle).font(SUIFont.font(size: 17, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant) }
            HStack(spacing: 12) { content() }.padding(.top, 8)
        }
            .multilineTextAlignment(start ? .leading : .center)
            .padding(.horizontal, 24).padding(.vertical, 48)
            .frame(maxWidth: .infinity, alignment: start ? .leading : .center)
            .suiLayout(layout)
    }
}
