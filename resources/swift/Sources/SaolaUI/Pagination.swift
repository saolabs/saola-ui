import SwiftUI
import SaolaNative

public struct SUIPagination: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let page: Double
    public let pages: Double
    public let previousLabel: String
    public let nextLabel: String
    public let onChange: (Double) -> Void
    public let layout: SUILayoutProps

    public init(page: Double = 1, pages: Double = 1, previousLabel: String = "Trang trước", nextLabel: String = "Trang sau", layout: SUILayoutProps = .default, onChange: @escaping (Double) -> Void = { _ in }) {
        self.page = page
        self.pages = pages
        self.previousLabel = previousLabel
        self.nextLabel = nextLabel
        self.layout = layout
        self.onChange = onChange
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 12) {
            step("chevron-left", previousLabel, page - 1, page <= 1, colors.onSurface, colors.outlineVariant)
            Text("\(Int(page)) / \(Int(pages))")
                .font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale, tabular: true))
                .foregroundStyle(colors.onSurfaceVariant)
            step("chevron-right", nextLabel, page + 1, page >= pages, colors.onSurface, colors.outlineVariant)
        }
        .frame(maxWidth: .infinity)
        .suiLayout(layout)
    }

    private func step(_ icon: String, _ label: String, _ target: Double, _ disabled: Bool, _ ink: Color, _ line: Color) -> some View {
        Button { onChange(target) } label: {
            SUIIcon(name: icon, size: 20, color: "inherit")
                .foregroundStyle(ink)
                .frame(width: 44, height: 44)
                .overlay(Circle().strokeBorder(line))
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .accessibilityLabel(label)
    }
}
