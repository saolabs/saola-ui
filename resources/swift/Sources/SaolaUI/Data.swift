import SwiftUI

public struct SUIListItem<Leading: View, Trailing: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let headline: String
    public let supporting: String
    public let icon: String
    public let selected: Bool
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void
    private let leading: () -> Leading
    private let trailing: () -> Trailing

    public init(
        headline: String,
        supporting: String = "",
        icon: String = "",
        selected: Bool = false,
        disabled: Bool = false,
        layout: SUILayoutProps = .default,
        onClick: @escaping () -> Void = {},
        @ViewBuilder leading: @escaping () -> Leading = { EmptyView() },
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() }
    ) {
        self.headline = headline
        self.supporting = supporting
        self.icon = icon
        self.selected = selected
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
        self.leading = leading
        self.trailing = trailing
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let fg = selected ? colors.onSecondaryContainer : colors.onSurface
        Button(action: { if !disabled { onClick() } }) {
            HStack(spacing: 12) {
                if Leading.self != EmptyView.self {
                    leading().foregroundStyle(colors.onSurfaceVariant)
                } else if !icon.isEmpty {
                    SUIIcon(name: icon, size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
                }
                VStack(alignment: .leading, spacing: 0) {
                    Text(headline)
                        .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                        .lineLimit(1)
                    if !supporting.isEmpty {
                        Text(supporting)
                            .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
                            .foregroundStyle(colors.onSurfaceVariant)
                            .lineLimit(1)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                trailing().foregroundStyle(colors.onSurfaceVariant)
            }
            .foregroundStyle(fg)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .frame(minHeight: 48)
            .background(Capsule().fill(selected ? colors.secondaryContainer : Color.clear))
            .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .suiLayout(layout)
    }
}

public struct SUISectionHeader: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let chevron: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(title: String, subtitle: String = "", chevron: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.chevron = chevron
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 2) {
                    Text(title).font(SUIFont.font(size: 22, weight: 700, scale: theme.fontScale))
                    if chevron { SUIIcon(name: "chevron-right", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
                }
                .foregroundStyle(colors.onSurface)
                if !subtitle.isEmpty {
                    Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                }
            }
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(.isHeader)
        .suiLayout(layout)
    }
}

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
        .suiLayout(layout)
    }
}

public struct SUIRating: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let value: String
    public let count: String
    public let layout: SUILayoutProps

    public init(value: String, count: String = "", layout: SUILayoutProps = .default) {
        self.value = value
        self.count = count
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 3) {
            SUIIcon(name: "star", size: 14, color: "inherit")
            Text(value)
            if !count.isEmpty { Text("(\(count))") }
        }
        .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
        .foregroundStyle(colors.onSurfaceVariant)
        .accessibilityElement(children: .combine)
        .suiLayout(layout)
    }
}

public struct SUIBadge: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let label: String
    public let tone: String
    public let layout: SUILayoutProps

    public init(label: String, tone: String = "primary", layout: SUILayoutProps = .default) {
        self.label = label
        self.tone = tone
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (bg, fg): (Color, Color) = switch tone {
        case "neutral": (colors.surfaceContainerHighest, colors.onSurfaceVariant)
        case "error": (colors.error, colors.onError)
        default: (colors.primary, colors.onPrimary)
        }
        Text(label)
            .font(SUIFont.font(size: 11, weight: 700, scale: theme.fontScale))
            .lineLimit(1)
            .padding(.horizontal, 7)
            .frame(height: 18)
            .background(bg, in: Capsule())
            .foregroundStyle(fg)
            .fixedSize()
            .suiLayout(layout)
    }
}
