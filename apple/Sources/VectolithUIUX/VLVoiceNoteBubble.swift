import SwiftUI

/// Voice message bubble with a play control, a progress-filled waveform and its duration.
public struct VLVoiceNoteBubble: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let duration: String
    private let progress: Double
    private let outgoing: Bool
    private let playing: Bool
    private let onPlay: () -> Void
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    private let bars: [CGFloat] = [6, 12, 18, 10, 22, 14, 8, 16, 20, 11, 7, 15]

    public init(
        duration: String,
        progress: Double = 0,
        outgoing: Bool = false,
        playing: Bool = false,
        onPlay: @escaping () -> Void = {}
    ) {
        self.duration = duration
        self.progress = min(max(progress, 0), 1)
        self.outgoing = outgoing
        self.playing = playing
        self.onPlay = onPlay
    }

    private var foreground: Color { outgoing ? theme.onAccent : theme.ink }
    private var barBase: Color { outgoing ? theme.onAccent : theme.ink }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            Button(action: onPlay) {
                Image(systemName: playing ? "pause.fill" : "play.fill")
                    .font(.system(size: VLIcon.medium, weight: .semibold))
                    .foregroundStyle(outgoing ? theme.accent : theme.onAccent)
                    .frame(width: 36, height: 36)
                    .background(outgoing ? theme.onAccent : theme.accent, in: Circle())
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(playing ? "Pause voice message" : "Play voice message")
            HStack(alignment: .center, spacing: 2) {
                ForEach(bars.indices, id: \.self) { index in
                    Capsule()
                        .fill(barBase.opacity(Double(index) / Double(bars.count) <= progress ? 1 : 0.35))
                        .frame(width: 2, height: bars[index] * 1.4)
                }
            }
            Text(duration)
                .font(.system(size: captionSize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(foreground.opacity(0.85))
                .padding(.trailing, VLSpace.s2)
        }
        .padding(.leading, VLSpace.s1)
        .padding(.trailing, VLSpace.s1)
        .frame(minHeight: 52)
        .background {
            if outgoing {
                Capsule().fill(theme.accent)
            } else {
                VLGlassSurface(.pill) { Color.clear }
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
