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

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Group {
            // sheet thấp, nền trong suốt, vẫn chạm được nội dung phía sau: thanh báo nổi ở đáy màn
            SUIAnchor().sheet(isPresented: presented(open, onClose)) {
                // iOS 26 vẽ sheet thấp thành viên kính: viên kính là thân thanh báo (chữ màu thường), không thêm khối tối lồng bên trong
                let glass = Self.glassSheet
                HStack(spacing: 8) {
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
                .padding(.leading, glass ? 28 : 16).padding(.trailing, glass ? 20 : 8).padding(.vertical, 4)
                .frame(minHeight: 48)
                .background(glass ? Color.clear : colors.inverseSurface, in: RoundedRectangle(cornerRadius: 4))
                .padding(.horizontal, glass ? 0 : 16)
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
