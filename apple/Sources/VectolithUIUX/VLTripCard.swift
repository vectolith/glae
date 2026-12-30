import SwiftUI

/// Trip summary card with route, dates, status and a details toggle.
public struct VLTripCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded = false
    private let origin: String
    private let destination: String
    private let dates: String
    private let status: String
    private let details: [String]
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        origin: String = "JFK",
        destination: String = "LHR",
        dates: String = "Jan 12 – Jan 19",
        status: String = "Confirmed",
        details: [String] = ["Flight GL 204 · 7:30 pm", "Seat 12A · Window", "Hotel check-in Jan 12"],
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.origin = origin
        self.destination = destination
        self.dates = dates
        self.status = status
        self.details = details
        self.onToggle = onToggle
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack {
                    Text("\(origin) → \(destination)")
                        .font(.system(size: titleSize * 0.8, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Text(status)
                        .font(.system(size: captionSize - 1, weight: .bold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 3)
                        .background(theme.accent, in: Capsule())
                }
                Text(dates)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                if expanded {
                    VStack(alignment: .leading, spacing: VLSpace.s2) {
                        ForEach(details, id: \.self) { line in
                            Text(line)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                        }
                    }
                }
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
                    onToggle?(expanded)
                } label: {
                    Text(expanded ? "Hide details" : "Show details")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .frame(minHeight: 44)
                        .padding(.horizontal, VLSpace.s3)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(expanded ? "Hide trip details" : "Show trip details")
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
