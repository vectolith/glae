import SwiftUI

/// Soft black gradient fade at the edges of a scroll area to signal more content.
public struct VLScrollShade: View {
    private let edges: Edge.Set
    private let strength: Double
    private let height: CGFloat

    public init(edges: Edge.Set = [.top, .bottom], strength: Double = 0.9, height: CGFloat = 24) {
        self.edges = edges
        self.strength = strength
        self.height = height
    }

    public var body: some View {
        VStack(spacing: 0) {
            if edges.contains(.top) {
                LinearGradient(colors: [VLColor.black.opacity(strength), VLColor.black.opacity(0)], startPoint: .top, endPoint: .bottom)
                    .frame(height: height)
            }
            Spacer(minLength: 0)
            if edges.contains(.bottom) {
                LinearGradient(colors: [VLColor.black.opacity(0), VLColor.black.opacity(strength)], startPoint: .top, endPoint: .bottom)
                    .frame(height: height)
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}
