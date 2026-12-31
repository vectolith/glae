import SwiftUI

/// Semicircular gauge: a rounded arc filled to a percentage, the reading and unit in the centre and
/// a caption below.
public struct VLGaugeChart: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let percent: Double
    private let value: String
    private let caption: String
    private let label: String
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        percent: Double = 72,
        value: String = "72",
        caption: String = "Mbps upload",
        label: String = "Connection speed"
    ) {
        self.percent = percent
        self.value = value
        self.caption = caption
        self.label = label
    }

    private var clamped: Double { min(max(percent, 0), 100) }
    private var tone: Color { clamped < 30 ? theme.danger : theme.accent }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            ZStack(alignment: .bottom) {
                ZStack {
                    Circle()
                        .trim(from: 0, to: 0.5)
                        .stroke(theme.line, style: StrokeStyle(lineWidth: 14, lineCap: .round))
                    Circle()
                        .trim(from: 0, to: 0.5 * CGFloat(clamped / 100))
                        .stroke(tone, style: StrokeStyle(lineWidth: 14, lineCap: .round))
                }
                .frame(width: 196, height: 196)
                .rotationEffect(.degrees(180))
                .frame(width: 196, height: 108, alignment: .top)
                .clipped()
                .accessibilityHidden(true)
                VStack(spacing: 2) {
                    Text(value)
                        .font(.system(size: titleSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Text(caption)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                .padding(.bottom, VLSpace.s1)
            }
            Text(label)
                .font(.system(size: captionSize, weight: .medium))
                .foregroundStyle(theme.inkMuted)
        }
        .frame(maxWidth: .infinity)
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(label), \(value) \(caption), \(Int(clamped.rounded())) percent")
    }
}
