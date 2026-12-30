import SwiftUI

/// Tip selector: bill amount, preset tip percentage chips and the tip and total they produce.
public struct VLTipSelector: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Int
    private let bill: Double
    private let percentages: [Int]
    private let currency: String
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        bill: Double = 48.5,
        percentages: [Int] = [10, 15, 18, 20],
        currency: String = "$",
        initialPercent: Int = 18,
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.bill = max(bill, 0)
        self.percentages = percentages
        self.currency = currency
        self.onSelect = onSelect
        let initial = percentages.firstIndex(of: initialPercent) ?? 0
        self._selected = State(initialValue: initial)
    }

    private var index: Int {
        guard !percentages.isEmpty else { return 0 }
        return min(selected, percentages.count - 1)
    }
    private var percent: Int { percentages.isEmpty ? 0 : percentages[index] }
    private var tip: Double { bill * Double(percent) / 100 }
    private var total: Double { bill + tip }

    private func money(_ value: Double) -> String {
        String(format: "%@%.2f", currency, value)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            Text("Bill \(money(bill))")
                .font(.system(size: bodySize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(theme.ink)
            HStack(spacing: VLSpace.s1) {
                ForEach(Array(percentages.enumerated()), id: \.offset) { position, value in
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = position }
                        onSelect?(value)
                    } label: {
                        Text("\(value)%")
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(position == index ? theme.onAccent : theme.ink)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(position == index ? theme.accent : theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("\(value) percent tip")
                    .accessibilityAddTraits(position == index ? [.isSelected] : [])
                }
            }
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Tip")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    Text(money(tip))
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                }
                Spacer()
                VStack(alignment: .trailing, spacing: 2) {
                    Text("Total")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    Text(money(total))
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                }
            }
            .padding(VLSpace.s3)
            .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
