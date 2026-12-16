import SwiftUI
import SaolaKit

public struct SUIBox<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let padding: SUIEdgeInsets
    public let background: String
    public let shape: String
    public let border: Bool
    public let elevation: Int
    public let material: String
    public let layout: SUILayoutProps
    private let contentBuilder: () -> Content

    public init(
        padding: String = "0",
        background: String = "",
        shape: String = "none",
        border: Bool = false,
        elevation: String = "0",
        material: String = "solid",
        layout: SUILayoutProps = .default,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.padding = SUIEdgeInsets.parsePadding(padding)
        self.background = background
        self.shape = shape
        self.border = border
        self.elevation = Int(elevation) ?? 0
        self.material = material
        self.layout = layout
        self.contentBuilder = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let radius = SUIShape.radius(shape) * theme.radiusScale
        let rounded = RoundedRectangle(cornerRadius: radius, style: .continuous)
        let shadow = SUIElevation.layers(elevation)
        let bg: Color = background.isEmpty ? .clear : (SUIColorParse.parse(background) ?? colors.role(background))

        contentBuilder()
            .padding(EdgeInsets(top: padding.top, leading: padding.start, bottom: padding.bottom, trailing: padding.end))
            .background {
                if material == "glass" {
                    ZStack {
                        rounded.fill(.ultraThinMaterial)
                        rounded.fill((background.isEmpty ? colors.surface : bg).opacity(0.78))
                    }
                } else {
                    rounded.fill(bg)
                }
            }
            .clipShape(rounded)
            .overlay {
                if border {
                    rounded.strokeBorder(colors.outlineVariant, lineWidth: 1)
                }
            }
            .shadow(color: colors.shadow.opacity(shadow.key.alpha), radius: shadow.key.blur, x: 0, y: shadow.key.y)
            .shadow(color: colors.shadow.opacity(shadow.ambient.alpha), radius: shadow.ambient.blur, x: 0, y: shadow.ambient.y)
            .suiLayout(layout)
    }
}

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

public struct SUIDivider: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let inset: CGFloat
    public let vertical: Bool
    public let thickness: CGFloat
    public let layout: SUILayoutProps

    public init(
        inset: String = "0",
        vertical: Bool = false,
        thickness: Double = 1,
        layout: SUILayoutProps = .default
    ) {
        self.inset = SUISpace.parse(inset)
        self.vertical = vertical
        self.thickness = CGFloat(thickness)
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            if vertical {
                Rectangle()
                    .fill(colors.outlineVariant)
                    .frame(width: thickness)
                    .frame(maxHeight: .infinity)
                    .padding(.vertical, inset)
            } else {
                Rectangle()
                    .fill(colors.outlineVariant)
                    .frame(height: thickness)
                    .frame(maxWidth: .infinity)
                    .padding(.horizontal, inset)
            }
        }
        .accessibilityHidden(true)
        .suiLayout(layout)
    }
}

public struct SUISpacer: View {
    public let size: CGFloat?
    public let layout: SUILayoutProps

    public init(
        size: String = "",
        layout: SUILayoutProps = .default
    ) {
        self.size = size.isEmpty ? nil : SUISpace.parse(size)
        var effectiveLayout = layout
        if size.isEmpty && effectiveLayout.grow == 0 {
            effectiveLayout.grow = 1
        }
        self.layout = effectiveLayout
    }

    public var body: some View {
        Group {
            if let s = size {
                Color.clear.frame(width: s, height: s)
            } else {
                Color.clear.frame(minWidth: 0, minHeight: 0)
            }
        }
        .accessibilityHidden(true)
        .suiLayout(layout)
    }
}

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
                .frame(maxWidth: .infinity, minHeight: anchor == "bottom" ? geo.size.height : nil, alignment: anchor == "bottom" ? .bottomLeading : .topLeading)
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

