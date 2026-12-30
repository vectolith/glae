import SwiftUI

/// Vertical bar chart with a baseline, value labels and an optional highlighted bar.
public struct VLBarChart: View {
    @Environment(\.vlTheme) private var theme
    private let values: [Double]
    private let labels: [String]
    private let highlight: Int?
    private let height: CGFloat
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ values: [Double],
        labels: [String] = [],
        highlight: Int? = nil,
        height: CGFloat = 140
    ) {
        self.values = values
        self.labels = labels
        self.highlight = highlight
        self.height = height
    }

    public var body: some View {
        Group {
            if values.isEmpty {
                Text("No data")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .frame(maxWidth: .infinity, minHeight: height)
            } else {
                let maxValue = max(values.max() ?? 1, 0.0001)
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    HStack(alignment: .bottom, spacing: VLSpace.s2) {
                        ForEach(values.indices, id: \.self) { index in
                            let fraction = max(0.04, min(1, values[index] / maxValue))
                            let isOn = highlight == index
                            RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                .fill(isOn ? theme.accent : theme.ink.opacity(0.42))
                                .frame(maxWidth: .infinity)
                                .frame(height: max(4, CGFloat(fraction) * (height - 8)))
                                .accessibilityLabel("\(index < labels.count ? labels[index] : "Bar \(index + 1)"): \(String(format: "%g", values[index]))")
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .bottom)
                    .frame(height: height, alignment: .bottom)
                    Rectangle()
                        .fill(theme.line)
                        .frame(height: VLStroke.hairline)
                    if !labels.isEmpty {
                        HStack(spacing: VLSpace.s2) {
                            ForEach(values.indices, id: \.self) { index in
                                Text(index < labels.count ? labels[index] : "")
                                    .font(.system(size: captionSize))
                                    .foregroundStyle(highlight == index ? theme.ink : theme.inkMuted)
                                    .lineLimit(1)
                                    .minimumScaleFactor(0.7)
                                    .frame(maxWidth: .infinity)
                            }
                        }
                    }
                }
            }
        }
    }
}
