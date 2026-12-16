import SwiftUI

// Lớp phủ dùng trình bày của hệ thống (sheet, fullScreenCover, alert, Menu): component chỉ là một điểm neo 0×0
// trong cây view, không cần tầng phủ riêng. Tất cả controlled: view giữ `open`, nghe sự kiện đóng.

/// Binding một chiều: hệ thống đóng (vuốt, chạm ngoài) thì gọi `close`, view tự đặt open = false.
private func presented(_ open: Bool, _ close: @escaping () -> Void) -> Binding<Bool> {
    Binding(get: { open }, set: { if !$0 && open { close() } })
}

private struct SUIAnchor: View {
    var body: some View { Color.clear.frame(width: 0, height: 0).accessibilityHidden(true) }
}

extension View {
    /// Phủ cả màn, nền trong suốt (tự vẽ nền mờ): dialog và Loading. macOS không có fullScreenCover → sheet.
    @ViewBuilder
    fileprivate func suiCover<C: View>(_ isPresented: Binding<Bool>, @ViewBuilder content: @escaping () -> C) -> some View {
        #if os(iOS)
        fullScreenCover(isPresented: isPresented) { content().presentationBackground(.clear) }
        #else
        sheet(isPresented: isPresented) { content() }
        #endif
    }
}

public struct SUIModal<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let open: Bool
    public let title: String
    public let variant: String
    public let layout: SUILayoutProps
    public let onClose: () -> Void
    private let content: () -> Content

    public init(open: Bool = false, title: String = "", variant: String = "sheet", layout: SUILayoutProps = .default, onClose: @escaping () -> Void = {}, @ViewBuilder content: @escaping () -> Content) {
        self.open = open
        self.title = title
        self.variant = variant
        self.layout = layout
        self.onClose = onClose
        self.content = content
    }

    private func panel(_ colors: SUIColorScheme) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            if !title.isEmpty {
                HStack(spacing: 8) {
                    Text(title).font(SUIFont.font(size: 22, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    SUIIconButton(icon: "close", label: "Đóng", onClick: onClose)
                }
                .padding(.leading, 24).padding(.trailing, 8).padding(.top, variant == "sheet" ? 16 : 8)
            }
            ScrollView {
                VStack(alignment: .leading, spacing: 8) { content() }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, 24).padding(.top, 8).padding(.bottom, 24)
            }
            .scrollBounceBehavior(.basedOnSize)
        }
        .suiLayout(layout)
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            if variant == "dialog" {
                SUIAnchor().suiCover(presented(open, onClose)) {
                    ZStack {
                        Color.black.opacity(0.32).ignoresSafeArea().onTapGesture(perform: onClose)
                        panel(colors)
                            .fixedSize(horizontal: false, vertical: true)
                            .frame(maxWidth: 560)
                            .background(colors.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 28))
                            .padding(24)
                    }
                }
            } else {
                SUIAnchor().sheet(isPresented: presented(open, onClose)) {
                    panel(colors)
                        .presentationDetents([.medium, .large])
                        .presentationDragIndicator(.visible)
                        .presentationBackground(colors.surfaceContainerLow)
                        .presentationCornerRadius(28)
                }
            }
        }
        .suiFlexSkip()
    }
}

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

public struct SUIToast: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let open: Bool
    public let message: String
    public let action: String
    public let duration: Double
    public let layout: SUILayoutProps
    public let onClose: () -> Void
    public let onAction: () -> Void

    public init(open: Bool = false, message: String = "", action: String = "", duration: Double = 3000, layout: SUILayoutProps = .default, onClose: @escaping () -> Void = {}, onAction: @escaping () -> Void = {}) {
        self.open = open
        self.message = message
        self.action = action
        self.duration = duration
        self.layout = layout
        self.onClose = onClose
        self.onAction = onAction
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            // sheet thấp, nền trong suốt, vẫn chạm được nội dung phía sau: thanh báo nổi ở đáy màn
            SUIAnchor().sheet(isPresented: presented(open, onClose)) {
                HStack(spacing: 8) {
                    Text(message).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.inverseOnSurface)
                        .frame(maxWidth: .infinity, alignment: .leading).padding(.vertical, 10)
                    if !action.isEmpty {
                        Button(action: onAction) {
                            Text(action).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).foregroundStyle(colors.inversePrimary)
                                .padding(.horizontal, 12).frame(minHeight: 40)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.leading, 16).padding(.trailing, 8).padding(.vertical, 4)
                .frame(minHeight: 48)
                .background(colors.inverseSurface, in: RoundedRectangle(cornerRadius: 4))
                .padding(.horizontal, 16)
                .suiLayout(layout)
                .accessibilityAddTraits(.updatesFrequently)
                .presentationDetents([.height(72)])
                .presentationBackground(.clear)
                .presentationBackgroundInteraction(.enabled)
                .presentationDragIndicator(.hidden)
                .task {
                    guard duration > 0 else { return }
                    try? await Task.sleep(for: .milliseconds(Int(duration)))
                    if !Task.isCancelled { onClose() }
                }
            }
        }
        .suiFlexSkip()
    }
}

public struct SUILoading: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let open: Bool
    public let message: String
    public let duration: Double
    public let layout: SUILayoutProps
    public let onClose: () -> Void

    public init(open: Bool = false, message: String = "", duration: Double = 0, layout: SUILayoutProps = .default, onClose: @escaping () -> Void = {}) {
        self.open = open
        self.message = message
        self.duration = duration
        self.layout = layout
        self.onClose = onClose
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            SUIAnchor().suiCover(Binding(get: { open }, set: { _ in })) {
                ZStack {
                    Color.black.opacity(0.32).ignoresSafeArea()
                    HStack(spacing: 16) {
                        SUISpinner(size: 32)
                        if !message.isEmpty {
                            Text(message).font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                        }
                    }
                    .padding(24)
                    .background(colors.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 16))
                    .suiLayout(layout)
                }
                .interactiveDismissDisabled()
                .accessibilityLabel(message.isEmpty ? "Đang tải" : message)
                .task {
                    guard duration > 0 else { return }
                    try? await Task.sleep(for: .milliseconds(Int(duration)))
                    if !Task.isCancelled { onClose() }
                }
            }
        }
        .suiFlexSkip()
    }
}

/// Menu của hệ thống. ponytail: mục trong menu iOS chỉ hiện chữ (Menu không vẽ icon tự vẽ); cần icon thì ánh xạ sang SF Symbols.
public struct SUIMenu<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let icon: String
    public let label: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(icon: String = "more-vertical", label: String = "", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.icon = icon
        self.label = label
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Menu {
            content()
        } label: {
            if label.isEmpty {
                SUIIcon(name: icon, size: 24, color: "inherit").foregroundStyle(colors.onSurfaceVariant).frame(width: 48, height: 48)
            } else {
                Text(label).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).foregroundStyle(colors.primary)
                    .padding(.horizontal, 16).frame(minHeight: 40)
            }
        }
        .menuStyle(.button)
        .buttonStyle(.plain)
        .accessibilityLabel(label.isEmpty ? "Thêm" : label)
        .suiLayout(layout)
    }
}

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
