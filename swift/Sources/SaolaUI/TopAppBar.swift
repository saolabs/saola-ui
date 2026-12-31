import SwiftUI
import SaolaNative

public struct SUITopAppBar<Leading: View, Trailing: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(\.saolaCanGoBack) private var canGoBack

    public let title: String
    public let size: String
    public let backButton: Bool
    public let subtitle: String
    public let layout: SUILayoutProps
    private let leading: () -> Leading
    private let trailing: () -> Trailing
    private let content: () -> Content

    public init(
        title: String = "",
        size: String = "small",
        backButton: Bool = false,
        subtitle: String = "",
        layout: SUILayoutProps = .default,
        @ViewBuilder leading: @escaping () -> Leading = { EmptyView() },
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.title = title
        self.size = size
        self.backButton = backButton
        self.subtitle = subtitle
        self.layout = layout
        self.leading = leading
        self.trailing = trailing
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 4) {
            HStack(spacing: 0) {
                #if os(iOS)
                // thanh này thay thanh điều hướng của hệ thống (đã ẩn): nút back vẽ ở đây
                if backButton && canGoBack {
                    // mũi tên quay lại mặc định của iOS (chevron), vùng chạm 44pt
                    Button(action: { SaolaRouter.back() }) {
                        Image(systemName: "chevron.left")
                            .font(.system(size: 20, weight: .semibold))
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Quay lại")
                }
                #endif
                leading()
            }
            // rộng theo nội dung như web: con `display: flex` của slot không được nuốt cả thanh
            .fixedSize(horizontal: true, vertical: false)
            HStack(spacing: 8) {
                if !title.isEmpty {
                    VStack(alignment: .leading, spacing: 0) {
                        Text(title)
                            .font(SUIFont.font(size: size == "large" ? 32 : 22, weight: size == "large" ? 700 : 500, scale: theme.fontScale))
                            .lineLimit(1)
                        if !subtitle.isEmpty {
                            Text(subtitle)
                                .font(SUIFont.font(size: size == "large" ? 20 : 13, weight: size == "large" ? 700 : 600, scale: theme.fontScale))
                                .foregroundStyle(colors.onSurfaceVariant)
                                .lineLimit(1)
                        }
                    }
                }
                content()
            }
            .padding(.horizontal, 12)
            .frame(maxWidth: .infinity, alignment: .leading)
            HStack(spacing: 0) { trailing() }
                .fixedSize(horizontal: true, vertical: false)
        }
        .padding(.horizontal, 4)
        .padding(.top, size == "large" ? 8 : 0)
        .frame(minHeight: 64)
        .foregroundStyle(colors.onSurface)
        .background(colors.surface.ignoresSafeArea(edges: .top))
        .suiLayout(layout)
        #if os(iOS)
        .saolaOwnsTopBar()
        #endif
    }
}
