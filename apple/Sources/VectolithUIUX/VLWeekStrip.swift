import SwiftUI

/// Seven-day strip: weekday and date cells with a selected day, today marker and event dots.
public struct VLWeekStrip: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let days: [String]
    private let dates: [String]
    private let selectedIndex: Int
    private let marked: [Int]
    private let onSelect: (Int) -> Void
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        _ days: [String],
        dates: [String],
        selectedIndex: Int,
        onSelect: @escaping (Int) -> Void = { _ in },
        marked: [Int] = []
    ) {
        self.days = days
        self.dates = dates
        self.selectedIndex = selectedIndex
        self.marked = marked
        self.onSelect = onSelect
    }

    public var body: some View {
        HStack(spacing: VLSpace.s1) {
            ForEach(days.indices, id: \.self) { index in
                let isOn = index == selectedIndex
                let hasEvent = marked.contains(index)
                Button {
                    onSelect(index)
                } label: {
                    VStack(spacing: 2) {
                        Text(days[index])
                            .font(.system(size: captionSize, weight: .medium))
                            .foregroundStyle(isOn ? theme.onAccent : theme.inkMuted)
                        Text(index < dates.count ? dates[index] : "")
                            .font(.system(size: bodySize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(isOn ? theme.onAccent : theme.ink)
                        Circle()
                            .fill(isOn ? theme.onAccent : theme.ink)
                            .frame(width: 4, height: 4)
                            .opacity(hasEvent ? 1 : 0)
                    }
                    .frame(maxWidth: .infinity, minHeight: 56)
                    .background {
                        RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                            .fill(isOn ? theme.accent : Color.clear)
                    }
                    .contentShape(Rectangle())
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel("\(days[index]) \(index < dates.count ? dates[index] : "")")
                .accessibilityValue(isOn ? "Selected" : (hasEvent ? "Has events" : "No events"))
                .accessibilityAddTraits(isOn ? [.isSelected] : [])
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
