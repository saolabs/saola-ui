import SwiftUI

// Lớp phủ dùng trình bày của hệ thống (sheet, fullScreenCover, alert, Menu): component chỉ là một điểm neo 0×0
// trong cây view, không cần tầng phủ riêng. Tất cả controlled: view giữ `open`, nghe sự kiện đóng.

/// Binding một chiều: hệ thống đóng (vuốt, chạm ngoài) thì gọi `close`, view tự đặt open = false.
func presented(_ open: Bool, _ close: @escaping () -> Void) -> Binding<Bool> {
    Binding(get: { open }, set: { if !$0 && open { close() } })
}

struct SUIAnchor: View {
    var body: some View { Color.clear.frame(width: 0, height: 0).accessibilityHidden(true) }
}

extension View {
    /// Phủ cả màn, nền trong suốt (tự vẽ nền mờ): dialog và Loading. macOS không có fullScreenCover → sheet.
    @ViewBuilder
    func suiCover<C: View>(_ isPresented: Binding<Bool>, @ViewBuilder content: @escaping () -> C) -> some View {
        #if os(iOS)
        fullScreenCover(isPresented: isPresented) { content().presentationBackground(.clear) }
        #else
        sheet(isPresented: isPresented) { content() }
        #endif
    }
}
