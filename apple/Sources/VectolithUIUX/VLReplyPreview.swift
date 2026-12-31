import SwiftUI

/// Reply preview for a message composer: an accent bar, the person replied to, the quoted message
/// and a dismiss button.
public struct VLReplyPreview: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var dismissed = false
    private let author: String
    private let message: String
    private let onDismiss: (() -> Void)?
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        author: String = "Maya",
        message: String = "Are we still on for 7?",
        onDismiss: (() -> Void)? = nil,
        onTap: (() -> Void)? = nil
    ) {
        self.author = author
        self.message = message
        self.onDismiss = onDismiss
        self.onTap = onTap
    }

    public var body: some View {
        if !dismissed {
            HStack(spacing: VLSpace.s2) {
                Capsule()
                    .fill(theme.accent)
                    .frame(width: 3, height: 36)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Replying to \(author)")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.accent)
                        .lineLimit(1)
                    Text(message)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkBody)
                        .lineLimit(2)
                }
                .contentShape(Rectangle())
                .onTapGesture { onTap?() }
                Spacer(minLength: VLSpace.s2)
                Button {
                    dismissed = true
                    onDismiss?()
                } label: {
                    VLIconView(.close, size: VLIcon.small, tint: theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Dismiss reply")
            }
            .padding(.leading, VLSpace.s3)
            .padding(.trailing, VLSpace.s1)
            .padding(.vertical, VLSpace.s1)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            .opacity(isEnabled ? 1 : VLOpacity.disabled)
            .accessibilityElement(children: .combine)
            .accessibilityLabel("Replying to \(author): \(message)")
        }
    }
}
