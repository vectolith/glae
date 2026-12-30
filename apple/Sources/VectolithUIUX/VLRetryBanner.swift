import SwiftUI

/// Inline retry banner with tone icon, message, retry action and optional dismiss button.
public struct VLRetryBanner: View {
    @Environment(\.vlTheme) private var theme
    public enum Tone { case warning, error, info }
    private let message: String
    private let tone: Tone
    private let retrying: Bool
    private let onRetry: () -> Void
    private let onDismiss: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ message: String,
        tone: Tone = .warning,
        retrying: Bool = false,
        onRetry: @escaping () -> Void = {},
        onDismiss: (() -> Void)? = nil
    ) {
        self.message = message
        self.tone = tone
        self.retrying = retrying
        self.onRetry = onRetry
        self.onDismiss = onDismiss
    }

    private var symbol: String {
        switch tone {
        case .warning, .error: return "exclamationmark.triangle"
        case .info: return "info.circle"
        }
    }

    private var iconTone: Color { tone == .error ? theme.danger : theme.inkMuted }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            Image(systemName: symbol)
                .font(.system(size: VLIcon.medium))
                .foregroundStyle(iconTone)
                .accessibilityHidden(true)
            Text(message)
                .font(.system(size: bodySize))
                .foregroundStyle(theme.ink)
                .lineLimit(2)
                .frame(maxWidth: .infinity, alignment: .leading)
            Button(action: onRetry) {
                Text(retrying ? "Retrying…" : "Retry")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.onAccent)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(theme.accent, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(retrying)
            .opacity(retrying ? VLOpacity.disabled : 1)
            .accessibilityLabel(retrying ? "Retrying" : "Retry")
            if let onDismiss {
                Button(action: onDismiss) {
                    Image(systemName: "xmark")
                        .font(.system(size: VLIcon.small, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel("Dismiss")
            }
        }
        .padding(.leading, VLSpace.s4)
        .padding(.trailing, onDismiss != nil ? VLSpace.s1 : VLSpace.s3)
        .padding(.vertical, VLSpace.s1)
        .frame(minHeight: 56)
        .background { VLGlassSurface(.surface) { Color.clear } }
    }
}
