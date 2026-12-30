import SwiftUI

/// Row of reaction chips with counts under a message; the sender's own reaction is highlighted.
public struct VLMessageReactions: View {
    @Environment(\.vlTheme) private var theme
    private let emojis: [String]
    private let counts: [Int]
    private let mine: String?
    private let onTap: (String) -> Void
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var emojiSize: CGFloat = 14

    public init(
        emojis: [String],
        counts: [Int],
        mine: String? = nil,
        onTap: @escaping (String) -> Void = { _ in }
    ) {
        self.emojis = emojis
        self.counts = counts
        self.mine = mine
        self.onTap = onTap
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            ForEach(emojis.indices, id: \.self) { index in
                let emoji = emojis[index]
                let count = index < counts.count ? counts[index] : 0
                let isMine = emoji == mine
                Button {
                    onTap(emoji)
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        Text(emoji).font(.system(size: emojiSize))
                        Text("\(count)")
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(isMine ? theme.ink : theme.inkMuted)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 32)
                    .background {
                        Capsule().fill(isMine ? theme.accent.opacity(0.18) : theme.surfaceRaised)
                    }
                    .overlay {
                        Capsule().strokeBorder(isMine ? theme.accent : theme.line, lineWidth: VLStroke.hairline)
                    }
                    .frame(minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel("\(emoji) \(count)")
                .accessibilityAddTraits(isMine ? [.isSelected] : [])
            }
        }
    }
}
