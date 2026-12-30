import SwiftUI

/// Weekly streak calendar: a row of day tiles marking active days and today, with the running
/// streak count; tap a day to select it.
public struct VLStreakCalendar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Int?
    private let days: [String]
    private let activeDays: [Int]
    private let today: Int
    private let streak: Int
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        days: [String] = ["M", "T", "W", "T", "F", "S", "S"],
        activeDays: [Int] = [0, 1, 2, 3, 4],
        today: Int = 4,
        streak: Int = 5,
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.days = days
        self.activeDays = activeDays
        self.today = today
        self.streak = streak
        self.onSelect = onSelect
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.fire, size: VLIcon.medium, tint: theme.ink)
                Text("\(streak) day streak")
                    .font(.system(size: VLTypography.body, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer()
                Text("This week")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            HStack(spacing: VLSpace.s1) {
                ForEach(Array(days.enumerated()), id: \.offset) { index, label in
                    let isActive = activeDays.contains(index)
                    let isSelected = selected == index
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = index }
                        onSelect?(index)
                    } label: {
                        VStack(spacing: VLSpace.s1) {
                            Text(label)
                                .font(.system(size: captionSize, weight: .medium))
                                .foregroundStyle(theme.inkMuted)
                            ZStack {
                                Circle()
                                    .fill(isActive ? theme.accent : theme.surfaceRaised)
                                    .frame(width: 32, height: 32)
                                if isActive {
                                    VLIconView(.check, size: VLIcon.small, tint: theme.onAccent)
                                } else {
                                    Circle().fill(theme.line).frame(width: 4, height: 4)
                                }
                                if index == today {
                                    Circle().stroke(theme.lineStrong, lineWidth: VLStroke.underline).frame(width: 38, height: 38)
                                }
                            }
                            .frame(width: 44, height: 44)
                        }
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("\(label)\(isActive ? ", active" : ", rest day")\(index == today ? ", today" : "")")
                    .accessibilityAddTraits(isSelected ? [.isSelected] : [])
                }
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
