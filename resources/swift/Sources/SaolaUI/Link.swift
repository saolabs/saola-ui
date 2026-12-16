import SwiftUI
import SaolaNative

public struct SUILink<Label: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let to: String
    public let params: SaolaValue
    public let external: Bool
    public let underline: String
    public let disabled: Bool
    public let onClick: (() -> Void)?
    public let layout: SUILayoutProps
    private let labelBuilder: () -> Label

    public init(
        to: String,
        params: SaolaValue = .null,
        external: Bool = false,
        underline: String = "hover",
        disabled: Bool = false,
        layout: SUILayoutProps = .default,
        onClick: (() -> Void)? = nil,
        @ViewBuilder content: @escaping () -> Label
    ) {
        self.to = to
        self.params = params
        self.external = external
        self.underline = underline
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
        self.labelBuilder = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: {
            guard !disabled else { return }
            onClick?()
            if external {
                SaolaRouter.open(to)
            } else {
                SaolaRouter.go(to, params)
            }
        }) {
            labelBuilder()
                .foregroundStyle(disabled ? colors.onSurface.opacity(0.45) : colors.primary)
                .underline(underline == "always")
                .frame(minHeight: SUISpace.minTarget / 2.0)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .suiLayout(layout)
    }
}
