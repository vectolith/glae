import SwiftUI

/// Bullet chart: a horizontal bar for the current value against a target tick, with the value and
/// target written above.
public struct VLBulletChart: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    private let value: Double
    private let target: Double
    private let maxValue: Double
    private let valueText: String
    private let targetText: String
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "Monthly revenue",
        value: Double = 18400,
        target: Double = 25000,
        max: Double = 30000,
        valueText: String = "$18.4k",
        targetText: String = "$25k target"
    ) {
        self.label = label
        self.value = value
        self.target = target
        self.maxValue = max
        self.valueText = valueText
        self.targetText = targetText
    }

    private func fraction(_ amount: Double) -> CGFloat {
        guard maxValue > 0 else { return 0 }
        return CGFloat(min(max(amount / maxValue, 0), 1))
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
                Text(label)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Spacer(minLength: VLSpace.s2)
                Text(valueText)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
            }
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(theme.line)
                        .frame(height: 12)
                        .frame(maxHeight: .infinity, alignment: .center)
                    Capsule()
                        .fill(value >= target ? theme.accent : theme.ink.opacity(0.55))
                        .frame(width: max(12, geo.size.width * fraction(value)), height: 12)
                    RoundedRectangle(cornerRadius: 1, style: .continuous)
                        .fill(theme.ink)
                        .frame(width: 2, height: 24)
                        .offset(x: max(0, geo.size.width * fraction(target) - 1))
                }
                .frame(height: 24)
            }
            .frame(height: 24)
            Text(targetText)
                .font(.system(size: captionSize))
                .monospacedDigit()
                .foregroundStyle(theme.inkMuted)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(label), \(valueText), \(targetText)")
    }
}
