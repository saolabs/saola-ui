import SwiftUI

public struct SUIAlert: View {
    public let open: Bool
    public let title: String
    public let message: String
    public let confirm: String
    public let cancel: String
    public let destructive: Bool
    public let layout: SUILayoutProps
    public let onConfirm: () -> Void
    public let onCancel: () -> Void

    public init(open: Bool = false, title: String = "", message: String = "", confirm: String = "OK", cancel: String = "", destructive: Bool = false, layout: SUILayoutProps = .default, onConfirm: @escaping () -> Void = {}, onCancel: @escaping () -> Void = {}) {
        self.open = open
        self.title = title
        self.message = message
        self.confirm = confirm
        self.cancel = cancel
        self.destructive = destructive
        self.layout = layout
        self.onConfirm = onConfirm
        self.onCancel = onCancel
    }

    public var body: some View {
        Group {
            // nút tự gọi sự kiện; binding chỉ để hệ thống đóng hộp, không phát lại lần nữa
            SUIAnchor().alert(title, isPresented: Binding(get: { open }, set: { _ in })) {
                if !cancel.isEmpty {
                    Button(cancel, role: .cancel, action: onCancel)
                }
                Button(confirm, role: destructive ? .destructive : nil, action: onConfirm)
            } message: {
                if !message.isEmpty { Text(message) }
            }
        }
        .suiFlexSkip()
    }
}
