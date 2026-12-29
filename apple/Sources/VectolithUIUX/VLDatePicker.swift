import SwiftUI

/// Glass date row and month grid: the chosen day is filled white, today keeps a hairline ring.
public struct VLDatePicker: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    @Binding private var date: Date
    private let calendar: Calendar
    private let showsTime: Bool
    @State private var month: Date

    public init(
        _ title: String,
        date: Binding<Date>,
        showsTime: Bool = false,
        calendar: Calendar = .current
    ) {
        self.title = title
        self._date = date
        self.showsTime = showsTime
        self.calendar = calendar
        let start = calendar.date(from: calendar.dateComponents([.year, .month], from: date.wrappedValue)) ?? date.wrappedValue
        self._month = State(initialValue: start)
    }

    private var dateText: String {
        let formatter = DateFormatter()
        formatter.calendar = calendar
        formatter.dateFormat = showsTime ? "EEE, MMM d · h:mm a" : "EEE, MMM d"
        return formatter.string(from: date)
    }

    private var monthText: String {
        let formatter = DateFormatter()
        formatter.calendar = calendar
        formatter.dateFormat = "MMMM yyyy"
        return formatter.string(from: month)
    }

    private var weekdaySymbols: [String] {
        let symbols = calendar.veryShortStandaloneWeekdaySymbols
        let first = calendar.firstWeekday - 1
        return Array(symbols[first...] + symbols[..<first])
    }

    private var days: [Date?] {
        guard let range = calendar.range(of: .day, in: .month, for: month),
              let first = calendar.date(from: calendar.dateComponents([.year, .month], from: month)) else { return [] }
        let leading = (calendar.component(.weekday, from: first) - calendar.firstWeekday + 7) % 7
        var cells: [Date?] = Array(repeating: nil, count: leading)
        for offset in 0..<range.count {
            cells.append(calendar.date(byAdding: .day, value: offset, to: first))
        }
        return cells
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack {
                Text(title).font(.system(size: VLTypography.body)).foregroundStyle(theme.inkBody)
                Spacer(minLength: VLSpace.s2)
                Text(dateText)
                    .font(.system(size: VLTypography.body, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
            }
            VStack(spacing: VLSpace.s2) {
                HStack {
                    Text(monthText)
                        .font(.system(size: VLTypography.caption, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    monthButton("chevron.left", step: -1)
                    monthButton("chevron.right", step: 1)
                }
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 4), count: 7), spacing: 6) {
                    ForEach(weekdaySymbols.indices, id: \.self) { index in
                        Text(weekdaySymbols[index])
                            .font(.system(size: 10, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(maxWidth: .infinity)
                    }
                    ForEach(days.indices, id: \.self) { index in
                        if let day = days[index] {
                            dayButton(day)
                        } else {
                            Color.clear.frame(height: 30)
                        }
                    }
                }
            }
        }
        .padding(14)
    }

    private func monthButton(_ systemName: String, step: Int) -> some View {
        Button {
            if let next = calendar.date(byAdding: .month, value: step, to: month) { month = next }
        } label: {
            Image(systemName: systemName)
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(theme.ink)
                .frame(width: 26, height: 26)
                .overlay { Circle().strokeBorder(theme.line, lineWidth: 1) }
        }
        .buttonStyle(.plain)
    }

    private func dayButton(_ day: Date) -> some View {
        let selected = calendar.isDate(day, inSameDayAs: date)
        let today = calendar.isDateInToday(day)
        return Button {
            date = day
        } label: {
            Text("\(calendar.component(.day, from: day))")
                .font(.system(size: 11, weight: selected ? .semibold : .regular))
                .monospacedDigit()
                .foregroundStyle(selected ? theme.onAccent : (today ? theme.ink : theme.inkBody))
                .frame(maxWidth: .infinity, minHeight: 30)
                .background {
                    if selected {
                        Capsule().fill(theme.accent)
                    } else if today {
                        Capsule().strokeBorder(theme.line, lineWidth: 1)
                    }
                }
        }
        .buttonStyle(.plain)
    }
}
