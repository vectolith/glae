import SwiftUI

/// Circular goal progress with a center percentage, a label and a completed state.
public struct VLGoalRing: View {
    @Environment(\.vlTheme) private var theme
    private let value: Double
    private let label: String
    private let caption: String
    private let size: CGFloat
    private let lineWidth: CGFloat
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ value: Double,
        label: String = "Goal",
        caption: String = "",
        size: CGFloat = 132,
        lineWidth: CGFloat = 12
    ) {
        self.value = value
        self.label = label
        self.caption = caption
        self.size = size
        self.lineWidth = lineWidth
    }

    private var clamped: Double { min(max(value, 0), 1) }

    public var body: some View {
        ZStack {
            Circle()
                .stroke(theme.line, lineWidth: lineWidth)
            Circle()
                .trim(from: 0, to: CGFloat(clamped))
                .stroke(theme.accent, style: StrokeStyle(lineWidth: lineWidth, lineCap: .round))
                .rotationEffect(.degrees(-90))
            VStack(spacing: 2) {
                if clamped >= 1 {
                    Image(systemName: "checkmark")
                        .font(.system(size: VLIcon.large, weight: .bold))
                        .foregroundStyle(theme.ink)
                } else {
                    Text("\(Int((clamped * 100).rounded()))%")
                        .font(.system(size: titleSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                }
                Text(label)
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(theme.inkMuted)
                if !caption.isEmpty {
                    Text(caption)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkFaint)
                }
            }
        }
        .frame(width: size, height: size)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(label) \(Int((clamped * 100).rounded())) percent complete\(caption.isEmpty ? "" : ", \(caption)")")
    }
}
