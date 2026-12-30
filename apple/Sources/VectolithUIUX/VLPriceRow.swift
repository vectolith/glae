import SwiftUI

/// Summary price row: a label and a tabular amount, with emphasis and discount tones.
public struct VLPriceRow: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    private let amount: String
    private let emphasized: Bool
    private let discount: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title

    public init(_ label: String, amount: String, emphasized: Bool = false, discount: Bool = false) {
        self.label = label
        self.amount = amount
        self.emphasized = emphasized
        self.discount = discount
    }

    public var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
            Text(label)
                .font(.system(size: emphasized ? titleSize : bodySize, weight: emphasized ? .semibold : .regular))
                .foregroundStyle(discount ? theme.inkMuted : (emphasized ? theme.ink : theme.inkBody))
            Spacer(minLength: VLSpace.s2)
            Text(amount)
                .font(.system(size: emphasized ? titleSize : bodySize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(discount ? theme.inkMuted : theme.ink)
        }
        .frame(minHeight: 28)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(label): \(amount)")
    }
}
