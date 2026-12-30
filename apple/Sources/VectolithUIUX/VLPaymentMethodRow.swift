import SwiftUI

/// Saved payment method row with brand mark, masked number, expiry and a selected or expired state.
public struct VLPaymentMethodRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Bool
    private let brand: String
    private let last4: String
    private let expiry: String
    private let expired: Bool
    private let onSelect: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        brand: String = "Visa",
        last4: String = "4242",
        expiry: String = "08/29",
        selected: Bool = false,
        expired: Bool = false,
        onSelect: (() -> Void)? = nil
    ) {
        self.brand = brand
        self.last4 = last4
        self.expiry = expiry
        self.expired = expired
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        Button {
            selected = true
            onSelect?()
        } label: {
            HStack(spacing: VLSpace.s3) {
                Text(brand.uppercased())
                    .font(.system(size: captionSize - 2, weight: .bold))
                    .tracking(0.6)
                    .foregroundStyle(theme.ink)
                    .frame(width: 52, height: 34)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.small))
                    .overlay(RoundedRectangle(cornerRadius: VLRadius.small).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text("•••• \(last4)")
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Text(expired ? "Expired \(expiry)" : "Expires \(expiry)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(expired ? theme.danger : theme.inkMuted)
                }
                Spacer(minLength: VLSpace.s2)
                ZStack {
                    Circle().strokeBorder(selected ? theme.accent : theme.lineStrong, lineWidth: selected ? 2 : 1)
                        .frame(width: 22, height: 22)
                    if selected {
                        Circle().fill(theme.accent).frame(width: 10, height: 10)
                    }
                }
                .accessibilityHidden(true)
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(maxWidth: .infinity, minHeight: 56, alignment: .leading)
            .background(selected ? theme.surfaceRaised : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.medium))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium).strokeBorder(selected ? theme.lineStrong : theme.line, lineWidth: VLStroke.hairline))
            .contentShape(Rectangle())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled || expired)
        .opacity(isEnabled && !expired ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(brand) ending \(last4), \(expired ? "expired" : "expires \(expiry)")")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }
}
