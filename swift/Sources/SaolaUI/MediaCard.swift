import SwiftUI
import SaolaNative

public struct SUIMediaCard<Footer: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let subtitle: String
    public let src: String
    public let shape: String
    public let icon: String
    public let variant: String
    public let eyebrow: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void
    private let footer: () -> Footer

    public init(
        title: String,
        subtitle: String = "",
        src: String = "",
        shape: String = "rounded",
        icon: String = "image",
        variant: String = "vertical",
        eyebrow: String = "",
        layout: SUILayoutProps = .default,
        onClick: @escaping () -> Void = {},
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() }
    ) {
        self.title = title
        self.subtitle = subtitle
        self.src = src
        self.shape = shape
        self.icon = icon
        self.variant = variant
        self.eyebrow = eyebrow
        self.layout = layout
        self.onClick = onClick
        self.footer = footer
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let hasFooter = Footer.self != EmptyView.self
        Group {
            if variant == "hero" {
                heroCard(colors, hasFooter: hasFooter)
            } else if variant == "horizontal" {
                horizontalCard(colors, hasFooter: hasFooter)
            } else {
                verticalCard(colors, hasFooter: hasFooter)
            }
        }
        .suiLayout(layout)
    }

    private func artView(_ colors: SUIColorScheme, ratio: CGFloat, corner: CGFloat) -> some View {
        Rectangle().fill(colors.surfaceContainerHigh)
            .aspectRatio(ratio, contentMode: .fit)
            .overlay {
                if src.isEmpty { SUIIcon(name: icon, size: 32, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
                else { SUIImage(src: src, fit: "cover") }
            }
            .clipShape(RoundedRectangle(cornerRadius: corner, style: .continuous))
    }

    private func verticalCard(_ colors: SUIColorScheme, hasFooter: Bool) -> some View {
        VStack(alignment: shape == "circle" ? .center : .leading, spacing: 6) {
            Button(action: onClick) {
                VStack(alignment: shape == "circle" ? .center : .leading, spacing: 4) {
                    artView(colors, ratio: 1, corner: shape == "circle" ? 999 : 10)
                        .padding(.bottom, 4)
                    if !eyebrow.isEmpty {
                        Text(eyebrow).font(SUIFont.font(size: 12, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(1)
                    }
                    Text(title).font(SUIFont.font(size: 14, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.onSurface).lineLimit(2)
                    if !subtitle.isEmpty { Text(subtitle).font(SUIFont.font(size: 13, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(1) }
                }
            }
            .buttonStyle(.plain)
            if hasFooter { footer() }
        }
    }

    private func heroCard(_ colors: SUIColorScheme, hasFooter: Bool) -> some View {
        let cardShape = RoundedRectangle(cornerRadius: 16, style: .continuous)
        return VStack(alignment: .leading, spacing: 0) {
            Button(action: onClick) {
                VStack(alignment: .leading, spacing: 0) {
                    artView(colors, ratio: 16.0 / 10.0, corner: 0)
                    VStack(alignment: .leading, spacing: 4) {
                        if !eyebrow.isEmpty {
                            Text(eyebrow).font(SUIFont.font(size: 12, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(1)
                        }
                        Text(title).font(SUIFont.font(size: 18, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurface).lineLimit(3)
                        if !subtitle.isEmpty {
                            Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(2)
                        }
                    }
                    .padding(.horizontal, 14).padding(.top, 12).padding(.bottom, hasFooter ? 8 : 14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .buttonStyle(.plain)
            if hasFooter {
                footer().padding(.horizontal, 14).padding(.bottom, 12)
            }
        }
        .background(cardShape.fill(colors.surfaceContainerLow))
        .clipShape(cardShape)
        .overlay { cardShape.strokeBorder(colors.outlineVariant, lineWidth: 1) }
    }

    private func horizontalCard(_ colors: SUIColorScheme, hasFooter: Bool) -> some View {
        let cardShape = RoundedRectangle(cornerRadius: 14, style: .continuous)
        return VStack(alignment: .leading, spacing: 8) {
            Button(action: onClick) {
                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        if !eyebrow.isEmpty {
                            Text(eyebrow).font(SUIFont.font(size: 12, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(1)
                        }
                        Text(title).font(SUIFont.font(size: 15, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurface).lineLimit(3)
                        if !subtitle.isEmpty {
                            Text(subtitle).font(SUIFont.font(size: 13, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(2)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    artView(colors, ratio: 1, corner: 10).frame(width: 88, height: 88)
                }
            }
            .buttonStyle(.plain)
            if hasFooter { footer() }
        }
        .padding(12)
        .background(cardShape.fill(colors.surfaceContainerLow))
        .overlay { cardShape.strokeBorder(colors.outlineVariant, lineWidth: 1) }
    }
}
