import SwiftUI

/// Order item row with a thumbnail tile, name, options, quantity and line price.
public struct VLOrderItemRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let name: String
    private let options: String
    private let quantity: String
    private let price: String
    private let refunded: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "GLÆ Tee",
        options: String = "Black · M",
        quantity: String = "1",
        price: String = "$32.00",
        refunded: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.name = name
        self.options = options
        self.quantity = quantity
        self.price = price
        self.refunded = refunded
        self.onTap = onTap
    }

    private var accessibilityText: String {
        refunded ? "\(name), \(options), quantity \(quantity), \(price), refunded" : "\(name), \(options), quantity \(quantity), \(price)"
    }

    public var body: some View {
        Button {
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                    VLIconView(.image, size: VLIcon.medium, tint: theme.inkMuted)
                }
                .frame(width: 48, height: 48)
                .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(options)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    if refunded {
                        Text("Refunded")
                            .font(.system(size: captionSize - 1, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                    }
                }
                Spacer()
                VStack(alignment: .trailing, spacing: 2) {
                    Text(price)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(refunded ? theme.inkMuted : theme.ink)
                    Text("Qty \(quantity)")
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s2)
            .frame(minHeight: 56)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel(accessibilityText)
    }
}
