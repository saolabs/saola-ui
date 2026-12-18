import SwiftUI
import SaolaNative

public struct SUIMenuItem: View {
    public let label: String
    public let icon: String
    public let destructive: Bool
    public let disabled: Bool
    public let href: String
    public let selected: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", destructive: Bool = false, disabled: Bool = false, href: String = "", selected: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.destructive = destructive
        self.disabled = disabled
        self.href = href
        self.selected = selected
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        Button(role: destructive ? .destructive : nil, action: {
            onClick()
            if !href.isEmpty { SaolaRouter.open(href) }
        }) {
            // menu hệ thống: dấu tích đứng trước nhãn của mục đang chọn
            if selected { Label(label, systemImage: "checkmark") } else { Text(label) }
        }
        .disabled(disabled)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}
