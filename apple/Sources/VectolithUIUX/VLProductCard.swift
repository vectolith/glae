import SwiftUI

/// Product card with a media panel, title, price, rating, badge and add-to-cart action.
public struct VLProductCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var added = false
    private let title: String
    private let price: String
    private let rating: Double
    private let badge: String?
    private let soldOut: Bool
    private let onAdd: (() -> Void)?
    private let onOpen: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Everyday Tote",
        price: String = "$48.00",
        rating: Double = 4.6,
        badge: String? = "New",
        soldOut: Bool = false,
        onAdd: (() -> Void)? = nil,
        onOpen: (() -> Void)? = nil
    ) {
        self.title = title
        self.price = price
        self.rating = rating
        self.badge = badge
        self.soldOut = soldOut
        self.onAdd = onAdd
        self.onOpen = onOpen
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                ZStack(alignment: .topLeading) {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                        .frame(height: 120)
                        .overlay(
                            Image(systemName: "bag")
                                .font(.system(size: 30, weight: .regular))
                                .foregroundStyle(theme.inkMuted)
                        )
                        .accessibilityHidden(true)
                    if let badge {
                        Text(badge.uppercased())
                            .font(.system(size: captionSize - 2, weight: .bold))
                            .tracking(0.5)
                            .foregroundStyle(theme.onAccent)
                            .padding(.horizontal, VLSpace.s2)
                            .padding(.vertical, 4)
                            .background(theme.accent, in: Capsule())
                            .padding(VLSpace.s2)
                    }
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    HStack {
                        Text(price)
                            .font(.system(size: bodySize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.ink)
                        Spacer()
                        HStack(spacing: 2) {
                            VLIconView(.star, size: VLIcon.small, tint: theme.inkMuted)
                            Text(String(format: "%.1f", rating))
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkMuted)
                        }
                    }
                }
                if soldOut {
                    Text("Sold out")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(maxWidth: .infinity, minHeight: 44)
                } else {
                    Button {
                        added.toggle()
                        onAdd?()
                    } label: {
                        HStack(spacing: 4) {
                            if added { VLIconView(.check, size: VLIcon.small, tint: theme.ink) }
                            Text(added ? "Added" : "Add to cart")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(added ? theme.ink : theme.onAccent)
                        }
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(added ? theme.surfaceRaised : theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(added ? "\(title) added to cart" : "Add \(title) to cart")
                }
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .contentShape(Rectangle())
        .onTapGesture { onOpen?() }
    }
}
