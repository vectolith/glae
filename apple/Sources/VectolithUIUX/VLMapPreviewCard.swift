import SwiftUI

/// Map preview card with a pin, place name and address, plus directions and details actions.
public struct VLMapPreviewCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded = false
    private let place: String
    private let address: String
    private let distance: String
    private let onDirections: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        place: String = "GLÆ Studio",
        address: String = "24 Market Street, San Francisco",
        distance: String = "1.2 mi away",
        onDirections: (() -> Void)? = nil
    ) {
        self.place = place
        self.address = address
        self.distance = distance
        self.onDirections = onDirections
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                    VStack(spacing: 2) {
                        Image(systemName: "mappin.circle.fill")
                            .font(.system(size: 22))
                            .foregroundStyle(theme.ink)
                        Text(distance)
                            .font(.system(size: captionSize - 1))
                            .foregroundStyle(theme.inkMuted)
                    }
                }
                .frame(maxWidth: .infinity, minHeight: expanded ? 180 : 110)
                .animation(reduceMotion ? nil : VLMotion.easing, value: expanded)
                .accessibilityLabel("Map preview for \(place)")
                VStack(alignment: .leading, spacing: 2) {
                    Text(place)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(address)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    if expanded {
                        Text(distance)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                    }
                }
                HStack(spacing: VLSpace.s2) {
                    Button {
                        onDirections?()
                    } label: {
                        Text("Directions")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Open directions to \(place)")
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
                    } label: {
                        Text(expanded ? "Less" : "Details")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel(expanded ? "Hide map details" : "Show map details")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
