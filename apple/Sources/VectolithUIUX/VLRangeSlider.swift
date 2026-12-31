import SwiftUI

/// Dual-thumb range slider with a highlighted span, tabular value labels and 44pt handles.
public struct VLRangeSlider: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    private let lower: Double
    private let upper: Double
    private let bounds: ClosedRange<Double>
    private let step: Double
    private let onRangeChange: (Double, Double) -> Void
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        _ label: String,
        lower: Double,
        upper: Double,
        onRangeChange: @escaping (Double, Double) -> Void = { _, _ in },
        bounds: ClosedRange<Double> = 0...100,
        step: Double = 1
    ) {
        self.label = label
        self.lower = lower
        self.upper = upper
        self.bounds = bounds
        self.step = max(step, 0.0001)
        self.onRangeChange = onRangeChange
    }

    private func snapped(_ value: Double) -> Double {
        let offset = value - bounds.lowerBound
        let snapped = (offset / step).rounded() * step
        return min(bounds.upperBound, max(bounds.lowerBound, bounds.lowerBound + snapped))
    }

    private func format(_ value: Double) -> String {
        value == value.rounded() ? String(Int(value)) : String(format: "%.1f", value)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack {
                Text(label)
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(theme.inkMuted)
                Spacer()
                Text("\(format(lower)) – \(format(upper))")
                    .font(.system(size: captionSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .accessibilityLabel("Selected range \(format(lower)) to \(format(upper))")
            }
            GeometryReader { geo in
                let width = max(geo.size.width, 1)
                let span = max(bounds.upperBound - bounds.lowerBound, 0.0001)
                let lowFraction = CGFloat((lower - bounds.lowerBound) / span)
                let highFraction = CGFloat((upper - bounds.lowerBound) / span)
                let lowX = lowFraction * width
                let highX = highFraction * width
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(theme.line)
                        .frame(height: 4)
                        .frame(maxHeight: .infinity, alignment: .center)
                    Capsule()
                        .fill(theme.accent)
                        .frame(width: max(0, highX - lowX), height: 4)
                        .offset(x: lowX, y: 0)
                        .frame(maxHeight: .infinity, alignment: .center)
                    thumb(title: "Minimum \(label)")
                        .position(x: lowX, y: geo.size.height / 2)
                        .gesture(
                            DragGesture(minimumDistance: 0, coordinateSpace: .named("vlRangeTrack"))
                                .onChanged { value in
                                    let next = snapped(bounds.lowerBound + Double(value.location.x / width) * span)
                                    onRangeChange(min(next, upper), upper)
                                }
                        )
                        .accessibilityAdjustableAction { direction in
                            switch direction {
                            case .increment: onRangeChange(min(snapped(lower + step), upper), upper)
                            case .decrement: onRangeChange(max(snapped(lower - step), bounds.lowerBound), upper)
                            @unknown default: break
                            }
                        }
                    thumb(title: "Maximum \(label)")
                        .position(x: highX, y: geo.size.height / 2)
                        .gesture(
                            DragGesture(minimumDistance: 0, coordinateSpace: .named("vlRangeTrack"))
                                .onChanged { value in
                                    let next = snapped(bounds.lowerBound + Double(value.location.x / width) * span)
                                    onRangeChange(lower, max(next, lower))
                                }
                        )
                        .accessibilityAdjustableAction { direction in
                            switch direction {
                            case .increment: onRangeChange(lower, min(snapped(upper + step), bounds.upperBound))
                            case .decrement: onRangeChange(lower, max(snapped(upper - step), lower))
                            @unknown default: break
                            }
                        }
                }
                .coordinateSpace(name: "vlRangeTrack")
            }
            .frame(height: 44)
            HStack {
                Text(format(bounds.lowerBound))
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkFaint)
                Spacer()
                Text(format(bounds.upperBound))
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkFaint)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }

    private func thumb(title: String) -> some View {
        ZStack {
            Circle()
                .fill(theme.surfaceRaised)
                .overlay { Circle().strokeBorder(theme.glassEdge, lineWidth: VLStroke.hairline) }
            Circle()
                .fill(theme.accent)
                .frame(width: 14, height: 14)
        }
        .frame(width: 28, height: 28)
        .frame(width: 44, height: 44)
        .contentShape(Rectangle())
        .accessibilityElement()
        .accessibilityLabel(title)
        .accessibilityValue(title.hasPrefix("Minimum") ? format(lower) : format(upper))
    }
}
