import SwiftUI
import SaolaNative

public struct SUIMiniPlayer: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let title: String
    public let subtitle: String
    public let src: String
    public let playing: Bool
    public let progress: Double
    public let layout: SUILayoutProps
    public let onToggle: () -> Void
    public let onNext: () -> Void
    public let onOpen: () -> Void

    public init(title: String, subtitle: String = "", src: String = "", playing: Bool = false, progress: Double = 0, layout: SUILayoutProps = .default, onToggle: @escaping () -> Void = {}, onNext: @escaping () -> Void = {}, onOpen: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.src = src
        self.playing = playing
        self.progress = progress
        self.layout = layout
        self.onToggle = onToggle
        self.onNext = onNext
        self.onOpen = onOpen
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 16)
        HStack(spacing: 4) {
            Button(action: onOpen) {
                HStack(spacing: 12) {
                    RoundedRectangle(cornerRadius: 8).fill(colors.surfaceContainerHighest)
                        .frame(width: 48, height: 48)
                        .overlay { if !src.isEmpty { SUIImage(src: src, fit: "cover") } }
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                    VStack(alignment: .leading, spacing: 0) {
                        Text(title).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurface).lineLimit(1)
                        if !subtitle.isEmpty { Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).lineLimit(1) }
                    }
                    Spacer(minLength: 0)
                }
            }
            .buttonStyle(.plain)
            SUIIconButton(icon: playing ? "pause" : "play", label: playing ? "Tạm dừng" : "Phát", onClick: onToggle)
            SUIIconButton(icon: "skip-next", label: "Bài kế", onClick: onNext)
        }
            .padding(8)
            .background(colors.surfaceContainerHigh)
            .overlay(alignment: .bottomLeading) {
                GeometryReader { geo in
                    colors.primary.frame(width: geo.size.width * min(100, max(0, progress)) / 100, height: 2)
                        .frame(maxHeight: .infinity, alignment: .bottom)
                }
                .allowsHitTesting(false)
            }
            .clipShape(shape)
            .overlay(shape.strokeBorder(colors.outlineVariant))
            .suiLayout(layout)
    }
}
