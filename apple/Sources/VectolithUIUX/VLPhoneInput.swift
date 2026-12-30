import SwiftUI

/// Phone number field with a country dial-code chip, formatted input and an error state.
public struct VLPhoneInput: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    @Binding private var text: String
    private let countryCode: String
    private let error: String?
    @FocusState private var focused: Bool
    private let onCodeTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ label: String,
        text: Binding<String>,
        countryCode: String = "+1",
        error: String? = nil,
        onCodeTap: (() -> Void)? = nil
    ) {
        self.label = label
        self._text = text
        self.countryCode = countryCode
        self.error = error
        self.onCodeTap = onCodeTap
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
            HStack(spacing: 0) {
                Button {
                    onCodeTap?()
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        Text(countryCode)
                            .font(.system(size: bodySize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.ink)
                        Image(systemName: "chevron.down")
                            .font(.system(size: VLIcon.small, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minWidth: 60, minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(onCodeTap == nil)
                .accessibilityLabel("Country code \(countryCode)")
                .accessibilityHint("Change country code")
                Rectangle()
                    .fill(theme.line)
                    .frame(width: VLStroke.hairline, height: 24)
                Image(systemName: "phone")
                    .font(.system(size: VLIcon.medium))
                    .foregroundStyle(theme.inkMuted)
                    .padding(.leading, VLSpace.s3)
                TextField("", text: $text, prompt: Text("Phone number").foregroundStyle(theme.inkMuted))
                    #if os(iOS)
                    .keyboardType(.phonePad)
                    .textContentType(.telephoneNumber)
                    #endif
                    .focused($focused)
                    .font(.system(size: bodySize))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .padding(.leading, VLSpace.s2)
                    .padding(.trailing, VLSpace.s4)
                    .accessibilityLabel(label)
                    .accessibilityHint("Digits only")
            }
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
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
