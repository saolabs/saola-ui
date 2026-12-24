import SwiftUI
import SaolaNative

public struct SUISpacer: View {
    public let size: CGFloat?
    public let layout: SUILayoutProps

    public init(
        size: String = "",
        layout: SUILayoutProps = .default
    ) {
        self.size = size.isEmpty ? nil : SUISpace.parse(size)
        var effectiveLayout = layout
        if size.isEmpty && effectiveLayout.grow == 0 {
            effectiveLayout.grow = 1
        }
        self.layout = effectiveLayout
    }

    public var body: some View {
        Group {
            if let s = size {
                Color.clear.frame(width: s, height: s)
            } else {
                Color.clear.frame(minWidth: 0, minHeight: 0)
            }
        }
        .accessibilityHidden(true)
        .suiLayout(layout)
    }
}
