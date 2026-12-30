import SwiftUI

/// Chat date divider: a centered date label between two hairlines for a message thread.
public struct VLChatDateDivider: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(_ label: String = "Today") {
        self.label = label
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            Rectangle()
                .fill(theme.line)
                .frame(height: VLStroke.hairline)
            Text(label)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
                .fixedSize()
            Rectangle()
                .fill(theme.line)
                .frame(height: VLStroke.hairline)
        }
        .padding(.vertical, VLSpace.s2)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label)
    }
}
