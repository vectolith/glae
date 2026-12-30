import SwiftUI

/// Task row with a checkbox, title, due date and priority indicator.
public struct VLTaskRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var checked: Bool
    private let title: String
    private let due: String
    private let priority: String
    private let overdue: Bool
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Review component specs",
        due: String = "Due today",
        priority: String = "High",
        overdue: Bool = false,
        done: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.due = due
        self.priority = priority
        self.overdue = overdue
        self.onToggle = onToggle
        self._checked = State(initialValue: done)
    }

    public var body: some View {
        HStack(alignment: .center, spacing: VLSpace.s3) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { checked.toggle() }
                onToggle?(checked)
            } label: {
                Image(systemName: checked ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 20))
                    .foregroundStyle(checked ? theme.accent : theme.inkMuted)
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(checked ? "Mark \(title) not done" : "Mark \(title) done")
            .accessibilityAddTraits(checked ? [.isSelected] : [])
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: bodySize))
                    .strikethrough(checked)
                    .foregroundStyle(checked ? theme.inkMuted : theme.ink)
                Text(due)
                    .font(.system(size: captionSize))
                    .foregroundStyle(overdue && !checked ? theme.danger : theme.inkMuted)
            }
            Spacer()
            Text(priority)
                .font(.system(size: captionSize - 1, weight: .bold))
                .foregroundStyle(overdue && !checked ? theme.onDanger : theme.inkBody)
                .padding(.horizontal, VLSpace.s2)
                .padding(.vertical, 3)
                .background(overdue && !checked ? theme.danger : theme.surfaceRaised, in: Capsule())
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s1)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled || checked ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
    }
}
