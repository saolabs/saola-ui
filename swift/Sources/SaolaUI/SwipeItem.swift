import SwiftUI
import SaolaNative

public struct SUISwipeItem<Actions: View, Content: View>: View {
    public let layout: SUILayoutProps
    private let actions: () -> Actions
    private let content: () -> Content
    @State private var offset: CGFloat = 0
    @State private var base: CGFloat = 0
    @State private var actionsWidth: CGFloat = 0

    public init(layout: SUILayoutProps = .default, @ViewBuilder actions: @escaping () -> Actions, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.actions = actions
        self.content = content
    }

    private func settle(open: Bool) {
        withAnimation(.snappy) { offset = open ? -actionsWidth : 0 }
        base = offset
    }

    public var body: some View {
        // swipeActions của hệ thống chỉ chạy trong List: tự kéo, nút nằm ngay sau mép phải của hàng
        content()
            .frame(maxWidth: .infinity, alignment: .leading)
            .offset(x: offset)
            .overlay(alignment: .trailing) {
                HStack(spacing: 0) { actions() }
                    .fixedSize(horizontal: true, vertical: false)
                    .onGeometryChange(for: CGFloat.self) { $0.size.width } action: { actionsWidth = $0 }
                    .offset(x: actionsWidth + offset)
                    .environment(\.suiSwipeClose, { settle(open: false) })
            }
            .clipped()
            .contentShape(Rectangle())
            .simultaneousGesture(
                DragGesture(minimumDistance: 12)
                    .onChanged { v in
                        guard abs(v.translation.width) > abs(v.translation.height) else { return }
                        offset = min(0, max(-actionsWidth, base + v.translation.width))
                    }
                    .onEnded { v in settle(open: base + v.predictedEndTranslation.width < -actionsWidth / 2) }
            )
            .suiLayout(layout)
    }
}
