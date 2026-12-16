import SwiftUI
import SaolaKit

public struct SUIListItem<Leading: View, Trailing: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let headline: String
    public let supporting: String
    public let icon: String
    public let selected: Bool
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void
    private let leading: () -> Leading
    private let trailing: () -> Trailing

    public init(
        headline: String,
        supporting: String = "",
        icon: String = "",
        selected: Bool = false,
        disabled: Bool = false,
        layout: SUILayoutProps = .default,
        onClick: @escaping () -> Void = {},
        @ViewBuilder leading: @escaping () -> Leading = { EmptyView() },
        @ViewBuilder trailing: @escaping () -> Trailing = { EmptyView() }
    ) {
        self.headline = headline
        self.supporting = supporting
        self.icon = icon
        self.selected = selected
        self.disabled = disabled
        self.layout = layout
        self.onClick = onClick
        self.leading = leading
        self.trailing = trailing
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let fg = selected ? colors.onSecondaryContainer : colors.onSurface
        Button(action: { if !disabled { onClick() } }) {
            HStack(spacing: 12) {
                if Leading.self != EmptyView.self {
                    leading().foregroundStyle(colors.onSurfaceVariant)
                } else if !icon.isEmpty {
                    SUIIcon(name: icon, size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
                }
                VStack(alignment: .leading, spacing: 0) {
                    Text(headline)
                        .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                        .lineLimit(1)
                    if !supporting.isEmpty {
                        Text(supporting)
                            .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
                            .foregroundStyle(colors.onSurfaceVariant)
                            .lineLimit(1)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                trailing().foregroundStyle(colors.onSurfaceVariant)
            }
            .foregroundStyle(fg)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .frame(minHeight: 48)
            .background(Capsule().fill(selected ? colors.secondaryContainer : Color.clear))
            .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .suiLayout(layout)
    }
}

public struct SUISectionHeader: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let chevron: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(title: String, subtitle: String = "", chevron: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.chevron = chevron
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 2) {
                    Text(title).font(SUIFont.font(size: 22, weight: 700, scale: theme.fontScale))
                    if chevron { SUIIcon(name: "chevron-right", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant) }
                }
                .foregroundStyle(colors.onSurface)
                if !subtitle.isEmpty {
                    Text(subtitle).font(SUIFont.font(size: 14, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
                }
            }
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(.isHeader)
        .suiLayout(layout)
    }
}

public struct SUICover: View {
    @Environment(\.suiTheme) private var theme

    public let title: String
    public let subtitle: String
    public let color: String
    public let src: String
    public let ratio: CGFloat
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(title: String, subtitle: String = "", color: String = "#334155", src: String = "", ratio: Double = 0.68, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.title = title
        self.subtitle = subtitle
        self.color = color
        self.src = src
        self.ratio = CGFloat(ratio)
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let lch = SUIOklch.fromHex(color)
        let fill = lch.map { SUIOklch.color($0.l, $0.c, $0.h) } ?? Color.gray
        Button(action: onClick) {
            Rectangle().fill(fill)
                .aspectRatio(ratio, contentMode: .fit)
                .overlay(alignment: .topLeading) {
                    if src.isEmpty {
                        GeometryReader { geo in
                            let w = geo.size.width
                            VStack(alignment: .leading, spacing: w * 0.03) {
                                Text(title).font(SUIFont.font(size: w * 0.125, weight: 700, scale: theme.fontScale))
                                if !subtitle.isEmpty {
                                    Text(subtitle).font(SUIFont.font(size: w * 0.09, weight: 400, scale: theme.fontScale)).opacity(0.85)
                                }
                            }
                            .foregroundStyle(.white)
                            .padding(w * 0.09)
                        }
                    } else {
                        SUIImage(src: src, fit: "cover")
                    }
                }
                .clipShape(RoundedRectangle(cornerRadius: 4))
                .shadow(color: .black.opacity(0.18), radius: 4, y: 2)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        .suiLayout(layout)
    }
}

public struct SUIRating: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let value: String
    public let count: String
    public let layout: SUILayoutProps

    public init(value: String, count: String = "", layout: SUILayoutProps = .default) {
        self.value = value
        self.count = count
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 3) {
            SUIIcon(name: "star", size: 14, color: "inherit")
            Text(value)
            if !count.isEmpty { Text("(\(count))") }
        }
        .font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale))
        .foregroundStyle(colors.onSurfaceVariant)
        .accessibilityElement(children: .combine)
        .suiLayout(layout)
    }
}

