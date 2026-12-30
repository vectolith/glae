import SwiftUI

/// Heart-rate chart: a compact bar chart of beats per minute with average, resting and peak
/// values and a range selector.
public struct VLHeartRateChart: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var rangeIndex: Int
    private let ranges: [String]
    private let readings: [[Double]]
    private let averages: [String]
    private let peaks: [String]
    private let onRangeChange: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        ranges: [String] = ["Day", "Week", "Month"],
        readings: [[Double]] = [[62, 74, 68, 88, 122, 96, 71, 66], [65, 72, 70, 78, 90, 84, 73, 68], [64, 69, 71, 75, 80, 79, 72, 67]],
        averages: [String] = ["68 bpm", "71 bpm", "70 bpm"],
        peaks: [String] = ["128 bpm", "142 bpm", "139 bpm"],
        onRangeChange: ((String) -> Void)? = nil
    ) {
        self.ranges = ranges.isEmpty ? ["Day"] : ranges
        self.readings = readings.isEmpty ? [[62, 74, 68, 88, 122, 96, 71, 66]] : readings
        self.averages = averages
        self.peaks = peaks
        self.onRangeChange = onRangeChange
        self._rangeIndex = State(initialValue: 0)
    }

    private var active: Int { min(rangeIndex, max(readings.count - 1, 0)) }
    private var values: [Double] { active < readings.count ? readings[active] : [] }
    private var maxValue: Double { max(values.max() ?? 1, 1) }

    private func averageLabel() -> String {
        active < averages.count ? averages[active] : "—"
    }

    private func peakLabel() -> String {
        active < peaks.count ? peaks[active] : "—"
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.monitorHeart, size: VLIcon.medium, tint: theme.ink)
                Text("Heart rate")
                    .font(.system(size: VLTypography.body, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer()
                HStack(spacing: 4) {
                    ForEach(Array(ranges.enumerated()), id: \.offset) { index, label in
                        Button {
                            rangeIndex = min(index, max(readings.count - 1, 0))
                            onRangeChange?(label)
                        } label: {
                            Text(label)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(index == rangeIndex ? theme.onAccent : theme.inkMuted)
                                .padding(.horizontal, VLSpace.s2)
                                .frame(minHeight: 44)
                                .background(index == rangeIndex ? theme.accent : Color.clear, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("\(label) range")
                        .accessibilityAddTraits(index == rangeIndex ? [.isSelected] : [])
                    }
                }
            }
            HStack(alignment: .bottom, spacing: 6) {
                ForEach(Array(values.enumerated()), id: \.offset) { index, reading in
                    Capsule()
                        .fill(reading >= 100 ? theme.ink : theme.lineStrong)
                        .frame(maxWidth: .infinity)
                        .frame(height: max(6, CGFloat(reading / maxValue) * 96))
                }
            }
            .frame(height: 96, alignment: .bottom)
            .accessibilityHidden(true)
            HStack {
                Text("Avg \(averageLabel())")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkBody)
                Spacer()
                Text("Peak \(peakLabel())")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
