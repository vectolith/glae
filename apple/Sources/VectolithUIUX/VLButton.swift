import SwiftUI

/// Pill button on the Liquid Glass surface with pressed, disabled, focused and loading states.
public struct VLButton: View {
    @Environment(\.vlTheme) private var theme
    public enum Variant { case primary, secondary, ghost }
    private let title: String
    private let variant: Variant
    private let loading: Bool
    private let onTap: () -> Void
    @Environment(\.isEnabled) private var isEnabled
    @State private var pressed = false
    @FocusState private var focused: Bool

    public init(
        title: String,
        onTap: @escaping () -> Void,
        variant: Variant = .primary,
        loading: Bool = false
    ) {
        self.title = title
        self.onTap = onTap
        self.variant = variant
        self.loading = loading
    }

    public var body: some View {
        Button(action: onTap) {
            HStack(spacing: VLSpace.s2) {
                if loading {
                    ProgressView().tint(variant == .primary ? theme.onAccent : theme.ink).scaleEffect(0.8)
                }
                Text(title)
                    .font(.system(size: 13, weight: .semibold))
                    .lineLimit(1)
            }
            .foregroundStyle(variant == .primary ? theme.onAccent : (variant == .ghost ? theme.inkMuted : theme.ink))
            .padding(.horizontal, 18)
            .frame(minHeight: 44)
            .frame(minWidth: 44)
            .background {
                switch variant {
                case .primary:
                    Capsule().fill(theme.accent)
                case .secondary:
                    Color.clear
                        .glassEffect(VLGlass.regular(theme, interactive: true), in: Capsule())
                        .overlay { Capsule().strokeBorder(theme.glassEdge, lineWidth: VLStroke.hairline) }
                case .ghost:
                    Color.clear
                }
            }
            .overlay {
                if focused {
                    Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-VLFocus.offset)
                }
            }
            .scaleEffect(pressed ? 0.97 : 1)
        }
        .buttonStyle(.plain)
        .focused($focused)
        .disabled(!isEnabled || loading)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .animation(.easeOut(duration: VLMotion.fast), value: pressed)
        .animation(.easeOut(duration: VLMotion.fast), value: loading)
        .accessibilityLabel(title)
        .accessibilityValue(loading ? "Loading" : "")
        .accessibilityAddTraits(.isButton)
        .onLongPressGesture(minimumDuration: 0, maximumDistance: 30, pressing: { pressed = $0 }, perform: {})
    }
}
