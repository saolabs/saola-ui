import SwiftUI
import SaolaNative

/// Kệ ngang: cuộn ngang, bám mép từng phần tử (`snap`), `padding` là lề hai bên.
/// Chừa 4/12 điểm trên/dưới cho bóng của con (khớp web) rồi trả lại bằng lề âm.
public struct SUICarousel<Content: View>: View {
    public let gap: CGFloat
    public let padding: CGFloat
    public let snap: Bool
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(gap: String = "md", padding: String = "md", snap: Bool = true, layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.gap = SUISpace.parse(gap)
        self.padding = SUISpace.parse(padding)
        self.snap = snap
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(alignment: .top, spacing: gap) { content() }
                .scrollTargetLayout()
                .padding(.top, 4)
                .padding(.bottom, 12)
        }
        .padding(.top, -4)
        .padding(.bottom, -12)
        .contentMargins(.horizontal, padding, for: .scrollContent)
        .scrollTargetBehavior(.viewAligned(limitBehavior: snap ? .automatic : .never))
        .suiLayout(layout)
    }
}
