import SwiftUI

/// Uptime history strip: one bar per day coloured by status with an uptime figure and the selected
/// day's state below.
public struct VLUptimeBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Int?
    private let title: String
    private let uptime: String
    private let days: [Int]
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Uptime · 30 days",
        uptime: String = "99.94%",
        days: [Int] = [0, 0, 0, 0, 0, 1, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.title = title
        self.uptime = uptime
        self.days = days
        self.onSelect = onSelect
    }

    private func tone(_ state: Int) -> Color {
        switch state {
        case 2: return theme.danger
        case 1: return theme.inkMuted
        default: return theme.accent
        }
    }

    private func stateLabel(_ state: Int) -> String {
        switch state {
        case 2: return "Down"
        case 1: return "Degraded"
        default: return "Operational"
        }
    }

    private var detail: String {
        guard let selected, selected < days.count else { return "All systems normal" }
        return "Day \(selected + 1) · \(stateLabel(days[selected]))"
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Spacer(minLength: VLSpace.s2)
                Text(uptime)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
            }
            HStack(alignment: .center, spacing: 2) {
                ForEach(days.indices, id: \.self) { index in
                    let isOn = selected == index
                    Button {
                        selected = index
                        onSelect?(index)
                    } label: {
                        RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                            .fill(tone(days[index]))
                            .frame(maxWidth: .infinity)
                            .frame(height: isOn ? 32 : 26)
                            .opacity(isOn || selected == nil ? 1 : 0.45)
                    }
                    .buttonStyle(.plain)
                    .frame(minWidth: 10, minHeight: 44)
                    .disabled(!isEnabled)
                    .accessibilityLabel("Day \(index + 1), \(stateLabel(days[index]))")
                }
            }
            .frame(height: 44)
            Text(detail)
                .font(.system(size: captionSize, weight: .medium))
                .foregroundStyle(theme.inkMuted)
                .monospacedDigit()
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
