import SwiftUI

public struct SUIComposer<Leading: View, Trailing: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text = ""
    @FocusState private var focused: Bool

    public let placeholder: String
    public let disabled: Bool
    public let maxRows: Int
    public let sendIcon: String
    public let layout: SUILayoutProps
    public let onSend: (String) -> Void
    private let leading: () -> Leading
    private let trailing: () -> Trailing

    public init(
        placeholder: String = "",
        disabled: Bool = false,
        maxRows: Double = 6,
        sendIcon: String = "send",
        layout: SUILayoutProps = .default,
        onSend: @escaping (String) -> Void = { _ in },
        @ViewBuilder leading: @escaping () -> Leading = { EmptyView() },
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() }
    ) {
        self.placeholder = placeholder
        self.disabled = disabled
        self.maxRows = max(1, Int(maxRows))
        self.sendIcon = sendIcon
        self.layout = layout
        self.onSend = onSend
        self.leading = leading
        self.trailing = trailing
    }

    private func send() {
        let t = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !t.isEmpty, !disabled else { return }
        onSend(t)
        text = ""
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let hasLeading = Leading.self != EmptyView.self
        HStack(alignment: .bottom, spacing: 8) {
            if hasLeading { leading() }
            TextField(placeholder, text: $text, axis: .vertical)
                .textFieldStyle(.plain)
                .focused($focused)
                .catchesMissedKeys($text, focused: focused)
                .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                .foregroundStyle(colors.onSurface)
                .lineLimit(1...maxRows)
                .padding(.vertical, 8)
                .frame(minHeight: 40)
                .disabled(disabled)
                .onSubmit(send)
                .accessibilityLabel(placeholder)
            trailing()
            SUIIconButton(
                icon: sendIcon,
                label: "Gửi",
                variant: "filled",
                disabled: disabled || text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
                onClick: send
            )
        }
        .padding(.leading, hasLeading ? 8 : 20)
        .padding([.trailing, .vertical], 8)
        .background(RoundedRectangle(cornerRadius: SUIShape.radius("xl"), style: .continuous).fill(colors.surfaceContainerLowest))
        .overlay { RoundedRectangle(cornerRadius: SUIShape.radius("xl"), style: .continuous).strokeBorder(focused ? colors.primary : colors.outlineVariant, lineWidth: focused ? 2 : 1) }
        .suiLayout(layout)
    }
}
