import SwiftUI
import SaolaNative

public struct SUIRating: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let value: String
    public let count: String
    public let layout: SUILayoutProps

    public init(value: String, count: String = "", layout: SUILayoutProps = .default) {
        self.value = value
        self.count = count
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 3) {
            SUIIcon(name: "star", size: 14, color: "inherit")
            Text(value)
            if !count.isEmpty { Text("(\(count))") }
        }
        .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
        .foregroundStyle(colors.onSurfaceVariant)
        .accessibilityElement(children: .combine)
        .suiLayout(layout)
    }
}
