import SwiftUI

/// Usage meter card showing consumption against a limit with a progress bar, percentage and an upgrade action.
public struct VLUsageCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    private let title: String
    private let used: Double
    private let limit: Double
    private let unit: String
    private let actionTitle: String?
    private let loading: Bool
    private let onAction: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Storage",
        used: Double = 6.4,
        limit: Double = 10,
        unit: String = "GB",
        actionTitle: String? = "Upgrade",
        loading: Bool = false,
        onAction: (() -> Void)? = nil
    ) {
        self.title = title
        self.used = used
        self.limit = limit
        self.unit = unit
        self.actionTitle = actionTitle
        self.loading = loading
        self.onAction = onAction
    }

    private var fraction: Double { limit > 0 ? min(1, max(0, used / limit)) : 0 }
    private var hot: Bool { fraction >= 0.9 }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Text(String(format: "%.1f / %.1f %@", used, limit, unit))
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
                GeometryReader { geo in
                    ZStack(alignment: .leading) {
                        Capsule().fill(theme.line)
                        Capsule()
                            .fill(hot ? theme.danger : theme.accent)
                            .frame(width: max(0, geo.size.width * fraction))
                    }
                }
                .frame(height: 6)
                .animation(reduceMotion ? nil : VLMotion.easing, value: fraction)
                .accessibilityHidden(true)
                HStack {
                    Text("\(Int((fraction * 100).rounded()))% used\(hot ? " · almost full" : "")")
                        .font(.system(size: captionSize))
                        .foregroundStyle(hot ? theme.danger : theme.inkMuted)
                    Spacer()
                    if let actionTitle, let onAction {
                        Button(action: onAction) {
                            Text(loading ? "Loading…" : actionTitle)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                                .background(theme.surfaceRaised, in: Capsule())
                                .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(loading)
                        .accessibilityLabel(actionTitle)
                    }
                }
            }
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(title): \(String(format: "%.1f", used)) of \(String(format: "%.1f", limit)) \(unit) used, \(Int((fraction * 100).rounded())) percent")
    }
}
