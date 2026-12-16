import SwiftUI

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
