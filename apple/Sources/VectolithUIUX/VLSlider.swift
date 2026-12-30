import SwiftUI

/// Horizontal range track with a white fill and a round thumb, 44pt touch target and adjustable VoiceOver support.
public struct VLSlider: View {
    @Environment(\.vlTheme) private var theme
    private let label: String?
    private let valueLabel: String?
    @Binding private var value: Double
    private let range: ClosedRange<Double>
    @Environment(\.isEnabled) private var isEnabled

    public init(
        _ label: String? = nil,
        value: Binding<Double>,
        in range: ClosedRange<Double> = 0...1,
        valueLabel: String? = nil
    ) {
        self.label = label
        self._value = value
        self.range = range
        self.valueLabel = valueLabel
    }

    private var fraction: CGFloat {
        let span = range.upperBound - range.lowerBound
        guard span > 0 else { return 0 }
        return CGFloat((value - range.lowerBound) / span)
    }

    private func setFraction(_ position: CGFloat) {
        let clamped = min(max(position, 0), 1)
        value = range.lowerBound + Double(clamped) * (range.upperBound - range.lowerBound)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            if label != nil || valueLabel != nil {
                HStack {
                    if let label {
                        Text(label).font(.system(size: VLTypography.body)).foregroundStyle(theme.ink)
                    }
                    Spacer(minLength: VLSpace.s2)
                    if let valueLabel {
                        Text(valueLabel).font(.system(size: VLTypography.caption)).monospacedDigit().foregroundStyle(theme.inkMuted)
                    }
                }
            }
            GeometryReader { proxy in track(width: proxy.size.width) }
                .frame(height: 44)
                .accessibilityElement()
                .accessibilityLabel(label ?? "Slider")
                .accessibilityValue(valueLabel ?? String(format: "%.2f", value))
                .accessibilityAdjustableAction { direction in
                    let step = (range.upperBound - range.lowerBound) / 20
                    switch direction {
                    case .increment: value = min(range.upperBound, value + step)
                    case .decrement: value = max(range.lowerBound, value - step)
                    @unknown default: break
                    }
                }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }

    private func track(width: CGFloat) -> some View {
        let thumb: CGFloat = 22
        let usable = max(1, width - thumb)
        let clamped = max(0, min(1, fraction))
        return ZStack(alignment: .leading) {
            Capsule().fill(theme.line).frame(height: 4)
            Capsule().fill(theme.accent).frame(width: clamped * width, height: 4)
            Circle()
                .fill(theme.accent)
                .frame(width: thumb, height: thumb)
                .shadow(color: theme.glassShadow.opacity(0.30), radius: 4, y: 2)
                .offset(x: clamped * usable)
        }
        .frame(maxHeight: .infinity)
        .contentShape(Rectangle())
        .gesture(
            DragGesture(minimumDistance: 0).onChanged { gesture in
                setFraction((gesture.location.x - thumb / 2) / usable)
            }
        )
    }
}
