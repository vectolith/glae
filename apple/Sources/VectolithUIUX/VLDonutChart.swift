import SwiftUI

/// Donut chart with up to five tonal segments, a center value and a compact legend.
public struct VLDonutChart: View {
    @Environment(\.vlTheme) private var theme
    private let segments: [Double]
    private let centerValue: String
    private let caption: String
    private let labels: [String]
    private let size: CGFloat
    private let thickness: CGFloat
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ segments: [Double],
        centerValue: String = "68%",
        caption: String = "Total",
        labels: [String] = [],
        size: CGFloat = 148,
        thickness: CGFloat = 16
    ) {
        self.segments = segments
        self.centerValue = centerValue
        self.caption = caption
        self.labels = labels
        self.size = size
        self.thickness = thickness
    }

    private var total: Double { max(segments.reduce(0, +), 0.0001) }

    private func range(at index: Int) -> (Double, Double) {
        let before = segments.prefix(index).reduce(0, +)
        let start = before / total
        let end = (before + segments[index]) / total
        return (min(start, 1), min(end, 1))
    }

    private func tone(_ index: Int) -> Color {
        switch index % 4 {
        case 0: return theme.accent
        case 1: return theme.ink.opacity(0.55)
        case 2: return theme.ink.opacity(0.30)
        default: return theme.inkFaint
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s6) {
            ZStack {
                Circle().stroke(theme.line, lineWidth: thickness)
                ForEach(segments.indices, id: \.self) { index in
                    let span = range(at: index)
                    Circle()
                        .trim(from: span.0, to: span.1)
                        .stroke(tone(index), style: StrokeStyle(lineWidth: thickness, lineCap: .butt))
                        .rotationEffect(.degrees(-90))
                }
                VStack(spacing: 2) {
                    Text(centerValue)
                        .font(.system(size: titleSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Text(caption)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
            }
            .frame(width: size, height: size)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("\(caption): \(centerValue)")
            if !labels.isEmpty {
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    ForEach(segments.indices, id: \.self) { index in
                        HStack(spacing: VLSpace.s2) {
                            Circle()
                                .fill(tone(index))
                                .frame(width: 8, height: 8)
                            Text(index < labels.count ? labels[index] : "Segment \(index + 1)")
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                                .lineLimit(1)
                        }
                    }
                }
            }
            Spacer(minLength: 0)
        }
    }
}
