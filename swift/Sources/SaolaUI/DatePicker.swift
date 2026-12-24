import SwiftUI
import SaolaNative

/// value: date = `yyyy-MM-dd`, time = `HH:mm` (như input gốc của web). Rỗng thì hiện hôm nay/bây giờ, chưa phát gì.
public struct SUIDatePicker: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let value: String
    public let mode: String
    public let label: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (String) -> Void

    public init(value: String = "", mode: String = "date", label: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (String) -> Void = { _ in }) {
        self.value = value
        self.mode = mode
        self.label = label
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
    }

    @ObservedObject private var app = SaolaAppState.shared

    /// Chữ của bộ chọn theo ngôn ngữ app (`SaolaApp.i18n`); app chưa nạp cấu hình ngôn ngữ thì theo máy.
    private var appLocale: Locale {
        let tag = app.localeRevision > 0 ? SaolaApp.i18n.locale : ""
        return tag.isEmpty ? .current : Locale(identifier: tag)
    }

    private var formatter: DateFormatter {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = mode == "time" ? "HH:mm" : "yyyy-MM-dd"
        return f
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let f = formatter
        VStack(alignment: .leading, spacing: 4) {
            if !label.isEmpty {
                Text(label).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.onSurfaceVariant)
            }
            DatePicker(label, selection: Binding(get: { f.date(from: value) ?? Date() }, set: { onChange(f.string(from: $0)) }), displayedComponents: mode == "time" ? .hourAndMinute : .date)
                .labelsHidden()
                .tint(colors.primary)
                .environment(\.locale, appLocale)
                .disabled(disabled)
        }
        .opacity(disabled ? 0.38 : 1)
        .suiLayout(layout)
    }
}
