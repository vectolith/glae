import SwiftUI

/// Sleep stages chart: a block per stage through the night coloured awake, REM, light and deep, with
/// duration, quality and a goal line.
public struct VLSleepChart: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let duration: String
    private let quality: String
    private let goal: String
    private let stages: [Int]
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Sleep",
        duration: String = "7h 24m",
        quality: String = "Good",
        goal: String = "8h goal",
        stages: [Int] = [0, 2, 3, 3, 2, 1, 2, 3, 2, 1, 0, 1, 2, 3, 2, 2, 1, 2, 0, 1, 2, 2, 1, 0]
    ) {
        self.title = title
        self.duration = duration
        self.quality = quality
        self.goal = goal
        self.stages = stages
    }

    private func height(_ stage: Int) -> CGFloat {
        switch stage {
        case 0: return 24
        case 1: return 44
        case 2: return 64
        default: return 88
        }
    }

    private func tone(_ stage: Int) -> Color {
        switch stage {
        case 0: return theme.inkFaint
        case 1: return theme.inkMuted
        case 2: return theme.inkBody.opacity(0.75)
        default: return theme.accent
        }
    }

    private func legend(_ label: String, _ stage: Int) -> some View {
        HStack(spacing: VLSpace.s1) {
            RoundedRectangle(cornerRadius: 2, style: .continuous)
                .fill(tone(stage))
                .frame(width: 10, height: 10)
            Text(label)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer(minLength: VLSpace.s2)
                Text(duration)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
            }
            HStack(alignment: .bottom, spacing: 2) {
                ForEach(stages.indices, id: \.self) { index in
                    let stage = stages[index]
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .fill(tone(stage))
                        .frame(maxWidth: .infinity)
                        .frame(height: height(stage))
                }
            }
            .frame(height: 88, alignment: .bottom)
            .accessibilityHidden(true)
            HStack(spacing: VLSpace.s3) {
                legend("Awake", 0)
                legend("REM", 1)
                legend("Light", 2)
                legend("Deep", 3)
                Spacer(minLength: 0)
                Text(quality)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.accent)
            }
            Text(goal)
                .font(.system(size: captionSize))
                .monospacedDigit()
                .foregroundStyle(theme.inkFaint)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(title), \(duration), \(quality), \(goal)")
    }
}
