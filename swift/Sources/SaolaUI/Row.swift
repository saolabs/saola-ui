import SwiftUI
import SaolaNative

public struct SUIRow<Content: View>: View {
    public let gap: CGFloat
    public let align: SUIAlign
    public let justify: SUIJustify
    public let padding: SUIEdgeInsets
    public let wrap: Bool
    public let layout: SUILayoutProps
    private let contentBuilder: () -> Content

    public init(
        gap: String = "0",
        align: String = "center",
        justify: String = "start",
        padding: String = "0",
        wrap: Bool = false,
        layout: SUILayoutProps = .default,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.gap = SUISpace.parse(gap)
        self.align = SUIAlign(rawValue: align) ?? .center
        self.justify = SUIJustify(rawValue: justify) ?? .start
        self.padding = SUIEdgeInsets.parsePadding(padding)
        self.wrap = wrap
        self.layout = layout
        self.contentBuilder = content
    }

    public var body: some View {
        if wrap {
            // ponytail: hàng xuống dòng chưa theo justify (luôn dồn đầu hàng)
            SaolaWrapRow(spacing: gap, rowSpacing: gap, alignment: align == .start ? .top : align == .end ? .bottom : .center) {
                contentBuilder()
            }
            .padding(EdgeInsets(top: padding.top, leading: padding.start, bottom: padding.bottom, trailing: padding.end))
            .suiLayout(layout)
        } else {
            SUIFlexLayout(axis: .horizontal, gap: gap, padding: padding, align: align, justify: justify) {
                contentBuilder()
                    .environment(\.suiInFlexLayout, true)
            }
            .suiLayout(layout)
        }
    }
}
