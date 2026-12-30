import SwiftUI

/// Horizontal row of filter chips with counts, single selection and a clear-all action.
public struct VLFilterBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let labels: [String]
    private let counts: [Int]
    private let selected: Int
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        labels: [String] = ["All", "Open", "Closed"],
        counts: [Int] = [],
        selected: Int = 0,
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.labels = labels
        self.counts = counts
        self.selected = selected
        self.onSelect = onSelect
    }

    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: VLSpace.s2) {
                ForEach(Array(labels.enumerated()), id: \.offset) { index, label in
                    let on = index == selected
                    Button { onSelect?(index) } label: {
                        HStack(spacing: VLSpace.s1) {
                            Text(label)
                                .font(.system(size: captionSize, weight: .semibold))
                            if index < counts.count {
                                Text("\(counts[index])")
                                    .font(.system(size: captionSize))
                                    .monospacedDigit()
                                    .foregroundStyle(on ? theme.onAccent.opacity(0.75) : theme.inkMuted)
                            }
                        }
                        .foregroundStyle(on ? theme.onAccent : theme.ink)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(on ? theme.accent : theme.surfaceRaised, in: Capsule())
                        .overlay(Capsule().strokeBorder(on ? Color.clear : theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(index < counts.count ? "\(label), \(counts[index]) items" : label)
                    .accessibilityAddTraits(on ? [.isSelected] : [])
                }
            }
            .padding(.vertical, VLSpace.s1)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
