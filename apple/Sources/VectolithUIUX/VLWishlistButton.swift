import SwiftUI

/// Heart toggle button for a wishlist, outlined when off and filled when saved.
public struct VLWishlistButton: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var saved: Bool
    private let label: String
    private let onToggle: ((Bool) -> Void)?

    public init(
        saved: Bool = false,
        label: String = "Save to wishlist",
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.label = label
        self.onToggle = onToggle
        self._saved = State(initialValue: saved)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { saved.toggle() }
            onToggle?(saved)
        } label: {
            ZStack {
                Circle().fill(saved ? theme.accent : theme.surfaceRaised)
                VLIconView(saved ? .favorite : .favoriteBorder, size: VLIcon.large, tint: saved ? theme.onAccent : theme.ink)
            }
            .frame(width: 44, height: 44)
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(saved ? "Remove from wishlist" : label)
        .accessibilityAddTraits(saved ? [.isSelected] : [])
    }
}
