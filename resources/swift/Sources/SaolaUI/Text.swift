import SwiftUI
import SaolaKit

public enum SUITextSpan: Sendable {
    case plain(String)
    case strong(String)
    case em(String)
    case link(label: String, to: String, params: SaolaValue = .null, external: Bool = false)
}

public struct SUIText<Content: View>: View {
    @Environment(\.suiTextHug) private var hug
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let variant: String
    public let color: String
    public let weight: String
    public let align: String
    public let maxLines: Double
    public let ellipsis: Bool
    public let selectable: Bool
    public let tabularNums: Bool
    public let layout: SUILayoutProps
    private let plainText: String?
    private let spans: [SUITextSpan]?
    private let contentBuilder: (() -> Content)?

    public init(
        _ text: String,
        variant: String = "bodyMedium",
        color: String = "onSurface",
        weight: String = "",
        align: String = "start",
        maxLines: Double = 0,
        ellipsis: Bool = false,
        selectable: Bool = false,
        tabularNums: Bool = false,
        layout: SUILayoutProps = .default
    ) where Content == EmptyView {
        self.variant = variant
        self.color = color
        self.weight = weight
        self.align = align
        self.maxLines = maxLines
        self.ellipsis = ellipsis
        self.selectable = selectable
        self.tabularNums = tabularNums
        self.layout = layout
        self.plainText = text
        self.spans = nil
        self.contentBuilder = nil
    }

    public init(
        spans: [SUITextSpan],
        variant: String = "bodyMedium",
        color: String = "onSurface",
        weight: String = "",
        align: String = "start",
        maxLines: Double = 0,
        ellipsis: Bool = false,
        selectable: Bool = false,
        tabularNums: Bool = false,
        layout: SUILayoutProps = .default
    ) where Content == EmptyView {
        self.variant = variant
        self.color = color
        self.weight = weight
        self.align = align
        self.maxLines = maxLines
        self.ellipsis = ellipsis
        self.selectable = selectable
        self.tabularNums = tabularNums
        self.layout = layout
        self.plainText = nil
        self.spans = spans
        self.contentBuilder = nil
    }

    public init(
        variant: String = "bodyMedium",
        color: String = "onSurface",
        weight: String = "",
        align: String = "start",
        maxLines: Double = 0,
        ellipsis: Bool = false,
        selectable: Bool = false,
        tabularNums: Bool = false,
        layout: SUILayoutProps = .default,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.variant = variant
        self.color = color
        self.weight = weight
        self.align = align
        self.maxLines = maxLines
        self.ellipsis = ellipsis
        self.selectable = selectable
        self.tabularNums = tabularNums
        self.layout = layout
        self.plainText = nil
        self.spans = nil
        self.contentBuilder = content
    }

    private var spec: SUITypeSpec { SUITypography.role(variant) }

    private var resolvedWeight: Int {
        SUIFont.weightFromName(weight, fallback: spec.weight)
    }

    private var resolvedAlign: TextAlignment {
        switch align {
        case "center": return .center
        case "end": return .trailing
        default: return .leading
        }
    }

    private var resolvedFrameAlign: Alignment {
        switch align {
        case "center": return .center
        case "end": return .trailing
        default: return .leading
        }
    }

    private var linkMap: [String: (to: String, params: SaolaValue, external: Bool)] {
        guard let spans else { return [:] }
        var map: [String: (to: String, params: SaolaValue, external: Bool)] = [:]
        for (idx, span) in spans.enumerated() {
            if case .link(_, let to, let params, let external) = span {
                map["saola-span://link-\(idx)"] = (to, params, external)
            }
        }
        return map
    }

    private func buildAttributed(_ spans: [SUITextSpan], linkColor: Color) -> AttributedString {
        var result = AttributedString()
        let baseSize = spec.size
        for (idx, span) in spans.enumerated() {
            switch span {
            case .plain(let s):
                var part = AttributedString(s)
                part.font = SUIFont.font(size: baseSize, weight: resolvedWeight, scale: theme.fontScale, tabular: tabularNums)
                result.append(part)
            case .strong(let s):
                var part = AttributedString(s)
                part.font = SUIFont.font(size: baseSize, weight: 700, scale: theme.fontScale, tabular: tabularNums)
                result.append(part)
            case .em(let s):
                var part = AttributedString(s)
                part.font = SUIFont.font(size: baseSize, weight: resolvedWeight, italic: true, scale: theme.fontScale, tabular: tabularNums)
                result.append(part)
            case .link(let label, _, _, _):
                var part = AttributedString(label)
                part.font = SUIFont.font(size: baseSize, weight: max(resolvedWeight, 500), scale: theme.fontScale, tabular: tabularNums)
                part.foregroundColor = linkColor
                part.underlineStyle = .single
                part.link = URL(string: "saola-span://link-\(idx)")
                result.append(part)
            }
        }
        return result
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let fg = color == "inherit" ? nil : theme.color(color, systemScheme: systemScheme)
        let font = SUIFont.font(size: spec.size, weight: resolvedWeight, scale: theme.fontScale, tabular: tabularNums)
        let scaledSize = spec.size * theme.fontScale
        let scaledLine = spec.lineHeight * theme.fontScale
        let lineExtra = max(0, scaledLine - scaledSize)
        let links = linkMap

        Group {
            if let text = plainText {
                Text(text).font(font)
            } else if let spans {
                Text(buildAttributed(spans, linkColor: colors.primary))
                    .environment(\.openURL, OpenURLAction { url in
                        if let entry = links[url.absoluteString] {
                            if entry.external {
                                SaolaRouter.open(entry.to)
                            } else {
                                SaolaRouter.go(entry.to, entry.params)
                            }
                            return .handled
                        }
                        return .systemAction
                    })
            } else if let builder = contentBuilder {
                builder().font(font)
            }
        }
        .tracking(spec.tracking)
        .multilineTextAlignment(resolvedAlign)
        .lineSpacing(lineExtra)
        .padding(.vertical, lineExtra / 2.0)
        .lineLimit(maxLines > 0 ? Int(maxLines) : nil)
        .truncationMode(ellipsis ? .tail : .tail)
        .applyIfColor(fg)
        .applySelectable(selectable)
        .frame(maxWidth: hug ? nil : .infinity, alignment: resolvedFrameAlign)
        .suiLayout(layout)
    }
}

private struct SUITextHugKey: EnvironmentKey { static let defaultValue = false }

extension EnvironmentValues {
    /// Chữ ôm nội dung thay vì giãn hết bề ngang (bong bóng tin nhắn: `width: fit-content` của web).
    var suiTextHug: Bool {
        get { self[SUITextHugKey.self] }
        set { self[SUITextHugKey.self] = newValue }
    }
}

public struct SUIStrong<Content: View>: View {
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
        .font(SUIFont.font(size: 14, weight: 700, scale: theme.fontScale))
    }
}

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

private extension View {
    @ViewBuilder
    func applyIfColor(_ c: Color?) -> some View {
        if let c { self.foregroundStyle(c) }
        else { self }
    }

    @ViewBuilder
    func applySelectable(_ enabled: Bool) -> some View {
        if enabled { self.textSelection(.enabled) }
        else { self }
    }
}
