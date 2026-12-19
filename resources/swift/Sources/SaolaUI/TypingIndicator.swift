import SwiftUI
import SaolaNative

public struct SUITypingIndicator: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let layout: SUILayoutProps

    public init(label: String = "Đang trả lời", layout: SUILayoutProps = .default) {
        self.label = label
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        TimelineView(.periodic(from: .now, by: 0.2)) { context in
            let step = Int(context.date.timeIntervalSinceReferenceDate / 0.2) % 3
            HStack(spacing: 4) {
                ForEach(0..<3, id: \.self) { i in
                    Circle().fill(colors.onSurfaceVariant).frame(width: 8, height: 8).opacity(i == step ? 1 : 0.3)
                }
            }
        }
            .frame(minHeight: 24)
            .accessibilityElement()
            .accessibilityLabel(label)
            .suiLayout(layout)
    }
}
