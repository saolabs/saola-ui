import SwiftUI
import SaolaNative

public struct SUIEmptyState<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let message: String
    public let icon: String
    private let content: () -> Content
    public let layout: SUILayoutProps

    public init(title: String, message: String = "", icon: String = "archive", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.title = title
        self.message = message
        self.icon = icon
        self.layout = layout
        self.content = content
    }

    public init(title: String, message: String = "", icon: String = "archive", layout: SUILayoutProps = .default) where Content == EmptyView {
        self.init(title: title, message: message, icon: icon, layout: layout, content: { EmptyView() })
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(spacing: 8) {
            if !icon.isEmpty {
                SUIIcon(name: icon, size: 32, color: "inherit")
                    .frame(width: 64, height: 64)
                    .background(colors.surfaceContainerHigh, in: Circle())
            }
            Text(title).font(SUIFont.font(size: 16, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
            if !message.isEmpty {
                Text(message).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).frame(maxWidth: 360).fixedSize(horizontal: false, vertical: true)
            }
            content()
        }
        .multilineTextAlignment(.center)
        .foregroundStyle(colors.onSurfaceVariant)
        .padding(.horizontal, 16).padding(.vertical, 32)
        .frame(maxWidth: .infinity)
        .suiLayout(layout)
    }
}
