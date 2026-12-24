import SwiftUI
import SaolaNative

public struct SUIMediaCard: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let subtitle: String
    public let src: String
    public let shape: String
    public let icon: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(title: String, subtitle: String = "", src: String = "", shape: String = "rounded", icon: String = "image", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.src = src
        self.shape = shape
        self.icon = icon
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let art = RoundedRectangle(cornerRadius: shape == "circle" ? 999 : 8)
        Button(action: onClick) {
            VStack(alignment: shape == "circle" ? .center : .leading, spacing: 4) {
                Rectangle().fill(colors.surfaceContainerHigh)
                    .aspectRatio(1, contentMode: .fit)
                    .overlay {
                        if src.isEmpty { SUIIcon(name: icon, size: 32, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
                        else { SUIImage(src: src, fit: "cover") }
                    }
                    .clipShape(art)
                    .padding(.bottom, 4)
                Text(title).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurface).lineLimit(1)
                if !subtitle.isEmpty { Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(1) }
            }
        }
            .buttonStyle(.plain)
            .suiLayout(layout)
    }
}
