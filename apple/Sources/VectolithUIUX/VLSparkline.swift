import SwiftUI

/// Compact trend line with an optional soft fill, a delta label and a loading skeleton.
public struct VLSparkline: View {
    @Environment(\.vlTheme) private var theme
    private let values: [Double]
    private let delta: String
    private let positive: Bool
    private let filled: Bool
    private let loading: Bool
    private let height: CGFloat
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ values: [Double],
        delta: String = "",
        positive: Bool = true,
        filled: Bool = true,
        loading: Bool = false,
        height: CGFloat = 48
    ) {
        self.values = values
        self.delta = delta
        self.positive = positive
        self.filled = filled
        self.loading = loading
        self.height = height
    }

    private func points(in size: CGSize) -> [CGPoint] {
        guard !values.isEmpty else { return [] }
        let minValue = values.min() ?? 0
        let maxValue = values.max() ?? 1
        let span = max(maxValue - minValue, 0.0001)
        let step = values.count > 1 ? size.width / CGFloat(values.count - 1) : 0
        return values.enumerated().map { index, value in
            let x = values.count > 1 ? CGFloat(index) * step : size.width / 2
            let y = size.height - CGFloat((value - minValue) / span) * max(size.height - 4, 1) - 2
            return CGPoint(x: x, y: y)
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            if loading {
                RoundedRectangle(cornerRadius: VLRadius.pill)
                    .fill(theme.line)
                    .frame(height: height * 0.5)
                    .accessibilityLabel("Loading trend")
            } else {
                GeometryReader { geo in
                    let pts = points(in: geo.size)
                    ZStack {
                        if filled, pts.count > 1 {
                            Path { path in
                                path.move(to: CGPoint(x: pts[0].x, y: geo.size.height))
                                for point in pts { path.addLine(to: point) }
                                path.addLine(to: CGPoint(x: pts[pts.count - 1].x, y: geo.size.height))
                                path.closeSubpath()
                            }
                            .fill(theme.ink.opacity(0.08))
                        }
                        if pts.count > 1 {
                            Path { path in
                                path.move(to: pts[0])
                                for point in pts.dropFirst() { path.addLine(to: point) }
                            }
                            .stroke(theme.ink, style: StrokeStyle(lineWidth: 1.5, lineCap: .round, lineJoin: .round))
                        } else if let point = pts.first {
                            Path { path in
                                path.move(to: CGPoint(x: 0, y: point.y))
                                path.addLine(to: CGPoint(x: geo.size.width, y: point.y))
                            }
                            .stroke(theme.ink, style: StrokeStyle(lineWidth: 1.5, lineCap: .round))
                        }
                    }
                }
                .frame(height: height)
            }
            if !delta.isEmpty && !loading {
                HStack(spacing: VLSpace.s1) {
                    Image(systemName: positive ? "arrow.up.right" : "arrow.down.right")
                        .font(.system(size: VLIcon.small, weight: .semibold))
                    Text(delta)
                        .font(.system(size: captionSize, weight: .semibold))
                        .monospacedDigit()
                }
                .foregroundStyle(positive ? theme.ink : theme.danger)
                .accessibilityLabel("\(positive ? "Up" : "Down") \(delta)")
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Trend line\(delta.isEmpty ? "" : ", \(positive ? "up" : "down") \(delta)")")
    }
}
