import SwiftUI

/// Vertical thread connector joining a column of avatars with hairline segments.
public struct VLThreadLine: View {
    @Environment(\.vlTheme) private var theme
    private let initials: [String]
    private let activeIndex: Int
    private let tail: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        initials: [String] = ["A", "B", "C"],
        activeIndex: Int = 0,
        tail: Bool = true
    ) {
        self.initials = initials
        self.activeIndex = activeIndex
        self.tail = tail
    }

    public var body: some View {
        VStack(spacing: 0) {
            ForEach(Array(initials.enumerated()), id: \.offset) { index, initial in
                ZStack {
                    Circle().fill(index == activeIndex ? theme.accent : theme.surfaceRaised)
                    Text(initial)
                        .font(.system(size: captionSize, weight: .bold))
                        .foregroundStyle(index == activeIndex ? theme.onAccent : theme.ink)
                }
                .frame(width: 32, height: 32)
                .accessibilityHidden(true)
                if index < initials.count - 1 || tail {
                    Rectangle()
                        .fill(index < activeIndex ? theme.lineStrong : theme.line)
                        .frame(width: 2, height: index < initials.count - 1 ? 28 : 16)
                        .accessibilityHidden(true)
                }
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Thread with \(initials.count) replies")
    }
}
