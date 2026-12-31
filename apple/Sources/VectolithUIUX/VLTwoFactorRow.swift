import SwiftUI

/// Two-factor authentication row with method, status pill and a manage button.
public struct VLTwoFactorRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var (isEnabled && enabled)
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var on: Bool
    private let enabled: Bool
    private let method: String
    private let detail: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        method: String = "Authenticator app",
        detail: String = "6-digit codes every 30s",
        enabled: Bool = true,
        enabledInitially: Bool = true,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.method = method
        self.detail = detail
        self.enabled = enabled
        self.onToggle = onToggle
        self._on = State(initialValue: enabledInitially)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                VLIconView(on ? .shield : .lockOpen, size: VLIcon.medium, tint: theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: VLSpace.s2) {
                    Text(method)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(on ? "On" : "Off")
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(on ? theme.onAccent : theme.inkMuted)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 2)
                        .background(on ? theme.accent : theme.surfaceRaised, in: Capsule())
                }
                Text(detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { on.toggle() }
                onToggle?(on)
            } label: {
                Text(on ? "Manage" : "Enable")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!(isEnabled && enabled))
            .accessibilityLabel(on ? "Manage \(method)" : "Enable \(method)")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity((isEnabled && enabled) ? 1 : VLOpacity.disabled)
    }
}
