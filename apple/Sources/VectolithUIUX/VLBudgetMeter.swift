import SwiftUI

/// Budget meter: category chips over a spend meter with spent and limit amounts and a remaining
/// or over-budget state.
public struct VLBudgetMeter: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Int = 0
    private let categories: [String]
    private let spent: [Double]
    private let limits: [Double]
    private let currency: String
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        categories: [String] = ["Groceries", "Dining", "Transport"],
        spent: [Double] = [420, 180, 60],
        limits: [Double] = [600, 300, 120],
        currency: String = "$",
        onSelect: ((String) -> Void)? = nil
    ) {
        self.categories = categories
        self.spent = spent
        self.limits = limits
        self.currency = currency
        self.onSelect = onSelect
    }

    private var index: Int {
        guard !categories.isEmpty else { return 0 }
        return min(selected, categories.count - 1)
    }
    private var spentValue: Double { index < spent.count ? spent[index] : 0 }
    private var limitValue: Double { max(index < limits.count ? limits[index] : 0, 1) }
    private var fraction: Double { min(max(spentValue / limitValue, 0), 1) }
    private var over: Bool { spentValue > limitValue }

    private func money(_ value: Double) -> String {
        String(format: "%@%.0f", currency, value)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s1) {
                ForEach(Array(categories.enumerated()), id: \.offset) { position, name in
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = position }
                        onSelect?(name)
                    } label: {
                        Text(name)
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(position == index ? theme.onAccent : theme.ink)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(position == index ? theme.accent : theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(name)
                    .accessibilityAddTraits(position == index ? [.isSelected] : [])
                }
            }
            HStack(alignment: .firstTextBaseline) {
                Text(money(spentValue))
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(over ? theme.danger : theme.ink)
                Text(" of \(money(limitValue))")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                Spacer()
                Text(over ? "Over by \(money(spentValue - limitValue))" : "\(money(limitValue - spentValue)) left")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(over ? theme.danger : theme.inkMuted)
            }
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule().fill(theme.surfaceRaised)
                    Capsule()
                        .fill(over ? theme.danger : theme.accent)
                        .frame(width: max(6, geo.size.width * CGFloat(fraction)))
                }
            }
            .frame(height: 10)
            .accessibilityHidden(true)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
