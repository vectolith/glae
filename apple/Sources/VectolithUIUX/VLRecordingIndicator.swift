import SwiftUI

/// Recording indicator with a pulsing record dot, elapsed time and a stop control.
public struct VLRecordingIndicator: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var recording: Bool
    @State private var pulse = false
    private let elapsed: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(elapsed: String = "00:12", recording: Bool = true, onToggle: ((Bool) -> Void)? = nil) {
        self.elapsed = elapsed
        self.onToggle = onToggle
        self._recording = State(initialValue: recording)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                if recording && !reduceMotion {
                    Circle()
                        .fill(theme.danger.opacity(0.28))
                        .frame(width: 18, height: 18)
                        .scaleEffect(pulse ? 1.25 : 0.7)
                        .opacity(pulse ? 0.2 : 0.9)
                }
                Circle()
                    .fill(recording ? theme.danger : theme.inkFaint)
                    .frame(width: 9, height: 9)
            }
            .frame(width: 18, height: 18)
            Text(recording ? "Recording" : "Paused")
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(theme.ink)
            Text(elapsed)
                .font(.system(size: bodySize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(theme.inkBody)
            Spacer()
            Button {
                recording.toggle()
                onToggle?(recording)
            } label: {
                ZStack {
                    Circle().fill(theme.surfaceRaised)
                    VLIconView(recording ? .stop : .record, size: VLIcon.medium, tint: recording ? theme.danger : theme.ink)
                }
                .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(recording ? "Stop recording" : "Start recording")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: Capsule())
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .onAppear {
            guard recording && !reduceMotion else { return }
            withAnimation(.easeInOut(duration: 0.9).repeatForever(autoreverses: true)) { pulse = true }
        }
        .accessibilityElement(children: .contain)
    }
}
