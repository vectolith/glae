import SwiftUI

/// Date chip: compact day tile with weekday, day number and month, selectable as a date picker.
public struct VLDateChip: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Bool
    private let weekday: String
    private let day: String
    private let month: String
    private let onSelect: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        weekday: String = "Sat",
        day: String = "4",
        month: String = "Jan",
        selected: Bool = false,
        onSelect: ((Bool) -> Void)? = nil
    ) {
        self.weekday = weekday
        self.day = day
        self.month = month
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { selected.toggle() }
            onSelect?(selected)
        } label: {
            VStack(spacing: 2) {
                Text(weekday.uppercased())
                    .font(.system(size: captionSize - 1, weight: .semibold))
                    .foregroundStyle(selected ? theme.onAccent : theme.inkMuted)
                Text(day)
                    .font(.system(size: titleSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(selected ? theme.onAccent : theme.ink)
                Text(month)
                    .font(.system(size: captionSize))
                    .foregroundStyle(selected ? theme.onAccent : theme.inkMuted)
            }
            .frame(width: 56).frame(minHeight: 72)
            .background(selected ? theme.accent : theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(selected ? theme.accent : theme.line, lineWidth: VLStroke.hairline))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(weekday) \(month) \(day)")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }
}
