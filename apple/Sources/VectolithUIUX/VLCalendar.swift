import SwiftUI

/// Month grid with one selected day, today outlined, and month stepping.
public struct VLCalendar: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var selection: Date
    private let range: ClosedRange<Date>?
    @State private var month: Date
    private let calendar = Calendar.current
    private let days = ["S", "M", "T", "W", "T", "F", "S"]

    public init(selection: Binding<Date>, range: ClosedRange<Date>? = nil) {
        self._selection = selection
        self.range = range
        self._month = State(initialValue: selection.wrappedValue)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(spacing: VLSpace.s3) {
                HStack {
                    Button { step(-1) } label: { Image(systemName: "chevron.left") }
                        .frame(minWidth: 44, minHeight: 44)
                        .accessibilityLabel("Previous month")
                    Spacer()
                    Text(month, format: .dateTime.month(.wide).year())
                        .font(.system(size: VLTypography.title, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .accessibilityAddTraits(.isHeader)
                    Spacer()
                    Button { step(1) } label: { Image(systemName: "chevron.right") }
                        .frame(minWidth: 44, minHeight: 44)
                        .accessibilityLabel("Next month")
                }
                .foregroundStyle(theme.ink)
                LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 7), spacing: VLSpace.s1) {
                    ForEach(days.indices, id: \.self) { i in
                        Text(days[i]).font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                    }
                    ForEach(Array(cells().enumerated()), id: \.offset) { _, day in
                        if let day {
                            dayCell(day)
                        } else {
                            Color.clear.frame(height: 36)
                        }
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .frame(maxWidth: .infinity)
    }

    @ViewBuilder private func dayCell(_ day: Date) -> some View {
        let selected = calendar.isDate(day, inSameDayAs: selection)
        let today = calendar.isDateInToday(day)
        let disabled = range.map { !$0.contains(day) } ?? false
        Button {
            withAnimation(VLMotion.easing) { selection = day }
        } label: {
            Text("\(calendar.component(.day, from: day))")
                .font(.system(size: VLTypography.caption, weight: .semibold))
                .monospacedDigit()
                .frame(minWidth: 36, minHeight: 36)
                .foregroundStyle(selected ? theme.onAccent : theme.ink)
                .background(selected ? theme.accent : Color.clear, in: Capsule())
                .overlay(Capsule().stroke(today && !selected ? theme.lineStrong : Color.clear, lineWidth: VLStroke.hairline))
        }
        .buttonStyle(.plain)
        .disabled(disabled)
        .opacity(disabled ? VLOpacity.disabled : 1)
        .accessibilityLabel(day.formatted(date: .long, time: .omitted))
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }

    private func step(_ delta: Int) {
        withAnimation(VLMotion.easing) {
            month = calendar.date(byAdding: .month, value: delta, to: month) ?? month
        }
    }

    private func cells() -> [Date?] {
        guard let start = calendar.date(from: calendar.dateComponents([.year, .month], from: month)),
              let range = calendar.range(of: .day, in: .month, for: start) else { return [] }
        let lead = calendar.component(.weekday, from: start) - 1
        var out = Array<Date?>(repeating: nil, count: lead)
        for d in range { out.append(calendar.date(byAdding: .day, value: d - 1, to: start)) }
        return out
    }
}
