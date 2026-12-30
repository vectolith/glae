import SwiftUI

/// Poll card with answer options that turn into percentage bars after a vote.
public struct VLPollCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var voted: Int?
    private let question: String
    private let options: [String]
    private let baseVotes: [Int]
    private let onVote: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        question: String = "Which surface do you use most?",
        options: [String] = ["Glass", "Card", "Plain"],
        votes: [Int] = [12, 7, 3],
        onVote: ((Int) -> Void)? = nil
    ) {
        self.question = question
        self.options = options
        self.baseVotes = votes
        self.onVote = onVote
    }

    private func counts() -> [Int] {
        var out = baseVotes
        while out.count < options.count { out.append(0) }
        if let voted { out[voted] += 1 }
        return Array(out.prefix(options.count))
    }

    private var total: Int { max(1, counts().reduce(0, +)) }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                Text(question)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                ForEach(Array(options.enumerated()), id: \.offset) { i, option in
                    Button {
                        guard voted == nil else { return }
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { voted = i }
                        onVote?(i)
                    } label: {
                        ZStack(alignment: .leading) {
                            if voted != nil {
                                GeometryReader { geo in
                                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                        .fill(i == voted ? theme.accent.opacity(0.35) : theme.surfaceRaised)
                                        .frame(width: geo.size.width * CGFloat(counts()[i]) / CGFloat(total))
                                }
                            }
                            HStack {
                                Text(option)
                                    .font(.system(size: captionSize, weight: voted == i ? .semibold : .regular))
                                    .foregroundStyle(theme.ink)
                                Spacer()
                                if voted != nil {
                                    Text("\(Int(round(Double(counts()[i]) * 100 / Double(total))))%")
                                        .font(.system(size: captionSize, weight: .semibold))
                                        .monospacedDigit()
                                        .foregroundStyle(theme.inkBody)
                                }
                            }
                            .padding(.horizontal, VLSpace.s3)
                        }
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised.opacity(voted == nil ? 1 : 0.4), in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                                .strokeBorder(i == voted ? theme.accent : theme.line, lineWidth: VLStroke.hairline)
                        )
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || voted != nil)
                    .accessibilityLabel(voted == nil ? option : "\(option), \(Int(round(Double(counts()[i]) * 100 / Double(total)))) percent")
                    .accessibilityAddTraits(voted == i ? [.isSelected] : [])
                }
                HStack {
                    Text(voted == nil ? "\(total) votes" : "Thanks for voting · \(total) votes")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    Spacer()
                    if voted != nil {
                        Button {
                            voted = nil
                        } label: {
                            Text("Undo")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(minHeight: 44)
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Undo vote")
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
