import SwiftUI

/// CI pipeline steps across stages with passed, running, queued and failed states.
public struct VLPipelineSteps: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var current: Int
    private let steps: [String]
    private let onAdvance: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        steps: [String] = ["Install", "Lint", "Test", "Build", "Deploy"],
        current: Int = 2,
        onAdvance: ((Int) -> Void)? = nil
    ) {
        self.steps = steps
        self.onAdvance = onAdvance
        self._current = State(initialValue: current)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s1) {
                ForEach(Array(steps.enumerated()), id: \.offset) { index, step in
                    VStack(spacing: VLSpace.s1) {
                        ZStack {
                            Circle()
                                .fill(index < current ? theme.accent : (index == current ? theme.surfaceRaised : theme.surface))
                                .frame(width: 24, height: 24)
                                .overlay(Circle().stroke(index == current ? theme.accent : theme.line, lineWidth: index == current ? 2 : VLStroke.hairline))
                            if index < current {
                                VLIconView(.check, size: VLIcon.small, tint: theme.onAccent)
                            } else if index == current {
                                VLIconView(.sync, size: VLIcon.small, tint: theme.ink)
                            }
                        }
                        Text(step)
                            .font(.system(size: captionSize - 1, weight: .semibold))
                            .foregroundStyle(index <= current ? theme.ink : theme.inkMuted)
                            .lineLimit(1)
                    }
                    .frame(maxWidth: .infinity)
                    if index < steps.count - 1 {
                        Rectangle()
                            .fill(index < current ? theme.accent : theme.line)
                            .frame(height: 2)
                            .frame(maxWidth: 18)
                            .padding(.bottom, 18)
                    }
                }
            }
            HStack {
                Text("\(steps[max(0, min(current, steps.count - 1))]) · \(current < steps.count ? "running" : "done")")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                Spacer()
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) {
                        current = current < steps.count ? current + 1 : 0
                    }
                    onAdvance?(current)
                } label: {
                    Text(current < steps.count ? "Run next" : "Restart")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(current < steps.count ? "Run next pipeline step" : "Restart pipeline")
            }
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
