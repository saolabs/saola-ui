import SwiftUI
import SaolaNative

public struct SUIReorderItem<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(SUIReorderModel.self) private var model: SUIReorderModel?

    public let layout: SUILayoutProps
    private let content: () -> Content
    @State private var id = UUID()

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let dragging = model?.dragging == id
        let shift = model?.shift(id) ?? 0
        HStack(spacing: 0) {
            content().frame(maxWidth: .infinity, alignment: .leading)
            SUIIcon(name: "grip", size: 20, color: "inherit")
                .foregroundStyle(colors.onSurfaceVariant)
                .frame(width: 48, height: 48)
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0, coordinateSpace: .named("suiReorder"))
                        .onChanged { v in model?.dragging = id; model?.dy = v.translation.height }
                        .onEnded { _ in withAnimation(.snappy) { model?.drop(id) } }
                )
                .accessibilityLabel("Kéo để sắp xếp")
        }
        // khung chỉ ghi khi không ai kéo: lúc kéo vị trí đã cộng phần dịch
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .named("suiReorder")) } action: { f in
            if model?.dragging == nil { model?.frames[id] = f }
        }
        .onDisappear { model?.frames[id] = nil }
        .background(RoundedRectangle(cornerRadius: 12).fill(dragging ? colors.surfaceContainerHigh : .clear).shadow(color: .black.opacity(dragging ? 0.2 : 0), radius: 8, y: 4))
        .offset(y: dragging ? (model?.dy ?? 0) : shift)
        .animation(.snappy, value: shift)
        .zIndex(dragging ? 1 : 0)
        .suiLayout(layout)
    }
}
