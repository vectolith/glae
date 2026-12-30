import SwiftUI

/// Promotional deal badge with a discount, optional caption and a limited-time marker.
public struct VLDealBadge: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    private let caption: String
    private let limited: Bool
    private let muted: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "-20%",
        caption: String = "Today only",
        limited: Bool = true,
        muted: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.label = label
        self.caption = caption
        self.limited = limited
        self.muted = muted
        self.onTap = onTap
    }

    private var accessibilityText: String {
        caption.isEmpty ? label : "\(label), \(caption)"
    }

    public var body: some View {
        Button {
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s2) {
                if limited {
                    VLIconView(.bolt, size: VLIcon.small, tint: muted ? theme.inkMuted : theme.onAccent)
                }
                Text(label)
                    .font(.system(size: captionSize, weight: .bold))
                    .foregroundStyle(muted ? theme.inkMuted : theme.onAccent)
                if !caption.isEmpty {
                    Text(caption)
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(muted ? theme.inkMuted : theme.onAccent.opacity(0.8))
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, 6)
            .frame(minHeight: 32)
            .background(muted ? theme.surfaceRaised : theme.accent, in: Capsule())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(accessibilityText)
    }
}
