import SwiftUI
import SaolaNative

public struct SUIChip: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let label: String
    public let icon: String
    public let selected: Bool
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", selected: Bool = false, disabled: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.selected = selected
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 8)
        let lead = selected ? "check" : icon
        Button(action: { if !disabled { onClick() } }) {
            HStack(spacing: 8) {
                if !lead.isEmpty { SUIIcon(name: lead, size: 18, color: "inherit") }
                Text(label).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).lineLimit(1)
            }
            .padding(.leading, lead.isEmpty ? 16 : 8)
            .padding(.trailing, 16)
            .frame(height: 32)
            .foregroundStyle(selected ? colors.onSecondaryContainer : colors.onSurface)
            .background(selected ? colors.secondaryContainer : Color.clear, in: shape)
            .overlay { if !selected { shape.stroke(colors.outlineVariant, lineWidth: 1) } }
            .contentShape(shape)
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .accessibilityAddTraits(selected ? .isSelected : [])
        .suiLayout(layout)
    }
}
