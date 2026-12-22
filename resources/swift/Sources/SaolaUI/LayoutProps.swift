import SwiftUI

public enum SUIDimension: Equatable, Sendable {
    case hug
    case fill
    case px(CGFloat)
    case percent(CGFloat)

    public static func parse(_ raw: String) -> SUIDimension {
        let s = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        if s.isEmpty || s == "hug" || s == "auto" { return .hug }
        if s == "fill" || s == "full" || s == "100%" { return s == "100%" ? .percent(100) : .fill }
        if s.hasSuffix("%"), let v = Double(s.dropLast()) {
            return .percent(CGFloat(v))
        }
        if s.hasSuffix("px"), let v = Double(s.dropLast(2)) {
            return .px(CGFloat(v))
        }
        if let v = Double(s) {
            return .px(CGFloat(v))
        }
        let sp = SUISpace.parse(s)
        if sp > 0 || s == "none" || s == "0" { return .px(sp) }
        return .hug
    }
}

public struct SUIEdgeInsets: Equatable, Sendable {
    public var top: CGFloat
    public var end: CGFloat
    public var bottom: CGFloat
    public var start: CGFloat

    public init(top: CGFloat = 0, end: CGFloat = 0, bottom: CGFloat = 0, start: CGFloat = 0) {
        self.top = top
        self.end = end
        self.bottom = bottom
        self.start = start
    }

    public static func uniform(_ v: CGFloat) -> SUIEdgeInsets {
        SUIEdgeInsets(top: v, end: v, bottom: v, start: v)
    }

    public static func parsePadding(_ raw: String) -> SUIEdgeInsets {
        let parts = raw.split(separator: " ").map { SUISpace.parse(String($0)) }
        switch parts.count {
        case 0: return SUIEdgeInsets()
        case 1: return .uniform(parts[0])
        case 2: return SUIEdgeInsets(top: parts[0], end: parts[1], bottom: parts[0], start: parts[1])
        case 3: return SUIEdgeInsets(top: parts[0], end: parts[1], bottom: parts[2], start: parts[1])
        default: return SUIEdgeInsets(top: parts[0], end: parts[1], bottom: parts[2], start: parts[3])
        }
    }
}

public enum SUIAlign: String, Sendable {
    case start, center, end, stretch
}

public enum SUIJustify: String, Sendable {
    case start, center, end, between, around, evenly
}

public struct SUILayoutProps: Equatable, Sendable {
    public var margin: CGFloat?
    public var marginX: CGFloat?
    public var marginY: CGFloat?
    public var marginTop: CGFloat?
    public var marginBottom: CGFloat?
    public var marginStart: CGFloat?
    public var marginEnd: CGFloat?
    public var width: SUIDimension?
    public var height: SUIDimension?
    public var minWidth: CGFloat?
    public var maxWidth: CGFloat?
    public var minHeight: CGFloat?
    public var maxHeight: CGFloat?
    public var fill: Bool
    public var grow: CGFloat
    public var shrink: CGFloat
    public var alignSelf: SUIAlign?
    public var span: Int?
    public var anchor: String?
    public var offset: CGPoint?
    public var hidden: Bool
    public var order: Int

    public init(
        margin: String? = nil,
        marginX: String? = nil,
        marginY: String? = nil,
        marginTop: String? = nil,
        marginBottom: String? = nil,
        marginStart: String? = nil,
        marginEnd: String? = nil,
        width: String? = nil,
        height: String? = nil,
        minWidth: Double? = nil,
        maxWidth: Double? = nil,
        minHeight: Double? = nil,
        maxHeight: Double? = nil,
        fill: Bool = false,
        grow: Double? = nil,
        shrink: Double? = nil,
        alignSelf: String? = nil,
        span: Int? = nil,
        anchor: String? = nil,
        offset: CGPoint? = nil,
        hidden: Bool = false,
        order: Int = 0
    ) {
        self.margin = margin.map { SUISpace.parse($0) }
        self.marginX = marginX.map { SUISpace.parse($0) }
        self.marginY = marginY.map { SUISpace.parse($0) }
        self.marginTop = marginTop.map { SUISpace.parse($0) }
        self.marginBottom = marginBottom.map { SUISpace.parse($0) }
        self.marginStart = marginStart.map { SUISpace.parse($0) }
        self.marginEnd = marginEnd.map { SUISpace.parse($0) }
        self.width = width.map { SUIDimension.parse($0) }
        self.height = height.map { SUIDimension.parse($0) }
        self.minWidth = minWidth.map { CGFloat($0) }
        self.maxWidth = maxWidth.map { CGFloat($0) }
        self.minHeight = minHeight.map { CGFloat($0) }
        self.maxHeight = maxHeight.map { CGFloat($0) }
        self.fill = fill
        self.grow = CGFloat(grow ?? (fill ? 1.0 : 0.0))
        self.shrink = CGFloat(shrink ?? 1.0)
        self.alignSelf = alignSelf.flatMap { SUIAlign(rawValue: $0) }
        self.span = span
        self.anchor = anchor
        self.offset = offset
        self.hidden = hidden
        self.order = order
    }

