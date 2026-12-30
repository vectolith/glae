import SwiftUI

/// Step progress with numbered or checked markers, labels, a current step and an error state.
public struct VLProgressSteps: View {
    @Environment(\.vlTheme) private var theme
    private let steps: [String]
    private let current: Int
    private let failed: Bool
    private let vertical: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        steps: [String] = ["Account", "Payment", "Review"],
        current: Int = 1,
        failed: Bool = false,
        vertical: Bool = false
    ) {
        self.steps = steps
        self.current = current
        self.failed = failed
        self.vertical = vertical
    }

    private func marker(_ index: Int) -> some View {
        let done = index < current
        let isCurrent = index == current
        let error = failed && isCurrent
        return ZStack {
            Circle()
                .fill(done ? theme.accent : (error ? theme.danger : (isCurrent ? theme.surfaceRaised : Color.clear)))
                .overlay(Circle().strokeBorder(done || error ? Color.clear : (isCurrent ? theme.accent : theme.line), lineWidth: isCurrent ? 2 : 1))
            if done {
                Image(systemName: "checkmark")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(theme.onAccent)
            } else {
                Text(vertical || steps.count <= 4 ? "\(index + 1)" : "\(index + 1)")
                    .font(.system(size: captionSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(error ? theme.onDanger : (isCurrent ? theme.ink : theme.inkMuted))
            }
        }
        .frame(width: 28, height: 28)
        .accessibilityLabel("Step \(index + 1), \(steps[index])" + (done ? ", complete" : (error ? ", error" : (isCurrent ? ", current" : ""))))
    }

    private func label(_ index: Int) -> some View {
        let done = index < current
        let isCurrent = index == current
        return Text(steps[index])
            .font(.system(size: captionSize, weight: isCurrent ? .semibold : .regular))
            .foregroundStyle(failed && isCurrent ? theme.danger : (isCurrent ? theme.ink : (done ? theme.inkMuted : theme.inkFaint)))
            .lineLimit(1)
            .minimumScaleFactor(0.75)
    }

    public var body: some View {
        Group {
            if vertical {
                VStack(alignment: .leading, spacing: VLSpace.s3) {
                    ForEach(Array(steps.enumerated()), id: \.offset) { index, _ in
                        HStack(spacing: VLSpace.s2) {
                            marker(index)
                            label(index)
                        }
                    }
                }
            } else {
                HStack(alignment: .top, spacing: 0) {
                    ForEach(Array(steps.enumerated()), id: \.offset) { index, _ in
                        VStack(spacing: VLSpace.s2) {
                            HStack(spacing: 0) {
                                Rectangle()
                                    .fill(index <= current ? theme.accent : theme.line)
                                    .frame(height: 2)
                                    .opacity(index == 0 ? 0 : 1)
                                marker(index)
                                Rectangle()
                                    .fill(index < current ? theme.accent : theme.line)
                                    .frame(height: 2)
                                    .opacity(index == steps.count - 1 ? 0 : 1)
                            }
                            label(index)
                                .frame(maxWidth: .infinity)
                        }
                        .frame(maxWidth: .infinity)
                    }
                }
            }
        }
        .accessibilityElement(children: .contain)
    }
}