/// Rộng từ 900pt: rail + sidebar cố định, ẩn topBar/bottomBar. Hẹp hơn: topBar + bottomBar, sidebar là ngăn kéo (khớp CSS `.sui-scaffold`).
public struct SUIScaffold<Rail: View, Sidebar: View, TopBar: View, BottomBar: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let drawerOpen: Bool
    public let sidebarWidth: CGFloat
    public let layout: SUILayoutProps
    public let onDrawerClose: () -> Void
    private let rail: () -> Rail
    private let sidebar: () -> Sidebar
    private let topBar: () -> TopBar
    private let bottomBar: () -> BottomBar
    private let content: () -> Content

    public init(
        drawerOpen: Bool = false,
        sidebarWidth: Double = 280,
        layout: SUILayoutProps = .default,
        onDrawerClose: @escaping () -> Void = {},
        @ViewBuilder rail: @escaping () -> Rail = { EmptyView() },
        @ViewBuilder sidebar: @escaping () -> Sidebar = { EmptyView() },
        @ViewBuilder topBar: @escaping () -> TopBar = { EmptyView() },
        @ViewBuilder bottomBar: @escaping () -> BottomBar = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.drawerOpen = drawerOpen
        self.sidebarWidth = sidebarWidth
        self.layout = layout
        self.onDrawerClose = onDrawerClose
        self.rail = rail
        self.sidebar = sidebar
        self.topBar = topBar
        self.bottomBar = bottomBar
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let hasSidebar = Sidebar.self != EmptyView.self
        GeometryReader { geo in
            let wide = geo.size.width >= 900
            let drawerW = min(sidebarWidth, geo.size.width * 0.85)
            ZStack(alignment: .leading) {
                HStack(spacing: 0) {
                    if wide {
                        rail()
                        if hasSidebar {
                            sidebar()
                                .frame(width: sidebarWidth)
                                .frame(maxHeight: .infinity, alignment: .top)
                                .background(colors.surfaceContainerLow)
                                .overlay(alignment: .trailing) { Rectangle().fill(colors.outlineVariant).frame(width: 1) }
                        }
                    }
                    VStack(spacing: 0) {
                        if !wide { topBar() }
                        // một khối dọc: ScrollView giãn, Composer giữ cỡ (frame trên cả nhóm sẽ chia đều chiều cao cho từng con)
                        VStack(spacing: 0) { content() }.frame(maxWidth: .infinity, maxHeight: .infinity)
                        if !wide { bottomBar() }
                    }
                }
                if !wide && hasSidebar {
                    colors.scrim
                        .opacity(drawerOpen ? 0.32 : 0)
                        .ignoresSafeArea()
                        .allowsHitTesting(drawerOpen)
                        .onTapGesture { onDrawerClose() }
                    sidebar()
                        .frame(width: drawerW)
                        .frame(maxHeight: .infinity, alignment: .top)
                        .background(colors.surfaceContainerLow.ignoresSafeArea())
                        .clipShape(UnevenRoundedRectangle(bottomTrailingRadius: 16, topTrailingRadius: 16))
                        .shadow(color: colors.shadow.opacity(drawerOpen ? 0.2 : 0), radius: 8)
                        .offset(x: drawerOpen ? 0 : -(drawerW + 24))
                }
            }
            .animation(.easeOut(duration: 0.3), value: drawerOpen)
        }
        // cả màn hình (100dvh của web): compiler cho vỏ trang `scrollable: false`, nên giãn hết chỗ và co lại khi bàn phím mở
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(colors.surface)
        .suiLayout(layout)
    }
}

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

public struct SUICard<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let variant: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(title: String = "", subtitle: String = "", variant: String = "elevated", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content = { EmptyView() }) {
        self.title = title
        self.subtitle = subtitle
        self.variant = variant
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 12)
        VStack(alignment: .leading, spacing: 12) {
            if !title.isEmpty {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(SUIFont.font(size: 18, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                    if !subtitle.isEmpty {
                        Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                    }
                }
            }
            content()
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        // bóng trên hình nền, không trên nội dung (shadow sau background làm chữ nhòe)
        .background(shape.fill(variant == "filled" ? colors.surfaceContainerHighest : variant == "outlined" ? colors.surface : colors.surfaceContainerLow)
            .shadow(color: variant == "elevated" ? .black.opacity(0.12) : .clear, radius: 2, y: 1))
        .overlay { if variant == "outlined" { shape.stroke(colors.outlineVariant, lineWidth: 1) } }
        .suiLayout(layout)
    }
}

public struct SUIAccordion<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var expanded: Bool

    public let title: String
    public let layout: SUILayoutProps
    public let onToggle: (Bool) -> Void
    private let content: () -> Content

    public init(title: String, open: Bool = false, layout: SUILayoutProps = .default, onToggle: @escaping (Bool) -> Void = { _ in }, @ViewBuilder content: @escaping () -> Content) {
        self.title = title
        self._expanded = State(initialValue: open)
        self.layout = layout
        self.onToggle = onToggle
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(alignment: .leading, spacing: 0) {
            Button {
                expanded.toggle()
                onToggle(expanded)
            } label: {
                HStack(spacing: 12) {
                    Text(title).font(SUIFont.font(size: 16, weight: 500, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    SUIIcon(name: "chevron-down", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
                        .rotationEffect(.degrees(expanded ? 180 : 0))
                }
                .padding(.horizontal, 16)
                .frame(minHeight: 56)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityValue(expanded ? "Đang mở" : "Đang đóng")
            if expanded {
                VStack(alignment: .leading, spacing: 8) { content() }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 16)
            }
            Rectangle().fill(colors.outlineVariant).frame(height: 1)
        }
        .animation(.easeOut(duration: 0.2), value: expanded)
        .suiLayout(layout)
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
