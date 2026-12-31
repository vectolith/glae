import SwiftUI

/// Video trimmer: a filmstrip with two draggable handles that mark the kept span, with duration and
/// trimmed length readouts.
public struct VLVideoTrimmer: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var low: Double
    @State private var high: Double
    @State private var lowAnchor: Double
    @State private var highAnchor: Double
    private let duration: String
    private let selection: String
    private let onTrim: ((Double, Double) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        start: Double = 0.15,
        end: Double = 0.85,
        duration: String = "0:42",
        selection: String = "0:24",
        onTrim: ((Double, Double) -> Void)? = nil
    ) {
        self.duration = duration
        self.selection = selection
        self.onTrim = onTrim
        self._low = State(initialValue: start)
        self._high = State(initialValue: end)
        self._lowAnchor = State(initialValue: start)
        self._highAnchor = State(initialValue: end)
    }

    private func handle() -> some View {
        RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
            .fill(theme.accent)
            .frame(width: 22, height: 56)
            .overlay(RoundedRectangle(cornerRadius: 1, style: .continuous).fill(theme.onAccent).frame(width: 2, height: 18))
            .frame(width: 44, height: 60)
            .contentShape(Rectangle())
    }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            HStack {
                Text(duration)
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkMuted)
                Spacer(minLength: VLSpace.s2)
                Text(selection)
                    .font(.system(size: captionSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
            }
            GeometryReader { geo in
                let w = max(geo.size.width, 1)
                ZStack(alignment: .leading) {
                    HStack(spacing: 2) {
                        ForEach(0..<8, id: \.self) { _ in
                            RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                .fill(theme.surfaceRaised)
                                .frame(maxWidth: .infinity)
                        }
                    }
                    .frame(height: 56)
                    .accessibilityHidden(true)
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .fill(theme.scrim.opacity(0.45))
                        .frame(width: w * CGFloat(low), height: 56)
                        .accessibilityHidden(true)
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .fill(theme.scrim.opacity(0.45))
                        .frame(width: w * CGFloat(max(0, 1 - high)), height: 56)
                        .offset(x: w * CGFloat(high))
                        .accessibilityHidden(true)
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .strokeBorder(theme.accent, lineWidth: 2)
                        .frame(width: w * CGFloat(max(0.02, high - low)), height: 56)
                        .offset(x: w * CGFloat(low))
                        .accessibilityHidden(true)
                    handle()
                        .offset(x: w * CGFloat(low) - 22)
                        .gesture(
                            DragGesture(minimumDistance: 0)
                                .onChanged { value in
                                    low = min(max(lowAnchor + Double(value.translation.width / w), 0), high - 0.08)
                                    onTrim?(low, high)
                                }
                                .onEnded { _ in lowAnchor = low }
                        )
                        .disabled(!isEnabled)
                        .accessibilityLabel("Trim start")
                        .accessibilityValue("\(Int((low * 100).rounded())) percent")
                    handle()
                        .offset(x: w * CGFloat(high) - 22)
                        .gesture(
                            DragGesture(minimumDistance: 0)
                                .onChanged { value in
                                    high = max(min(highAnchor + Double(value.translation.width / w), 1), low + 0.08)
                                    onTrim?(low, high)
                                }
                                .onEnded { _ in highAnchor = high }
                        )
                        .disabled(!isEnabled)
                        .accessibilityLabel("Trim end")
                        .accessibilityValue("\(Int((high * 100).rounded())) percent")
                }
            }
            .frame(height: 60)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
