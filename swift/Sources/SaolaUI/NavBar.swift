import SwiftUI
import SaolaNative

public struct SUINavBar<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(\.saolaHasNativeTabHost) private var hasNativeTabHost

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
        #if os(iOS)
        if #available(iOS 26.0, *), hasNativeTabHost {
            SUINativeTabBarBridge(tint: colors.primary, content: content)
        } else {
            SUIFloatingBar(content: content).suiLayout(layout)
        }
        #else
        if variant == "floating" {
            SUIFloatingBar(content: content).suiLayout(layout)
        } else {
            HStack(spacing: 0) { content() }
                .frame(maxWidth: .infinity)
                .frame(height: 64)
                .background(colors.surfaceContainerLow.ignoresSafeArea(edges: .bottom))
                .overlay(alignment: .top) { colors.outlineVariant.frame(height: 1) }
                .suiLayout(layout)
        }
        #endif
    }
}

/// Một mục trong thanh điều hướng báo thông tin và hành động của nó lên `SUINavBar`.
struct SUINavSlot: Equatable {
    let id: String
    let icon: String
    let label: String
    let badge: String
    let frame: CGRect
    let active: Bool
    let select: @MainActor () -> Void
    static func == (a: Self, b: Self) -> Bool {
        a.id == b.id && a.icon == b.icon && a.label == b.label && a.badge == b.badge && a.frame == b.frame && a.active == b.active
    }
}

struct SUINavSlotKey: PreferenceKey {
    static var defaultValue: [SUINavSlot] { [] }
    static func reduce(value: inout [SUINavSlot], nextValue: () -> [SUINavSlot]) { value += nextValue() }
}

private struct SUIFloatingNavKey: EnvironmentKey { static let defaultValue = false }
private struct SUINativeTabCollectKey: EnvironmentKey { static let defaultValue = false }

extension EnvironmentValues {
    var suiFloatingNav: Bool {
        get { self[SUIFloatingNavKey.self] }
        set { self[SUIFloatingNavKey.self] = newValue }
    }

    /// `true` khi `SUINavBar` chỉ thu thập mục để gửi lên `UITabBarController` gốc của iOS 26+.
    var suiNativeTabCollect: Bool {
        get { self[SUINativeTabCollectKey.self] }
        set { self[SUINativeTabCollectKey.self] = newValue }
    }
}

#if os(iOS)
/// Thu thập các `SUINavItem` và chuyển thẳng sang `UITabBarController` gốc (hiệu ứng Liquid Glass hệ thống).
@available(iOS 26.0, *)
private struct SUINativeTabBarBridge<Content: View>: View {
    let tint: Color
    let content: () -> Content
    @State private var owner = UUID()
    @State private var slots: [SUINavSlot] = []

    var body: some View {
        HStack(spacing: 0) { content() }
            .environment(\.suiNativeTabCollect, true)
            .frame(width: 0, height: 0)
            .clipped()
            .allowsHitTesting(false)
            .accessibilityHidden(true)
            .onPreferenceChange(SUINavSlotKey.self) { next in
                slots = next
                publish(next)
            }
            .onChange(of: tint) { _, _ in
                if !slots.isEmpty { publish(slots) }
            }
            .onAppear {
                if !slots.isEmpty { publish(slots) }
            }
            .onDisappear {
                SaolaTabBarState.shared.clear(owner: owner)
            }
    }

    @MainActor
    private func publish(_ next: [SUINavSlot]) {
        let items = next.map { s in
            SaolaNativeTabItem(
                id: s.id,
                title: s.label,
                badge: s.badge,
                image: SUIIcon.uiImage(s.icon),
                active: s.active,
                select: s.select
            )
        }
        SaolaTabBarState.shared.update(owner: owner, items: items, tint: tint)
    }
}
#endif

/// Thanh nổi dự phòng cho iOS < 26, macOS `floating` và SwiftUI Preview (ngoài `SaolaRoot`).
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
            .padding(4)
            .frame(maxWidth: .infinity)
            .frame(height: 60)
            .background(alignment: .topLeading) { pill(colors.onSurface) }
            .coordinateSpace(name: "suiNavBar")
            .onPreferenceChange(SUINavSlotKey.self) { slots = $0 }
            .modifier(SUIGlassCapsule())
            .simultaneousGesture(
                DragGesture(minimumDistance: 8, coordinateSpace: .named("suiNavBar"))
                    .onChanged { dragX = $0.location.x }
                    .onEnded { g in
                        dragX = nil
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
