import SwiftUI

/// Rating summary with average score, star row, total count and a five-bar distribution.
public struct VLStarSummary: View {
    @Environment(\.vlTheme) private var theme
    private let rating: Double
    private let count: Int
    private let distribution: [Double]
    private let loading: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .largeTitle) private var displaySize: CGFloat = VLTypography.display

    public init(
        rating: Double = 4.6,
        count: Int = 128,
        distribution: [Double] = [0.7, 0.12, 0.08, 0.05, 0.05],
        loading: Bool = false
    ) {
        self.rating = rating
        self.count = count
        self.distribution = distribution
        self.loading = loading
    }

    private func share(_ index: Int) -> Double {
        guard distribution.indices.contains(index) else { return 0 }
        return min(1, max(0, distribution[index]))
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(alignment: .center, spacing: VLSpace.s4) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(String(format: "%.1f", rating))
                        .font(.system(size: displaySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    HStack(spacing: 1) {
                        ForEach(0..<5, id: \.self) { _ in
                            VLIconView(.star, size: captionSize, tint: theme.ink)
                        }
                    }
                    .accessibilityHidden(true)
                    Text(count == 0 ? "No ratings yet" : "\(count) ratings")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(minWidth: 92, alignment: .leading)
                VStack(spacing: 4) {
                    ForEach(0..<5, id: \.self) { index in
                        HStack(spacing: VLSpace.s2) {
                            HStack(spacing: 1) {
                                Text("\(5 - index)")
                                    .font(.system(size: captionSize))
                                    .foregroundStyle(theme.inkMuted)
                                VLIconView(.star, size: 10, tint: theme.inkMuted)
                            }
                            .frame(width: 28, alignment: .leading)
                            GeometryReader { geo in
                                ZStack(alignment: .leading) {
                                    Capsule().fill(theme.line)
                                    Capsule().fill(theme.accent).frame(width: max(0, geo.size.width * share(index)))
                                }
                            }
                            .frame(height: 4)
                            Text("\(Int((share(index) * 100).rounded()))%")
                                .font(.system(size: captionSize))
                                .monospacedDigit()
                                .foregroundStyle(theme.inkMuted)
                                .frame(width: 34, alignment: .trailing)
                        }
                    }
                }
                .opacity(loading ? VLOpacity.disabled : 1)
            }
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(count == 0 ? "No ratings yet" : "Rated \(String(format: "%.1f", rating)) out of 5 from \(count) ratings")
    }
}
