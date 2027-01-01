import SwiftUI

/// Compact line chart: the dotted grid is the rectangle (no outline), a white line with a soft fill,
/// range pills below, and an empty state that keeps a faint flat line behind the message.
public struct VLChart: View {
    @Environment(\.vlTheme) private var theme
    public enum Range: String, CaseIterable { case day = "1D", week = "1W", month = "1M" }
    private let points: [Double]
    private let emptyText: String
    private let onRange: (Range) -> Void
    @State private var range: Range

    public init(
        points: [Double],
        range: Range = .day,
        emptyText: String = "No data for this range yet",
        onRange: @escaping (Range) -> Void = { _ in }
    ) {
        self.points = points
        self.emptyText = emptyText
        self.onRange = onRange
        self._range = State(initialValue: range)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            ZStack {
                Canvas { context, size in
                    let step: CGFloat = 12
                    var y: CGFloat = step / 2
                    while y < size.height {
                        var x: CGFloat = step / 2
                        while x < size.width {
                            context.fill(Path(ellipseIn: CGRect(x: x - 1, y: y - 1, width: 2, height: 2)), with: .color(theme.ink.opacity(0.30)))
                            x += step
                        }
                        y += step
                    }
                    if points.count < 2 {
                        var flat = Path()
                        flat.move(to: CGPoint(x: 0, y: size.height / 2))
                        flat.addLine(to: CGPoint(x: size.width, y: size.height / 2))
                        context.stroke(flat, with: .color(theme.ink.opacity(0.18)), style: StrokeStyle(lineWidth: 1.5, lineCap: .round))
                        return
                    }
                    let minV = points.min() ?? 0, maxV = points.max() ?? 1
                    let span = max(maxV - minV, 0.0001)
                    var line = Path()
                    for (index, value) in points.enumerated() {
                        let px = CGFloat(index) / CGFloat(points.count - 1) * size.width
                        let py = size.height - CGFloat((value - minV) / span) * (size.height - 10) - 5
                        if index == 0 { line.move(to: CGPoint(x: px, y: py)) } else { line.addLine(to: CGPoint(x: px, y: py)) }
                    }
                    var area = line
                    area.addLine(to: CGPoint(x: size.width, y: size.height))
                    area.addLine(to: CGPoint(x: 0, y: size.height))
                    area.closeSubpath()
                    context.fill(area, with: .color(theme.ink.opacity(0.08)))
                    context.stroke(line, with: .color(theme.accent), style: StrokeStyle(lineWidth: 1.5, lineJoin: .round))
                }
                if points.count < 2 {
                    Text(emptyText).vlFont(12).foregroundStyle(theme.inkMuted)
                }
            }
            .frame(height: 120)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("Chart")
            .accessibilityValue(points.count < 2 ? emptyText : "\(points.count) points from \(Int(points.min() ?? 0)) to \(Int(points.max() ?? 0))")

            GlassEffectContainer(spacing: 8) {
                HStack(spacing: 8) {
                    ForEach(Range.allCases, id: \.self) { option in
                        Button {
                            range = option
                            onRange(option)
                        } label: {
                            Text(option.rawValue)
                                .vlFont(12, weight: .semibold)
                                .foregroundStyle(range == option ? theme.ink : theme.inkMuted)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 6)
                                .background {
                                    Color.clear.glassEffect(VLGlass.regular(theme, interactive: true), in: Capsule())
                                }
                                .overlay { Capsule().strokeBorder(range == option ? theme.accent.opacity(0.6) : theme.glassEdge, lineWidth: VLStroke.hairline) }
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }
}