    public static let `default` = SUILayoutProps()

    public var resolvedMargins: SUIEdgeInsets {
        let base = margin ?? 0
        let mx = marginX ?? base
        let my = marginY ?? base
        return SUIEdgeInsets(
            top: marginTop ?? my,
            end: marginEnd ?? mx,
            bottom: marginBottom ?? my,
            start: marginStart ?? mx
        )
    }

    public func effectiveWidthSpec() -> SUIDimension {
        if let w = width { return w }
        if fill { return .fill }
        return .hug
    }

    public func effectiveHeightSpec() -> SUIDimension {
        if let h = height { return h }
        return .hug
    }
}

private struct SUILayoutPropsKey: LayoutValueKey {
    static let defaultValue = SUILayoutProps.default
}

private struct SUIInFlexLayoutKey: EnvironmentKey {
    static let defaultValue = false
}

public extension EnvironmentValues {
    var suiInFlexLayout: Bool {
        get { self[SUIInFlexLayoutKey.self] }
        set { self[SUIInFlexLayoutKey.self] = newValue }
    }
}

private struct SUILayoutViewModifier: ViewModifier {
    @Environment(\.suiInFlexLayout) private var inFlex
    let props: SUILayoutProps

    func body(content outer: Content) -> some View {
        // Dấu «đang trong flex» chỉ dành cho con trực tiếp của SUIFlexLayout: tắt cho phần bên trong component này,
        // nếu không view con trong Surface/Card (xếp bằng VStack) bỏ qua width/height/margin của chính nó.
        let content = outer.environment(\.suiInFlexLayout, false)
        if props.hidden {
            content.frame(width: 0, height: 0).hidden().accessibilityHidden(true)
        } else if inFlex {
            // Inside SUIFlexLayout, the layout container already solves margin/dimensions/order.
            // The mark reaches through plain SwiftUI stacks too (a component inside a plain `<a>`), where nothing
            // solves it: cap explicit pixel sizes so they still hold.
            let capped = content.frame(
                maxWidth: { if case .px(let v) = props.width { return v }; return nil }(),
                maxHeight: { if case .px(let v) = props.height { return v }; return nil }()
            )
            if let off = props.offset {
                capped.offset(x: off.x, y: off.y)
            } else {
                capped
            }
        } else {
            let m = props.resolvedMargins
            let sized = content.frame(
                minWidth: props.minWidth,
                idealWidth: {
                    if case .px(let v) = props.width { return v }
                    return nil
                }(),
                maxWidth: {
                    if case .px(let v) = props.width { return v }
                    if props.fill || props.width == .fill { return .infinity }
                    return props.maxWidth
                }(),
                minHeight: props.minHeight,
                idealHeight: {
                    if case .px(let v) = props.height { return v }
                    return nil
                }(),
                maxHeight: {
                    if case .px(let v) = props.height { return v }
                    if props.height == .fill { return .infinity }
                    return props.maxHeight
                }()
            )
            .padding(EdgeInsets(top: m.top, leading: m.start, bottom: m.bottom, trailing: m.end))
            if let off = props.offset {
                sized.offset(x: off.x, y: off.y)
            } else {
                sized
            }
        }
    }
}

extension View {
    /// Điểm neo 0×0 của lớp phủ: bộ giải flex bỏ qua như mục hidden (không chiếm gap), nhưng view vẫn hiện để trình bày được.
    func suiFlexSkip() -> some View {
        layoutValue(key: SUILayoutPropsKey.self, value: SUILayoutProps(hidden: true))
    }
}

