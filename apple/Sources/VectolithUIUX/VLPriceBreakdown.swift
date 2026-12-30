import SwiftUI

/// Price breakdown: collapsible subtotal, shipping, tax and discount rows with the final total.
public struct VLPriceBreakdown: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded: Bool
    private let labels: [String]
    private let values: [String]
    private let totalLabel: String
    private let total: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        labels: [String] = ["Subtotal", "Shipping", "Tax", "Discount"],
        values: [String] = ["$86.00", "$6.00", "$7.20", "-$10.00"],
        totalLabel: String = "Total",
        total: String = "$89.20",
        expanded: Bool = true,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.labels = labels
        self.values = values
        self.totalLabel = totalLabel
        self.total = total
        self.onToggle = onToggle
        self._expanded = State(initialValue: expanded)
    }

    private func value(_ index: Int) -> String { index < values.count ? values[index] : "" }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
                onToggle?(expanded)
            } label: {
                HStack(spacing: VLSpace.s2) {
                    Text(totalLabel)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Text(total)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    VLIconView(expanded ? .chevronUp : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                }
                .frame(minHeight: 44)
                .contentShape(Rectangle())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(totalLabel) \(total)")
            .accessibilityHint(expanded ? "Hides the price rows" : "Shows the price rows")
            .accessibilityValue(expanded ? "Expanded" : "Collapsed")
            if expanded {
                VStack(alignment: .leading, spacing: VLSpace.s1) {
                    ForEach(Array(labels.enumerated()), id: \.offset) { index, label in
                        HStack {
                            Text(label)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkMuted)
                            Spacer()
                            Text(value(index))
                                .font(.system(size: captionSize))
                                .monospacedDigit()
                                .foregroundStyle(label.lowercased().contains("discount") ? theme.ink : theme.inkBody)
                        }
                        .frame(minHeight: 24)
                    }
                }
                .padding(.top, VLSpace.s1)
                .overlay(Rectangle().fill(theme.line).frame(height: VLStroke.hairline), alignment: .top)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
