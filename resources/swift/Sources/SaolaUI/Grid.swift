import SwiftUI
import SaolaNative

/// Lưới tự chia cột: mỗi cột rộng ít nhất `minItemWidth`, phần dư chia đều (như `repeat(auto-fill, minmax(…, 1fr))`).
public struct SUIGrid<Content: View>: View {
    public let minItemWidth: CGFloat
    public let gap: CGFloat
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(minItemWidth: Double = 140, gap: String = "md", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.minItemWidth = CGFloat(minItemWidth)
        self.gap = SUISpace.parse(gap)
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: minItemWidth), spacing: gap, alignment: .top)], alignment: .leading, spacing: gap) {
            content()
        }
        .suiLayout(layout)
    }
}
