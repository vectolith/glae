import SwiftUI

/// Audio recorder: a 56pt record control that becomes stop while recording, a level meter driven by
/// the supplied levels, an elapsed clock and pause and resume actions.
public struct VLAudioRecorder: View {
    @Environment(\.vlTheme) private var theme
    public enum Phase: String { case idle, recording, paused, finished }
    private let limit: Double
    private let levels: [Double]
    private let onStart: (() -> Void)?
    private let onStop: (() -> Void)?
    @Binding private var elapsed: Double
    @State private var phase: Phase

    public init(limit: Double = 300, elapsed: Binding<Double>, levels: [Double] = [], phase: Phase = .idle, onStart: (() -> Void)? = nil, onStop: (() -> Void)? = nil) {
        self.limit = max(limit, 1)
        self.levels = levels.isEmpty ? Array(repeating: 0.3, count: 24) : levels
        self._elapsed = elapsed
        self._phase = State(initialValue: phase)
        self.onStart = onStart
        self.onStop = onStop
    }

    private func clock(_ value: Double) -> String {
        let seconds = Int(max(0, value))
        return String(format: "%d:%02d", seconds / 60, seconds % 60)
    }

    private var busy: Bool { phase == .recording || phase == .paused }
    private var atLimit: Bool { elapsed >= limit }
    private var meter: [Double] { Array(levels.prefix(24)) }

    private var statusText: String {
        switch phase {
        case .idle: return "Tap to record"
        case .recording: return "Recording"
        case .paused: return "Paused"
        case .finished: return "Recording saved"
        }
    }

    private func main() {
        switch phase {
        case .idle, .finished:
            elapsed = 0
            phase = .recording
            onStart?()
        case .recording, .paused:
            phase = .finished
            onStop?()
        }
    }

    public var body: some View {
        VStack(spacing: VLSpace.s4) {
            HStack(alignment: .center, spacing: 3) {
                ForEach(meter.indices, id: \.self) { index in
                    Capsule()
                        .fill(phase == .recording ? theme.accent : theme.line)
                        .frame(width: 3, height: 6 + CGFloat(meter[index]) * 26)
                        .animation(.easeOut(duration: VLMotion.fast), value: meter[index])
                }
            }
            .frame(height: 34)
            .accessibilityHidden(true)

            VStack(spacing: 2) {
                Text(clock(elapsed))
                    .font(.system(size: VLTypography.title, weight: .semibold, design: .monospaced))
                    .foregroundStyle(atLimit ? theme.danger : theme.ink)
                Text(statusText)
                    .font(.system(size: VLTypography.caption))
                    .foregroundStyle(phase == .recording ? theme.danger : theme.inkMuted)
            }
            .accessibilityElement(children: .combine)
            .accessibilityLabel("\(statusText), \(clock(elapsed))")

            HStack(spacing: VLSpace.s6) {
                if busy {
                    Button {
                        phase = phase == .recording ? .paused : .recording
                    } label: {
                        Image(systemName: phase == .recording ? "pause.fill" : "play.fill")
                            .font(.system(size: VLIcon.medium, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(width: 44, height: 44)
                            .background(theme.ink.opacity(0.08), in: Circle())
                            .overlay(Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(phase == .recording ? "Pause recording" : "Resume recording")
                }
                Button(action: main) {
                    ZStack {
                        Circle()
                            .fill(busy ? theme.danger : theme.accent)
                            .frame(width: 56, height: 56)
                        Image(systemName: busy ? "stop.fill" : "mic.fill")
                            .font(.system(size: VLIcon.large, weight: .semibold))
                            .foregroundStyle(busy ? theme.onDanger : theme.onAccent)
                    }
                }
                .buttonStyle(.plain)
                .accessibilityLabel(busy ? "Stop recording" : "Record")
            }
        }
        .padding(VLSpace.s4)
        .frame(maxWidth: .infinity)
        .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
    }
}
