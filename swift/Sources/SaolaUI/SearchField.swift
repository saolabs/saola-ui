import SwiftUI
import SaolaNative

public struct SUISearchField<Trailing: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text = ""
    @FocusState private var focused: Bool

    public let placeholder: String
    public let disabled: Bool
    public let shape: String
    public let layout: SUILayoutProps
    public let onInput: (String) -> Void
    public let onSubmit: (String) -> Void
    private let trailing: () -> Trailing

    public init(
        placeholder: String = "Tìm kiếm",
        disabled: Bool = false,
        shape: String = "pill",
        layout: SUILayoutProps = .default,
        onInput: @escaping (String) -> Void = { _ in },
        onSubmit: @escaping (String) -> Void = { _ in },
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() }
    ) {
        self.placeholder = placeholder
        self.disabled = disabled
        self.shape = shape
        self.layout = layout
        self.onInput = onInput
        self.onSubmit = onSubmit
        self.trailing = trailing
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let corner: CGFloat = shape == "rounded" ? 12 : 999
        let box = RoundedRectangle(cornerRadius: corner, style: .continuous)
        HStack(spacing: 8) {
            SUIIcon(name: "search", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
            SaolaTextInput($text.reporting(onInput)) { TextField(placeholder, text: $0) }
                .textFieldStyle(.plain)
                .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                .foregroundStyle(colors.onSurface)
                .focused($focused)
                .submitLabel(.search)
                .onSubmit { onSubmit(text.trimmingCharacters(in: .whitespaces)) }
                .disabled(disabled)
            if Trailing.self != EmptyView.self {
                trailing().foregroundStyle(colors.onSurfaceVariant)
            }
        }
        .padding(.horizontal, 16)
        .frame(height: 44)
        .background(colors.surfaceContainerLowest, in: box)
        .overlay { box.strokeBorder(focused ? colors.primary : colors.outlineVariant, lineWidth: focused ? 2 : 1) }
        .suiLayout(layout)
    }
}
