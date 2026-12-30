import SwiftUI

/// Voice waveform of vertical bars with played and unplayed split, seek and play control.
public struct VLVoiceWaveform: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var playing: Bool
    @State private var position: Double
    private let levels: [Double]
    private let duration: String
    private let onTogglePlay: ((Bool) -> Void)?
    private let onSeek: ((Double) -> Void)?

    public init(
        levels: [Double] = [0.3, 0.5, 0.8, 0.4, 0.9, 0.6, 0.35, 0.7, 0.85, 0.5, 0.4, 0.75, 0.9, 0.45, 0.6, 0.3],
        progress: Double = 0.4,
        playing: Bool = false,
        duration: String = "0:24",
        onTogglePlay: ((Bool) -> Void)? = nil,
        onSeek: ((Double) -> Void)? = nil
    ) {
        self.levels = levels
        self.duration = duration
        self.onTogglePlay = onTogglePlay
        self.onSeek = onSeek
        self._position = State(initialValue: progress)
        self._playing = State(initialValue: playing)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { playing.toggle() }
                onTogglePlay?(playing)
            } label: {
                ZStack {
                    Circle().fill(theme.accent)
                    VLIconView(playing ? .pause : .play, size: VLIcon.medium, tint: theme.onAccent)
                }
                .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(playing ? "Pause voice note" : "Play voice note")
            GeometryReader { geo in
                HStack(alignment: .center, spacing: 2) {
                    ForEach(Array(levels.enumerated()), id: \.offset) { index, level in
                        Capsule()
                            .fill(Double(index) / Double(max(levels.count - 1, 1)) <= position ? theme.ink : theme.inkFaint)
                            .frame(width: 3, height: CGFloat(8 + level * 28))
                    }
                }
                .frame(width: geo.size.width, height: geo.size.height, alignment: .leading)
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onEnded { value in
                            let f = min(max(value.location.x / max(geo.size.width, 1), 0), 1)
                            position = f
                            onSeek?(f)
                        }
                )
            }
            .frame(height: 44)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("Waveform, \(Int(position * 100)) percent played")
            Text(duration)
                .font(.system(size: VLTypography.caption, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(theme.inkMuted)
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
