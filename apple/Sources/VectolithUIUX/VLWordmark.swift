import SwiftUI

/// Product wordmark: an optional glyph beside the name in the heading face, with compact sizing
/// and interactive pressed, focused and disabled states.
public struct VLWordmark: View {
    @Environment(\.vlTheme) private var theme
    private let name: String
    private let glyph: String?
    private let compact: Bool
    private let enabled: Bool
    private let onTap: (() -> Void)?

    @FocusState private var focused: Bool
    @State private var pressed = false
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title

    public init(_ name: String, glyph: String? = nil, compact: Bool = false, enabled: Bool = true, onTap: (() -> Void)? = nil) {
        self.name = name
        self.glyph = glyph
        self.compact = compact
        self.enabled = enabled
        self.onTap = onTap
    }

    private var content: some View {
        HStack(spacing: VLSpace.s1 + 2) {
            if let glyph {
                Image(systemName: glyph)
                    .font(.system(size: compact ? VLIcon.small : VLIcon.medium, weight: .bold))
                    .foregroundStyle(theme.ink)
                    .accessibilityHidden(true)
            }
            Text(name)
                .font(.system(size: compact ? titleSize * 0.8 : titleSize, weight: .bold))
                .foregroundStyle(enabled ? theme.ink : theme.inkMuted)
                .lineLimit(1)
        }
        .overlay {
            if focused {
                RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                    .strokeBorder(theme.accent, lineWidth: VLFocus.width)
                    .padding(-VLFocus.offset)
            }
        }
    }

    public var body: some View {
        Group {
            if let onTap {
                Button { if enabled { onTap() } } label: {
                    content.frame(minHeight: 44)
                }
                .buttonStyle(.plain)
                .focused($focused)
                .disabled(!enabled)
                .onLongPressGesture(minimumDuration: 0, maximumDistance: 30, pressing: { pressed = $0 }, perform: {})
                .scaleEffect(pressed ? 0.97 : 1)
                .animation(.easeOut(duration: VLMotion.fast), value: pressed)
                .accessibilityAddTraits(.isButton)
            } else {
                content
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(name)
        .accessibilityAddTraits(.isHeader)
    }
}