public extension View {
    func suiLayout(_ props: SUILayoutProps) -> some View {
        self
            .modifier(SUILayoutViewModifier(props: props))
            .layoutValue(key: SUILayoutPropsKey.self, value: props)
    }
}

// MARK: - Two-Pass Layout Algorithm (§6.1)

public struct SUILayoutChildInput {
    public var props: SUILayoutProps
    public var measure: (CGFloat?, CGFloat?) -> CGSize

    public init(props: SUILayoutProps, measure: @escaping (CGFloat?, CGFloat?) -> CGSize) {
        self.props = props
        self.measure = measure
    }
}

public struct SUILayoutSolution {
    public var totalSize: CGSize
    public var frames: [CGRect]
}

public enum SUILayoutSolver {
    public static func solve(
        axis: Axis,
        availableMain: CGFloat?,
        availableCross: CGFloat?,
        padding: SUIEdgeInsets,
        gap: CGFloat,
        align: SUIAlign,
        justify: SUIJustify,
        children: [SUILayoutChildInput]
    ) -> SUILayoutSolution {
        let padMain = axis == .horizontal ? (padding.start + padding.end) : (padding.top + padding.bottom)
        let padCross = axis == .horizontal ? (padding.top + padding.bottom) : (padding.start + padding.end)
        let padMainStart = axis == .horizontal ? padding.start : padding.top
        let padCrossStart = axis == .horizontal ? padding.top : padding.start

        let indexed = children.enumerated().filter { !$0.element.props.hidden }
        let sorted = indexed.sorted { a, b in
            if a.element.props.order != b.element.props.order {
                return a.element.props.order < b.element.props.order
            }
            return a.offset < b.offset
        }

        var frames = Array(repeating: CGRect.zero, count: children.count)
        let m = sorted.count
        if m == 0 {
            let w = axis == .horizontal ? padMain : padCross
            let h = axis == .horizontal ? padCross : padMain
            return SUILayoutSolution(totalSize: CGSize(width: w, height: h), frames: frames)
        }

        let innerMain = availableMain.map { max(0, $0 - padMain) }
        let innerCross = availableCross.map { max(0, $0 - padCross) }

        struct Item {
            let origIdx: Int
            let props: SUILayoutProps
            let mStart: CGFloat
            let mEnd: CGFloat
            let cStart: CGFloat
            let cEnd: CGFloat
            let mainSpec: SUIDimension
            let crossSpec: SUIDimension
            let minMain: CGFloat
            let maxMain: CGFloat
            let minCross: CGFloat
            let maxCross: CGFloat
            let grow: CGFloat
            let shrink: CGFloat
            var basis: CGFloat
            var finalMain: CGFloat
            var finalCross: CGFloat
        }

        var items: [Item] = []
        items.reserveCapacity(m)

        for (origIdx, child) in sorted {
            let p = child.props
            let margin = p.resolvedMargins
            let (mStart, mEnd, cStart, cEnd) = axis == .horizontal
                ? (margin.start, margin.end, margin.top, margin.bottom)
                : (margin.top, margin.bottom, margin.start, margin.end)
            let mainSpec = axis == .horizontal ? p.effectiveWidthSpec() : p.effectiveHeightSpec()
            let crossSpec = axis == .horizontal ? p.effectiveHeightSpec() : p.effectiveWidthSpec()
            let minMain = (axis == .horizontal ? p.minWidth : p.minHeight) ?? 0
            let maxMain = (axis == .horizontal ? p.maxWidth : p.maxHeight) ?? .greatestFiniteMagnitude
            let minCross = (axis == .horizontal ? p.minHeight : p.minWidth) ?? 0
            let maxCross = (axis == .horizontal ? p.maxHeight : p.maxWidth) ?? .greatestFiniteMagnitude
            let effAlign = p.alignSelf ?? align

            var crossConstraint: CGFloat? = nil
            switch crossSpec {
            case .px(let v): crossConstraint = v
            case .percent(let pct):
                if let ic = innerCross { crossConstraint = ic * pct / 100.0 }
            case .fill:
                if let ic = innerCross { crossConstraint = max(0, ic - cStart - cEnd) }
            case .hug:
                if effAlign == .stretch, let ic = innerCross {
                    crossConstraint = max(0, ic - cStart - cEnd)
                }
            }

            let rawBasis: CGFloat
            var measuredCross: CGFloat = 0
            switch mainSpec {
            case .px(let v):
                rawBasis = v
                let s = axis == .horizontal ? child.measure(v, crossConstraint) : child.measure(crossConstraint, v)
                measuredCross = axis == .horizontal ? s.height : s.width
            case .percent(let pct):
                if let im = innerMain {
                    let v = im * pct / 100.0
                    rawBasis = v
                    let s = axis == .horizontal ? child.measure(v, crossConstraint) : child.measure(crossConstraint, v)
                    measuredCross = axis == .horizontal ? s.height : s.width
                } else {
                    let s = axis == .horizontal ? child.measure(nil, crossConstraint) : child.measure(crossConstraint, nil)
                    rawBasis = axis == .horizontal ? s.width : s.height
                    measuredCross = axis == .horizontal ? s.height : s.width
                }
            case .fill:
                rawBasis = 0
                let s = axis == .horizontal ? child.measure(nil, crossConstraint) : child.measure(crossConstraint, nil)
                measuredCross = axis == .horizontal ? s.height : s.width
            case .hug:
                let s = axis == .horizontal ? child.measure(nil, crossConstraint) : child.measure(crossConstraint, nil)
                rawBasis = axis == .horizontal ? s.width : s.height
                measuredCross = axis == .horizontal ? s.height : s.width
            }

            let clampedBasis = min(max(rawBasis, minMain), maxMain)
            let effGrow = (mainSpec == .fill && p.grow == 0) ? 1.0 : p.grow
            // cột: mục cao theo nội dung không co dưới nội dung (CSS `min-height: auto`), trừ khi khai `minHeight`
            var floorMain = minMain
            if axis == .vertical, case .hug = mainSpec, p.minHeight == nil { floorMain = clampedBasis }
            items.append(Item(
                origIdx: origIdx,
                props: p,
                mStart: mStart,
                mEnd: mEnd,
                cStart: cStart,
                cEnd: cEnd,
                mainSpec: mainSpec,
                crossSpec: crossSpec,
                minMain: floorMain,
                maxMain: maxMain,
                minCross: minCross,
                maxCross: maxCross,
                grow: effGrow,
                shrink: p.shrink,
                basis: clampedBasis,
                finalMain: clampedBasis,
                finalCross: measuredCross
            ))
        }

        let totalGap = gap * CGFloat(max(0, m - 1))
        let usedMain = totalGap + items.reduce(CGFloat(0)) { $0 + $1.basis + $1.mStart + $1.mEnd }
        var remaining = (innerMain ?? usedMain) - usedMain

        if innerMain != nil && remaining > 0.0001 {
            var active = items.indices.filter { items[$0].grow > 0 && items[$0].basis < items[$0].maxMain }
            var rem = remaining
            while !active.isEmpty && rem > 0.0001 {
                let totalW = active.reduce(CGFloat(0)) { $0 + items[$1].grow }
                if totalW <= 0 { break }
                var frozeAny = false
                var nextActive: [Int] = []
                for idx in active {
                    let target = items[idx].basis + rem * (items[idx].grow / totalW)
                    if target >= items[idx].maxMain - 0.0001 {
                        items[idx].finalMain = items[idx].maxMain
                        rem -= (items[idx].maxMain - items[idx].basis)
                        frozeAny = true
                    } else {
                        items[idx].finalMain = target
                        nextActive.append(idx)
                    }
                }
                if !frozeAny {
                    rem = 0
                    break
                }
                active = nextActive
            }
            remaining = max(0, rem)
        } else if innerMain != nil && remaining < -0.0001 {
            var deficit = -remaining
            var active = items.indices.filter { items[$0].shrink > 0 && items[$0].basis > items[$0].minMain }
            while !active.isEmpty && deficit > 0.0001 {
                var weighted = active.reduce(CGFloat(0)) { $0 + items[$1].shrink * items[$1].basis }
                let useRawShrink = weighted <= 0.0001
                if useRawShrink {
                    weighted = active.reduce(CGFloat(0)) { $0 + items[$1].shrink }
                }
                if weighted <= 0 { break }
                var frozeAny = false
                var nextActive: [Int] = []
                for idx in active {
                    let w = useRawShrink ? items[idx].shrink : (items[idx].shrink * items[idx].basis)
                    let cut = deficit * (w / weighted)
                    if items[idx].basis - cut <= items[idx].minMain + 0.0001 {
                        items[idx].finalMain = items[idx].minMain
                        deficit -= (items[idx].basis - items[idx].minMain)
                        frozeAny = true
                    } else {
                        items[idx].finalMain = items[idx].basis - cut
                        nextActive.append(idx)
                    }
                }
                if !frozeAny {
                    deficit = 0
                    break
                }
                active = nextActive
            }
            remaining = 0
        }

        // Re-measure cross size with resolved finalMain and compute container cross size.
        var maxMeasuredCross: CGFloat = 0
        for i in items.indices {
            let effAlign = items[i].props.alignSelf ?? align
            // Hàng: con `hug` cao theo nội dung (CSS `height: auto`). Đề xuất chiều cao của cha (thường là một dòng,
            // tính trước khi con bị co hẹp) sẽ cắt chữ thành "…".
            var rowCross = innerCross.map { max(0, $0 - items[i].cStart - items[i].cEnd) }
            if case .hug = items[i].crossSpec { rowCross = nil }
            let measured = axis == .horizontal
                ? sorted[i].element.measure(items[i].finalMain, rowCross)
                : sorted[i].element.measure(innerCross.map { max(0, $0 - items[i].cStart - items[i].cEnd) }, items[i].finalMain)
            var fc = axis == .horizontal ? measured.height : measured.width
            switch items[i].crossSpec {
            case .px(let v): fc = v
            case .percent(let pct):
                if let ic = innerCross { fc = ic * pct / 100.0 }
            case .fill:
                if let ic = innerCross { fc = max(0, ic - items[i].cStart - items[i].cEnd) }
            case .hug:
                if effAlign == .stretch, let ic = innerCross {
                    // hàng `stretch` giãn tới khung nhưng không thấp hơn nội dung
                    let stretched = max(0, ic - items[i].cStart - items[i].cEnd)
                    fc = axis == .horizontal ? max(fc, stretched) : stretched
                }
            }
            fc = min(max(fc, items[i].minCross), items[i].maxCross)
            items[i].finalCross = fc
            maxMeasuredCross = max(maxMeasuredCross, fc + items[i].cStart + items[i].cEnd)
        }

        // `stretch`: mọi mục cao bằng mục cao nhất của hàng, kể cả khi cha không đề xuất chiều cao
        if axis == .horizontal {
            for i in items.indices where (items[i].props.alignSelf ?? align) == .stretch {
                if case .hug = items[i].crossSpec {
                    items[i].finalCross = min(max(maxMeasuredCross - items[i].cStart - items[i].cEnd, items[i].minCross), items[i].maxCross)
                }
            }
        }

        // Hàng không bao giờ thấp hơn nội dung (CSS `height: auto`): cha đề xuất ít hơn (VStack dò 0, một dòng)
        // thì không được cắt chữ. Cột thì chiều ngang đúng bằng đề xuất.
        let resolvedInnerCross = axis == .horizontal ? max(innerCross ?? 0, maxMeasuredCross) : innerCross ?? maxMeasuredCross
        let finalInnerMain: CGFloat = {
            let content = totalGap + items.reduce(CGFloat(0)) { $0 + $1.finalMain + $1.mStart + $1.mEnd }
            guard let im = innerMain else { return content }
            // cột báo đủ chiều cao nội dung dù cha đề xuất ít hơn, để cha không xếp đè phần sau lên
            return axis == .vertical ? max(im, content) : im
        }()

        // Place along main and cross axes.
        let free = max(0, innerMain != nil ? remaining : 0)
        let lead: CGFloat
        let stepGap: CGFloat
        switch justify {
        case .start:
            lead = 0; stepGap = gap
        case .center:
            lead = free / 2.0; stepGap = gap
        case .end:
            lead = free; stepGap = gap
        case .between:
            lead = 0; stepGap = gap + (m > 1 ? free / CGFloat(m - 1) : 0)
        case .around:
            let slot = free / CGFloat(m)
            lead = slot / 2.0; stepGap = gap + slot
        case .evenly:
            let slot = free / CGFloat(m + 1)
            lead = slot; stepGap = gap + slot
        }

        var cursor = padMainStart + lead
        for (pos, item) in items.enumerated() {
            cursor += item.mStart
            let effAlign = item.props.alignSelf ?? align
            let crossPos: CGFloat
            switch effAlign {
            case .start, .stretch:
                crossPos = padCrossStart + item.cStart
            case .center:
                crossPos = padCrossStart + (resolvedInnerCross - item.cStart - item.cEnd - item.finalCross) / 2.0 + item.cStart
            case .end:
                crossPos = padCrossStart + resolvedInnerCross - item.cEnd - item.finalCross
            }
            let rect = axis == .horizontal
                ? CGRect(x: cursor, y: crossPos, width: item.finalMain, height: item.finalCross)
                : CGRect(x: crossPos, y: cursor, width: item.finalCross, height: item.finalMain)
            frames[item.origIdx] = rect
            cursor += item.finalMain + item.mEnd
            if pos + 1 < m {
                cursor += stepGap
            }
        }

        let totalW = axis == .horizontal ? (finalInnerMain + padMain) : (resolvedInnerCross + padCross)
        let totalH = axis == .horizontal ? (resolvedInnerCross + padCross) : (finalInnerMain + padMain)
        return SUILayoutSolution(totalSize: CGSize(width: totalW, height: totalH), frames: frames)
    }
}

