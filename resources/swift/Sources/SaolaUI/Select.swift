import SwiftUI
import SaolaNative

public struct SUISelect<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var current: String?
    public let label: String
    public let placeholder: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (String) -> Void
    private let content: () -> Content

    public init(label: String = "", placeholder: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (String) -> Void = { _ in }, @ViewBuilder content: @escaping () -> Content) {
        self.label = label
        self.placeholder = placeholder
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        VStack(alignment: .leading, spacing: 4) {
            if !label.isEmpty {
                Text(label).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
            }
            Menu {
                content().environment(\.suiSelectChange, onChange)
            } label: {
                HStack(spacing: 8) {
                    Text(current ?? placeholder).font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                        .foregroundStyle(current == nil ? colors.onSurfaceVariant : colors.onSurface)
                        .lineLimit(1)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    SUIIcon(name: "chevron-down", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
                }
                .padding(.horizontal, 16)
                .frame(minHeight: 48)
                .background(colors.surfaceContainerHighest, in: UnevenRoundedRectangle(topLeadingRadius: 4, topTrailingRadius: 4))
                .overlay(alignment: .bottom) { Rectangle().fill(colors.onSurfaceVariant).frame(height: 1) }
                .contentShape(Rectangle())
            }
            .menuStyle(.button)
            .buttonStyle(.plain)
            .disabled(disabled)
            .background { VStack { content() }.hidden().frame(width: 0, height: 0).clipped() }
            .onPreferenceChange(SUISelectLabelKey.self) { current = $0 }
        }
        .opacity(disabled ? 0.38 : 1)
        .accessibilityLabel(label.isEmpty ? placeholder : label)
        .suiLayout(layout)
    }
}
