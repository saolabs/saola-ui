import SwiftUI
import SaolaNative

public struct SUIAccordion<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var expanded: Bool

    public let title: String
    public let layout: SUILayoutProps
    public let onToggle: (Bool) -> Void
    private let content: () -> Content

    public init(title: String, open: Bool = false, layout: SUILayoutProps = .default, onToggle: @escaping (Bool) -> Void = { _ in }, @ViewBuilder content: @escaping () -> Content) {
        self.title = title
        self._expanded = State(initialValue: open)
        self.layout = layout
        self.onToggle = onToggle
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(alignment: .leading, spacing: 0) {
            Button {
                expanded.toggle()
                onToggle(expanded)
            } label: {
                HStack(spacing: 12) {
                    Text(title).font(SUIFont.font(size: 16, weight: 500, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    SUIIcon(name: "chevron-down", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
                        .rotationEffect(.degrees(expanded ? 180 : 0))
                }
                .padding(.horizontal, 16)
                .frame(minHeight: 56)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityValue(expanded ? "Đang mở" : "Đang đóng")
            if expanded {
                VStack(alignment: .leading, spacing: 8) { content() }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 16)
            }
            Rectangle().fill(colors.outlineVariant).frame(height: 1)
        }
        .animation(.easeOut(duration: 0.2), value: expanded)
        .suiLayout(layout)
    }
}
