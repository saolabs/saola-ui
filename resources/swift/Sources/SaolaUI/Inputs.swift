import SwiftUI

public struct SUISearchField: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text = ""

    public let placeholder: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onInput: (String) -> Void
    public let onSubmit: (String) -> Void

    public init(placeholder: String = "Tìm kiếm", disabled: Bool = false, layout: SUILayoutProps = .default, onInput: @escaping (String) -> Void = { _ in }, onSubmit: @escaping (String) -> Void = { _ in }) {
        self.placeholder = placeholder
        self.disabled = disabled
        self.layout = layout
        self.onInput = onInput
        self.onSubmit = onSubmit
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 8) {
            SUIIcon(name: "search", size: 20, color: "inherit").foregroundStyle(colors.onSurfaceVariant)
            TextField(placeholder, text: $text)
                .textFieldStyle(.plain)
                .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
                .foregroundStyle(colors.onSurface)
                .submitLabel(.search)
                .onSubmit { onSubmit(text.trimmingCharacters(in: .whitespaces)) }
                .onChange(of: text) { _, v in onInput(v) }
                .disabled(disabled)
        }
        .padding(.horizontal, 12)
        .frame(height: 44)
        .background(colors.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 12))
        .suiLayout(layout)
    }
}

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

public struct SUICheckbox: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let checked: Bool
    public let label: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (Bool) -> Void

    public init(checked: Bool = false, label: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (Bool) -> Void = { _ in }) {
        self.checked = checked
        self.label = label
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        SUIToggleRow(label: label, disabled: disabled, trait: checked ? .isSelected : [], action: { onChange(!checked) }) {
            ZStack {
                RoundedRectangle(cornerRadius: 3).fill(checked ? colors.primary : Color.clear)
                RoundedRectangle(cornerRadius: 3).strokeBorder(checked ? colors.primary : colors.onSurfaceVariant, lineWidth: 2)
                if checked { SUIIcon(name: "check", size: 14, color: "inherit", weight: 3).foregroundStyle(colors.onPrimary) }
            }
            .frame(width: 18, height: 18)
        }
        .suiLayout(layout)
    }
}

public struct SUISwitch: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let checked: Bool
    public let label: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (Bool) -> Void

    public init(checked: Bool = false, label: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (Bool) -> Void = { _ in }) {
        self.checked = checked
        self.label = label
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        SUIToggleRow(label: label, disabled: disabled, trait: checked ? .isSelected : [], action: { onChange(!checked) }) {
            ZStack(alignment: checked ? .trailing : .leading) {
                Capsule().fill(checked ? colors.primary : colors.surfaceContainerHighest)
                Capsule().strokeBorder(checked ? colors.primary : colors.outline, lineWidth: 2)
                Circle().fill(checked ? colors.onPrimary : colors.outline)
                    .frame(width: checked ? 24 : 16, height: checked ? 24 : 16)
                    .padding(.horizontal, checked ? 4 : 6)
            }
            .frame(width: 52, height: 32)
            .animation(.easeOut(duration: 0.2), value: checked)
        }
        .suiLayout(layout)
    }
}

public struct SUIRadio: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let checked: Bool
    public let label: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onSelect: () -> Void

    public init(checked: Bool = false, label: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onSelect: @escaping () -> Void = {}) {
        self.checked = checked
        self.label = label
        self.disabled = disabled
        self.layout = layout
        self.onSelect = onSelect
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        SUIToggleRow(label: label, disabled: disabled, trait: checked ? .isSelected : [], action: { if !checked { onSelect() } }) {
            ZStack {
                Circle().strokeBorder(checked ? colors.primary : colors.onSurfaceVariant, lineWidth: 2)
                if checked { Circle().fill(colors.primary).frame(width: 10, height: 10) }
            }
            .frame(width: 20, height: 20)
        }
        .suiLayout(layout)
    }
}

