import SwiftUI

/// Secure password field with a reveal toggle, optional hint or error and a 44pt touch target.
public struct VLPasswordField: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    @Binding private var text: String
    private let placeholder: String
    private let hint: String?
    private let error: String?
    @State private var revealed = false
    @FocusState private var focused: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ label: String,
        text: Binding<String>,
        placeholder: String = "Password",
        hint: String? = nil,
        error: String? = nil
    ) {
        self.label = label
        self._text = text
        self.placeholder = placeholder
        self.hint = hint
        self.error = error
    }

    private var edgeColor: Color {
        if error != nil { return theme.danger }
        return focused ? theme.accent : theme.glassEdge
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Text(label)
                .font(.system(size: captionSize, weight: .medium))
                .foregroundStyle(theme.inkMuted)
            HStack(spacing: VLSpace.s2) {
                Image(systemName: "lock")
                    .font(.system(size: VLIcon.medium))
                    .foregroundStyle(theme.inkMuted)
                Group {
                    if revealed {
                        TextField("", text: $text, prompt: Text(placeholder).foregroundStyle(theme.inkMuted))
                    } else {
                        SecureField("", text: $text, prompt: Text(placeholder).foregroundStyle(theme.inkMuted))
                    }
                }
                #if os(iOS)
                .textContentType(.password)
                .textInputAutocapitalization(.never)
                #endif
                .autocorrectionDisabled()
                .focused($focused)
                .font(.system(size: bodySize))
                .foregroundStyle(theme.ink)
                .frame(minHeight: 44)
                .accessibilityLabel(label)
                .accessibilityHint(hint ?? "")
                Button {
                    revealed.toggle()
                } label: {
                    Image(systemName: revealed ? "eye.slash" : "eye")
                        .font(.system(size: VLIcon.medium))
                        .foregroundStyle(revealed ? theme.ink : theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel(revealed ? "Hide \(label)" : "Show \(label)")
                .accessibilityValue(revealed ? "Shown" : "Hidden")
            }
            .padding(.leading, VLSpace.s4)
            .padding(.trailing, VLSpace.s1)
            .frame(minHeight: 48)
            .background {
                VLGlassSurface(.pill, interactive: focused) { Color.clear }
            }
            .overlay {
                Capsule().strokeBorder(edgeColor, lineWidth: error != nil || focused ? VLStroke.underline : VLStroke.hairline)
            }
            if let error {
                Text(error)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.danger)
                    .accessibilityLabel("Error: \(error)")
            } else if let hint {
                Text(hint)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
