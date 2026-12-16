import SwiftUI

public struct SUIProgressBar: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var phase = false
    public let value: Double
    public let indeterminate: Bool
    public let layout: SUILayoutProps

    public init(value: Double = 0, indeterminate: Bool = false, layout: SUILayoutProps = .default) {
        self.value = value
        self.indeterminate = indeterminate
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        GeometryReader { geo in
            let w = geo.size.width
            ZStack(alignment: .leading) {
                Capsule().fill(colors.secondaryContainer)
                if indeterminate {
                    Capsule().fill(colors.primary).frame(width: w * 0.4)
                        .offset(x: phase ? w : -w * 0.4)
                        .onAppear { withAnimation(.easeInOut(duration: 1.4).repeatForever(autoreverses: false)) { phase = true } }
                } else {
                    Capsule().fill(colors.primary).frame(width: w * Swift.min(1, Swift.max(0, value)))
                }
            }
        }
        .frame(height: 4)
        .clipShape(Capsule())
        .accessibilityValue(indeterminate ? "" : "\(Int(value * 100))%")
        .suiLayout(layout)
    }
}
