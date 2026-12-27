import SwiftUI

/// Three dots that fade in sequence while the assistant is replying; static under reduced motion.
public struct VLTypingDots: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var step = 0

    public init() {}

    public var body: some View {
        HStack(spacing: 5) {
            ForEach(0..<3, id: \.self) { index in
                Circle()
                    .fill(index == step ? VLColor.white : VLColor.mute)
                    .frame(width: 6, height: 6)
            }
        }
        .task {
            guard !reduceMotion else { return }
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 420_000_000)
                step = (step + 1) % 3
            }
        }
        .accessibilityLabel("Typing")
    }
}
