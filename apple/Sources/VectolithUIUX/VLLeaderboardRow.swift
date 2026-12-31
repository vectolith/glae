import SwiftUI

/// Leaderboard row with rank, avatar, name, score and a rank movement indicator.
public struct VLLeaderboardRow: View {
    @Environment(\.vlTheme) private var theme
    private let rank: Int
    private let name: String
    private let score: String
    private let delta: Int
    private let highlighted: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        rank: Int = 1,
        name: String = "Maya R.",
        score: String = "2,480",
        delta: Int = 2,
        highlighted: Bool = false
    ) {
        self.rank = rank
        self.name = name
        self.score = score
        self.delta = delta
        self.highlighted = highlighted
    }

    private var deltaSymbol: VLSymbol? {
        if delta > 0 { return .arrowUp }
        if delta < 0 { return .arrowDown }
        return nil
    }

    private var deltaText: String {
        if delta == 0 { return "—" }
        return "\(abs(delta))"
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            Text("\(rank)")
                .font(.system(size: captionSize, weight: .bold))
                .monospacedDigit()
                .foregroundStyle(rank <= 3 ? theme.onAccent : theme.inkMuted)
                .frame(width: 28, height: 28)
                .background(rank <= 3 ? theme.accent : theme.surfaceRaised, in: Circle())
                .accessibilityLabel("Rank \(rank)")
            ZStack {
                Circle().fill(theme.surfaceRaised)
                Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                Text(String(name.prefix(1)))
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(theme.ink)
            }
            .frame(width: 34, height: 34)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 1) {
                Text(name)
                    .font(.system(size: bodySize, weight: highlighted ? .semibold : .regular))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                HStack(spacing: 2) {
                    if let deltaSymbol {
                        VLIconView(deltaSymbol, size: 10, tint: delta < 0 ? theme.danger : theme.inkMuted)
                    }
                    Text(deltaText)
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(delta < 0 ? theme.danger : theme.inkMuted)
                }
            }
            Spacer(minLength: VLSpace.s2)
            Text(score)
                .font(.system(size: bodySize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(theme.ink)
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(maxWidth: .infinity, minHeight: 52)
        .background(highlighted ? theme.surfaceRaised : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.medium))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium).strokeBorder(highlighted ? theme.lineStrong : Color.clear, lineWidth: VLStroke.hairline))
        .accessibilityElement(children: .combine)
        .accessibilityLabel("Rank \(rank), \(name), \(score) points, \(delta > 0 ? "up \(delta)" : (delta < 0 ? "down \(abs(delta))" : "no change"))")
    }
}
