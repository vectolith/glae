import SwiftUI

/// Weekly availability grid: one toggle per day and time slot with a header of days and a live count
/// of open slots.
public struct VLAvailabilityGrid: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var cells: [Bool]
    private let days: [String]
    private let slots: [String]
    private let onToggle: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        days: [String] = ["Mon", "Tue", "Wed", "Thu", "Fri"],
        slots: [String] = ["9:00", "10:00", "11:00", "13:00", "14:00", "15:00"],
        available: [Bool] = [true, true, false, true, false, true, false, true, true, true, true, true, true, false, false, false, true, true, true, true, true, false, true, true, false, false, true, false, true, true],
        onToggle: ((Int) -> Void)? = nil
    ) {
        self.days = days
        self.slots = slots
        self.onToggle = onToggle
        self._cells = State(initialValue: available)
    }

    private var openCount: Int { cells.filter { $0 }.count }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text("\(openCount) slots open this week")
                .font(.system(size: captionSize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(theme.inkMuted)
            HStack(spacing: VLSpace.s1) {
                Color.clear.frame(width: 44, height: 1)
                ForEach(days.indices, id: \.self) { day in
                    Text(days[day])
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(maxWidth: .infinity)
                }
            }
            .accessibilityHidden(true)
            ForEach(slots.indices, id: \.self) { slot in
                HStack(spacing: VLSpace.s1) {
                    Text(slots[slot])
                        .font(.system(size: captionSize, weight: .medium))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                        .frame(width: 44, alignment: .leading)
                    ForEach(days.indices, id: \.self) { day in
                        let index = slot * days.count + day
                        let isOn = index < cells.count && cells[index]
                        Button {
                            if index < cells.count { cells[index].toggle() }
                            onToggle?(index)
                        } label: {
                            RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                .fill(isOn ? theme.accent : theme.surfaceRaised)
                                .overlay(RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous).strokeBorder(isOn ? theme.accent : theme.line, lineWidth: VLStroke.hairline))
                                .frame(height: 32)
                                .frame(maxWidth: .infinity)
                                .frame(height: 44)
                                .contentShape(Rectangle())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("\(days[day]) \(slots[slot])")
                        .accessibilityValue(isOn ? "Available" : "Unavailable")
                    }
                }
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