public struct SUIFlexLayout: Layout {
    public let axis: Axis
    public let gap: CGFloat
    public let padding: SUIEdgeInsets
    public let align: SUIAlign
    public let justify: SUIJustify

    public init(
        axis: Axis,
        gap: CGFloat = 0,
        padding: SUIEdgeInsets = SUIEdgeInsets(),
        align: SUIAlign = .start,
        justify: SUIJustify = .start
    ) {
        self.axis = axis
        self.gap = gap
        self.padding = padding
        self.align = align
        self.justify = justify
    }

    public func sizeThatFits(
        proposal: ProposedViewSize,
        subviews: Subviews,
        cache: inout ()
    ) -> CGSize {
        let inputs = subviews.map { subview in
            SUILayoutChildInput(props: subview[SUILayoutPropsKey.self]) { w, h in
                subview.sizeThatFits(ProposedViewSize(width: w, height: h))
            }
        }
        let availMain = axis == .horizontal ? proposal.width : proposal.height
        let availCross = axis == .horizontal ? proposal.height : proposal.width
        func size(_ main: CGFloat?) -> CGSize {
            SUILayoutSolver.solve(
                axis: axis,
                availableMain: main,
                availableCross: availCross,
                padding: padding,
                gap: gap,
                align: align,
                justify: justify,
                children: inputs
            ).totalSize
        }
        // Cột của web cao bằng nội dung (`height: auto`): chỉ nhận trọn chiều cao được đề xuất khi có mục giãn hoặc
        // cần chỗ trống để căn; không thì khung cha (`min-height` + `justify-content: center`) không căn được.
        if SUIFlexLayout.hugsContent(axis: axis, justify: justify, children: inputs.map(\.props)) {
            let natural = size(nil)
            if natural.height <= (availMain ?? .infinity) { return natural }
        }
        return size(availMain)
    }

