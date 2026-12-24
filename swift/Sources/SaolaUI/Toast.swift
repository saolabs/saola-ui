import SwiftUI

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

    private static var glassSheet: Bool {
        #if os(iOS)
        if #available(iOS 26, *) { return true }
        #endif
        return false
    }

    private func bar(_ colors: SUIColorScheme) -> some View {
        let glass = Self.glassSheet
        return HStack(spacing: 8) {
            Text(message).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(glass ? colors.onSurface : colors.inverseOnSurface)
                .frame(maxWidth: .infinity, alignment: .leading).padding(.vertical, 10)
            if !action.isEmpty {
                Button(action: onAction) {
                    Text(action).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).foregroundStyle(glass ? colors.primary : colors.inversePrimary)
                        .padding(.horizontal, 12).frame(minHeight: 40)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.leading, 20).padding(.trailing, 12).padding(.vertical, 4)
        .frame(minHeight: 48)
        .modifier(SUIToastSurface(glass: glass, fill: colors.inverseSurface))
        .padding(.horizontal, 16)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.updatesFrequently)
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            #if os(iOS)
            // thanh báo nổi ở ĐẦU màn, trong cửa sổ riêng trong suốt: không đè thanh tab dưới, chạm xuyên qua phần trống
            SUIAnchor()
                .onChange(of: open, initial: true) { _, now in
                    if now { SUIToastHost.show(VStack(spacing: 0) { bar(colors).suiLayout(layout); Spacer(minLength: 0) }) } else { SUIToastHost.hide() }
                }
                .onDisappear { SUIToastHost.hide() }
                .task(id: open) {
                    guard open, duration > 0 else { return }
                    try? await Task.sleep(for: .milliseconds(Int(duration)))
                    if !Task.isCancelled { onClose() }
                }
            #else
            SUIAnchor().sheet(isPresented: presented(open, onClose)) {
                bar(colors).suiLayout(layout)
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
            #endif
        }
        .suiFlexSkip()
    }
}

private struct SUIToastSurface: ViewModifier {
    let glass: Bool
    let fill: Color
    func body(content: Content) -> some View {
        #if os(iOS)
        if glass, #available(iOS 26, *) {
            content.glassEffect(.regular, in: RoundedRectangle(cornerRadius: 24))
        } else {
            content.background(fill, in: RoundedRectangle(cornerRadius: 8))
        }
        #else
        content.background(fill, in: RoundedRectangle(cornerRadius: 4))
        #endif
    }
}

#if os(iOS)
private final class SUIToastWindow: UIWindow {
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        let v = super.hitTest(point, with: event)
        return v === rootViewController?.view ? nil : v
    }
}

@MainActor
private enum SUIToastHost {
    static var window: UIWindow?
    static func show<V: View>(_ content: V) {
        let host = UIHostingController(rootView: content)
        host.view.backgroundColor = .clear
        if let w = window { w.rootViewController = host; return }
        let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
        guard let scene = scenes.first(where: { $0.activationState == .foregroundActive }) ?? scenes.first else { return }
        let w = SUIToastWindow(windowScene: scene)
        w.windowLevel = .alert + 1
        w.backgroundColor = .clear
        w.rootViewController = host
        w.isHidden = false
        window = w
    }
    static func hide() {
        window?.isHidden = true
        window = nil
    }
}
#endif
