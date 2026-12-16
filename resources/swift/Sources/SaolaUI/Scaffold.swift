import SwiftUI
import SaolaNative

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
