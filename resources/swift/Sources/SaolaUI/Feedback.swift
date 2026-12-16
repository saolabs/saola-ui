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
