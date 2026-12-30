import SwiftUI
import Combine

/// Stopwatch display with an elapsed time, lap list and start / lap / reset controls.
public struct VLStopwatchDisplay: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var elapsed: Double = 0
    @State private var running = false
    @State private var laps: [String] = []
    private let onToggle: ((Bool) -> Void)?
    private let timer = Timer.publish(every: 0.1, on: .main, in: .common).autoconnect()
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(onToggle: ((Bool) -> Void)? = nil) {
        self.onToggle = onToggle
    }

    private func format(_ seconds: Double) -> String {
        let tenths = Int((seconds * 10).rounded())
        let mins = tenths / 600
        let secs = (tenths % 600) / 10
        return String(format: "%02d:%02d.%d", mins, secs, tenths % 10)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(spacing: VLSpace.s3) {
                Text(format(elapsed))
                    .font(.system(size: 44, weight: .semibold, design: .rounded))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .accessibilityLabel("Elapsed \(format(elapsed))")
                HStack(spacing: VLSpace.s2) {
                    Button {
                        running.toggle()
                        onToggle?(running)
                    } label: {
                        Text(running ? "Stop" : (elapsed > 0 ? "Resume" : "Start"))
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(minWidth: 88, minHeight: 44)
                            .background(running ? theme.inkMuted : theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(running ? "Stop stopwatch" : "Start stopwatch")
                    Button {
                        guard running else { return }
                        laps.insert(format(elapsed), at: 0)
                    } label: {
                        Text("Lap")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(minWidth: 76, minHeight: 44)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || !running)
                    .accessibilityLabel("Record lap")
                    Button {
                        running = false
                        elapsed = 0
                        laps = []
                    } label: {
                        Text("Reset")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(minWidth: 76, minHeight: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || elapsed == 0)
                    .accessibilityLabel("Reset stopwatch")
                }
                if !laps.isEmpty {
                    VStack(alignment: .leading, spacing: VLSpace.s1) {
                        ForEach(Array(laps.enumerated()), id: \.offset) { i, lap in
                            HStack {
                                Text("Lap \(laps.count - i)")
                                    .font(.system(size: captionSize))
                                    .foregroundStyle(theme.inkMuted)
                                Spacer()
                                Text(lap)
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .monospacedDigit()
                                    .foregroundStyle(theme.ink)
                            }
                        }
                    }
                    .padding(VLSpace.s3)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                }
            }
            .padding(VLSpace.s4)
            .onReceive(timer) { _ in
                if running { elapsed += 0.1 }
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
