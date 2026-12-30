import SwiftUI

/// Activity heatmap grid of weeks by days, shaded from empty to full on the theme ink role.
public struct VLHeatmap: View {
    @Environment(\.vlTheme) private var theme
    private let values: [Int]
    private let weeks: Int
    private let label: String
    private let cell: CGFloat
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ values: [Int],
        weeks: Int = 12,
        label: String = "Activity",
        cell: CGFloat = 12
    ) {
        self.values = values
        self.weeks = max(weeks, 1)
        self.label = label
        self.cell = cell
    }

    private var maxValue: Int { max(values.max() ?? 0, 1) }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack {
                Text(label)
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(theme.inkMuted)
                Spacer()
                HStack(spacing: 4) {
                    Text("Less")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkFaint)
                    ForEach(0..<4, id: \.self) { level in
                        RoundedRectangle(cornerRadius: 2, style: .continuous)
                            .fill(theme.ink.opacity(0.08 + 0.27 * Double(level)))
                            .frame(width: 8, height: 8)
                    }
                    Text("More")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkFaint)
                }
                .accessibilityHidden(true)
            }
            HStack(alignment: .top, spacing: 3) {
                ForEach(0..<weeks, id: \.self) { week in
                    VStack(spacing: 3) {
                        ForEach(0..<7, id: \.self) { day in
                            let index = week * 7 + day
                            let value = index < values.count ? values[index] : 0
                            let level = Double(value) / Double(maxValue)
                            RoundedRectangle(cornerRadius: 2, style: .continuous)
                                .fill(theme.ink.opacity(0.08 + 0.82 * level))
                                .frame(width: cell, height: cell)
                                .accessibilityLabel("Day \(index + 1): \(value)")
                        }
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityElement(children: .contain)
    }
}
