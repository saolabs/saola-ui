import SwiftUI
import SaolaNative

struct SUISwipeCloseKey: EnvironmentKey {
    static let defaultValue: () -> Void = {}
}

extension EnvironmentValues {
    var suiSwipeClose: () -> Void {
        get { self[SUISwipeCloseKey.self] }
        set { self[SUISwipeCloseKey.self] = newValue }
    }
}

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
