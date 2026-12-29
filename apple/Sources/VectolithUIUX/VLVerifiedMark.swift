import SwiftUI

/// Seal with a check marking a verified account or asset, in solid and outline variants with
/// muted, pressed, focused and disabled states.
public struct VLVerifiedMark: View {
    @Environment(\.vlTheme) private var theme
    private let size: CGFloat
    private let muted: Bool
    private let outline: Bool
    private let enabled: Bool
    private let onTap: (() -> Void)?

    @FocusState private var focused: Bool
    @State private var pressed = false
    @ScaledMetric(relativeTo: .body) private var scaledSize: CGFloat = 14

    public init(
        size: CGFloat = 14,
        muted: Bool = false,
        outline: Bool = false,
        enabled: Bool = true,
        onTap: (() -> Void)? = nil
    ) {
        self.size = size
        self.muted = muted
        self.outline = outline
        self.enabled = enabled
        self.onTap = onTap
    }

    private var mark: some View {
        Image(systemName: outline ? "checkmark.seal" : "checkmark.seal.fill")
            .font(.system(size: max(size, scaledSize * (size / 14)), weight: .semibold))
            .foregroundStyle(muted ? theme.inkMuted : theme.ink)
            .overlay {
                if focused {
                    Circle().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-2)
                }
            }
    }

    public var body: some View {
        Group {
            if let onTap {
                Button { if enabled { onTap() } } label: {
                    mark.frame(minWidth: 44, minHeight: 44)
                }
                .buttonStyle(.plain)
                .focused($focused)
                .disabled(!enabled)
                .onLongPressGesture(minimumDuration: 0, maximumDistance: 30, pressing: { pressed = $0 }, perform: {})
                .scaleEffect(pressed ? 0.9 : 1)
                .animation(.easeOut(duration: VLMotion.fast), value: pressed)
                .accessibilityAddTraits(.isButton)
            } else {
                mark
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Verified")
        .accessibilityAddTraits(.isImage)
    }
}
