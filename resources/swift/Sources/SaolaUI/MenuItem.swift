import SwiftUI

public struct SUIMenuItem: View {
    public let label: String
    public let icon: String
    public let destructive: Bool
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", destructive: Bool = false, disabled: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.destructive = destructive
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        Button(label, role: destructive ? .destructive : nil, action: onClick).disabled(disabled)
    }
}
