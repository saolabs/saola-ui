import SwiftUI
import SaolaNative

public struct SUIBanner<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let message: String
    public let tone: String
    public let compact: Bool
    public let closable: Bool
    public let closeLabel: String
    public let icon: String
    public let onClose: () -> Void
    private let content: () -> Content
    public let layout: SUILayoutProps

    public init(title: String = "", message: String = "", tone: String = "info", compact: Bool = false, closable: Bool = false, closeLabel: String = "Đóng", icon: String = "", layout: SUILayoutProps = .default, onClose: @escaping () -> Void = {}, @ViewBuilder content: @escaping () -> Content) {
        self.title = title
        self.message = message
        self.tone = tone
        self.compact = compact
        self.closable = closable
        self.closeLabel = closeLabel
        self.icon = icon
        self.onClose = onClose
        self.layout = layout
        self.content = content
    }

    public init(title: String = "", message: String = "", tone: String = "info", compact: Bool = false, closable: Bool = false, closeLabel: String = "Đóng", icon: String = "", layout: SUILayoutProps = .default, onClose: @escaping () -> Void = {}) where Content == EmptyView {
        self.init(title: title, message: message, tone: tone, compact: compact, closable: closable, closeLabel: closeLabel, icon: icon, layout: layout, onClose: onClose, content: { EmptyView() })
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (back, ink, defaultIcon): (Color, Color, String) = switch tone {
        case "success": (colors.successContainer, colors.onSuccessContainer, "check-circle")
        case "warning": (colors.warningContainer, colors.onWarningContainer, "warning")
        case "error": (colors.errorContainer, colors.onErrorContainer, "error")
        default: (colors.infoContainer, colors.onInfoContainer, "info")
        }
        let iconName = icon.isEmpty ? defaultIcon : icon
        return HStack(alignment: compact ? .center : .top, spacing: compact ? 4 : 12) {
            if !compact { SUIIcon(name: iconName, size: 20, color: "inherit") }
            VStack(alignment: .leading, spacing: 4) {
                if !title.isEmpty { Text(title).font(SUIFont.font(size: 14, weight: 600, scale: theme.fontScale)) }
                if !message.isEmpty { Text(message).font(SUIFont.font(size: compact ? 13 : 14, weight: 400, scale: theme.fontScale)).fixedSize(horizontal: false, vertical: true) }
                content()
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if closable {
                Button(action: onClose) { SUIIcon(name: "close", size: 18, color: "inherit").frame(width: 32, height: 32).contentShape(Rectangle()) }
                    .buttonStyle(.plain)
                    .accessibilityLabel(closeLabel)
            }
        }
        .foregroundStyle(ink)
        .padding(.leading, compact ? 12 : 16).padding(.trailing, compact ? 4 : 16).padding(.vertical, compact ? 4 : 12)
        .background(back, in: RoundedRectangle(cornerRadius: 12))
        .suiLayout(layout)
    }
}
