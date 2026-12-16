import SwiftUI
import SaolaNative

public struct SUISelectOption: View {
    @Environment(\.suiSelectChange) private var change
    public let value: String
    public let label: String
    public let selected: Bool
    public let layout: SUILayoutProps

    public init(value: String, label: String, selected: Bool = false, layout: SUILayoutProps = .default) {
        self.value = value
        self.label = label
        self.selected = selected
        self.layout = layout
    }

    public var body: some View {
        Button { change(value) } label: {
            if selected { Label(label, systemImage: "checkmark") } else { Text(label) }
        }
        .preference(key: SUISelectLabelKey.self, value: selected ? label : nil)
    }
}
