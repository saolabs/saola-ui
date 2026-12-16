import SwiftUI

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
