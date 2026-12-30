import SwiftUI

/// Customer review card with author, star rating, date, body text and a helpful action.
public struct VLReviewCard: View {
    @Environment(\.vlTheme) private var theme
    @State private var helpful = false
    @State private var helpfulCount: Int
    private let author: String
    private let rating: Int
    private let date: String
    private let text: String
    private let onHelpful: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        author: String = "Maya R.",
        rating: Int = 4,
        date: String = "Dec 28",
        text: String = "Solid build and quick delivery.",
        helpfulCount: Int = 12,
        onHelpful: (() -> Void)? = nil
    ) {
        self.author = author
        self.rating = max(0, min(5, rating))
        self.date = date
        self.text = text
        self.onHelpful = onHelpful
        self._helpfulCount = State(initialValue: helpfulCount)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                HStack(spacing: VLSpace.s2) {
                    ZStack {
                        Circle().fill(theme.surfaceRaised)
                        Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                        Text(String(author.prefix(1)))
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(theme.ink)
                    }
                    .frame(width: 34, height: 34)
                    .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 1) {
                        Text(author)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(date)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Spacer()
                    HStack(spacing: 1) {
                        ForEach(1...5, id: \.self) { index in
                            Text("★")
                                .font(.system(size: captionSize))
                                .foregroundStyle(index <= rating ? theme.ink : theme.inkFaint)
                        }
                    }
                    .accessibilityElement(children: .ignore)
                    .accessibilityLabel("Rated \(rating) out of 5")
                }
                Text(text)
                    .font(.system(size: bodySize))
                    .foregroundStyle(theme.inkBody)
                    .fixedSize(horizontal: false, vertical: true)
                Button {
                    helpful.toggle()
                    helpfulCount += helpful ? 1 : -1
                    if helpful { onHelpful?() }
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        Image(systemName: helpful ? "hand.thumbsup.fill" : "hand.thumbsup")
                            .font(.system(size: 11, weight: .semibold))
                        Text("Helpful · \(helpfulCount)")
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                    }
                    .foregroundStyle(helpful ? theme.ink : theme.inkMuted)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(helpful ? theme.surfaceRaised : Color.clear, in: Capsule())
                    .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel("Mark review helpful, \(helpfulCount) found this helpful")
                .accessibilityAddTraits(helpful ? [.isSelected] : [])
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}
