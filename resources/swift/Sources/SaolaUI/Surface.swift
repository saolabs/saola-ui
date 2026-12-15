import SwiftUI

public struct SUISurface<Content: View, Header: View, Footer: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let material: String
    public let elevation: Int
    public let shape: String
    public let border: Bool
    public let tone: String
    public let padding: SUIEdgeInsets
    public let layout: SUILayoutProps
    private let headerBuilder: () -> Header
    private let contentBuilder: () -> Content
    private let footerBuilder: () -> Footer

    public init(
        material: String = "solid",
        elevation: String = "0",
        shape: String = "md",
        border: Bool = false,
        tone: String = "surface",
        padding: String = "0",
        layout: SUILayoutProps = .default,
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.material = material
        self.elevation = Int(elevation) ?? 0
        self.shape = shape
        self.border = border
        self.tone = tone
        self.padding = SUIEdgeInsets.parsePadding(padding)
        self.layout = layout
        self.headerBuilder = header
        self.footerBuilder = footer
        self.contentBuilder = content
    }

    public init(
        material: String = "solid",
        elevation: Int,
        shape: String = "md",
        border: Bool = false,
        tone: String = "surface",
        padding: String = "0",
        layout: SUILayoutProps = .default,
        @ViewBuilder header: @escaping () -> Header = { EmptyView() },
        @ViewBuilder footer: @escaping () -> Footer = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.material = material
        self.elevation = elevation
        self.shape = shape
        self.border = border
        self.tone = tone
        self.padding = SUIEdgeInsets.parsePadding(padding)
        self.layout = layout
        self.headerBuilder = header
        self.footerBuilder = footer
        self.contentBuilder = content
    }

    private func toneBackground(_ colors: SUIColorScheme) -> Color {
        if material == "tonal" && tone == "surface" {
            return colors.surfaceContainerLow
        }
        return colors.role(tone)
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let radius = SUIShape.radius(shape) * theme.radiusScale
        let rounded = RoundedRectangle(cornerRadius: radius, style: .continuous)
        let effectiveElevation = (material == "glass" && elevation == 0) ? 1 : elevation
        let shadow = SUIElevation.layers(effectiveElevation)
        let baseColor = toneBackground(colors)
        let hasHeader = Header.self != EmptyView.self
        let hasFooter = Footer.self != EmptyView.self

        VStack(alignment: .leading, spacing: 0) {
            if hasHeader {
                headerBuilder()
                    .padding(EdgeInsets(top: SUISpace.sm, leading: SUISpace.md, bottom: SUISpace.sm, trailing: SUISpace.md))
                Divider().overlay(colors.outlineVariant)
            }
            contentBuilder()
                .padding(EdgeInsets(top: padding.top, leading: padding.start, bottom: padding.bottom, trailing: padding.end))
            if hasFooter {
                Divider().overlay(colors.outlineVariant)
                footerBuilder()
                    .padding(EdgeInsets(top: SUISpace.sm, leading: SUISpace.md, bottom: SUISpace.sm, trailing: SUISpace.md))
            }
        }
        .background {
            if material == "glass" {
                ZStack {
                    rounded.fill(.ultraThinMaterial)
                    rounded.fill(baseColor.opacity(0.78))
                }
            } else {
                rounded.fill(baseColor)
            }
        }
        .clipShape(rounded)
        .overlay {
            if border || material == "glass" {
                rounded.strokeBorder(
                    material == "glass" ? colors.outlineVariant.opacity(0.65) : colors.outlineVariant,
                    lineWidth: 1
                )
            }
        }
        .shadow(
            color: colors.shadow.opacity(shadow.key.alpha),
            radius: shadow.key.blur,
            x: 0,
            y: shadow.key.y
        )
        .shadow(
            color: colors.shadow.opacity(shadow.ambient.alpha),
            radius: shadow.ambient.blur,
            x: 0,
            y: shadow.ambient.y
        )
        .foregroundStyle(colors.onSurface)
        .suiLayout(layout)
    }
}
