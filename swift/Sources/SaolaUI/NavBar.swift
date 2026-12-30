import SwiftUI
import SaolaNative

public struct SUINavBar<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let variant: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(variant: String = "standard", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.variant = variant
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        // iOS: tab bar nào cũng là kính nổi (HIG), kể cả `standard`; thanh đặc chỉ còn trên macOS
        #if os(iOS)
        let glass = true
        #else
        let glass = variant == "floating"
        #endif
        if glass {
            SUIFloatingBar(content: content).suiLayout(layout)
        } else {
            HStack(spacing: 0) { content() }
                .frame(maxWidth: .infinity)
                .frame(height: 64)
                .background(colors.surface.ignoresSafeArea(edges: .bottom))
                .overlay(alignment: .top) { colors.outlineVariant.opacity(0.5).frame(height: 1) }
                .suiLayout(layout)
        }
    }
}

/// Một mục trong thanh nổi báo khung và hành động của nó, để thanh vẽ viên chọn và cho kéo ngón tay qua lại.
struct SUINavSlot: Equatable {
    let id: String
    let frame: CGRect
    let active: Bool
    let select: () -> Void
    static func == (a: Self, b: Self) -> Bool { a.id == b.id && a.frame == b.frame && a.active == b.active }
}

struct SUINavSlotKey: PreferenceKey {
    static var defaultValue: [SUINavSlot] { [] }
    static func reduce(value: inout [SUINavSlot], nextValue: () -> [SUINavSlot]) { value += nextValue() }
}

private struct SUIFloatingNavKey: EnvironmentKey { static let defaultValue = false }

extension EnvironmentValues {
    var suiFloatingNav: Bool {
        get { self[SUIFloatingNavKey.self] }
        set { self[SUIFloatingNavKey.self] = newValue }
    }
}

/// Tab bar kiểu iOS: viên kính lỏng nổi trên nội dung, không nền phía sau. Bấm, hoặc giữ rồi kéo viên chọn sang mục khác.
private struct SUIFloatingBar<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    let content: () -> Content

    @State private var slots: [SUINavSlot] = []
    @State private var dragX: CGFloat?

    private func slot(at x: CGFloat) -> SUINavSlot? {
        slots.min { abs($0.frame.midX - x) < abs($1.frame.midX - x) }
    }

    var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 0) { content() }
            .environment(\.suiFloatingNav, true)
            .background(alignment: .topLeading) { pill(colors.onSurface) }
            .coordinateSpace(name: "suiNavBar")
            .onPreferenceChange(SUINavSlotKey.self) { slots = $0 }
            .padding(4)
            .frame(maxWidth: .infinity)
            .frame(height: 60)
            .modifier(SUIGlassCapsule())
            .simultaneousGesture(
                DragGesture(minimumDistance: 8, coordinateSpace: .named("suiNavBar"))
                    .onChanged { dragX = $0.location.x }
                    .onEnded { g in
                        dragX = nil
                        // thả ở mục xuất phát thì nút của mục đó đã tự nhận cú bấm
                        if let target = slot(at: g.location.x), target.id != slot(at: g.startLocation.x)?.id { target.select() }
                    }
            )
            .padding(.horizontal, 16)
            .padding(.bottom, 8)
    }

    @ViewBuilder private func pill(_ tint: Color) -> some View {
        if let base = dragX.flatMap(slot(at:)) ?? slots.first(where: \.active) {
            let half = base.frame.width / 2
            let low = slots.map(\.frame.minX).min() ?? 0
            let high = slots.map(\.frame.maxX).max() ?? 0
            let x = dragX.map { min(max($0, low + half), high - half) } ?? base.frame.midX
            Capsule()
                .fill(tint.opacity(dragX == nil ? 0.08 : 0.12))
                .frame(width: base.frame.width, height: base.frame.height)
                .scaleEffect(dragX == nil ? 1 : 1.12)
                .position(x: x, y: base.frame.midY)
                .animation(.spring(response: 0.3, dampingFraction: 0.75), value: x)
                .animation(.spring(response: 0.3, dampingFraction: 0.75), value: dragX == nil)
        }
    }
}

/// iOS/macOS 26: kính lỏng của hệ thống; cũ hơn: vật liệu mờ mỏng.
private struct SUIGlassCapsule: ViewModifier {
    func body(content: Content) -> some View {
        if #available(iOS 26.0, macOS 26.0, *) {
            content.glassEffect(.regular.interactive(), in: Capsule())
        } else {
            content
                .background(.ultraThinMaterial, in: Capsule())
                .shadow(color: .black.opacity(0.12), radius: 8, y: 4)
        }
    }
}
