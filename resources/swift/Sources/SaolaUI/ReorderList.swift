import SwiftUI
import SaolaNative

public struct SUIReorderList<Content: View>: View {
    public let layout: SUILayoutProps
    public let onReorder: (SaolaValue) -> Void
    private let content: () -> Content
    @State private var model = SUIReorderModel()

    public init(layout: SUILayoutProps = .default, onReorder: @escaping (SaolaValue) -> Void = { _ in }, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.onReorder = onReorder
        self.content = content
    }

    public var body: some View {
        let _ = (model.onReorder = onReorder)
        VStack(spacing: 0) { content() }
            .frame(maxWidth: .infinity, alignment: .leading)
            .coordinateSpace(.named("suiReorder"))
            .environment(model)
            .suiLayout(layout)
    }
}