public struct SUITextField: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    @State private var text: String
    @FocusState private var focused: Bool

    public let value: String
    public let label: String
    public let placeholder: String
    public let type: String
    public let multiline: Bool
    public let rows: Double
    public let error: String
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onInput: (String) -> Void
    public let onSubmit: (String) -> Void

    public init(value: String = "", label: String = "", placeholder: String = "", type: String = "text", multiline: Bool = false, rows: Double = 3, error: String = "", disabled: Bool = false, layout: SUILayoutProps = .default, onInput: @escaping (String) -> Void = { _ in }, onSubmit: @escaping (String) -> Void = { _ in }) {
        self._text = State(initialValue: value)
        self.value = value
        self.label = label
        self.placeholder = placeholder
        self.type = type
        self.multiline = multiline
        self.rows = rows
        self.error = error
        self.disabled = disabled
        self.layout = layout
        self.onInput = onInput
        self.onSubmit = onSubmit
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        let accent = !error.isEmpty ? colors.error : focused ? colors.primary : colors.onSurfaceVariant
        VStack(alignment: .leading, spacing: 4) {
            if !label.isEmpty {
                Text(label).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(error.isEmpty ? colors.onSurfaceVariant : colors.error)
            }
            Group {
                if multiline {
                    TextField(placeholder, text: $text, axis: .vertical).lineLimit(max(1, Int(rows))...)
                } else if type == "password" {
                    SecureField(placeholder, text: $text)
                } else {
                    TextField(placeholder, text: $text)
                }
            }
            .textFieldStyle(.plain)
            .font(SUIFont.font(size: 16, weight: 400, scale: theme.fontScale))
            .foregroundStyle(colors.onSurface)
            .focused($focused)
            .disabled(disabled)
            .onSubmit { onSubmit(text) }
            .onChange(of: text) { _, v in onInput(v) }
            .onChange(of: value) { _, v in if v != text { text = v } }
            #if os(iOS)
            .keyboardType(type == "email" ? .emailAddress : type == "number" ? .decimalPad : type == "tel" ? .phonePad : type == "url" ? .URL : .default)
            .textInputAutocapitalization(type == "text" ? .sentences : .never)
            #endif
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .frame(minHeight: 48, alignment: .leading)
            .background(colors.surfaceContainerHighest, in: UnevenRoundedRectangle(topLeadingRadius: 4, topTrailingRadius: 4))
            .overlay(alignment: .bottom) { Rectangle().fill(accent).frame(height: focused ? 2 : 1) }
            if !error.isEmpty {
                Text(error).font(SUIFont.font(size: 12, weight: 400, scale: theme.fontScale)).foregroundStyle(colors.error)
            }
        }
        .opacity(disabled ? 0.38 : 1)
        .suiLayout(layout)
    }
}

public struct SUISlider: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let value: Double
    public let min: Double
    public let max: Double
    public let step: Double
    public let disabled: Bool
    public let layout: SUILayoutProps
    public let onChange: (Double) -> Void

    public init(value: Double = 0, min: Double = 0, max: Double = 100, step: Double = 1, disabled: Bool = false, layout: SUILayoutProps = .default, onChange: @escaping (Double) -> Void = { _ in }) {
        self.value = value
        self.min = min
        self.max = max
        self.step = step
        self.disabled = disabled
        self.layout = layout
        self.onChange = onChange
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Slider(value: Binding(get: { value }, set: { onChange($0) }), in: min...Swift.max(min + step, max), step: step)
            .tint(colors.primary)
            .disabled(disabled)
            .frame(minHeight: 48)
            .suiLayout(layout)
    }
}

public struct SUISegment<Content: View>: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let layout: SUILayoutProps
    private let content: () -> Content

    public init(layout: SUILayoutProps = .default, @ViewBuilder content: @escaping () -> Content) {
        self.layout = layout
        self.content = content
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        HStack(spacing: 4) { content() }
            .padding(4)
            .frame(maxWidth: .infinity)
            .frame(height: 40)
            .background(colors.surfaceContainerHigh, in: Capsule())
            .suiLayout(layout)
    }
}

public struct SUISegmentItem: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme
    public let label: String
    public let icon: String
    public let selected: Bool
    public let layout: SUILayoutProps
    public let onClick: () -> Void

    public init(label: String, icon: String = "", selected: Bool = false, layout: SUILayoutProps = .default, onClick: @escaping () -> Void = {}) {
        self.label = label
        self.icon = icon
        self.selected = selected
        self.layout = layout
        self.onClick = onClick
    }

    public var body: some View {
        let colors = theme.colors(systemScheme: systemScheme)
        Button(action: onClick) {
            HStack(spacing: 6) {
                if !icon.isEmpty { SUIIcon(name: icon, size: 18, color: "inherit") }
                Text(label).font(SUIFont.font(size: 14, weight: 500, scale: theme.fontScale)).lineLimit(1)
            }
            .padding(.horizontal, 4)
            .foregroundStyle(selected ? colors.onSurface : colors.onSurfaceVariant)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Capsule().fill(selected ? colors.surface : Color.clear).shadow(color: selected ? .black.opacity(0.12) : .clear, radius: 2, y: 1))
            .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(selected ? .isSelected : [])
        .suiLayout(layout)
    }
}