    static func hugsContent(axis: Axis, justify: SUIJustify, children: [SUILayoutProps]) -> Bool {
        axis == .vertical && justify == .start && !children.contains { p in
            if p.grow > 0 { return true }
            switch p.effectiveHeightSpec() {
            case .percent, .fill: return true
            default: return false
            }
        }
    }

    public func placeSubviews(
        in bounds: CGRect,
        proposal: ProposedViewSize,
        subviews: Subviews,
        cache: inout ()
    ) {
        let inputs = subviews.map { subview in
            SUILayoutChildInput(props: subview[SUILayoutPropsKey.self]) { w, h in
                subview.sizeThatFits(ProposedViewSize(width: w, height: h))
            }
        }
        let availMain = axis == .horizontal ? bounds.width : bounds.height
        let availCross = axis == .horizontal ? bounds.height : bounds.width
        let sol = SUILayoutSolver.solve(
            axis: axis,
            availableMain: availMain,
            availableCross: availCross,
            padding: padding,
            gap: gap,
            align: align,
            justify: justify,
            children: inputs
        )
        for (idx, subview) in subviews.enumerated() {
            let f = sol.frames[idx]
            let p = subview[SUILayoutPropsKey.self]
            if p.hidden {
                subview.place(at: bounds.origin, proposal: ProposedViewSize(width: 0, height: 0))
            } else {
                subview.place(
                    at: CGPoint(x: bounds.minX + f.minX, y: bounds.minY + f.minY),
                    proposal: ProposedViewSize(width: f.width, height: f.height)
                )
            }
        }
    }
}
