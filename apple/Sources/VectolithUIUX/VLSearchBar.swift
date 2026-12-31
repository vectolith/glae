import SwiftUI

/// Glass search field with a magnifier, a 44pt clear control and a cancel action while editing.
public struct VLSearchBar: View {
    @Environment(\.vlTheme) private var theme
    private let placeholder: String
    @Binding private var text: String
    private let onSubmit: (() -> Void)?
    private let onCancel: (() -> Void)?
    @FocusState private var focused: Bool

    public init(
        text: Binding<String>,
        _ placeholder: String = "Search",
        onSubmit: (() -> Void)? = nil,
        onCancel: (() -> Void)? = nil
    ) {
        self.placeholder = placeholder
        self._text = text
        self.onSubmit = onSubmit
        self.onCancel = onCancel
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VLGlassSurface(.pill, interactive: true) {
                HStack(spacing: VLSpace.s2) {
                    Image(systemName: "magnifyingglass")
                        .font(.system(size: 14, weight: .medium))
                        .foregroundStyle(focused ? theme.ink : theme.inkMuted)
                        .accessibilityHidden(true)
                    TextField("", text: $text, prompt: Text(placeholder).foregroundStyle(theme.inkMuted))
                        .font(.system(size: 14))
                        .foregroundStyle(theme.ink)
                        .focused($focused)
                        .submitLabel(.search)
                        .onSubmit { onSubmit?() }
                        .accessibilityLabel(placeholder)
                    if !text.isEmpty {
                        Button { text = "" } label: {
                            Image(systemName: "xmark.circle.fill")
                                .font(.system(size: 15))
                                .foregroundStyle(theme.inkMuted)
                                .frame(width: 44, height: 44)
                                .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Clear search")
                    }
                }
                .padding(.leading, 14)
                .padding(.trailing, text.isEmpty ? 14 : 0)
                .frame(minHeight: 44)
            }
            .overlay {
                if focused {
                    Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-VLFocus.offset)
                }
            }
            .frame(minHeight: 44)

            if focused || !text.isEmpty {
                Button("Cancel") {
                    text = ""
                    focused = false
                    onCancel?()
                }
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
                .frame(minHeight: 44)
                .buttonStyle(.plain)
                .accessibilityLabel("Cancel search")
            }
        }
        .animation(.easeOut(duration: VLMotion.fast), value: focused)
    }
}
