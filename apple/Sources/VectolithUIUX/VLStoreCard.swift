import SwiftUI

/// Store card with a storefront icon tile, store name, category, star rating and open status.
public struct VLStoreCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let name: String
    private let category: String
    private let rating: String
    private let reviews: String
    private let verified: Bool
    private let open: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "GLÆ Store",
        category: String = "Design goods",
        rating: String = "4.8",
        reviews: String = "2.4k",
        verified: Bool = true,
        open: Bool = true,
        onTap: (() -> Void)? = nil
    ) {
        self.name = name
        self.category = category
        self.rating = rating
        self.reviews = reviews
        self.verified = verified
        self.open = open
        self.onTap = onTap
    }

    public var body: some View {
        Button {
            onTap?()
        } label: {
            VLGlassSurface(.surface) {
                HStack(spacing: VLSpace.s3) {
                    ZStack {
                        RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                            .fill(theme.surfaceRaised)
                        VLIconView(.storefront, size: VLIcon.large, tint: theme.ink)
                    }
                    .frame(width: 48, height: 48)
                    .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 3) {
                        HStack(spacing: 4) {
                            Text(name)
                                .font(.system(size: bodySize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                            if verified {
                                VLIconView(.verified, size: VLIcon.medium, tint: theme.ink)
                            }
                        }
                        Text(category)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                        HStack(spacing: 4) {
                            VLIconView(.star, size: VLIcon.small, tint: theme.ink)
                            Text("\(rating) (\(reviews))")
                                .font(.system(size: captionSize))
                                .monospacedDigit()
                                .foregroundStyle(theme.inkBody)
                        }
                    }
                    Spacer()
                    Text(open ? "Open" : "Closed")
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(open ? theme.onAccent : theme.inkMuted)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 4)
                        .background(open ? theme.accent : theme.surfaceRaised, in: Capsule())
                }
                .padding(VLSpace.s3)
            }
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(name), \(category), \(rating) stars from \(reviews) reviews, \(open ? "open" : "closed")")
    }
}
