import SwiftUI
import SaolaNative

public struct SUIDivider: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let inset: CGFloat
    public let vertical: Bool
    public let thickness: CGFloat
    public let layout: SUILayoutProps

    public init(
        inset: String = "0",
        vertical: Bool = false,
        thickness: Double = 1,
        layout: SUILayoutProps = .default
    ) {
        self.inset = SUISpace.parse(inset)
        self.vertical = vertical
        self.thickness = CGFloat(thickness)
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            if vertical {
                Rectangle()
                    .fill(colors.outlineVariant)
                    .frame(width: thickness)
                    .frame(maxHeight: .infinity)
                    .padding(.vertical, inset)
            } else {
                Rectangle()
                    .fill(colors.outlineVariant)
                    .frame(height: thickness)
                    .frame(maxWidth: .infinity)
                    .padding(.horizontal, inset)
            }
        }
        .accessibilityHidden(true)
        .suiLayout(layout)
    }
}
