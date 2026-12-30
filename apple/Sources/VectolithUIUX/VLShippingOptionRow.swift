import SwiftUI

/// Shipping options: a list of delivery methods with eta and price, each row selectable.
public struct VLShippingOptionRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Int
    private let options: [String]
    private let details: [String]
    private let prices: [String]
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        options: [String] = ["Standard", "Express", "Pickup"],
        details: [String] = ["3–5 days", "1–2 days", "Today"],
        prices: [String] = ["Free", "$12.00", "$4.00"],
        selected: Int = 0,
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.options = options
        self.details = details
        self.prices = prices
        self.onSelect = onSelect
        let initial = options.isEmpty ? 0 : min(max(selected, 0), options.count - 1)
        self._selected = State(initialValue: initial)
    }

    private func detail(_ index: Int) -> String { index < details.count ? details[index] : "" }
    private func price(_ index: Int) -> String { index < prices.count ? prices[index] : "" }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            ForEach(Array(options.enumerated()), id: \.offset) { index, name in
                let active = index == selected
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = index }
                    onSelect?(index)
                } label: {
                    HStack(spacing: VLSpace.s2) {
                        ZStack {
                            Circle()
                                .stroke(active ? theme.accent : theme.lineStrong, lineWidth: VLStroke.underline)
                                .frame(width: 22, height: 22)
                            if active {
                                Circle().fill(theme.accent).frame(width: 12, height: 12)
                            }
                        }
                        VStack(alignment: .leading, spacing: 2) {
                            Text(name)
                                .font(.system(size: bodySize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                            Text(detail(index))
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkMuted)
                        }
                        Spacer()
                        Text(price(index))
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.ink)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 56)
                    .background(active ? theme.surfaceRaised : theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                    .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(active ? theme.lineStrong : theme.line, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("\(name), \(detail(index)), \(price(index))")
                .accessibilityAddTraits(active ? [.isSelected] : [])
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
