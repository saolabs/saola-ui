import SwiftUI
import SaolaNative

public struct SUICover: View {
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let color: String
    public let src: String
    public let ratio: CGFloat
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(title: String, subtitle: String = "", color: String = "#334155", src: String = "", ratio: Double = 0.68, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.color = color
        self.src = src
        self.ratio = CGFloat(ratio)
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let lch = SUIOklch.fromHex(color)
        let fill = lch.map { SUIOklch.color($0.l, $0.c, $0.h) } ?? Color.gray
        Button(action: onClick) {
            Rectangle().fill(fill)
                .aspectRatio(ratio, contentMode: .fit)
                .overlay(alignment: .topLeading) {
                    if src.isEmpty {
                        GeometryReader { geo in
                            let w = geo.size.width
                            VStack(alignment: .leading, spacing: w * 0.03) {
                                Text(title).font(SUIFont.font(size: w * 0.125, weight: 700, scale: theme.fontScale))
                                if !subtitle.isEmpty {
                                    Text(subtitle).font(SUIFont.font(size: w * 0.09, weight: 400, scale: theme.fontScale)).opacity(0.85)
                                }
                            }
                            .foregroundStyle(.white)
                            .padding(w * 0.09)
                        }
                    } else {
                        SUIImage(src: src, fit: "cover")
                    }
                }
                .clipShape(RoundedRectangle(cornerRadius: 4))
                .shadow(color: .black.opacity(0.18), radius: 4, y: 2)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        // như `width: 100%` của web: bìa chiếm bề ngang được cấp (cả trong Row), không co về cỡ lý tưởng 10pt của Rectangle
        .suiLayout(widthFill(layout))
    }

    private func widthFill(_ l: SUILayoutProps) -> SUILayoutProps {
        guard l.width == nil, !l.fill else { return l }
        var l = l
        l.width = .fill
        return l
    }
}
