import SwiftUI

/// Error state: warning icon, title, muted message and a glass retry action with loading state.
public struct VLErrorState: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let message: String
    private let retryTitle: String
    private let loading: Bool
    private let onRetry: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ title: String,
        message: String = "Something went wrong.",
        retryTitle: String = "Try again",
        loading: Bool = false,
        onRetry: (() -> Void)? = nil
    ) {
        self.title = title
        self.message = message
        self.retryTitle = retryTitle
        self.loading = loading
        self.onRetry = onRetry
    }

    public var body: some View {
        VStack(spacing: VLSpace.s3) {
            ZStack {
                Circle()
                    .fill(theme.surfaceRaised)
                    .frame(width: 56, height: 56)
                    .overlay { Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
                Image(systemName: "exclamationmark.triangle")
                    .font(.system(size: VLIcon.xlarge))
                    .foregroundStyle(theme.danger)
            }
            .accessibilityHidden(true)
            Text(title)
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(theme.ink)
                .multilineTextAlignment(.center)
            Text(message)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
                .multilineTextAlignment(.center)
            if let onRetry {
                Button(action: onRetry) {
                    Text(loading ? "Retrying…" : retryTitle)
                        .font(.system(size: VLTypography.body, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s4)
                        .frame(minHeight: 44)
                        .background(theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(loading || !isEnabled)
                .opacity(loading ? VLOpacity.disabled : 1)
                .accessibilityLabel(loading ? "Retrying" : retryTitle)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(VLSpace.s6)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
