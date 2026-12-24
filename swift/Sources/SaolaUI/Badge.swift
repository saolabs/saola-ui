import SwiftUI
import SaolaNative

public struct SUIBadge: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let label: String
    public let tone: String
    public let layout: SUILayoutProps

    public init(label: String, tone: String = "primary", layout: SUILayoutProps = .default) {
        self.label = label
        self.tone = tone
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (bg, fg): (Color, Color) = switch tone {
        case "neutral": (colors.surfaceContainerHighest, colors.onSurfaceVariant)
        case "error": (colors.error, colors.onError)
        default: (colors.primary, colors.onPrimary)
        }
        Text(label)
            .font(SUIFont.font(size: 11, weight: 700, scale: theme.fontScale))
            .lineLimit(1)
            .padding(.horizontal, 7)
            .frame(height: 18)
            .background(bg, in: Capsule())
            .foregroundStyle(fg)
            .fixedSize()
            .suiLayout(layout)
    }
}

// MARK: - SwipeItem / SwipeAction (U9): vuốt hàng sang trái để lộ nút hành động
