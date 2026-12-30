import SwiftUI

/// Invoice card: invoice number, customer, amount, due date, status badge and a mark-paid action.
public struct VLInvoiceCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var paid: Bool
    private let number: String
    private let customer: String
    private let amount: String
    private let due: String
    private let onMarkPaid: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        number: String = "INV-2041",
        customer: String = "GLÆ Studio",
        amount: String = "$1,280.00",
        due: String = "Jan 4",
        paid: Bool = false,
        onMarkPaid: (() -> Void)? = nil
    ) {
        self.number = number
        self.customer = customer
        self.amount = amount
        self.due = due
        self.onMarkPaid = onMarkPaid
        self._paid = State(initialValue: paid)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.receipt, size: VLIcon.medium, tint: theme.ink)
                Column(alignment: .leading, spacing: 1) {
                    Text(number)
                        .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.ink)
                    Text(customer)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                Text(paid ? "Paid" : "Due")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(paid ? theme.onAccent : theme.ink)
                    .padding(.horizontal, VLSpace.s2)
                    .padding(.vertical, 3)
                    .background(paid ? theme.accent : theme.surfaceRaised, in: Capsule())
            }
            HStack(alignment: .firstTextBaseline) {
                Text(amount)
                    .font(.system(size: VLTypography.title, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                Spacer()
                Text(paid ? "Settled" : "Due \(due)")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            if !paid {
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { paid = true }
                    onMarkPaid?()
                } label: {
                    Text("Mark as paid")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background(theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Mark invoice \(number) as paid")
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
