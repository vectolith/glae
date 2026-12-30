import SwiftUI

/// API key row with label, masked prefix, created and last-used notes and a revoke action.
public struct VLApiKeyRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revoked = false
    private let label: String
    private let prefix: String
    private let detail: String
    private let onRevoke: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "Live key",
        prefix: String = "gl_live_9f2c…a41",
        detail: String = "Created 12 Dec · Last used 2 days ago",
        onRevoke: (() -> Void)? = nil
    ) {
        self.label = label
        self.prefix = prefix
        self.detail = detail
        self.onRevoke = onRevoke
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                VLIconView(revoked ? .lock : .key, size: VLIcon.medium, tint: revoked ? theme.inkMuted : theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: VLSpace.s2) {
                    Text(label)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(revoked ? theme.inkMuted : theme.ink)
                    Text(revoked ? "Revoked" : "Active")
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(revoked ? theme.danger : theme.onAccent)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 2)
                        .background(revoked ? theme.surfaceRaised : theme.accent, in: Capsule())
                }
                Text(prefix)
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.inkBody)
                Text(revoked ? "This key can no longer be used" : detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { revoked = true }
                onRevoke?()
            } label: {
                Text(revoked ? "Revoked" : "Revoke")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(revoked ? theme.inkMuted : theme.danger)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled || revoked)
            .accessibilityLabel(revoked ? "\(label) revoked" : "Revoke \(label)")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
