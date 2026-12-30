import SwiftUI

/// Inline upgrade banner with a short pitch, an upgrade button and a dismiss control.
public struct VLPaywallBanner: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var dismissed = false
    private let message: String
    private let detail: String
    private let action: String
    private let onUpgrade: (() -> Void)?
    private let onDismiss: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        message: String = "Unlock every GLÆ component",
        detail: String = "One licence, both platforms, all themes.",
        action: String = "Upgrade",
        onUpgrade: (() -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.message = message
        self.detail = detail
        self.action = action
        self.onUpgrade = onUpgrade
        self.onDismiss = onDismiss
    }

    public var body: some View {
        if dismissed {
            Button {
                dismissed = false
            } label: {
                Text("Show banner")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .padding(.horizontal, VLSpace.s3)
                    .background(theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .accessibilityLabel("Show upgrade banner")
        } else {
            VLGlassSurface(.surface) {
                HStack(alignment: .center, spacing: VLSpace.s3) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(message)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(detail)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Spacer()
                    Button {
                        onUpgrade?()
                    } label: {
                        Text(action)
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(action)
                    Button {
                        onDismiss?()
                        withAnimation { dismissed = true }
                    } label: {
                        Image(systemName: "xmark")
                            .frame(minWidth: 44, minHeight: 44)
                            .foregroundStyle(theme.inkMuted)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Dismiss banner")
                }
                .padding(VLSpace.s3)
            }
            .opacity(isEnabled ? 1 : VLOpacity.disabled)
        }
    }
}
