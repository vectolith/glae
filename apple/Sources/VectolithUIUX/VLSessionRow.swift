import SwiftUI

/// Active session row with a device icon, browser and device, location and sign-out action.
public struct VLSessionRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var signedOut = false
    private let device: String
    private let detail: String
    private let current: Bool
    private let onSignOut: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        device: String = "Chrome on iPhone",
        detail: String = "Jacksonville · Active now",
        current: Bool = true,
        onSignOut: (() -> Void)? = nil
    ) {
        self.device = device
        self.detail = detail
        self.current = current
        self.onSignOut = onSignOut
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                VLIconView(.smartphone, size: VLIcon.medium, tint: signedOut ? theme.inkMuted : theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: VLSpace.s2) {
                    Text(device)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(signedOut ? theme.inkMuted : theme.ink)
                    if current && !signedOut {
                        Text("This device")
                            .font(.system(size: captionSize - 1, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .padding(.horizontal, VLSpace.s2)
                            .padding(.vertical, 2)
                            .background(theme.accent, in: Capsule())
                    }
                }
                Text(signedOut ? "Signed out" : detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(signedOut ? theme.inkMuted : theme.inkMuted)
            }
            Spacer()
            if !current {
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { signedOut = true }
                    onSignOut?()
                } label: {
                    Text(signedOut ? "Signed out" : "Sign out")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(signedOut ? theme.inkMuted : theme.danger)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || signedOut)
                .accessibilityLabel(signedOut ? "\(device) signed out" : "Sign out \(device)")
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
