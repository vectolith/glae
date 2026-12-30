import SwiftUI

/// Circular timer with a progress arc, tabular time readout, optional label and play/pause control.
public struct VLTimerRing: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let progress: Double
    private let time: String
    private let label: String
    private let running: Bool
    private let countdown: Bool
    private let onToggle: (() -> Void)?
    private let size: CGFloat = 148
    private let lineWidth: CGFloat = 10
    @ScaledMetric(relativeTo: .title) private var timeSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ progress: Double,
        time: String = "00:00",
        label: String = "",
        running: Bool = false,
        countdown: Bool = true,
        onToggle: (() -> Void)? = nil
    ) {
        self.progress = progress
        self.time = time
        self.label = label
        self.running = running
        self.countdown = countdown
        self.onToggle = onToggle
    }

    private var clamped: Double { min(max(progress, 0), 1) }
    private var arc: Double { countdown ? 1 - clamped : clamped }

    public var body: some View {
        VStack(spacing: VLSpace.s3) {
            ZStack {
                Circle().stroke(theme.line, lineWidth: lineWidth)
                Circle()
                    .trim(from: 0, to: CGFloat(arc))
                    .stroke(theme.accent, style: StrokeStyle(lineWidth: lineWidth, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                VStack(spacing: 2) {
                    Text(time)
                        .font(.system(size: timeSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    if !label.isEmpty {
                        Text(label)
                            .font(.system(size: captionSize, weight: .medium))
                            .foregroundStyle(theme.inkMuted)
                    }
                }
            }
            .frame(width: size, height: size)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("\(label.isEmpty ? "Timer" : label), \(time)\(countdown ? " remaining" : " elapsed")")
            if let onToggle {
                Button(action: onToggle) {
                    Image(systemName: running ? "pause.fill" : "play.fill")
                        .font(.system(size: VLIcon.medium, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .frame(width: 48, height: 48)
                        .background(theme.accent, in: Circle())
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(running ? "Pause timer" : "Start timer")
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
