import SwiftUI

public struct SUIMessage<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let role: String
    public let name: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(role: String = "assistant", name: String = "", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.role = role
        self.name = name
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(alignment: .top, spacing: 12) {
            if role == "user" {
                // ponytail: lề trái 20% thay cho max-width 80% của web; đo bằng GeometryReader nếu cần khớp từng px
                Spacer(minLength: 64)
                VStack(alignment: .leading, spacing: 8) { content() }
                    .environment(\.suiTextHug, true)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(RoundedRectangle(cornerRadius: SUIShape.radius("lg"), style: .continuous).fill(colors.primaryContainer))
                    .foregroundStyle(colors.onPrimaryContainer)
            } else {
                if !name.isEmpty { SUIAvatar(name: name, size: 32) }
                VStack(alignment: .leading, spacing: 8) { content() }
                    .padding(.top, 4)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .frame(maxWidth: .infinity, alignment: role == "user" ? .trailing : .leading)
        .suiLayout(layout)
    }
}

public struct SUIComposer<Leading: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text = ""

    public let placeholder: String
    public let disabled: Bool
    public let maxRows: Int
    public let layout: SUILayoutProps
    public let onSend: (String) -> Void
    private let leading: () -> Leading

    public init(
        placeholder: String = "",
        disabled: Bool = false,
        maxRows: Double = 6,
        layout: SUILayoutProps = .default,
        onSend: @escaping (String) -> Void = { _ in },
        @ViewBuilder leading: @escaping () -> Leading = { EmptyView() }
    ) {
        self.placeholder = placeholder
        self.disabled = disabled
        self.maxRows = max(1, Int(maxRows))
        self.layout = layout
        self.onSend = onSend
        self.leading = leading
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
                .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                .foregroundStyle(colors.onSurface)
                .lineLimit(1...maxRows)
                .padding(.vertical, 8)
                .frame(minHeight: 40)
                .disabled(disabled)
                .onSubmit(send)
                .accessibilityLabel(placeholder)
            SUIIconButton(
                icon: "send",
                label: "Gửi",
                variant: "filled",
                disabled: disabled || text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
                onClick: send
            )
        }
        .padding(.leading, hasLeading ? 8 : 20)
        .padding([.trailing, .vertical], 8)
        .background(RoundedRectangle(cornerRadius: SUIShape.radius("xl"), style: .continuous).fill(colors.surfaceContainerHigh))
        .suiLayout(layout)
    }
}
