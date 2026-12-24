import SwiftUI
import SaolaNative

public struct SUISwitch: View {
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
            ZStack(alignment: checked ? .trailing : .leading) {
                Capsule().fill(checked ? colors.primary : colors.surfaceContainerHighest)
                Capsule().strokeBorder(checked ? colors.primary : colors.outline, lineWidth: 2)
                Circle().fill(checked ? colors.onPrimary : colors.outline)
                    .frame(width: checked ? 24 : 16, height: checked ? 24 : 16)
                    .padding(.horizontal, checked ? 4 : 6)
            }
            .frame(width: 52, height: 32)
            .animation(.easeOut(duration: 0.2), value: checked)
        }
        .suiLayout(layout)
    }
}
