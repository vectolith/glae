import SwiftUI

/// Line loader: a row of vertical lines that breathe in sequence.
public struct VLLineLoader: View {
    private let count: Int
    private let height: CGFloat

    public init(count: Int = 12, height: CGFloat = 16) {
        self.count = count
        self.height = height
    }

    public var body: some View {
        TimelineView(.animation(minimumInterval: 1.0 / 30.0)) { timeline in
            let t = timeline.date.timeIntervalSinceReferenceDate
            HStack(alignment: .center, spacing: 3) {
                ForEach(0..<count, id: \.self) { index in
                    let wave = 0.5 + 0.5 * sin(t * 4 - Double(index) * 0.45)
                    Capsule()
                        .fill(VLColor.white.opacity(0.25 + 0.75 * wave))
                        .frame(width: 2, height: max(4, height * (0.35 + 0.65 * wave)))
                }
            }
            .frame(height: height)
        }
        .accessibilityLabel("Loading")
    }
}
