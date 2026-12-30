import SwiftUI

/// Native Liquid Glass configuration in the active theme.
///
/// GLÆ targets iOS 26 and macOS 26, so Apple components use SwiftUI's Liquid Glass directly:
/// `glassEffect(_:in:)` with the theme's glass fill token as the tint, so `.vlTheme(_:)`
/// recolours the glass along with the rest of the theme. `GlassEffectContainer` groups multiple
/// glass elements so they blend and morph together.
public enum VLGlass {
    /// Regular glass tinted with the theme's glass fill colour.
    public static func regular(_ theme: VLTheme, interactive: Bool = false) -> Glass {
        let base = Glass.regular.tint(theme.glassFillTop)
        return interactive ? base.interactive() : base
    }

    /// Clear glass for controls laid over media, tinted with the theme's glass fill colour.
    public static func clear(_ theme: VLTheme, interactive: Bool = false) -> Glass {
        let base = Glass.clear.tint(theme.glassFillTop)
        return interactive ? base.interactive() : base
    }
}

/// Shape shared by the glass effect, the hairline edge and the hit area.
public struct VLGlassShape: InsettableShape {
    public enum Kind {
        case rounded(CGFloat)
        case capsule
    }

    public let kind: Kind
    public var insetAmount: CGFloat = 0

    public init(_ kind: Kind) {
        self.kind = kind
    }

    public func path(in rect: CGRect) -> Path {
        let r = rect.insetBy(dx: insetAmount, dy: insetAmount)
        switch kind {
        case .rounded(let radius):
            return Path(roundedRect: r, cornerRadius: max(0, radius - insetAmount), style: .continuous)
        case .capsule:
            return Capsule().path(in: r)
        }
    }

    public func inset(by amount: CGFloat) -> VLGlassShape {
        var copy = self
        copy.insetAmount += amount
        return copy
    }
}

/// GLÆ's Liquid Glass surface on Apple platforms: SwiftUI's native `glassEffect(_:in:)` in the
/// theme's shape and tint, with the theme's hairline edge and a soft shadow.
public struct VLGlassSurface<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let style: Style
    private let radius: CGFloat?
    private let interactive: Bool
    private let content: Content

    public enum Style { case surface, bar, pill }

    /// - Parameters:
    ///   - style: `.surface` (rounded card), `.bar` or `.pill` (capsule).
    ///   - radius: optional corner radius override for `.surface`.
    ///   - interactive: native interactive glass for controls that respond to touch.
    public init(
        _ style: Style = .surface,
        radius: CGFloat? = nil,
        interactive: Bool = false,
        @ViewBuilder content: () -> Content
    ) {
        self.style = style
        self.radius = radius
        self.interactive = interactive
        self.content = content()
    }

    public var body: some View {
        content
            .glassEffect(VLGlass.regular(theme, interactive: interactive), in: shape)
            .overlay { shape.strokeBorder(theme.glassEdge, lineWidth: VLStroke.hairline) }
            .shadow(color: theme.glassShadow.opacity(0.30), radius: 9, y: 6)
    }

    /// The native shape behind the glass effect, edge and hit area.
    public var shape: VLGlassShape {
        switch style {
        case .surface: return VLGlassShape(.rounded(radius ?? VLRadius.card))
        case .bar, .pill: return VLGlassShape(.capsule)
        }
    }
}
