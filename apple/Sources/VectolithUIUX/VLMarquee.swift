import SwiftUI

/// Infinite scrolling strip: the content is duplicated and scrolls horizontally on a continuous loop.
public struct VLMarquee<Content: View>: View {
    private let duration: Double
    private let content: Content
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var offset: CGFloat = 0

    public init(duration: Double = VLMotion.loop, @ViewBuilder content: () -> Content) {
        self.duration = duration
        self.content = content()
    }

    public var body: some View {
        GeometryReader { geo in
            HStack(spacing: VLSpace.s6) {
                content
                content
            }
            .offset(x: offset)
            .onAppear {
                guard !reduceMotion else { return }
                offset = geo.size.width / 2
                withAnimation(.linear(duration: duration).repeatForever(autoreverses: false)) {
                    offset = -geo.size.width
                }
            }
        }
        .frame(height: 28)
        .clipped()
        .accessibilityElement(children: .combine)
    }
}