public struct SUIBadge: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let label: String
    public let tone: String
    public let layout: SUILayoutProps

    public init(label: String, tone: String = "primary", layout: SUILayoutProps = .default) {
        self.label = label
        self.tone = tone
        self.layout = layout
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (bg, fg): (Color, Color) = switch tone {
        case "neutral": (colors.surfaceContainerHighest, colors.onSurfaceVariant)
        case "error": (colors.error, colors.onError)
        default: (colors.primary, colors.onPrimary)
        }
        Text(label)
            .font(SUIFont.font(size: 11, weight: 700, scale: theme.fontScale))
            .lineLimit(1)
            .padding(.horizontal, 7)
            .frame(height: 18)
            .background(bg, in: Capsule())
            .foregroundStyle(fg)
            .fixedSize()
            .suiLayout(layout)
    }
}

// MARK: - SwipeItem / SwipeAction (U9): vuốt hàng sang trái để lộ nút hành động

private struct SUISwipeCloseKey: EnvironmentKey {
    static let defaultValue: () -> Void = {}
}

extension EnvironmentValues {
    fileprivate var suiSwipeClose: () -> Void {
        get { self[SUISwipeCloseKey.self] }
        set { self[SUISwipeCloseKey.self] = newValue }
    }
}

public struct SUISwipeItem<Actions: View, Content: View>: View {
    public let layout: SUILayoutProps
    private let actions: () -> Actions
    private let content: () -> Content
    @State private var offset: CGFloat = 0
    @State private var base: CGFloat = 0
    @State private var actionsWidth: CGFloat = 0

    public init(layout: SUILayoutProps = .default, @ViewBuilder actions: @escaping () -> Actions, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.actions = actions
        self.content = content
    }

    private func settle(open: Bool) {
        withAnimation(.snappy) { offset = open ? -actionsWidth : 0 }
        base = offset
    }

    public var body: some View {
        // swipeActions của hệ thống chỉ chạy trong List: tự kéo, nút nằm ngay sau mép phải của hàng
        content()
            .frame(maxWidth: .infinity, alignment: .leading)
            .offset(x: offset)
            .overlay(alignment: .trailing) {
                HStack(spacing: 0) { actions() }
                    .fixedSize(horizontal: true, vertical: false)
                    .onGeometryChange(for: CGFloat.self) { $0.size.width } action: { actionsWidth = $0 }
                    .offset(x: actionsWidth + offset)
                    .environment(\.suiSwipeClose, { settle(open: false) })
            }
            .clipped()
            .contentShape(Rectangle())
            .simultaneousGesture(
                DragGesture(minimumDistance: 12)
                    .onChanged { v in
                        guard abs(v.translation.width) > abs(v.translation.height) else { return }
                        offset = min(0, max(-actionsWidth, base + v.translation.width))
                    }
                    .onEnded { v in settle(open: base + v.predictedEndTranslation.width < -actionsWidth / 2) }
            )
            .suiLayout(layout)
    }
}

public struct SUISwipeAction: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(\.suiSwipeClose) private var close

    public let label: String
    public let icon: String
    public let tone: String
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", tone: String = "primary", layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.tone = tone
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let (bg, fg) = tone == "danger" ? (colors.error, colors.onError) : tone == "neutral" ? (colors.secondary, colors.onSecondary) : (colors.primary, colors.onPrimary)
        Button(action: { onClick(); close() }) {
            VStack(spacing: 4) {
                if !icon.isEmpty { SUIIcon(name: icon, size: 20, color: "inherit") }
                Text(label).font(SUIFont.font(size: 12, weight: 500, scale: theme.fontScale)).lineLimit(1)
            }
            .foregroundStyle(fg)
            .padding(.horizontal, 12)
            .frame(minWidth: 72, maxHeight: .infinity)
            .background(bg)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .suiLayout(layout)
    }
}

