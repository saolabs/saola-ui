import SwiftUI
import SaolaNative

public struct SUICard<Header: View, Footer: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let variant: String
    public let tone: String
    public let layout: SUILayoutProps
    private let header: () -> Header
    private let footer: () -> Footer
    private let content: () -> Content

    public init(
        title: String = "",
        subtitle: String = "",
        variant: String = "elevated",
        tone: String = "neutral",
        layout: SUILayoutProps = .default,
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content = { EmptyView() }
    ) {
        self.title = title
        self.subtitle = subtitle
        self.variant = variant
        self.tone = tone
        self.layout = layout
        self.header = header
        self.footer = footer
        self.content = content
    }

    private func surfaceFill(_ colors: SUIColorScheme) -> Color {
        switch tone {
        case "primary": return colors.primaryContainer.opacity(0.65)
        case "secondary": return colors.secondaryContainer.opacity(0.70)
        case "success": return colors.successContainer.opacity(0.65)
        case "warning": return colors.warningContainer.opacity(0.65)
        case "error": return colors.errorContainer.opacity(0.65)
        default:
            return variant == "filled" ? colors.surfaceContainerHighest : variant == "outlined" ? colors.surfaceContainerLowest : colors.surfaceContainerLow
        }
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 12, style: .continuous)
        VStack(alignment: .leading, spacing: 12) {
            if Header.self != EmptyView.self { header() }
            if !title.isEmpty {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(SUIFont.font(size: 18, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                    if !subtitle.isEmpty {
                        Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                    }
                }
            }
            content()
            if Footer.self != EmptyView.self { footer() }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        // bóng trên hình nền, không trên nội dung (shadow sau background làm chữ nhòe)
        .background(shape.fill(surfaceFill(colors))
            .shadow(color: variant == "elevated" ? .black.opacity(0.12) : .clear, radius: 2, y: 1))
        .overlay { if variant == "outlined" { shape.stroke(colors.outlineVariant, lineWidth: 1) } }
        .suiLayout(layout)
    }
}
