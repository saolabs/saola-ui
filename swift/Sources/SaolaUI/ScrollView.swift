import SwiftUI
import SaolaNative

public struct SUIScrollView<Content: View>: View {
    public let anchor: String
    public let padding: CGFloat
    public let gap: CGFloat
    public let refreshing: Bool
    public let layout: SUILayoutProps
    public let onRefresh: (() -> Void)?
    public let onEnd: (() -> Void)?
    private let content: () -> Content
    @State private var pulling = false
    @State private var stillRefreshing = false
    @State private var endArmed = true
    @State private var atTop = true
    @State private var pullFromTop: Bool? = nil
    @State private var touching = false

    public init(
        anchor: String = "top",
        padding: String = "0",
        gap: String = "0",
        refreshing: Bool = false,
        layout: SUILayoutProps = .default,
        onRefresh: (() -> Void)? = nil,
        onEnd: (() -> Void)? = nil,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.anchor = anchor
        self.padding = SUISpace.parse(padding)
        self.gap = SUISpace.parse(gap)
        self.refreshing = refreshing
        self.layout = layout
        self.onRefresh = onRefresh
        self.onEnd = onEnd
        self.content = content
    }

    public var body: some View {
        // anchor="bottom": nội dung ngắn nằm sát đáy (như column-reverse của web), dài thì cuộn sẵn ở đáy
        GeometryReader { geo in
            ScrollView(.vertical) {
                VStack(alignment: .leading, spacing: gap) {
                    if onRefresh != nil {
                        Color.clear.frame(height: 0).onGeometryChange(for: Bool.self) { p in
                            p.frame(in: .named("suiScroll")).minY >= -1
                        } action: { atTop = $0 }
                    }
                    if refreshing && !pulling {
                        ProgressView().frame(maxWidth: .infinity).padding(.vertical, 8)
                    }
                    content()
                    if onEnd != nil {
                        // cuộn vô tận: mốc cuối nội dung vào gần khung (200pt) thì phát end, ra xa (nội dung dài thêm) thì mở lại
                        Color.clear.frame(height: 1).onGeometryChange(for: Bool.self) { p in
                            p.frame(in: .named("suiScroll")).minY < geo.size.height + 200
                        } action: { near in
                            if near && endArmed { endArmed = false; onEnd?() } else if !near { endArmed = true }
                        }
                    }
                }
                .padding(padding)
                .frame(width: geo.size.width, alignment: anchor == "bottom" ? .bottomLeading : .topLeading)
                .frame(minHeight: anchor == "bottom" ? geo.size.height : nil, alignment: anchor == "bottom" ? .bottomLeading : .topLeading)
                .background { if onRefresh != nil { SUIOuterScrollFreeze(touching: touching, frozen: pullFromTop == true) } }
            }
            .coordinateSpace(.named("suiScroll"))
            .defaultScrollAnchor(anchor == "bottom" ? .bottom : .top)
            .suiRefreshable(onRefresh == nil ? nil : {
                // giữ vòng xoay của hệ thống đến khi view đặt refreshing = false (tối đa 30 giây)
                pulling = true
                onRefresh?()
                try? await Task.sleep(for: .milliseconds(150))
                var waited = 0
                while stillRefreshing && waited < 300 {
                    try? await Task.sleep(for: .milliseconds(100))
                    waited += 1
                }
                pulling = false
            })
            // khung lồng trong trang cuộn: ở đầu khung mà kéo xuống thì iOS chuyển cử chỉ cho trang ngoài, `.refreshable`
            // không bao giờ chạy → tự nhận: bắt đầu ở đầu khung và kéo xuống quá 64pt thì phát refresh
            .simultaneousGesture(DragGesture(minimumDistance: 0).onChanged { g in
                guard onRefresh != nil else { return }
                if !touching { touching = true }
                if pullFromTop == nil && abs(g.translation.height) >= 2 { pullFromTop = atTop && g.translation.height > 0 }
                if pullFromTop == true && g.translation.height > 64 && !pulling && !refreshing && !stillRefreshing {
                    pullFromTop = false
                    stillRefreshing = true
                    onRefresh?()
                }
            }.onEnded { _ in pullFromTop = nil; touching = false })
            .onAppear { stillRefreshing = refreshing }
            .onChange(of: refreshing) { _, v in stillRefreshing = v }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .suiLayout(layout)
    }
}

extension View {
    @ViewBuilder
    fileprivate func suiRefreshable(_ action: (@Sendable () async -> Void)?) -> some View {
        // vỏ app đặt scrollBounceBehavior(.basedOnSize) (lan xuống mọi ScrollView con): nội dung ngắn thì không nảy,
        // không kéo được → có @refresh thì luôn cho nảy
        if let action { refreshable(action: action).scrollBounceBehavior(.always) } else { self }
    }
}

/// Đang kéo-để-tải ở khung lồng: tắt cuộn của trang bao ngoài để trang không trôi theo ngón tay.
private struct SUIOuterScrollFreeze: View {
    let touching: Bool
    let frozen: Bool
    var body: some View {
        #if canImport(UIKit)
        Probe(touching: touching, frozen: frozen)
        #else
        Color.clear
        #endif
    }
    #if canImport(UIKit)
    private struct Probe: UIViewRepresentable {
        let touching: Bool
        let frozen: Bool
        final class Coordinator { weak var outer: UIScrollView?; var saved: Bool?; var startY: CGFloat? }
        func makeCoordinator() -> Coordinator { Coordinator() }
        func makeUIView(context: Context) -> UIView { let v = UIView(); v.isUserInteractionEnabled = false; return v }
        func updateUIView(_ view: UIView, context: Context) {
            let c = context.coordinator
            if c.outer == nil {
                // ScrollView thứ nhất trên đường lên là chính khung, thứ hai là trang bao ngoài
                var hit = 0, v = view.superview
                while let cur = v { if let s = cur as? UIScrollView { hit += 1; if hit == 2 { c.outer = s; break } }; v = cur.superview }
            }
            guard let outer = c.outer else { return }
            if touching, c.startY == nil { c.startY = outer.contentOffset.y } else if !touching { c.startY = nil }
            if frozen, c.saved == nil {
                // trang ngoài có thể đã nhận vài điểm đầu của cú kéo: tắt cuộn (huỷ cú kéo của nó) rồi trả về chỗ lúc chạm
                c.saved = outer.isScrollEnabled
                outer.isScrollEnabled = false
                if let y = c.startY { outer.setContentOffset(CGPoint(x: outer.contentOffset.x, y: y), animated: false) }
            } else if !frozen, let saved = c.saved {
                outer.isScrollEnabled = saved
                c.saved = nil
            }
        }
    }
    #endif
}
