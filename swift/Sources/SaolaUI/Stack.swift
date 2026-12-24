import SwiftUI
import SaolaNative

public struct SUIStack<Content: View>: View {
    public let gap: CGFloat
    public let align: SUIAlign
    public let justify: SUIJustify
    public let padding: SUIEdgeInsets
    public let layout: SUILayoutProps
    private let contentBuilder: () -> Content

    public init(
        gap: String = "0",
        align: String = "stretch",
        justify: String = "start",
        padding: String = "0",
        layout: SUILayoutProps = .default,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.gap = SUISpace.parse(gap)
        self.align = SUIAlign(rawValue: align) ?? .stretch
        self.justify = SUIJustify(rawValue: justify) ?? .start
        self.padding = SUIEdgeInsets.parsePadding(padding)
        self.layout = layout
        self.contentBuilder = content
    }

    public var body: some View {
        SUIFlexLayout(axis: .vertical, gap: gap, padding: padding, align: align, justify: justify) {
            contentBuilder()
                .environment(\.suiInFlexLayout, true)
        }
        .suiLayout(layout)
    }
}
