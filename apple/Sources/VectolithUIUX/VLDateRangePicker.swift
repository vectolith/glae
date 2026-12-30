import SwiftUI

/// Two-date range calendar with month navigation, quick presets and a summary of the selected range.
public struct VLDateRangePicker: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var startDay: Int?
    @State private var endDay: Int?
    private let month: String
    private let days: Int
    private let presets: [String]
    private let onChange: ((Int, Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        month: String = "January 2027",
        days: Int = 31,
        startDay: Int? = nil,
        endDay: Int? = nil,
        presets: [String] = ["Last 7 days", "This month"],
        onChange: ((Int, Int) -> Void)? = nil
    ) {
        self.month = month
        self.days = days
        self.presets = presets
        self.onChange = onChange
        self._startDay = State(initialValue: startDay)
        self._endDay = State(initialValue: endDay)
    }

    private var summary: String {
        guard let startDay else { return "Select a start date" }
        guard let endDay else { return "Day \(startDay) – …" }
        return "Day \(startDay) – \(endDay)"
    }

    private func inRange(_ day: Int) -> Bool {
        guard let startDay, let endDay else { return false }
        return day > min(startDay, endDay) && day < max(startDay, endDay)
    }

    private func select(_ day: Int) {
        withAnimation(reduceMotion ? nil : VLMotion.easing) {
            if let start = startDay, endDay == nil, day != start {
                let lo = min(start, day)
                let hi = max(start, day)
                startDay = lo
                endDay = hi
                onChange?(lo, hi)
            } else {
                startDay = day
                endDay = nil
            }
        }
    }

    private func applyPreset(_ index: Int) {
        let span = min(days, 7 + index * 7)
        withAnimation(reduceMotion ? nil : VLMotion.easing) {
            startDay = 1
            endDay = span
        }
        onChange?(1, span)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack {
                    Text(month)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer(minLength: VLSpace.s2)
                    Text(summary)
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: VLSpace.s2) {
                        ForEach(Array(presets.enumerated()), id: \.offset) { index, preset in
                            Button { applyPreset(index) } label: {
                                Text(preset)
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                    .padding(.horizontal, VLSpace.s3)
                                    .frame(minHeight: 44)
                                    .background(theme.surfaceRaised, in: Capsule())
                                    .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(!isEnabled)
                            .accessibilityLabel("Preset \(preset)")
                        }
                    }
                }
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: VLSpace.s1), count: 7), spacing: VLSpace.s1) {
                    ForEach(1...max(1, days), id: \.self) { day in
                        let selected = day == startDay || day == endDay
                        Button { select(day) } label: {
                            Text("\(day)")
                                .font(.system(size: captionSize, weight: selected ? .semibold : .regular))
                                .monospacedDigit()
                                .foregroundStyle(selected ? theme.onAccent : theme.ink)
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(selected ? theme.accent : (inRange(day) ? theme.surfaceRaised : Color.clear), in: RoundedRectangle(cornerRadius: VLRadius.small))
                        }
                        .buttonStyle(.plain)
                        .disabled(!isEnabled)
                        .accessibilityLabel("Day \(day)")
                        .accessibilityAddTraits(selected ? [.isSelected] : [])
                    }
                }
            }
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
