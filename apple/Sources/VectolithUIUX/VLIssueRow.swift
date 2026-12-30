import SwiftUI

/// Issue row: number, title, author, labels and comment count, with a tap that toggles open and
/// closed state.
public struct VLIssueRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var closed: Bool
    private let number: String
    private let title: String
    private let author: String
    private let labels: [String]
    private let comments: Int
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        number: String = "#128",
        title: String = "Number field clamps typed values",
        author: String = "maya",
        labels: [String] = ["bug", "forms"],
        comments: Int = 4,
        closed: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.number = number
        self.title = title
        self.author = author
        self.labels = labels
        self.comments = comments
        self.onToggle = onToggle
        self._closed = State(initialValue: closed)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { closed.toggle() }
            onToggle?(closed)
        } label: {
            HStack(alignment: .top, spacing: VLSpace.s2) {
                VLIconView(closed ? .checkCircle : .bug, size: VLIcon.medium, tint: closed ? theme.inkMuted : theme.danger)
                VStack(alignment: .leading, spacing: VLSpace.s1) {
                    HStack(spacing: VLSpace.s1) {
                        Text(number)
                            .font(.system(size: captionSize, design: .monospaced))
                            .foregroundStyle(theme.inkMuted)
                        Text(title)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(closed ? theme.inkMuted : theme.ink)
                            .lineLimit(2)
                            .multilineTextAlignment(.leading)
                    }
                    HStack(spacing: VLSpace.s1) {
                        ForEach(labels, id: \.self) { label in
                            Text(label)
                                .font(.system(size: captionSize - 1, weight: .semibold))
                                .foregroundStyle(theme.inkBody)
                                .padding(.horizontal, VLSpace.s2)
                                .padding(.vertical, 2)
                                .background(theme.surfaceRaised, in: Capsule())
                        }
                        Spacer()
                        VLIconView(.chat, size: VLIcon.small, tint: theme.inkMuted)
                        Text("\(comments)")
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Text("\(author) · \(closed ? "Closed" : "Open")")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("Issue \(number), \(title), \(closed ? "closed" : "open"), \(comments) comments")
        .accessibilityHint(closed ? "Reopens the issue" : "Closes the issue")
    }
}
