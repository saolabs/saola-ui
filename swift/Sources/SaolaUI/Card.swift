import SwiftUI
import SaolaNative

public struct SUICard<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let variant: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(title: String = "", subtitle: String = "", variant: String = "elevated", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.title = title
        self.subtitle = subtitle
        self.variant = variant
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 12)
        VStack(alignment: .leading, spacing: 12) {
            if !title.isEmpty {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(SUIFont.font(size: 18, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                    if !subtitle.isEmpty {
                        Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                    }
                }
            }
            content()
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        // bóng trên hình nền, không trên nội dung (shadow sau background làm chữ nhòe)
        .background(shape.fill(variant == "filled" ? colors.surfaceContainerHighest : variant == "outlined" ? colors.surfaceContainerLowest : colors.surfaceContainerLow)
            .shadow(color: variant == "elevated" ? .black.opacity(0.12) : .clear, radius: 2, y: 1))
        .overlay { if variant == "outlined" { shape.stroke(colors.outlineVariant, lineWidth: 1) } }
        .suiLayout(layout)
    }
}
