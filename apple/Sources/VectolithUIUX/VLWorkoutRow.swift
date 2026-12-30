import SwiftUI

/// Activity row for a workout: type icon, title, duration, calories and distance, expanding to
/// show pace and heart-rate zone details on tap.
public struct VLWorkoutRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded: Bool
    private let icon: VLSymbol
    private let title: String
    private let duration: String
    private let calories: String
    private let distance: String
    private let detail: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Morning run",
        duration: String = "32:10",
        calories: String = "284 kcal",
        distance: String = "5.2 km",
        detail: String = "Avg pace 6:11 /km · Zone 3",
        icon: VLSymbol = .run,
        expandedInitially: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.duration = duration
        self.calories = calories
        self.distance = distance
        self.detail = detail
        self.icon = icon
        self.onToggle = onToggle
        self._expanded = State(initialValue: expandedInitially)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
                onToggle?(expanded)
            } label: {
                HStack(spacing: VLSpace.s3) {
                    VLIconView(icon, size: VLIcon.large, tint: theme.ink)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(title)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .lineLimit(1)
                        Text("\(duration) · \(calories) · \(distance)")
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                            .lineLimit(1)
                    }
                    Spacer()
                    VLIconView(expanded ? .chevronUp : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 56)
                .contentShape(Rectangle())
            }
            .buttonStyle(VLPressableStyle())
            .accessibilityLabel("\(title), \(duration), \(calories), \(distance)")
            .accessibilityHint(expanded ? "Collapses workout details" : "Shows workout details")
            .accessibilityValue(expanded ? "Expanded" : "Collapsed")
            if expanded {
                Text(detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkBody)
                    .padding(.horizontal, VLSpace.s3)
                    .padding(.bottom, VLSpace.s3)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .transition(.opacity)
            }
        }
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
