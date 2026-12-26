import SwiftUI
import SaolaNative

public struct SUISearchField: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text = ""
    @FocusState private var focused: Bool

    public let placeholder: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onInput: (String) -> Void
    public let onSubmit: (String) -> Void

    public init(placeholder: String = "Tìm kiếm", disabled: Bool = false, layout: SUILayoutProps = .default, onInput: @escaping (String) -> Void = { _ in }, onSubmit: @escaping (String) -> Void = { _ in }) {
        self.placeholder = placeholder
        self.disabled = disabled
        self.layout = layout
        self.onInput = onInput
        self.onSubmit = onSubmit
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let input = $text.reporting(onInput)
        HStack(spacing: 8) {
            SUIIcon(name: "search", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
            TextField(placeholder, text: input)
                .textFieldStyle(.plain)
                .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                .foregroundStyle(colors.onSurface)
                .focused($focused)
                .catchesMissedKeys(input, focused: focused)
                .submitLabel(.search)
                .onSubmit { onSubmit(text.trimmingCharacters(in: .whitespaces)) }
                .disabled(disabled)
        }
        .padding(.horizontal, 12)
        .frame(height: 44)
        .background(colors.surfaceContainerLowest, in: RoundedRectangle(cornerRadius: 12))
        .overlay { RoundedRectangle(cornerRadius: 12).strokeBorder(focused ? colors.primary : colors.outlineVariant, lineWidth: focused ? 2 : 1) }
        .suiLayout(layout)
    }
}
