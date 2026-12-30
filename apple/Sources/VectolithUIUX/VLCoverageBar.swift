import SwiftUI

/// Coverage bar: line and branch coverage percentages with a target marker and a metric switch.
public struct VLCoverageBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var showSecondary = false
    private let primaryLabel: String
    private let secondaryLabel: String
    private let primaryPercent: Int
    private let secondaryPercent: Int
    private let target: Int
    private let onChange: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        primaryLabel: String = "Lines",
        secondaryLabel: String = "Branches",
        primaryPercent: Int = 86,
        secondaryPercent: Int = 74,
        target: Int = 80,
        onChange: ((String) -> Void)? = nil
    ) {
        self.primaryLabel = primaryLabel
        self.secondaryLabel = secondaryLabel
        self.primaryPercent = min(max(primaryPercent, 0), 100)
        self.secondaryPercent = min(max(secondaryPercent, 0), 100)
        self.target = min(max(target, 0), 100)
        self.onChange = onChange
    }

    private var percent: Int { showSecondary ? secondaryPercent : primaryPercent }
    private var label: String { showSecondary ? secondaryLabel : primaryLabel }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(alignment: .firstTextBaseline) {
                Text(label)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer()
                Text("\(percent)%")
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(percent >= target ? theme.ink : theme.danger)
                Text(" / target \(target)%")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule().fill(theme.surfaceRaised)
                    Capsule()
                        .fill(percent >= target ? theme.accent : theme.danger)
                        .frame(width: max(6, geo.size.width * CGFloat(percent) / 100))
                    Rectangle()
                        .fill(theme.ink)
                        .frame(width: 2)
                        .offset(x: max(0, geo.size.width * CGFloat(target) / 100 - 1))
                }
            }
            .frame(height: 10)
            .accessibilityHidden(true)
            HStack(spacing: VLSpace.s1) {
                metricButton(primaryLabel, isSecondary: false)
                metricButton(secondaryLabel, isSecondary: true)
                Spacer()
                Text(percent >= target ? "On target" : "Below target")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(percent >= target ? theme.inkMuted : theme.danger)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }

    private func metricButton(_ title: String, isSecondary: Bool) -> some View {
        let active = showSecondary == isSecondary
        return Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { showSecondary = isSecondary }
            onChange?(title)
        } label: {
            Text(title)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(active ? theme.onAccent : theme.inkMuted)
                .padding(.horizontal, VLSpace.s2)
                .frame(minHeight: 44)
                .background(active ? theme.accent : theme.surfaceRaised, in: Capsule())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .accessibilityLabel("\(title) coverage")
        .accessibilityAddTraits(active ? [.isSelected] : [])
    }
}
