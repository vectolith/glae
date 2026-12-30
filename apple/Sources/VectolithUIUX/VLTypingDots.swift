import SwiftUI

/// Rounded glass speech bubble with a small two-dot tail at the lower left and three dots inside
/// pulsing in sequence while the assistant is replying; static under reduced motion or when paused.
public struct VLTypingDots: View {
    @Environment(\.vlTheme) private var theme
    private let paused: Bool
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var pulsing = false

    public init(paused: Bool = false) {
        self.paused = paused
    }

    private var still: Bool { paused || reduceMotion }

    public var body: some View {
        ZStack {
            Color.clear
                .frame(width: 64, height: 44)
                .glassEffect(VLGlass.regular(theme), in: VLTypingBubbleShape())
                .overlay {
                    VLTypingBubbleShape()
                        .stroke(theme.glassEdge, lineWidth: VLStroke.hairline)
                }
                .shadow(color: theme.glassShadow.opacity(0.30), radius: 9, y: 6)
            HStack(spacing: VLSpace.s1) {
                ForEach(0..<3, id: \.self) { index in
                    Circle()
                        .fill(theme.accent)
                        .frame(width: 7, height: 7)
                        .opacity(still ? (index == 0 ? 1 : 0.35) : (pulsing ? 1 : 0.35))
                        .scaleEffect(still ? 1 : (pulsing ? 1 : 0.85))
                        .animation(
                            still
                                ? .easeOut(duration: VLMotion.fast)
                                : .easeInOut(duration: 0.6)
                                    .repeatForever(autoreverses: true)
                                    .delay(Double(index) * 0.2),
                            value: pulsing
                        )
                }
            }
            .offset(x: 3, y: -4)
        }
        .frame(width: 64, height: 44)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Typing")
        .accessibilityValue(still ? "Paused" : "Assistant is typing")
        .onAppear { pulsing = !still }
        .onChange(of: still) { _, stopped in
            pulsing = !stopped
        }
    }
}

/// Speech bubble with a small two-dot tail at the lower left, drawn in the 64 × 44 frame.
public struct VLTypingBubbleShape: Shape {
    public init() {}

    public func path(in rect: CGRect) -> Path {
        let sx = rect.width / 64
        let sy = rect.height / 44
        let bubble = CGRect(
            x: rect.minX + 6.5 * sx,
            y: rect.minY + 0.5 * sy,
            width: 57 * sx,
            height: 35 * sy
        )
        var path = Path(roundedRect: bubble, cornerRadius: 17.5 * sy, style: .continuous)
        let tail = Path(ellipseIn: CGRect(x: rect.minX + 4.5 * sx, y: rect.minY + 29 * sy, width: 9 * sx, height: 9 * sy))
        let tip = Path(ellipseIn: CGRect(x: rect.minX + 1 * sx, y: rect.minY + 37.5 * sy, width: 5 * sx, height: 5 * sy))
        path = path.union(tail).union(tip)
        return path
    }
}
