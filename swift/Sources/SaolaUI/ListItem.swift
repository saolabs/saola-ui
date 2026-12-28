import SwiftUI
import SaolaNative

public struct SUIListItem<Leading: View, Trailing: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let headline: String
    public let supporting: String
    public let icon: String
    public let selected: Bool
    public let disabled: Bool
    public let variant: String
    public let lines: Int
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
        variant: String = "plain",
        lines: Double = 1,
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
        self.variant = variant
        self.lines = max(1, Int(lines))
        self.layout = layout
        self.onClick = onClick
        self.leading = leading
        self.trailing = trailing
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let fg = selected ? colors.onSecondaryContainer : colors.onSurface
        let outlined = variant == "outlined"
        let shape = RoundedRectangle(cornerRadius: outlined ? SUIShape.radius("lg") : 999, style: .continuous)
        let hasTrailing = Trailing.self != EmptyView.self
        let label = HStack(alignment: outlined ? .top : .center, spacing: 12) {
            if Leading.self != EmptyView.self {
                leading().foregroundStyle(colors.onSurfaceVariant)
            } else if !icon.isEmpty {
                SUIIcon(name: icon, size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
            }
            VStack(alignment: .leading, spacing: 0) {
                Text(headline)
                    .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                    .lineLimit(min(lines, 2))
                if !supporting.isEmpty {
                    Text(supporting)
                        .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
                        .foregroundStyle(colors.onSurfaceVariant)
                        .lineSpacing(1) // khoảng dòng của trang (chữ 15–16) thừa hưởng xuống làm hai dòng phụ rời nhau
                        .lineLimit(lines)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        // a trailing control (button, switch) sits beside the row's own button, not inside it: nested, VoiceOver and
        // UI tests only saw the row and the control could not be reached
        let row = HStack(alignment: outlined ? .top : .center, spacing: 12) {
            if hasTrailing {
                Button(action: { if !disabled { onClick() } }) { label }.buttonStyle(.plain)
                trailing().foregroundStyle(colors.onSurfaceVariant)
            } else {
                label
            }
        }
        .foregroundStyle(fg)
        .padding(.horizontal, outlined ? 12 : 16)
        .padding(.vertical, outlined ? 14 : 8)
        .frame(minHeight: 48)
        .background(shape.fill(selected ? colors.secondaryContainer : (outlined ? colors.surfaceContainerLowest : Color.clear)))
        .overlay { if outlined { shape.strokeBorder(colors.outlineVariant, lineWidth: 1) } }
        .contentShape(shape)
        return Group {
            if hasTrailing {
                row.accessibilityElement(children: .contain)
            } else {
                Button(action: { if !disabled { onClick() } }) { row }.buttonStyle(.plain)
            }
        }
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .suiLayout(layout)
    }
}
