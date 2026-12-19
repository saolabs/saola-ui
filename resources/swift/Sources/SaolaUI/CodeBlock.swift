import SwiftUI
import SaolaNative

public struct SUICodeBlock: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let code: String
    public let language: String
    public let layout: SUILayoutProps
    public let onCopy: () -> Void

    public init(code: String, language: String = "", layout: SUILayoutProps = .default, onCopy: @escaping () -> Void = {}) {
        self.code = code
        self.language = language
        self.layout = layout
        self.onCopy = onCopy
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let shape = RoundedRectangle(cornerRadius: 12)
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text(language).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                Spacer()
                SUIIconButton(icon: "copy", label: "Sao chép", size: "sm", onClick: { suiCopy(code); onCopy() })
            }
            .padding(.leading, 16).padding(.trailing, 4)
            ScrollView(.horizontal) {
                Text(code).font(.system(size: 13 * theme.fontScale, design: .monospaced)).foregroundStyle(colors.onSurface)
                    .textSelection(.enabled)
                    .padding(.horizontal, 16).padding(.bottom, 16)
            }
        }
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(colors.surfaceContainerLow, in: shape)
            .overlay(shape.strokeBorder(colors.outlineVariant))
            .suiLayout(layout)
    }
}

private func suiCopy(_ text: String) {
    #if canImport(UIKit)
    UIPasteboard.general.string = text
    #elseif canImport(AppKit)
    NSPasteboard.general.clearContents()
    NSPasteboard.general.setString(text, forType: .string)
    #endif
}
