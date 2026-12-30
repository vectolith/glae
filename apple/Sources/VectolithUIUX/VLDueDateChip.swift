import SwiftUI

/// Due date chip: calendar icon, due date and relative status that toggles done when tapped.
public struct VLDueDateChip: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var done: Bool
    private let date: String
    private let label: String
    private let urgent: Bool
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        date: String = "Jan 4",
        label: String = "Due soon",
        urgent: Bool = true,
        done: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.date = date
        self.label = label
        self.urgent = urgent
        self.onToggle = onToggle
        self._done = State(initialValue: done)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { done.toggle() }
            onToggle?(done)
        } label: {
            HStack(spacing: VLSpace.s1) {
                VLIconView(done ? .checkCircle : .calendar, size: VLIcon.small, tint: done ? theme.onAccent : (urgent ? theme.danger : theme.ink))
                Text(date)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(done ? theme.onAccent : theme.ink)
                Text(done ? "Done" : label)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(done ? theme.onAccent : (urgent ? theme.danger : theme.inkMuted))
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 44)
            .background(done ? theme.accent : theme.surfaceRaised, in: Capsule())
            .overlay(Capsule().stroke(urgent && !done ? theme.danger : theme.line, lineWidth: VLStroke.hairline))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(date), \(done ? "done" : label)")
        .accessibilityHint(done ? "Marks the task not done" : "Marks the task done")
        .accessibilityAddTraits(done ? [.isSelected] : [])
    }
}
