import SwiftUI

/// Small count or status pill over a dark edge: count, status and dot variants with danger and
/// muted tones, truncating counts past 99.
public struct VLBadge: View {
    @Environment(\.vlTheme) private var theme
    public enum Style { case count, status, dot }
    private let text: String
    private let style: Style
    private let danger: Bool
    private let muted: Bool
    private let enabled: Bool
    private let accessibilityText: String?

    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = 10

    public init(
        _ text: String,
        danger: Bool = false,
        style: Style = .count,
        muted: Bool = false,
        enabled: Bool = true,
        accessibilityLabel: String? = nil
    ) {
        self.text = text
        self.danger = danger
        self.style = style
        self.muted = muted
        self.enabled = enabled
        self.accessibilityText = accessibilityLabel
    }

    private var display: String {
        if style == .count, let number = Int(text), number > 99 { return "99+" }
        if style == .status { return text.uppercased() }
        return text
    }

    private var tone: Color {
        if muted { return theme.inkMuted }
        return danger ? theme.danger : theme.ink
    }

    private var spoken: String {
        if let accessibilityText { return accessibilityText }
        return style == .dot ? "Status" : display
    }

    public var body: some View {
        Group {
            if style == .dot {
                Circle()
                    .fill(tone)
                    .frame(width: 8, height: 8)
                    .padding(5)
                    .background(theme.surfaceRaised, in: Capsule())
                    .overlay { Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
            } else {
                Text(display)
                    .font(.system(size: captionSize, weight: .semibold))
                    .monospacedDigit()
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
                    .foregroundStyle(tone)
                    .padding(.horizontal, 6)
                    .frame(minWidth: 18, minHeight: 18)
                    .background(theme.surfaceRaised, in: Capsule())
                    .overlay { Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(spoken)
        .accessibilityAddTraits(.isStaticText)
    }
}
