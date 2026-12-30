import SwiftUI

/// Participant tile with an avatar, name, muted badge and active-speaker ring.
public struct VLCallParticipantTile: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var muted: Bool
    private let name: String
    private let speaking: Bool
    private let onToggleMute: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Ada",
        muted: Bool = false,
        speaking: Bool = false,
        onToggleMute: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.speaking = speaking
        self.onToggleMute = onToggleMute
        self._muted = State(initialValue: muted)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { muted.toggle() }
            onToggleMute?(muted)
        } label: {
            VStack(spacing: VLSpace.s2) {
                ZStack(alignment: .bottomTrailing) {
                    ZStack {
                        Circle().fill(theme.surfaceRaised)
                        Text(String(name.prefix(1)))
                            .font(.system(size: VLTypography.title, weight: .bold))
                            .foregroundStyle(theme.ink)
                    }
                    .frame(width: 56, height: 56)
                    .overlay(Circle().stroke(theme.accent.opacity(speaking ? 1 : 0), lineWidth: 2))
                    ZStack {
                        Circle().fill(theme.surface)
                        VLIconView(muted ? .micOff : .mic, size: VLIcon.small, tint: muted ? theme.danger : theme.inkMuted)
                    }
                    .frame(width: 22, height: 22)
                    .offset(x: 2, y: 2)
                }
                Text(name)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
            }
            .frame(minWidth: 72, minHeight: 88)
            .padding(VLSpace.s2)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(name), \(muted ? "muted" : "unmuted")\(speaking ? ", speaking" : "")")
        .accessibilityHint(muted ? "Tap to unmute" : "Tap to mute")
    }
}
