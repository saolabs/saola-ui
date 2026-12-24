import SwiftUI
import SaolaNative

public struct SUIEm<Content: View>: View {
    @Environment(\.suiTheme) private var theme
    private let text: String?
    private let contentBuilder: (() -> Content)?

    public init(_ text: String) where Content == EmptyView {
        self.text = text
        self.contentBuilder = nil
    }

    public init(@ViewBuilder content: @escaping () -> Content) {
        self.text = nil
        self.contentBuilder = content
    }

    public var body: some View {
        Group {
            if let text { Text(text) }
            else if let builder = contentBuilder { builder() }
        }
        .font(SUIFont.font(size: 14, weight: 400, italic: true, scale: theme.fontScale))
    }
}
