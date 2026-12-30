import SwiftUI

/// Comment item with an avatar tile, author, time, body and like and reply actions.
public struct VLCommentItem: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var liked: Bool
    @State private var likeCount: Int
    private let author: String
    private let time: String
    private let text: String
    private let initialLikes: Int
    private let onLike: ((Bool) -> Void)?
    private let onReply: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        author: String = "Ada",
        time: String = "2h",
        text: String = "This component is exactly what I needed.",
        likes: Int = 3,
        liked: Bool = false,
        onLike: ((Bool) -> Void)? = nil,
        onReply: (() -> Void)? = nil
    ) {
        self.author = author
        self.time = time
        self.text = text
        self.initialLikes = likes
        self.onLike = onLike
        self.onReply = onReply
        self._liked = State(initialValue: liked)
        self._likeCount = State(initialValue: likes)
    }

    public var body: some View {
        HStack(alignment: .top, spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(theme.surfaceRaised)
                Text(String(author.prefix(1)))
                    .font(.system(size: captionSize, weight: .bold))
                    .foregroundStyle(theme.ink)
            }
            .frame(width: 36, height: 36)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: VLSpace.s1) {
                HStack(spacing: VLSpace.s2) {
                    Text(author)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(time)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Text(text)
                    .font(.system(size: bodySize))
                    .foregroundStyle(theme.inkBody)
                    .fixedSize(horizontal: false, vertical: true)
                HStack(spacing: VLSpace.s3) {
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) {
                            liked.toggle()
                            likeCount += liked ? 1 : -1
                        }
                        onLike?(liked)
                    } label: {
                        HStack(spacing: VLSpace.s1) {
                            VLIconView(liked ? .favorite : .favoriteBorder, size: VLIcon.medium, tint: liked ? theme.ink : theme.inkMuted)
                            Text("\(likeCount)")
                                .font(.system(size: captionSize, weight: .semibold))
                                .monospacedDigit()
                                .foregroundStyle(liked ? theme.ink : theme.inkMuted)
                        }
                        .frame(minHeight: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel(liked ? "Unlike comment, \(likeCount) likes" : "Like comment, \(likeCount) likes")
                    .accessibilityAddTraits(liked ? [.isSelected] : [])
                    Button {
                        onReply?()
                    } label: {
                        HStack(spacing: VLSpace.s1) {
                            VLIconView(.reply, size: VLIcon.medium, tint: theme.inkMuted)
                            Text("Reply")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                        }
                        .frame(minHeight: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Reply to \(author)")
                }
            }
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
