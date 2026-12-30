import SwiftUI

/// Promo code field with an apply button and idle, loading, applied and invalid states.
public struct VLCouponField: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    public enum Status { case idle, loading, applied, invalid }
    @Binding private var code: String
    private let status: Status
    private let message: String?
    private let onApply: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        code: Binding<String>,
        status: Status = .idle,
        message: String? = nil,
        onApply: (() -> Void)? = nil
    ) {
        self._code = code
        self.status = status
        self.message = message
        self.onApply = onApply
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                VLGlassSurface(.pill) {
                    TextField("Promo code", text: $code)
                        .textFieldStyle(.plain)
                        .textInputAutocapitalization(.characters)
                        .autocorrectionDisabled()
                        .font(.system(size: bodySize))
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s4)
                        .frame(minHeight: 44)
                        .accessibilityLabel("Promo code")
                }
                Button { onApply?() } label: {
                    Text(status == .loading ? "Applying…" : "Apply")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s4)
                        .frame(minHeight: 44)
                        .background(theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || status == .loading || code.trimmingCharacters(in: .whitespaces).isEmpty)
                .accessibilityLabel("Apply promo code")
            }
            if let message {
                HStack(spacing: VLSpace.s1) {
                    Image(systemName: status == .invalid ? "exclamationmark.circle" : (status == .applied ? "checkmark.circle" : "info.circle"))
                        .font(.system(size: 11, weight: .semibold))
                        .foregroundStyle(status == .invalid ? theme.danger : (status == .applied ? theme.accent : theme.inkMuted))
                        .accessibilityHidden(true)
                    Text(message)
                        .font(.system(size: captionSize))
                        .foregroundStyle(status == .invalid ? theme.danger : (status == .applied ? theme.ink : theme.inkMuted))
                }
                .accessibilityElement(children: .combine)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
