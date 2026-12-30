import SwiftUI

/// Pulsing live indicator with a label, plus recording and inactive states.
public struct VLLiveDot: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    private let label: String
    private let active: Bool
    private let recording: Bool
    @State private var pulse = false
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(_ label: String = "Live", active: Bool = true, recording: Bool = false) {
        self.label = label
        self.active = active
        self.recording = recording
    }

    private var tone: Color {
        if !active { return theme.inkMuted }
        return recording ? theme.danger : theme.accent
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            ZStack {
                if active && !reduceMotion {
                    Circle()
                        .fill(tone.opacity(0.28))
                        .frame(width: 16, height: 16)
                        .scaleEffect(pulse ? 1.25 : 0.7)
                        .opacity(pulse ? 0.2 : 0.9)
                }
                Circle()
                    .fill(tone)
                    .frame(width: 7, height: 7)
            }
            .frame(width: 16, height: 16)
            Text(label.uppercased())
                .font(.system(size: captionSize, weight: .semibold))
                .tracking(0.8)
                .foregroundStyle(active ? (recording ? theme.danger : theme.ink) : theme.inkMuted)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(label), \(active ? (recording ? "recording" : "live") : "inactive")")
        .onAppear {
            guard active && !reduceMotion else { return }
            withAnimation(.easeInOut(duration: 0.9).repeatForever(autoreverses: true)) { pulse = true }
        }
        .onChange(of: active) { _, isActive in
            guard isActive && !reduceMotion else { pulse = false; return }
            withAnimation(.easeInOut(duration: 0.9).repeatForever(autoreverses: true)) { pulse = true }
        }
    }
}
