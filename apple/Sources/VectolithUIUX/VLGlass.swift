import SwiftUI

/// Liquid Glass surface: translucent fill, blurred backdrop, hairline edge, a single soft top highlight.
public struct VLGlassSurface<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let style: Style
    private let content: Content

    public enum Style { case surface, bar, pill }

    public init(_ style: Style = .surface, @ViewBuilder content: () -> Content) {
        self.style = style
        self.content = content()
    }

    public var body: some View {
        content
            .background(.thinMaterial)
            .background(
                LinearGradient(
                    colors: [theme.glassFillTop, theme.glassFillBottom],
                    startPoint: .top, endPoint: .bottom
                )
            )
            .overlay(alignment: .top) { theme.glassSheen.frame(height: 1) }
            .overlay { shape.strokeBorder(theme.glassEdge, lineWidth: 1) }
            .clipShape(shape)
            .shadow(color: theme.glassShadow.opacity(0.30), radius: 9, y: 6)
    }

    private var shape: AnyShape {
        switch style {
        case .surface: return AnyShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        case .bar: return AnyShape(Capsule())
        case .pill: return AnyShape(Capsule())
        }
    }
}

struct AnyShape: Shape {
    private let pathFor: (CGRect) -> Path
    init<S: Shape>(_ shape: S) { pathFor = { shape.path(in: $0) } }
    func path(in rect: CGRect) -> Path { pathFor(rect) }
}
