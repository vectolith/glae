import SwiftUI

/// Countdown display: tabular time remaining with progress bar and start, pause and reset controls.
public struct VLCountdownDisplay: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    private let seconds: Int
    private let total: Int
    private let label: String
    private let running: Bool
    private let onToggle: (() -> Void)?
    private let onReset: (() -> Void)?
    @ScaledMetric(relativeTo: .display) private var displaySize: CGFloat = VLTypography.display
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        seconds: Int = 125,
        total: Int = 300,
        label: String = "Focus session",
        running: Bool = false,
        onToggle: (() -> Void)? = nil,
        onReset: (() -> Void)? = nil
    ) {
        self.seconds = max(seconds, 0)
        self.total = max(total, 1)
        self.label = label
        self.running = running
        self.onToggle = onToggle
        self.onReset = onReset
    }

    private func clock(_ value: Int) -> String {
        String(format: "%d:%02d", value / 60, value % 60)
    }

    private var fraction: Double { min(max(Double(seconds) / Double(total), 0), 1) }
    private var finished: Bool { seconds <= 0 }

    public var body: some View {
        VStack(spacing: VLSpace.s3) {
            Text(clock(seconds))
                .font(.system(size: displaySize, weight: .semibold, design: .monospaced))
                .monospacedDigit()
                .foregroundStyle(finished ? theme.danger : theme.ink)
                .accessibilityLabel("\(label), \(clock(seconds)) remaining")
            Text(label)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule().fill(theme.surfaceRaised)
                    Capsule()
                        .fill(theme.accent)
                        .frame(width: max(6, geo.size.width * CGFloat(fraction)))
                }
            }
            .frame(height: 8)
            .accessibilityHidden(true)
            HStack(spacing: VLSpace.s3) {
                Button { onToggle?() } label: {
                    VLIconView(running ? .pause : .play, size: VLIcon.medium, tint: theme.onAccent)
                        .frame(width: 52, height: 52)
                        .background(theme.accent, in: Circle())
                        .frame(minWidth: 44, minHeight: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || finished)
                .accessibilityLabel(running ? "Pause countdown" : "Start countdown")
                Button { onReset?() } label: {
                    VLIconView(.refresh, size: VLIcon.medium, tint: theme.ink)
                        .frame(width: 52, height: 52)
                        .background(theme.surfaceRaised, in: Circle())
                        .frame(minWidth: 44, minHeight: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Reset countdown")
            }
        }
        .padding(VLSpace.s4)
        .frame(maxWidth: .infinity)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
