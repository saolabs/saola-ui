import SwiftUI
import SaolaNative

public struct SUIListGroup<Trailing: View, Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let collapsible: Bool
    public let open: Bool
    public let layout: SUILayoutProps
    public let onToggle: () -> Void
    private let trailing: () -> Trailing
    private let content: () -> Content

    public init(
        title: String = "",
        subtitle: String = "",
        collapsible: Bool = false,
        open: Bool = true,
        layout: SUILayoutProps = .default,
        onToggle: @escaping () -> Void = {},
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() },
        @ViewBuilder content: @escaping () -> Content = { EmptyView() }
    ) {
        self.title = title
        self.subtitle = subtitle
        self.collapsible = collapsible
        self.open = open
        self.layout = layout
        self.onToggle = onToggle
        self.trailing = trailing
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: SUIShape.radius("lg"), style: .continuous)
        let hasTrailing = Trailing.self != EmptyView.self

        VStack(alignment: .leading, spacing: 6) {
            if !title.isEmpty || hasTrailing {
                HStack(spacing: 10) {
                    if collapsible {
                        Button(action: onToggle) {
                            HStack(spacing: 8) {
                                titleBlock(colors)
                                Spacer(minLength: 0)
                                SUIIcon(name: "chevron-down", size: 18, color: "inherit")
                                    .foregroundStyle(colors.onSurfaceVariant)
                                    .rotationEffect(.degrees(open ? 0 : -90))
                                    .animation(.easeInOut(duration: 0.2), value: open)
                            }
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                    } else {
                        titleBlock(colors)
                        Spacer(minLength: 0)
                    }
                    if hasTrailing { trailing() }
                }
                .padding(.horizontal, 4)
            }
            if !collapsible || open {
                VStack(alignment: .leading, spacing: 0) {
                    content()
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(shape.fill(colors.surfaceContainerLowest))
                .clipShape(shape)
                .overlay { shape.strokeBorder(colors.outlineVariant, lineWidth: 1) }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .suiLayout(layout)
    }

    private func titleBlock(_ colors: SUIColorScheme) -> some View {
        VStack(alignment: .leading, spacing: 1) {
            if !title.isEmpty {
                Text(title)
                    .font(SUIFont.font(size: 13, weight: 700, scale: theme.fontScale))
                    .foregroundStyle(colors.onSurfaceVariant)
                    .accessibilityAddTraits(.isHeader)
            }
            if !subtitle.isEmpty {
                Text(subtitle)
                    .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
                    .foregroundStyle(colors.onSurfaceVariant.opacity(0.85))
            }
        }
    }
}
