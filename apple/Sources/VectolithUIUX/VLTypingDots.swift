import SwiftUI

/// Three dots that fade in sequence while the assistant is replying; static under reduced motion
/// or when paused.
public struct VLTypingDots: View {
    @Environment(\.vlTheme) private var theme
    private let paused: Bool
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var step = 0

    public init(paused: Bool = false) {
        self.paused = paused
    }

    private var still: Bool { paused || reduceMotion }

    public var body: some View {
        HStack(spacing: 5) {
            ForEach(0..<3, id: \.self) { index in
                Circle()
                    .fill(still ? (index == 0 ? theme.accent : theme.inkMuted) : (index == step ? theme.accent : theme.inkMuted))
                    .frame(width: 6, height: 6)
                    .scaleEffect(!still && index == step ? 1.15 : 1)
            }
        }
        .animation(.easeOut(duration: VLMotion.fast), value: step)
        .task(id: still) {
            step = 0
            guard !still else { return }
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: UInt64(VLMotion.normal * 2 * 1_000_000_000))
                if Task.isCancelled { break }
                step = (step + 1) % 3
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Typing")
        .accessibilityValue(still ? "Paused" : "Assistant is typing")
    }
}
