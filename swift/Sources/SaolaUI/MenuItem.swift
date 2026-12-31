import SwiftUI
import SaolaNative

public struct SUIMenuItem: View {
    public let label: String
    public let icon: String
    public let destructive: Bool
    public let disabled: Bool
    public let href: String
    public let selected: Bool
    public let subtitle: String
    public let divider: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", destructive: Bool = false, disabled: Bool = false, href: String = "", selected: Bool = false, subtitle: String = "", divider: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.destructive = destructive
        self.disabled = disabled
        self.href = href
        self.selected = selected
        self.subtitle = subtitle
        self.divider = divider
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        Group {
            if divider { Divider() }
            if selected {
                // menu hệ thống: `Toggle` bật là mục đang chọn, dấu tích đứng riêng nên icon của mục vẫn còn
                Toggle(isOn: Binding(get: { true }, set: { _ in open() })) { title }
            } else {
                Button(role: destructive ? .destructive : nil, action: open) { title }
            }
        }
        .disabled(disabled)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }

    private func open() {
        onClick()
        if !href.isEmpty { SaolaRouter.open(href) }
    }

    @ViewBuilder private var title: some View {
        if let image = SUIIcon.image(icon) {
            Label {
                Text(label)
                if !subtitle.isEmpty { Text(subtitle) }
            } icon: { image }
        } else {
            Text(label)
            if !subtitle.isEmpty { Text(subtitle) }
        }
    }
}
