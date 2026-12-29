import SwiftUI

/// Infinite scrolling strip: the content is duplicated and scrolls horizontally on a continuous
/// loop, paused by a 44pt tap or when reduced motion is on.
public struct VLMarquee<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let duration: Double
    private let content: Content
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var userPaused = false
    @State private var pressed = false
    @FocusState private var focused: Bool

    public init(duration: Double = VLMotion.loop, @ViewBuilder content: () -> Content) {
        self.duration = duration
        self.content = content()
    }

    private var paused: Bool { reduceMotion || userPaused }

    private func toggle() {
        guard !reduceMotion else { return }
        userPaused.toggle()
    }

    public var body: some View {
        GeometryReader { geo in
            TimelineView(.animation(minimumInterval: 1.0 / 60.0, paused: paused)) { timeline in
                let t = timeline.date.timeIntervalSinceReferenceDate
                let phase = duration > 0 ? (t.truncatingRemainder(dividingBy: duration)) / duration : 0
                let offset = paused ? geo.size.width / 2 : geo.size.width / 2 - CGFloat(phase) * geo.size.width * 1.5
                HStack(spacing: VLSpace.s6) {
                    content
                    content
                }
                .offset(x: offset)
            }
        }
        .frame(height: 28)
        .clipped()
        .contentShape(Rectangle())
        .opacity(pressed ? 0.75 : 1)
        .overlay {
            if focused {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .strokeBorder(theme.accent, lineWidth: VLFocus.width)
                    .padding(-VLFocus.offset)
            }
        }
        .focusable()
        .focused($focused)
        .onTapGesture(perform: toggle)
        .onLongPressGesture(minimumDuration: 0, maximumDistance: 30, pressing: { pressed = $0 }, perform: {})
        .animation(.easeOut(duration: VLMotion.fast), value: pressed)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("Scrolling content")
        .accessibilityValue(paused ? "Paused" : "Running")
        .accessibilityHint(reduceMotion ? "Reduced motion is on" : "Double tap to pause or resume")
        .accessibilityAddTraits(.isButton)
        .accessibilityAction { toggle() }
    }
}
