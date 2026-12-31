import SwiftUI
import SaolaNative

/// Rộng từ 900pt: rail + sidebar cố định, header (thanh đầu trang kiểu website) trên nội dung, ẩn topBar/bottomBar. Hẹp hơn: topBar + bottomBar, sidebar là ngăn kéo (khớp CSS `.sui-scaffold`).
public struct SUIScaffold<Rail: View, Sidebar: View, Header: View, TopBar: View, BottomBar: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let drawerOpen: Bool
    public let sidebarWidth: CGFloat
    public let drawerOnly: Bool
    public let layout: SUILayoutProps
    public let onDrawerClose: () -> Void
    private let rail: () -> Rail
    private let sidebar: () -> Sidebar
    private let header: () -> Header
    private let topBar: () -> TopBar
    private let bottomBar: () -> BottomBar
    private let content: () -> Content

    public init(
        drawerOpen: Bool = false,
        sidebarWidth: Double = 280,
        skipLabel: String = "", // chỉ web (link bỏ qua tới nội dung); VoiceOver nhảy theo vùng
        drawerOnly: Bool = false,
        layout: SUILayoutProps = .default,
        onDrawerClose: @escaping () -> Void = {},
        @ViewBuilder rail: @escaping () -> Rail = { EmptyView() },
        @ViewBuilder sidebar: @escaping () -> Sidebar = { EmptyView() },
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder topBar: @escaping () -> TopBar = { EmptyView() },
        @ViewBuilder bottomBar: @escaping () -> BottomBar = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.drawerOpen = drawerOpen
        self.sidebarWidth = sidebarWidth
        self.drawerOnly = drawerOnly
        self.layout = layout
        self.onDrawerClose = onDrawerClose
        self.rail = rail
        self.sidebar = sidebar
        self.header = header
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
            // bàn phím phủ lên thanh đáy như web; để thanh đi lên theo thì nó nổi che nội dung cuộn (nút gửi của ô chat).
            // Vùng an toàn đáy gồm cả bàn phím: thanh Home 34pt, hàng phím tắt của bàn phím rời trên iPad 55pt, bàn phím từ 200pt.
            let keyboard = geo.safeAreaInsets.bottom > 120
            ZStack(alignment: .leading) {
                HStack(spacing: 0) {
                    if wide {
                        rail()
                        if hasSidebar && !drawerOnly {
                            sidebar()
                                .frame(width: sidebarWidth, height: geo.size.height, alignment: .top)
                                // phủ cả dưới thanh trạng thái và thanh home như rail bên cạnh; nội dung vẫn trong vùng an toàn
                                .background(colors.sidebar.ignoresSafeArea())
                                .overlay(alignment: .trailing) { Rectangle().fill(colors.outlineVariant).frame(width: 1).ignoresSafeArea() }
                        }
                    }
                    VStack(spacing: 0) {
                        if wide { header() } else { topBar() }
                        // một khối dọc: ScrollView giãn, Composer giữ cỡ (frame trên cả nhóm sẽ chia đều chiều cao cho từng con)
                        VStack(spacing: 0) { content() }
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                            // thanh dưới nổi trên nội dung: danh sách cuộn luồn qua sau nó (kính), vẫn cuộn hết được tới dòng cuối
                            .safeAreaInset(edge: .bottom, spacing: 0) { if !wide && !keyboard && !drawerOpen { bottomBar() } }
                            // kéo nội dung xuống thì đóng bàn phím như trang cuộn của `NativeShell`, để lấy lại thanh đáy
                            .scrollDismissesKeyboard(.interactively)
                    }
                }
                if !wide && hasSidebar {
                    colors.scrim
                        .opacity(drawerOpen ? 0.32 : 0)
                        .ignoresSafeArea()
                        .allowsHitTesting(drawerOpen)
                        .onTapGesture { onDrawerClose() }
                    // nền phủ cả chiều cao màn hình (dưới tai thỏ, thanh home) như ngăn kéo của hệ thống; nội dung vẫn trong vùng an toàn
                    sidebar()
                        // cao đúng bằng khung: nội dung dài hơn (danh sách không tự cuộn) không được kéo giãn cả trang, đẩy ô chat xuống dưới bàn phím
                        .frame(width: drawerW, height: geo.size.height, alignment: .top)
                        .background {
                            Rectangle()
                                .fill(colors.sidebar)
                                .shadow(color: colors.shadow.opacity(drawerOpen ? 0.2 : 0), radius: 8)
                                .ignoresSafeArea()
                        }
                        .offset(x: drawerOpen ? 0 : -(drawerW + 24))
                }
            }
            .animation(.easeOut(duration: 0.3), value: drawerOpen)
            // bấm một mục trong ngăn kéo chuyển route: đóng ngăn kéo như web đóng khi bấm link
            .onReceive(SaolaRouter.shared.$currentRoute.dropFirst()) { _ in if drawerOpen { onDrawerClose() } }
        }
        // cả màn hình (100dvh của web): compiler cho vỏ trang `scrollable: false`, nên giãn hết chỗ và co lại khi bàn phím mở
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(colors.surface)
        .suiLayout(layout)
    }
}
