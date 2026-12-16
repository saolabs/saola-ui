import SwiftUI
import SaolaNative

public struct SUIBreadcrumbs<Content: View>: View {
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        // ponytail: dấu › nằm trong từng Breadcrumb nên mục cuối vẫn có; web ẩn bằng :last-child
        SaolaWrapRow(spacing: 4, rowSpacing: 4, alignment: .center) { content() }
            .accessibilityElement(children: .contain)
            .suiLayout(layout)
    }
}
