import SwiftUI

/// Round icon with an initial and an optional badge at the bottom corner.
/// Supports compact, large, selected, pressed, focused and disabled states.
public struct VLTokenIcon: View {
    @Environment(\.vlTheme) private var theme
    private let symbol: String
    private let badge: String?
    private let compact: Bool
    private let large: Bool
    private let selected: Bool
    private let enabled: Bool
    private let onTap: (() -> Void)?

    @FocusState private var focused: Bool
    @State private var pressed = false
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ symbol: String,
        badge: String? = nil,
        compact: Bool = false,
        large: Bool = false,
        selected: Bool = false,
        enabled: Bool = true,
        onTap: (() -> Void)? = nil
    ) {
        self.symbol = symbol
        self.badge = badge
        self.compact = compact
        self.large = large
        self.selected = selected
        self.enabled = enabled
        self.onTap = onTap
    }

    private var diameter: CGFloat { compact ? 24 : (large ? 40 : 28) }
    private var badgeSize: CGFloat { compact ? 10 : 14 }

    private var label: String {
        var parts = [symbol]
        if let badge { parts.append("badge \(badge)") }
        if selected { parts.append("selected") }
        return parts.joined(separator: ", ")
    }

    private var glyph: some View {
        ZStack(alignment: .bottomTrailing) {
            Text(String(symbol.prefix(1)).uppercased())
                .font(.system(size: large ? 16 : captionSize, weight: .bold))
                .foregroundStyle(theme.ink)
                .frame(width: diameter, height: diameter)
                .background(theme.surfaceRaised, in: Circle())
                .overlay {
                    Circle().strokeBorder(
                        focused ? theme.accent : (selected ? theme.accent : theme.line),
                        lineWidth: focused || selected ? VLFocus.width : VLStroke.hairline
                    )
                }
            if let badge {
                Text(String(badge.prefix(1)).uppercased())
                    .font(.system(size: badgeSize * 0.58, weight: .bold))
                    .foregroundStyle(theme.ink)
                    .frame(width: badgeSize, height: badgeSize)
                    .background(theme.canvas, in: Circle())
                    .overlay { Circle().strokeBorder(theme.line, lineWidth: 1) }
                    .offset(x: badgeSize * 0.18, y: badgeSize * 0.18)
            }
        }
    }

    public var body: some View {
        Group {
            if let onTap {
                Button { if enabled { onTap() } } label: {
                    glyph
                        .frame(minWidth: 44, minHeight: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .focused($focused)
                .disabled(!enabled)
                .onLongPressGesture(minimumDuration: 0, maximumDistance: 30, pressing: { pressed = $0 }, perform: {})
                .scaleEffect(pressed ? 0.93 : 1)
                .animation(.easeOut(duration: VLMotion.fast), value: pressed)
                .accessibilityAddTraits(selected ? [.isButton, .isSelected] : .isButton)
            } else {
                glyph
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label)
    }
}
