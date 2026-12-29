import SwiftUI

/// Inline glass notice across the width: icon, title, one line of body text, an optional action and dismiss.
public struct VLBanner: View {
    private let title: String
    private let message: String?
    private let systemImage: String
    private let warning: Bool
    private let actionTitle: String?
    private let onAction: (() -> Void)?
    private let onDismiss: (() -> Void)?

    public init(
        _ title: String,
        message: String? = nil,
        systemImage: String = "info.circle",
        warning: Bool = false,
        actionTitle: String? = nil,
        onAction: (() -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.title = title
        self.message = message
        self.systemImage = systemImage
        self.warning = warning
        self.actionTitle = actionTitle
        self.onAction = onAction
        self.onDismiss = onDismiss
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(alignment: .top, spacing: 10) {
                Image(systemName: systemImage)
                    .font(.system(size: VLIcon.medium, weight: .medium))
                    .foregroundStyle(warning ? VLColor.danger : VLColor.white)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: VLTypography.body, weight: .semibold))
                        .foregroundStyle(VLColor.white)
                    if let message {
                        Text(message)
                            .font(.system(size: VLTypography.caption))
                            .foregroundStyle(VLColor.mute)
                            .fixedSize(horizontal: false, vertical: true)
                    }
                }
                Spacer(minLength: VLSpace.s2)
                if let actionTitle, let onAction {
                    Button(actionTitle, action: onAction)
                        .font(.system(size: VLTypography.caption, weight: .semibold))
                        .foregroundStyle(VLColor.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(Color.white.opacity(0.10))
                        .clipShape(Capsule())
                        .buttonStyle(.plain)
                }
                if let onDismiss {
                    Button(action: onDismiss) {
                        Image(systemName: "xmark")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(VLColor.mute)
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Dismiss")
                }
            }
            .padding(VLSpace.s3)
        }
    }
}
