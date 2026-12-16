import SwiftUI
import SaolaNative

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
