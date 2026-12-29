import SwiftUI

/// Line loader: a row of vertical lines that breathe in sequence. Pauses statically under reduced
/// motion or when paused, and settles into a done state.
public struct VLLineLoader: View {
    @Environment(\.vlTheme) private var theme
    public enum Variant { case inline, full }
    private let count: Int
    private let height: CGFloat
    private let variant: Variant
    private let paused: Bool
    private let done: Bool

    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    public init(count: Int = 12, height: CGFloat = 16, variant: Variant = .inline, paused: Bool = false, done: Bool = false) {
        self.count = count
        self.height = height
        self.variant = variant
        self.paused = paused
        self.done = done
    }

    private var still: Bool { paused || reduceMotion || done }

    public var body: some View {
        TimelineView(.animation(minimumInterval: 1.0 / 30.0, paused: still)) { timeline in
            let t = timeline.date.timeIntervalSinceReferenceDate
            HStack(alignment: .center, spacing: variant == .full ? 4 : 3) {
                ForEach(0..<count, id: \.self) { index in
                    let wave = 0.5 + 0.5 * sin(t * 4 - Double(index) * 0.45)
                    let settled: CGFloat = done ? 0.4 : 0.6
                    let level: CGFloat = still ? settled : CGFloat(0.35 + 0.65 * wave)
                    Capsule()
                        .fill(theme.accent.opacity(done ? 0.35 : 0.25 + 0.75 * (still ? 0.6 : CGFloat(wave))))
                        .frame(width: 2, height: max(4, height * level))
                }
            }
            .frame(height: height)
            .frame(maxWidth: variant == .full ? .infinity : nil, alignment: .leading)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Loading")
        .accessibilityValue(done ? "Done" : (paused || reduceMotion ? "Paused" : "Loading"))
        .animation(.easeOut(duration: VLMotion.normal), value: done)
    }
}
