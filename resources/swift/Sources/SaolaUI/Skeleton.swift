import SwiftUI

public struct SUISkeleton: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var dim = false
    public let shape: String
    public let layout: SUILayoutProps

    public init(shape: String = "text", layout: SUILayoutProps = .default) {
        self.shape = shape
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            switch shape {
            case "circle": Circle().fill(colors.surfaceContainerHighest).frame(width: 40, height: 40)
            case "rect": RoundedRectangle(cornerRadius: 8).fill(colors.surfaceContainerHighest).frame(maxWidth: .infinity, minHeight: 48)
            default: RoundedRectangle(cornerRadius: 4).fill(colors.surfaceContainerHighest).frame(maxWidth: .infinity).frame(height: 16)
            }
        }
        .opacity(dim ? 0.5 : 1)
        .onAppear { withAnimation(.easeInOut(duration: 0.7).repeatForever()) { dim = true } }
        .accessibilityHidden(true)
        .suiLayout(layout)
    }
}
