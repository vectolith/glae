import SwiftUI

/// Webhook row: endpoint URL, subscribed events and a live toggle that enables or pauses delivery.
public struct VLWebhookRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var active: Bool
    private let url: String
    private let events: [String]
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        url: String = "https://api.glae.dev/hooks",
        events: [String] = ["push", "pull_request"],
        active: Bool = true,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.url = url
        self.events = events
        self.onToggle = onToggle
        self._active = State(initialValue: active)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VLIconView(.webhook, size: VLIcon.medium, tint: active ? theme.ink : theme.inkMuted)
            VStack(alignment: .leading, spacing: 2) {
                Text(url)
                    .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                    .foregroundStyle(active ? theme.ink : theme.inkMuted)
                    .lineLimit(1)
                Text(events.joined(separator: " · "))
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
            }
            Spacer()
            Text(active ? "Active" : "Paused")
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(active ? theme.onAccent : theme.inkMuted)
                .padding(.horizontal, VLSpace.s2)
                .frame(minHeight: 28)
                .background(active ? theme.accent : theme.surfaceRaised, in: Capsule())
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { active.toggle() }
                onToggle?(active)
            } label: {
                Capsule()
                    .fill(active ? theme.accent : theme.surfaceRaised)
                    .frame(width: 44, height: 26)
                    .overlay(
                        Circle()
                            .fill(active ? theme.onAccent : theme.inkMuted)
                            .frame(width: 20, height: 20)
                            .offset(x: active ? 9 : -9)
                    )
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(active ? "Pause deliveries" : "Enable deliveries")
            .accessibilityValue(active ? "On" : "Off")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
