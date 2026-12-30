import SwiftUI

/// Meeting link row with a link icon, title, join URL and copy button.
public struct VLMeetingLinkRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var copied = false
    private let title: String
    private let url: String
    private let onCopy: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(title: String = "Design review", url: String = "glae.me/design-review", onCopy: (() -> Void)? = nil) {
        self.title = title
        self.url = url
        self.onCopy = onCopy
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(theme.surfaceRaised)
                VLIconView(.link, size: VLIcon.medium, tint: theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Text(url)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { copied = true }
                onCopy?()
            } label: {
                HStack(spacing: VLSpace.s1) {
                    VLIconView(copied ? .check : .copy, size: VLIcon.small, tint: copied ? theme.onAccent : theme.ink)
                    Text(copied ? "Copied" : "Copy")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(copied ? theme.onAccent : theme.ink)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(copied ? theme.accent : theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(copied ? "Link copied" : "Copy meeting link")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
