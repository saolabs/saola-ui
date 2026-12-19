import SwiftUI
import SaolaNative

public struct SUIBanner<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let message: String
    public let tone: String
    private let content: () -> Content
    public let layout: SUILayoutProps

    public init(title: String = "", message: String = "", tone: String = "info", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.title = title
        self.message = message
        self.tone = tone
        self.layout = layout
        self.content = content
    }

    public init(title: String = "", message: String = "", tone: String = "info", layout: SUILayoutProps = .default) where Content == EmptyView {
        self.init(title: title, message: message, tone: tone, layout: layout, content: { EmptyView() })
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (back, ink, icon): (Color, Color, String) = switch tone {
        case "success": (colors.successContainer, colors.onSuccessContainer, "check-circle")
        case "warning": (colors.warningContainer, colors.onWarningContainer, "warning")
        case "error": (colors.errorContainer, colors.onErrorContainer, "error")
        default: (colors.infoContainer, colors.onInfoContainer, "info")
        }
        return HStack(alignment: .top, spacing: 12) {
            SUIIcon(name: icon, size: 20, color: "inherit")
            VStack(alignment: .leading, spacing: 4) {
                if !title.isEmpty { Text(title).font(SUIFont.font(size: 14, weight: 600, scale: theme.fontScale)) }
                if !message.isEmpty { Text(message).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).fixedSize(horizontal: false, vertical: true) }
                content()
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .foregroundStyle(ink)
        .padding(.horizontal, 16).padding(.vertical, 12)
        .background(back, in: RoundedRectangle(cornerRadius: 12))
        .suiLayout(layout)
    }
}
