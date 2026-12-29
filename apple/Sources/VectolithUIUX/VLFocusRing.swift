import SwiftUI

/// Wraps a control in a visible focus ring for keyboard navigation.
public struct VLFocusRing<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let focused: Bool
    private let cornerRadius: CGFloat
    private let content: Content

    public init(focused: Bool, cornerRadius: CGFloat = VLRadius.medium, @ViewBuilder content: () -> Content) {
        self.focused = focused
        self.cornerRadius = cornerRadius
        self.content = content()
    }

    public var body: some View {
        content
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .stroke(focused ? theme.accent : Color.clear, lineWidth: VLFocus.width)
                    .padding(-VLFocus.offset)
                    .allowsHitTesting(false)
            )
            .animation(.easeOut(duration: VLMotion.fast), value: focused)
            .accessibilityAddTraits(focused ? [.isSelected] : [])
    }
}
