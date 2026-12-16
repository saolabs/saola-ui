import SwiftUI
import SaolaNative

public struct SUINavBar<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let variant: String
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(variant: String = "standard", layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.variant = variant
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        if variant == "floating" {
            // viên thuốc nổi trên nội dung, nền mờ như tab bar của iOS
            HStack(spacing: 0) { content() }
                .padding(4)
                .frame(maxWidth: .infinity)
                .frame(height: 60)
                .background(.regularMaterial, in: Capsule())
                .background(colors.surfaceContainer.opacity(0.6), in: Capsule())
                .shadow(color: colors.shadow.opacity(0.12), radius: 8, y: 4)
                .padding(.horizontal, 16)
                .padding(.bottom, 8)
                .suiLayout(layout)
        } else {
            HStack(spacing: 0) { content() }
                .frame(maxWidth: .infinity)
                .frame(height: 64)
                .background(colors.surfaceContainer.ignoresSafeArea(edges: .bottom))
                .suiLayout(layout)
        }
    }
}
