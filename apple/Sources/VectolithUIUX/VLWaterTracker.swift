import SwiftUI

/// Water intake tracker: a row of glass fill markers that fill as you log water, with the count,
/// daily goal and add and remove controls.
public struct VLWaterTracker: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var count: Int
    private let goal: Int
    private let onCountChange: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(count: Int = 4, goal: Int = 8, onCountChange: ((Int) -> Void)? = nil) {
        let safeGoal = max(goal, 1)
        self.goal = safeGoal
        self.onCountChange = onCountChange
        self._count = State(initialValue: min(max(count, 0), safeGoal))
    }

    private func set(_ next: Int) {
        let clamped = min(max(next, 0), goal)
        count = clamped
        onCountChange?(clamped)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.waterDrop, size: VLIcon.medium, tint: theme.ink)
                VStack(alignment: .leading, spacing: 1) {
                    Text("Water")
                        .font(.system(size: VLTypography.body, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text("\(count) of \(goal) glasses")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                Button { set(count - 1) } label: {
                    VLIconView(.remove, size: VLIcon.medium, tint: theme.ink)
                        .frame(width: 44, height: 44)
                        .background(theme.surfaceRaised, in: Circle())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || count <= 0)
                .accessibilityLabel("Remove a glass")
                Button { set(count + 1) } label: {
                    VLIconView(.add, size: VLIcon.medium, tint: theme.onAccent)
                        .frame(width: 44, height: 44)
                        .background(theme.accent, in: Circle())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || count >= goal)
                .accessibilityLabel("Add a glass")
            }
            HStack(spacing: VLSpace.s1) {
                ForEach(0..<goal, id: \.self) { index in
                    Capsule()
                        .fill(index < count ? theme.accent : theme.surfaceRaised)
                        .frame(height: 10)
                }
            }
            .accessibilityHidden(true)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
    }
}
