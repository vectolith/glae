import SwiftUI

/// Cart line item with a thumbnail, name, variant, quantity stepper, price and remove action.
public struct VLCartLine: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var quantity: Int
    private let name: String
    private let variant: String
    private let price: String
    private let unavailable: Bool
    private let onQuantityChange: ((Int) -> Void)?
    private let onRemove: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Everyday Tote",
        variant: String = "Black · One size",
        price: String = "$48.00",
        quantity: Int = 1,
        unavailable: Bool = false,
        onQuantityChange: ((Int) -> Void)? = nil,
        onRemove: (() -> Void)? = nil
    ) {
        self.name = name
        self.variant = variant
        self.price = price
        self.unavailable = unavailable
        self.onQuantityChange = onQuantityChange
        self.onRemove = onRemove
        self._quantity = State(initialValue: max(1, quantity))
    }

    private func setQuantity(_ next: Int) {
        let clamped = max(1, min(99, next))
        quantity = clamped
        onQuantityChange?(clamped)
    }

    public var body: some View {
        HStack(alignment: .top, spacing: VLSpace.s3) {
            RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                .fill(theme.surfaceRaised)
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                .frame(width: 56, height: 56)
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 4) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Text(unavailable ? "Unavailable" : variant)
                    .font(.system(size: captionSize))
                    .foregroundStyle(unavailable ? theme.danger : theme.inkMuted)
                    .lineLimit(1)
                HStack(spacing: VLSpace.s1) {
                    Button { setQuantity(quantity - 1) } label: {
                        Text("−")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(width: 44, height: 44)
                            .background(theme.surfaceRaised, in: Circle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || unavailable || quantity <= 1)
                    .accessibilityLabel("Decrease quantity")

                    Text("\(quantity)")
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                        .frame(minWidth: 28)

                    Button { setQuantity(quantity + 1) } label: {
                        Text("+")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(width: 44, height: 44)
                            .background(theme.surfaceRaised, in: Circle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || unavailable)
                    .accessibilityLabel("Increase quantity")
                }
            }
            Spacer(minLength: VLSpace.s2)
            VStack(alignment: .trailing, spacing: VLSpace.s2) {
                Text(price)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(unavailable ? theme.inkMuted : theme.ink)
                Button { onRemove?() } label: {
                    Text("Remove")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.danger)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                }
                .buttonStyle(.plain)
                .disabled(!isEnabled)
                .accessibilityLabel("Remove \(name)")
            }
        }
        .padding(VLSpace.s3)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
    }
}
