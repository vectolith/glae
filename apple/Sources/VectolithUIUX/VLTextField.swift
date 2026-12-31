import SwiftUI

/// Floating composer capsule the size of a search bar: glass surface, attachment button, input, send button.
public struct VLTextField: View {
    @Environment(\.vlTheme) private var theme
    private let placeholder: String
    @Binding private var text: String
    private let onAttach: (() -> Void)?
    private let onSend: (() -> Void)?

    public init(
        _ placeholder: String,
        text: Binding<String>,
        onAttach: (() -> Void)? = nil,
        onSend: (() -> Void)? = nil
    ) {
        self.placeholder = placeholder
        self._text = text
        self.onAttach = onAttach
        self.onSend = onSend
    }

    public var body: some View {
        VLGlassSurface(.pill, interactive: true) {
            HStack(spacing: 10) {
                Button { onAttach?() } label: {
                    VLIconView(.add, size: 15, weight: .medium, tint: theme.inkMuted)
                        .frame(width: 44, height: 44)
                        .background(theme.ink.opacity(0.08))
                        .clipShape(Circle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Attach file")

                TextField("", text: $text, prompt: Text(placeholder).foregroundStyle(theme.inkMuted))
                    .font(.system(size: 14))
                    .foregroundStyle(theme.ink)
                    .frame(maxWidth: .infinity, alignment: .leading)

                Button { onSend?() } label: {
                    VLIconView(.arrowUp, size: 14, weight: .semibold, tint: theme.onAccent)
                        .frame(width: 44, height: 44)
                        .background(theme.accent)
                        .clipShape(Circle())
                }
                .buttonStyle(.plain)
                .opacity(text.trimmingCharacters(in: .whitespaces).isEmpty ? 0.5 : 1)
                .accessibilityLabel("Send")
                .disabled(text.trimmingCharacters(in: .whitespaces).isEmpty)
            }
            .padding(.horizontal, 6)
            .padding(.vertical, 6)
        }
        .frame(minHeight: 48)
    }
}
