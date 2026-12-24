import SwiftUI
import SaolaNative

public struct SUIRadio: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let checked: Bool
    public let label: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onSelect: () -> Void

    public init(checked: Bool = false, label: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onSelect: @escaping () -> Void = {}) {
        self.checked = checked
        self.label = label
        self.disabled = disabled
        self.layout = layout
        self.onSelect = onSelect
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        SUIToggleRow(label: label, disabled: disabled, trait: checked ? .isSelected : [], action: { if !checked { onSelect() } }) {
            ZStack {
                Circle().strokeBorder(checked ? colors.primary : colors.onSurfaceVariant, lineWidth: 2)
                if checked { Circle().fill(colors.primary).frame(width: 10, height: 10) }
            }
            .frame(width: 20, height: 20)
        }
        .suiLayout(layout)
    }
}
