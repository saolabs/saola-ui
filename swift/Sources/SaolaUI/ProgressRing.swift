import SwiftUI

public struct SUIProgressRing<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let value: Double
    public let size: CGFloat
    public let thickness: CGFloat
    public let tone: String
    public let label: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(
        value: Double = 0,
        size: Double = 64,
        thickness: Double = 7,
        tone: String = "primary",
        label: String = "",
        layout: SUILayoutProps = .default,
        @ViewBuilder content: @escaping () -> Content = { EmptyView() }
    ) {
        self.value = value
        self.size = max(16, CGFloat(size))
        self.thickness = max(2, CGFloat(thickness))
        self.tone = tone
        self.label = label
        self.layout = layout
        self.content = content
    }

    private func ringColor(_ colors: SUIColorScheme) -> Color {
        switch tone {
        case "secondary": return colors.secondary
        case "success": return colors.success
        case "warning": return colors.warning
        case "error": return colors.error
        default: return colors.primary
        }
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let clamped = Swift.min(1, Swift.max(0, value))
        let hasContent = Content.self != EmptyView.self
        ZStack {
            Circle()
                .stroke(colors.surfaceContainerHighest, lineWidth: thickness)
            Circle()
                .trim(from: 0, to: clamped)
                .stroke(ringColor(colors), style: StrokeStyle(lineWidth: thickness, lineCap: .round))
                .rotationEffect(.degrees(-90))
                .animation(.easeOut(duration: 0.35), value: clamped)
            if hasContent {
                content()
            } else if !label.isEmpty {
                Text(label)
                    .font(SUIFont.font(size: max(10, size * 0.21), weight: 700, scale: theme.fontScale).monospacedDigit())
                    .foregroundStyle(colors.onSurface)
            }
        }
        .padding(thickness / 2)
        .frame(width: size, height: size)
        .accessibilityLabel(label.isEmpty ? "\(Int(clamped * 100))%" : label)
        .accessibilityValue("\(Int(clamped * 100))%")
        .suiLayout(layout)
    }
}
