import SwiftUI

/// Video player frame: a 16:9 stage with a centred play control, play and pause, a scrubbable
/// progress bar with elapsed and total time, and a mute toggle, all on 44pt targets.
public struct VLVideoPlayer: View {
    @Environment(\.vlTheme) private var theme
    public enum Playback: String { case idle, playing, paused, buffering, ended }
    private let title: String
    private let total: Double
    @Binding private var time: Double
    @State private var state: Playback
    @State private var muted = false

    public init(title: String = "", duration: Double = 90, time: Binding<Double>, state: Playback = .idle) {
        self.title = title
        self.total = max(duration, 1)
        self._time = time
        self._state = State(initialValue: state)
    }

    private func clock(_ value: Double) -> String {
        let seconds = Int(max(0, value).rounded())
        return String(format: "%d:%02d", seconds / 60, seconds % 60)
    }

    private var active: Bool { state == .playing || state == .buffering }

    private func toggle() {
        switch state {
        case .playing, .buffering: state = .paused
        case .paused, .idle: state = .playing
        case .ended:
            time = 0
            state = .playing
        }
    }

    public var body: some View {
        VStack(spacing: 0) {
            ZStack {
                LinearGradient(colors: [theme.surfaceRaised, theme.canvas], startPoint: .topLeading, endPoint: .bottomTrailing)
                if state == .buffering {
                    ProgressView().tint(theme.ink).accessibilityLabel("Buffering")
                } else if !active {
                    Button(action: toggle) {
                        Image(systemName: state == .ended ? "arrow.counterclockwise" : "play.fill")
                            .font(.system(size: VLIcon.large, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(width: 56, height: 56)
                            .background(theme.accent, in: Circle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(state == .ended ? "Replay" : "Play")
                }
                if !title.isEmpty {
                    VStack {
                        Spacer()
                        HStack {
                            Text(title)
                                .font(.system(size: VLTypography.caption, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .padding(.vertical, VLSpace.s2)
                                .background(theme.scrim.opacity(VLOpacity.scrim), in: Capsule())
                                .padding(VLSpace.s3)
                            Spacer()
                        }
                    }
                }
            }
            .aspectRatio(16.0 / 9.0, contentMode: .fit)
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
            .onTapGesture { toggle() }

            HStack(spacing: VLSpace.s2) {
                Button(action: toggle) {
                    Image(systemName: active ? "pause.fill" : "play.fill")
                        .font(.system(size: VLIcon.medium, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(active ? "Pause" : "Play")

                Text(clock(time))
                    .font(.system(size: VLTypography.numeric, design: .monospaced))
                    .foregroundStyle(theme.ink)

                GeometryReader { geo in
                    let progress = CGFloat(min(1, max(0, time / total)))
                    ZStack(alignment: .leading) {
                        Capsule().fill(theme.line).frame(height: 4)
                        Capsule().fill(theme.accent).frame(width: geo.size.width * progress, height: 4)
                    }
                    .frame(maxHeight: .infinity)
                    .contentShape(Rectangle())
                    .gesture(DragGesture(minimumDistance: 0).onChanged { value in
                        time = min(total, max(0, Double(value.location.x / max(geo.size.width, 1)) * total))
                        if state == .ended { state = .paused }
                    })
                }
                .frame(height: 44)
                .accessibilityElement()
                .accessibilityLabel("Playback position")
                .accessibilityValue("\(clock(time)) of \(clock(total))")
                .accessibilityAdjustableAction { direction in
                    switch direction {
                    case .increment: time = min(total, time + 5)
                    case .decrement: time = max(0, time - 5)
                    @unknown default: break
                    }
                }

                Text(clock(total))
                    .font(.system(size: VLTypography.numeric, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)

                Button { muted.toggle() } label: {
                    Image(systemName: muted ? "speaker.slash.fill" : "speaker.wave.2.fill")
                        .font(.system(size: VLIcon.medium, weight: .semibold))
                        .foregroundStyle(muted ? theme.inkMuted : theme.ink)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(muted ? "Unmute" : "Mute")
            }
            .padding(.horizontal, VLSpace.s2)
            .padding(.vertical, VLSpace.s2)
        }
        .background(theme.canvas)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
    }
}
