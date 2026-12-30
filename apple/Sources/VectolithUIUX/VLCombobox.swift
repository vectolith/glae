import SwiftUI

/// Editable combo box: a glass input that filters a glass list of suggestions as you type.
public struct VLCombobox: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    @Binding private var text: String
    private let options: [String]
    private let placeholder: String
    private let onSelect: (String) -> Void
    @State private var open = false
    @FocusState private var focused: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ label: String,
        text: Binding<String>,
        options: [String],
        placeholder: String = "Search…",
        onSelect: @escaping (String) -> Void = { _ in }
    ) {
        self.label = label
        self._text = text
        self.options = options
        self.placeholder = placeholder
        self.onSelect = onSelect
    }

    private var filtered: [String] {
        let query = text.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if query.isEmpty { return options }
        return options.filter { $0.lowercased().contains(query) }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Text(label)
                .font(.system(size: captionSize, weight: .medium))
                .foregroundStyle(theme.inkMuted)
            HStack(spacing: VLSpace.s2) {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: VLIcon.medium))
                    .foregroundStyle(theme.inkMuted)
                TextField("", text: $text, prompt: Text(placeholder).foregroundStyle(theme.inkMuted))
                    .focused($focused)
                    .font(.system(size: bodySize))
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .accessibilityLabel(label)
                    .accessibilityHint("Type to filter \(options.count) options")
                    .onChange(of: focused) { _, isFocused in
                        if isFocused { open = true }
                    }
                    .onChange(of: text) { _, _ in open = true }
                Button {
                    open.toggle()
                } label: {
                    Image(systemName: open ? "chevron.up" : "chevron.down")
                        .font(.system(size: VLIcon.small, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel(open ? "Hide options" : "Show options")
            }
            .padding(.leading, VLSpace.s4)
            .padding(.trailing, VLSpace.s1)
            .frame(minHeight: 48)
            .background { VLGlassSurface(.pill, interactive: focused) { Color.clear } }
            .overlay {
                Capsule().strokeBorder(focused ? theme.accent : theme.glassEdge, lineWidth: focused ? VLStroke.underline : VLStroke.hairline)
            }
            if open {
                let matches = filtered
                VStack(alignment: .leading, spacing: 0) {
                    if matches.isEmpty {
                        Text("No matches")
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                            .padding(.horizontal, VLSpace.s4)
                            .frame(minHeight: 44)
                    } else {
                        ForEach(matches.prefix(6), id: \.self) { option in
                            Button {
                                text = option
                                onSelect(option)
                                open = false
                            } label: {
                                HStack {
                                    Text(option)
                                        .font(.system(size: bodySize))
                                        .foregroundStyle(theme.ink)
                                    Spacer()
                                    if option == text {
                                        Image(systemName: "checkmark")
                                            .font(.system(size: VLIcon.small, weight: .semibold))
                                            .foregroundStyle(theme.inkMuted)
                                    }
                                }
                                .padding(.horizontal, VLSpace.s4)
                                .frame(minHeight: 44)
                                .contentShape(Rectangle())
                            }
                            .buttonStyle(VLPressableStyle())
                        }
                    }
                }
                .padding(.vertical, VLSpace.s1)
                .background { VLGlassSurface(.surface) { Color.clear } }
                .transition(.opacity)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
