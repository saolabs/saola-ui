import SwiftUI
import SaolaNative

public struct SUICheckbox: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let checked: Bool
    public let label: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (Bool) -> Void

    public init(checked: Bool = false, label: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (Bool) -> Void = { _ in }) {
        self.checked = checked
        self.label = label
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        SUIToggleRow(label: label, disabled: disabled, trait: checked ? .isSelected : [], action: { onChange(!checked) }) {
            ZStack {
                RoundedRectangle(cornerRadius: 3).fill(checked ? colors.primary : Color.clear)
                RoundedRectangle(cornerRadius: 3).strokeBorder(checked ? colors.primary : colors.onSurfaceVariant, lineWidth: 2)
                if checked { SUIIcon(name: "check", size: 14, color: "inherit", weight: 3).foregroundStyle(colors.onPrimary) }
            }
            .frame(width: 18, height: 18)
        }
        .suiLayout(layout)
    }
}