// MARK: - ReorderList / ReorderItem (U9): kéo tay nắm để đổi chỗ, thả thì báo thứ tự mới

@MainActor @Observable
final class SUIReorderModel {
    var frames: [UUID: CGRect] = [:]
    var dragging: UUID?
    var dy: CGFloat = 0
    @ObservationIgnored var onReorder: (SaolaValue) -> Void = { _ in }

    private var ordered: [UUID] { frames.sorted { $0.value.minY < $1.value.minY }.map(\.key) }

    /// (chỉ số cũ, chỉ số đích) của mục đang kéo, theo tâm các mục lúc chưa kéo
    private func move(_ id: UUID) -> (from: Int, to: Int)? {
        let ids = ordered
        guard let f = frames[id], let from = ids.firstIndex(of: id) else { return nil }
        let y = f.midY + dy
        return (from, ids.filter { $0 != id && (frames[$0]?.midY ?? 0) < y }.count)
    }

    /// mục khác dạt đi một chiều cao của mục đang kéo khi nằm giữa chỗ cũ và chỗ đích
    func shift(_ id: UUID) -> CGFloat {
        guard let d = dragging, d != id, let h = frames[d]?.height, let m = move(d), let i = ordered.firstIndex(of: id) else { return 0 }
        if m.from < m.to && i > m.from && i <= m.to { return -h }
        if m.to < m.from && i >= m.to && i < m.from { return h }
        return 0
    }

    func drop(_ id: UUID) {
        defer { dragging = nil; dy = 0 }
        guard let (from, to) = move(id), to != from else { return }
        var order = Array(ordered.indices)
        order.remove(at: from)
        order.insert(from, at: to)
        onReorder(.array(order.map { .number(Double($0)) }))
    }
}

public struct SUIReorderList<Content: View>: View {
    public let layout: SUILayoutProps
    public let onReorder: (SaolaValue) -> Void
    private let content: () -> Content
    @State private var model = SUIReorderModel()

    public init(layout: SUILayoutProps = .default, onReorder: @escaping (SaolaValue) -> Void = { _ in }, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.onReorder = onReorder
        self.content = content
    }

    public var body: some View {
        let _ = (model.onReorder = onReorder)
        VStack(spacing: 0) { content() }
            .frame(maxWidth: .infinity, alignment: .leading)
            .coordinateSpace(.named("suiReorder"))
            .environment(model)
            .suiLayout(layout)
    }
}

public struct SUIReorderItem<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @Environment(SUIReorderModel.self) private var model: SUIReorderModel?

    public let layout: SUILayoutProps
    private let content: () -> Content
    @State private var id = UUID()

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let dragging = model?.dragging == id
        let shift = model?.shift(id) ?? 0
        HStack(spacing: 0) {
            content().frame(maxWidth: .infinity, alignment: .leading)
            SUIIcon(name: "grip", size: 20, color: "inherit")
                .foregroundStyle(colors.onSurfaceVariant)
                .frame(width: 48, height: 48)
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0, coordinateSpace: .named("suiReorder"))
                        .onChanged { v in model?.dragging = id; model?.dy = v.translation.height }
                        .onEnded { _ in withAnimation(.snappy) { model?.drop(id) } }
                )
                .accessibilityLabel("Kéo để sắp xếp")
        }
        // khung chỉ ghi khi không ai kéo: lúc kéo vị trí đã cộng phần dịch
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .named("suiReorder")) } action: { f in
            if model?.dragging == nil { model?.frames[id] = f }
        }
        .onDisappear { model?.frames[id] = nil }
        .background(RoundedRectangle(cornerRadius: 12).fill(dragging ? colors.surfaceContainerHigh : .clear).shadow(color: .black.opacity(dragging ? 0.2 : 0), radius: 8, y: 4))
        .offset(y: dragging ? (model?.dy ?? 0) : shift)
        .animation(.snappy, value: shift)
        .zIndex(dragging ? 1 : 0)
        .suiLayout(layout)
    }
}
