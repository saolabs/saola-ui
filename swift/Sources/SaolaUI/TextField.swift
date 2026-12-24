import SwiftUI
import SaolaNative

public struct SUITextField: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text: String
    @FocusState private var focused: Bool

    public let value: String
    public let label: String
    public let placeholder: String
    public let type: String
    public let multiline: Bool
    public let rows: Double
    public let error: String
    public let name: String
    public let autocomplete: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onInput: (String) -> Void
    public let onSubmit: (String) -> Void

    public init(value: String = "", label: String = "", placeholder: String = "", type: String = "text", multiline: Bool = false, rows: Double = 3, error: String = "", name: String = "", autocomplete: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onInput: @escaping (String) -> Void = { _ in }, onSubmit: @escaping (String) -> Void = { _ in }) {
        self._text = State(initialValue: value)
        self.value = value
        self.label = label
        self.placeholder = placeholder
        self.type = type
        self.multiline = multiline
        self.rows = rows
        self.error = error
        self.name = name
        self.autocomplete = autocomplete
        self.disabled = disabled
        self.layout = layout
        self.onInput = onInput
        self.onSubmit = onSubmit
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let accent = !error.isEmpty ? colors.error : focused ? colors.primary : colors.outlineVariant
        VStack(alignment: .leading, spacing: 4) {
            if !label.isEmpty {
                Text(label).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(error.isEmpty ? colors.onSurfaceVariant : colors.error)
            }
            Group {
                if multiline {
                    TextField(placeholder, text: $text, axis: .vertical).lineLimit(max(1, Int(rows))...)
                } else if type == "password" {
                    SecureField(placeholder, text: $text)
                } else {
                    TextField(placeholder, text: $text)
                }
            }
            .textFieldStyle(.plain)
            .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
            .foregroundStyle(colors.onSurface)
            .focused($focused)
            .disabled(disabled)
            .onSubmit { onSubmit(text) }
            .onChange(of: text) { _, v in onInput(v) }
            .onChange(of: value) { _, v in if v != text { text = v } }
            #if os(iOS)
            .keyboardType(type == "email" ? .emailAddress : type == "number" ? .decimalPad : type == "tel" ? .phonePad : type == "url" ? .URL : autocomplete == "username" ? .asciiCapable : .default)
            .textInputAutocapitalization(type == "text" && autocomplete != "username" ? .sentences : .never)
            .autocorrectionDisabled(autocomplete == "username" || type == "email")
            .textContentType(autocomplete == "username" ? .username : autocomplete == "current-password" ? .password : autocomplete == "new-password" ? .newPassword : autocomplete == "email" ? .emailAddress : autocomplete == "name" ? .name : nil)
            #endif
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .frame(minHeight: 48, alignment: .leading)
            .background(colors.surfaceContainerLowest, in: RoundedRectangle(cornerRadius: 8))
            .overlay { RoundedRectangle(cornerRadius: 8).strokeBorder(accent, lineWidth: focused ? 2 : 1) }
            if !error.isEmpty {
                Text(error).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.error)
            }
        }
        .opacity(disabled ? 0.38 : 1)
        .suiLayout(layout)
    }
}
