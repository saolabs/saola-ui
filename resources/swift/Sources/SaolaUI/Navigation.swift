import SwiftUI
import SaolaKit

public struct SUINavItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let icon: String
    public let label: String
    public let active: Bool
    public let badge: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(icon: String, label: String, active: Bool = false, badge: String = "", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.icon = icon
        self.label = label
        self.active = active
        self.badge = badge
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            VStack(spacing: 4) {
                SUIIcon(name: icon, size: 24, color: "inherit")
                    .foregroundStyle(active ? colors.onSecondaryContainer : colors.onSurfaceVariant)
                    .frame(width: 56, height: 32)
                    .background(Capsule().fill(active ? colors.secondaryContainer : Color.clear))
                    .overlay(alignment: .topTrailing) {
                        if !badge.isEmpty {
                            Text(badge)
                                .font(SUIFont.font(size: 11, weight: 500, scale: 1))
                                .padding(.horizontal, 4)
                                .frame(minWidth: 16, minHeight: 16)
                                .background(Capsule().fill(colors.error))
                                .foregroundStyle(colors.onError)
                                .offset(x: -10)
                        }
                    }
                Text(label)
                    .font(SUIFont.font(size: 12, weight: active ? 700 : 500, scale: theme.fontScale))
                    .foregroundStyle(active ? colors.onSurface : colors.onSurfaceVariant)
                    .lineLimit(1)
            }
            .padding(.vertical, 4)
            .frame(minWidth: 56, maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
        .accessibilityAddTraits(active ? .isSelected : [])
        .suiLayout(layout)
    }
}

public struct SUINavRail<Header: View, Footer: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let layout: SUILayoutProps
    private let header: () -> Header
    private let footer: () -> Footer
    private let content: () -> Content

    public init(
        layout: SUILayoutProps = .default,
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.layout = layout
        self.header = header
        self.footer = footer
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(spacing: 12) {
            VStack(spacing: 8) { header() }
            VStack(spacing: 12) { content() }
            Spacer(minLength: 0)
            VStack(spacing: 8) { footer() }
        }
        .padding(.vertical, 12)
        .frame(width: 80)
        .frame(maxHeight: .infinity)
        .background(colors.surfaceContainer.ignoresSafeArea())
        .suiLayout(layout)
    }
}

public struct SUINavBar<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 0) { content() }
            .frame(maxWidth: .infinity)
            .frame(height: 64)
            .background(colors.surfaceContainer.ignoresSafeArea(edges: .bottom))
            .suiLayout(layout)
    }
}

public struct SUITopAppBar<Leading: View, Trailing: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(\.saolaCanGoBack) private var canGoBack

    public let title: String
    public let layout: SUILayoutProps
    private let leading: () -> Leading
    private let trailing: () -> Trailing
    private let content: () -> Content

    public init(
        title: String = "",
        layout: SUILayoutProps = .default,
        @ViewBuilder leading: @escaping () -> Leading = { EmptyView() },
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.title = title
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
                if canGoBack {
                    SUIIconButton(icon: "arrow-left", label: "Quay lại", onClick: { SaolaRouter.back() })
                }
                #endif
                leading()
            }
            HStack(spacing: 8) {
                if !title.isEmpty {
                    Text(title)
                        .font(SUIFont.font(size: 22, weight: 500, scale: theme.fontScale))
                        .lineLimit(1)
                }
                content()
            }
            .padding(.horizontal, 12)
            .frame(maxWidth: .infinity, alignment: .leading)
            HStack(spacing: 0) { trailing() }
        }
        .padding(.horizontal, 4)
        .frame(height: 64)
        .foregroundStyle(colors.onSurface)
        .background(colors.surface.ignoresSafeArea(edges: .top))
        .suiLayout(layout)
        #if os(iOS)
        .saolaOwnsTopBar()
        #endif
    }
}
