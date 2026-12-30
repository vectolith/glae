import SwiftUI

/// Feature comparison table across plans with check and dash marks and a highlighted plan column.
public struct VLComparisonTable: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var highlight: Int
    private let plans: [String]
    private let features: [String]
    private let included: [[Bool]]
    private let onSelectPlan: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        plans: [String] = ["Free", "Pro"],
        features: [String] = ["Components", "Themes", "Support"],
        included: [[Bool]] = [[true, true], [true, true], [false, true]],
        highlight: Int = 1,
        onSelectPlan: ((Int) -> Void)? = nil
    ) {
        self.plans = plans
        self.features = features
        self.included = included
        self.onSelectPlan = onSelectPlan
        self._highlight = State(initialValue: highlight)
    }

    private func mark(_ row: Int, _ plan: Int) -> String {
        guard included.indices.contains(row), included[row].indices.contains(plan) else { return "–" }
        return included[row][plan] ? "✓" : "–"
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(spacing: 0) {
                HStack(spacing: 0) {
                    Text("Feature")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    ForEach(Array(plans.enumerated()), id: \.offset) { i, plan in
                        Button {
                            highlight = i
                            onSelectPlan?(i)
                        } label: {
                            Text(plan)
                                .font(.system(size: captionSize, weight: highlight == i ? .bold : .semibold))
                                .foregroundStyle(highlight == i ? theme.ink : theme.inkMuted)
                                .frame(width: 64).frame(minHeight: 44)
                                .background(highlight == i ? theme.surfaceRaised : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous))
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("\(plan) plan column")
                        .accessibilityAddTraits(highlight == i ? [.isSelected] : [])
                    }
                }
                ForEach(Array(features.enumerated()), id: \.offset) { row, feature in
                    HStack(spacing: 0) {
                        Text(feature)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        ForEach(Array(plans.enumerated()), id: \.offset) { col, _ in
                            Text(mark(row, col))
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(included.indices.contains(row) && included[row].indices.contains(col) && included[row][col] ? theme.ink : theme.inkMuted)
                                .frame(width: 64).frame(minHeight: 44)
                                .background(highlight == col ? theme.surfaceRaised : Color.clear)
                                .accessibilityLabel("\(feature), \(plans[col]): \(included.indices.contains(row) && included[row].indices.contains(col) && included[row][col] ? "included" : "not included")")
                        }
                    }
                    Divider().overlay(theme.line)
                }
            }
            .padding(VLSpace.s3)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
