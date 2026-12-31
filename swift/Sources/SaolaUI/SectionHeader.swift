import SwiftUI
import SaolaNative

public struct SUISectionHeader<Trailing: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let chevron: Bool
    public let actionLabel: String
    public let collapsible: Bool
    public let open: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void
    public let onAction: () -> Void
    private let trailing: () -> Trailing

    public init(
        title: String,
        subtitle: String = "",
        chevron: Bool = false,
        actionLabel: String = "",
        collapsible: Bool = false,
        open: Bool = true,
        layout: SUILayoutProps = .default,
        onClick: @escaping () -> Void = {},
        onAction: @escaping () -> Void = {},
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() }
    ) {
        self.title = title
        self.subtitle = subtitle
        self.chevron = chevron
        self.actionLabel = actionLabel
        self.collapsible = collapsible
        self.open = open
        self.layout = layout
        self.onClick = onClick
        self.onAction = onAction
        self.trailing = trailing
    }

    @ViewBuilder public var body: some View {
        let hasTrailing = Trailing.self != EmptyView.self
        if !actionLabel.isEmpty || hasTrailing {
            withAction(hasTrailing: hasTrailing)
        } else {
            plain
        }
    }

    private func withAction(hasTrailing: Bool) -> some View {
        let colors = theme.colors(systemScheme: systemScheme)
        return HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 1) {
                Text(title).font(SUIFont.font(size: 14, weight: 700, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant).accessibilityAddTraits(.isHeader)
                if !subtitle.isEmpty {
                    Text(subtitle).font(SUIFont.font(size: 13, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                }
            }
            Spacer(minLength: 0)
            if hasTrailing { trailing() }
            if !actionLabel.isEmpty {
                Button(action: onAction) {
                    Text(actionLabel + " →").font(SUIFont.font(size: 13, weight: 600, scale: theme.fontScale)).foregroundStyle(colors.primary)
                }
                .buttonStyle(.plain)
            }
        }
        .frame(minHeight: 32)
        .suiLayout(layout)
    }

    private var plain: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        return Button(action: onClick) {
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    HStack(spacing: 2) {
                        Text(title).font(SUIFont.font(size: 22, weight: 700, scale: theme.fontScale))
                        if chevron && !collapsible { SUIIcon(name: "chevron-right", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
                    }
                    .foregroundStyle(colors.onSurface)
                    if collapsible {
                        Spacer(minLength: 0)
                        SUIIcon(name: "chevron-down", size: 18, color: "inherit")
                            .foregroundStyle(colors.onSurfaceVariant)
                            .rotationEffect(.degrees(open ? 0 : -90))
                            .animation(.easeInOut(duration: 0.2), value: open)
                    }
                }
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
