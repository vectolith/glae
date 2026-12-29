import SwiftUI

/// Horizontal range track with a white fill and a round thumb.
public struct VLSlider: View {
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

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            if label != nil || valueLabel != nil {
                HStack {
                    if let label {
                        Text(label).font(.system(size: VLTypography.body)).foregroundStyle(VLColor.white)
                    }
                    Spacer(minLength: VLSpace.s2)
                    if let valueLabel {
                        Text(valueLabel).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.mute)
                    }
                }
            }
            GeometryReader { proxy in track(width: proxy.size.width) }
                .frame(height: 28)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }

    private func track(width: CGFloat) -> some View {
        let thumb: CGFloat = 22
        let usable = max(1, width - thumb)
        let clamped = max(0, min(1, fraction))
        return ZStack(alignment: .leading) {
            Capsule().fill(VLColor.line).frame(height: 4)
            Capsule().fill(VLColor.white).frame(width: clamped * width, height: 4)
            Circle()
                .fill(VLColor.white)
                .frame(width: thumb, height: thumb)
                .shadow(color: .black.opacity(0.30), radius: 4, y: 2)
                .offset(x: clamped * usable)
        }
        .frame(maxHeight: .infinity)
        .contentShape(Rectangle())
        .gesture(
            DragGesture(minimumDistance: 0).onChanged { gesture in
                let position = min(max((gesture.location.x - thumb / 2) / usable, 0), 1)
                value = range.lowerBound + Double(position) * (range.upperBound - range.lowerBound)
            }
        )
    }
}
