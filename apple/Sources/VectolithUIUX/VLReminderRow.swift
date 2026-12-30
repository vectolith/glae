import SwiftUI

/// Reminder row with time, label, repeat text and a toggle to turn it on or off.
public struct VLReminderRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var on: Bool
    private let time: String
    private let label: String
    private let repeatText: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        time: String = "9:00 AM",
        label: String = "Daily standup",
        repeatText: String = "Every weekday",
        on: Bool = true,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.time = time
        self.label = label
        self.repeatText = repeatText
        self.onToggle = onToggle
        self._on = State(initialValue: on)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            VStack(alignment: .leading, spacing: 2) {
                Text(time)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(on ? theme.ink : theme.inkMuted)
                Text(label)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkBody)
                Text(repeatText)
                    .font(.system(size: captionSize - 1))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                on.toggle()
                onToggle?(on)
            } label: {
                ZStack(alignment: on ? .trailing : .leading) {
                    Capsule()
                        .fill(on ? theme.accent : theme.surfaceRaised)
                        .frame(width: 52, height: 32)
                        .overlay(Capsule().strokeBorder(theme.line, lineWidth: on ? 0 : VLStroke.hairline))
                    Circle()
                        .fill(on ? theme.onAccent : theme.inkMuted)
                        .frame(width: 26, height: 26)
                        .padding(3)
                }
                .frame(width: 44, height: 44)
                .animation(VLMotion.easing, value: on)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(on ? "Turn off reminder \(label)" : "Turn on reminder \(label)")
            .accessibilityAddTraits(on ? [.isSelected] : [])
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
