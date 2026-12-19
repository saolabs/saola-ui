import SwiftUI

public struct SUIAvatar: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let name: String
    public let src: String
    public let size: Double
    public let shape: String
    public let layout: SUILayoutProps

    public init(name: String, src: String = "", size: Double = 40, shape: String = "circle", layout: SUILayoutProps = .default) {
        self.name = name
        self.src = src
        self.size = size
        self.shape = shape
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let initial = Text(String(name.trimmingCharacters(in: .whitespaces).prefix(1)).uppercased())
            .font(SUIFont.font(size: size * 0.4, weight: 500, scale: 1))
            .foregroundStyle(colors.onPrimaryContainer)
        let outline = RoundedRectangle(cornerRadius: shape == "rounded" ? SUIShape.radius("md") : size / 2, style: .continuous)
        return ZStack {
            outline.fill(colors.primaryContainer)
            if let url = URL(string: src), !src.isEmpty {
                AsyncImage(url: url) { img in img.resizable().scaledToFill() } placeholder: { initial }
            } else {
                initial
            }
        }
        .frame(width: size, height: size)
        .clipShape(outline)
        .accessibilityElement()
        .accessibilityLabel(name)
        .suiLayout(layout)
    }
}
