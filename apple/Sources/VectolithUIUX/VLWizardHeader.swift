import SwiftUI

/// Multi-step wizard header: back and close controls, step count, title and segmented progress.
public struct VLWizardHeader: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let step: Int
    private let total: Int
    private let subtitle: String?
    private let onBack: (() -> Void)?
    private let onClose: (() -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ title: String,
        step: Int,
        total: Int,
        subtitle: String? = nil,
        onBack: (() -> Void)? = nil,
        onClose: (() -> Void)? = nil
    ) {
        self.title = title
        self.step = step
        self.total = max(total, 1)
        self.subtitle = subtitle
        self.onBack = onBack
        self.onClose = onClose
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                if let onBack {
                    Button(action: onBack) {
                        Image(systemName: "chevron.left")
                            .font(.system(size: VLIcon.medium, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Back")
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text("Step \(min(max(step, 1), total)) of \(total)")
                        .font(.system(size: captionSize, weight: .semibold))
                        .tracking(0.5)
                        .foregroundStyle(theme.inkMuted)
                    Text(title)
                        .font(.system(size: titleSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    if let subtitle {
                        Text(subtitle)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                            .lineLimit(2)
                    }
                }
                Spacer(minLength: VLSpace.s2)
                if let onClose {
                    Button(action: onClose) {
                        Image(systemName: "xmark")
                            .font(.system(size: VLIcon.small, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Close")
                }
            }
            HStack(spacing: VLSpace.s1) {
                ForEach(0..<total, id: \.self) { index in
                    Capsule()
                        .fill(index < step ? theme.accent : theme.line)
                        .frame(height: 4)
                        .frame(maxWidth: .infinity)
                }
            }
            .accessibilityHidden(true)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Step \(min(max(step, 1), total)) of \(total), \(title)")
    }
}
