import SwiftUI

/// System message row: centered notice with an icon and an optional action for thread events.
public struct VLSystemMessageRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let text: String
    private let icon: VLSymbol
    private let actionTitle: String
    private let onAction: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        text: String = "You joined the group",
        icon: VLSymbol = .info,
        actionTitle: String = "View",
        onAction: (() -> Void)? = nil
    ) {
        self.text = text
        self.icon = icon
        self.actionTitle = actionTitle
        self.onAction = onAction
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VLIconView(icon, size: VLIcon.small, tint: theme.inkMuted)
            Text(text)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
                .multilineTextAlignment(.center)
            Spacer(minLength: 0)
            if !actionTitle.isEmpty {
                Button(action: { onAction?() }) {
                    Text(actionTitle)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("\(actionTitle): \(text)")
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(maxWidth: .infinity, minHeight: 44)
        .background(theme.surface.opacity(0.6), in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
