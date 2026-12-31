import SwiftUI

/// Chat composer: glass pill input with a placeholder on the left and a round send button on the right.
public struct VLComposer: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var text: String
    private let placeholder: String
    private let sending: Bool
    private let onSend: () -> Void

    public init(text: Binding<String>, placeholder: String = "Message", sending: Bool = false, onSend: @escaping () -> Void) {
        self._text = text
        self.placeholder = placeholder
        self.sending = sending
        self.onSend = onSend
    }

    private var canSend: Bool { !text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && !sending }

    public var body: some View {
        VLGlassSurface(.pill, interactive: true) {
            HStack(spacing: VLSpace.s2) {
                TextField("", text: $text, prompt: Text(placeholder).foregroundStyle(theme.inkMuted))
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(theme.ink)
                    .textFieldStyle(.plain)
                Button(action: onSend) {
                    VLIconView(.arrowUp, size: VLIcon.medium, weight: .bold, tint: theme.onAccent)
                        .frame(width: 34, height: 34)
                        .background(theme.accent, in: Circle())
                        .frame(width: 44, height: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .disabled(!canSend)
                .opacity(canSend ? 1 : VLOpacity.disabled)
                .accessibilityLabel("Send")
            }
            .padding(.leading, VLSpace.s4)
            .padding(.trailing, VLSpace.s1)
            .frame(minHeight: 48)
        }
    }
}
