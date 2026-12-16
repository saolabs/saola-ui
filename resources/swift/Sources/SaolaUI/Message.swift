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
