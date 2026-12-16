import SwiftUI

public struct SUISpinner: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var spin = false
    public let size: Double
    public let layout: SUILayoutProps

    public init(size: Double = 24, layout: SUILayoutProps = .default) {
        self.size = size
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        ZStack {
            Circle().stroke(colors.secondaryContainer, lineWidth: 3)
            Circle().trim(from: 0, to: 0.25).stroke(colors.primary, style: StrokeStyle(lineWidth: 3, lineCap: .round))
                .rotationEffect(.degrees(spin ? 360 : 0))
        }
        .frame(width: size, height: size)
        .onAppear { withAnimation(.linear(duration: 0.8).repeatForever(autoreverses: false)) { spin = true } }
        .accessibilityLabel("Đang tải")
        .suiLayout(layout)
    }
}
