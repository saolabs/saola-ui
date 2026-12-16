import SwiftUI
import SaolaNative

public struct SUISlider: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let value: Double
    public let min: Double
    public let max: Double
    public let step: Double
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (Double) -> Void

    public init(value: Double = 0, min: Double = 0, max: Double = 100, step: Double = 1, disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (Double) -> Void = { _ in }) {
        self.value = value
        self.min = min
        self.max = max
        self.step = step
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Slider(value: Binding(get: { value }, set: { onChange($0) }), in: min...Swift.max(min + step, max), step: step)
            .tint(colors.primary)
            .disabled(disabled)
            .frame(minHeight: 48)
            .suiLayout(layout)
    }
}
