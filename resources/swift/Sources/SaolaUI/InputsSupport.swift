import SwiftUI
import SaolaNative

/// Checkbox / Switch / Radio dùng chung: vẽ theo prop (controlled), bấm thì báo giá trị mới.
struct SUIToggleRow<Mark: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    let label: String
    let disabled: Bool
    let trait: AccessibilityTraits
    let action: () -> Void
    @ViewBuilder let mark: () -> Mark

    var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: { if !disabled { action() } }) {
            HStack(spacing: 12) {
                mark()
                if !label.isEmpty {
                    Text(label).font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurface)
                }
            }
            .frame(minHeight: 48)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? 0.38 : 1)
        .accessibilityAddTraits(trait)
    }
}

// Select: Menu của hệ thống, các SelectOption là nút trong menu. Nhãn đang chọn lấy qua preference từ một bản ẩn của nội dung
// (nội dung menu chỉ dựng khi mở).
struct SUISelectLabelKey: PreferenceKey {
    static let defaultValue: String? = nil
    static func reduce(value: inout String?, nextValue: () -> String?) { value = value ?? nextValue() }
}

struct SUISelectChangeKey: EnvironmentKey {
    static let defaultValue: (String) -> Void = { _ in }
}

extension EnvironmentValues {
    var suiSelectChange: (String) -> Void {
        get { self[SUISelectChangeKey.self] }
        set { self[SUISelectChangeKey.self] = newValue }
    }
}
