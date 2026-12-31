import SwiftUI

/// Soft black gradient fade at the edges of a scroll area to signal more content.
/// Hides when there is nothing to scroll.
public struct VLScrollShade: View {
    @Environment(\.vlTheme) private var theme
    private let top: Bool
    private let bottom: Bool
    private let strength: Double
    private let height: CGFloat
    private let visible: Bool

    public init(
        top: Bool = true,
        bottom: Bool = true,
        strength: Double = 0.9,
        height: CGFloat = 24,
        visible: Bool = true
    ) {
        self.top = top
        self.bottom = bottom
        self.strength = strength
        self.height = height
        self.visible = visible
    }

    public var body: some View {
        Group {
            if visible {
                VStack(spacing: 0) {
                    if top {
                        LinearGradient(
                            colors: [theme.canvas.opacity(strength), theme.canvas.opacity(0)],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                        .frame(height: height)
                    }
                    Spacer(minLength: 0)
                    if bottom {
                        LinearGradient(
                            colors: [theme.canvas.opacity(0), theme.canvas.opacity(strength)],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                        .frame(height: height)
                    }
                }
                .transition(.opacity)
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
        .animation(.easeOut(duration: VLMotion.normal), value: visible)
    }
}
