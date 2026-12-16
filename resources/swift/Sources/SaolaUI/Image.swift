import SwiftUI
import SaolaNative

public struct SUIImage: View {
    public let src: String
    public let alt: String
    public let fit: String
    public let ratio: Double
    public let placeholder: String
    public let shape: String
    public let onLoad: (() -> Void)?
    public let onError: (() -> Void)?
    public let layout: SUILayoutProps

    public init(
        src: String,
        alt: String = "",
        fit: String = "cover",
        ratio: Double = 0,
        placeholder: String = "",
        lazy: Bool = true,
        shape: String = "none",
        onLoad: (() -> Void)? = nil,
        onError: (() -> Void)? = nil,
        layout: SUILayoutProps = .default
    ) {
        self.src = src
        self.alt = alt
        self.fit = fit
        self.ratio = ratio
        self.placeholder = placeholder
        self.shape = shape
        self.onLoad = onLoad
        self.onError = onError
        self.layout = layout
    }

    private var radius: CGFloat { SUIShape.radius(shape) }
    private var bg: Color {
        if placeholder.isEmpty { return .clear }
        return SUIColorParse.parse(placeholder) ?? Color.gray.opacity(0.15)
    }

    private var remoteUrl: URL? {
        if src.hasPrefix("http://") || src.hasPrefix("https://") { return URL(string: src) }
        guard src.hasPrefix("/"), !FileManager.default.fileExists(atPath: src), !SaolaRoutes.apiURL.isEmpty else {
            return nil
        }
        let base = SaolaRoutes.apiURL.trimmingCharacters(in: CharacterSet(charactersIn: "/"))
        return URL(string: base + src)
    }

    @ViewBuilder
    private func renderImage(_ image: Image) -> some View {
        switch fit {
        case "contain":
            image.resizable().scaledToFit()
        case "fill":
            image.resizable()
        case "none":
            image
        default: // "cover"
            image.resizable().scaledToFill()
        }
    }

    public var body: some View {
        let content = ZStack {
            bg
            if let url = remoteUrl {
                AsyncImage(url: url) { phase in
                    switch phase {
                    case .success(let image):
                        renderImage(image)
                            .onAppear { onLoad?() }
                    case .failure:
                        Color.clear
                            .onAppear { onError?() }
                    default:
                        bg
                    }
                }
            } else {
                SaolaImage(src)
                    .onAppear { onLoad?() }
            }
        }
        .clipped()
        .clipShape(RoundedRectangle(cornerRadius: radius, style: .continuous))
        .accessibilityLabel(alt)

        Group {
            if ratio > 0 {
                content.aspectRatio(CGFloat(ratio), contentMode: fit == "contain" ? .fit : .fill)
            } else {
                content
            }
        }
        .suiLayout(layout)
    }
}
