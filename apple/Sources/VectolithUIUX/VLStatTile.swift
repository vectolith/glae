import SwiftUI

/// Stat tile: a small label over a tabular value on the glass surface, with an optional trend
/// line, loading placeholder and interactive pressed, focused and disabled states.
public struct VLStatTile: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    private let value: String
    private let delta: String?
    private let deltaUp: Bool
    private let accent: Bool
    private let loading: Bool
    private let enabled: Bool
    private let onTap: (() -> Void)?

    @FocusState private var focused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title

    public init(
        label: String,
        value: String,
        delta: String? = nil,
        deltaUp: Bool = true,
        accent: Bool = false,
        loading: Bool = false,
        enabled: Bool = true,
        onTap: (() -> Void)? = nil
    ) {
        self.label = label
        self.value = value
        self.delta = delta
        self.deltaUp = deltaUp
        self.accent = accent
        self.loading = loading
        self.enabled = enabled
        self.onTap = onTap
    }

    private var spoken: String {
        if loading { return "Loading" }
        var parts = [label, value]
        if let delta { parts.append(deltaUp ? "up \(delta)" : "down \(delta)") }
        return parts.joined(separator: ", ")
    }

    private var content: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Text(label)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
                .lineLimit(1)
            if loading {
                Capsule().fill(theme.line).frame(width: 88, height: 20)
            } else {
                Text(value)
                    .font(.system(size: titleSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(accent ? theme.onAccent : theme.ink)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }
            if let delta, !loading {
                HStack(spacing: 3) {
                    Image(systemName: deltaUp ? "arrow.up.right" : "arrow.down.right")
                        .font(.system(size: 9, weight: .bold))
                    Text(delta)
                        .font(.system(size: captionSize, weight: .semibold))
                        .monospacedDigit()
                }
                .foregroundStyle(accent ? theme.onAccent.opacity(0.7) : (deltaUp ? theme.inkBody : theme.danger))
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(VLSpace.s3)
    }

    private var focusRing: some View {
        RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
            .strokeBorder(
                focused ? theme.accent : Color.clear,
                lineWidth: focused ? VLFocus.width : VLStroke.hairline
            )
            .padding(focused ? -VLFocus.offset : 0)
    }

    public var body: some View {
        let tile = Group {
            if accent {
                content
                    .background {
                        RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous).fill(theme.accent)
                    }
                    .overlay { focusRing }
                    .clipShape(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
            } else {
                VLGlassSurface(.surface, radius: VLRadius.large, interactive: onTap != nil) {
                    content
                }
                .overlay { focusRing }
            }
        }
        .contentShape(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))

        Group {
            if let onTap {
                Button { if !loading { onTap() } } label: { tile }
                    .buttonStyle(VLStatTilePressStyle())
                    .focused($focused)
                    .disabled(!enabled || loading)
                    .accessibilityAddTraits(.isButton)
            } else {
                tile
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(spoken)
    }
}

private struct VLStatTilePressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.98 : 1)
            .opacity(configuration.isPressed ? 0.88 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
