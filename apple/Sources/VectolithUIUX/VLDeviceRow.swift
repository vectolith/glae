import SwiftUI

/// Device row with a device icon, name, status, online dot and a trusted toggle.
public struct VLDeviceRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var trusted: Bool
    private let name: String
    private let detail: String
    private let online: Bool
    private let onToggleTrust: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "MacBook Pro",
        detail: String = "GLÆ OS · 14-inch",
        online: Bool = true,
        trusted: Bool = true,
        onToggleTrust: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.detail = detail
        self.online = online
        self.onToggleTrust = onToggleTrust
        self._trusted = State(initialValue: trusted)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                VLIconView(.devices, size: VLIcon.medium, tint: theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                HStack(spacing: 4) {
                    Circle()
                        .fill(online ? theme.accent : theme.inkFaint)
                        .frame(width: 7, height: 7)
                    Text("\(detail) · \(online ? "Online" : "Offline")")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { trusted.toggle() }
                onToggleTrust?(trusted)
            } label: {
                HStack(spacing: VLSpace.s1) {
                    VLIconView(trusted ? .verified : .shield, size: VLIcon.small, tint: trusted ? theme.onAccent : theme.inkMuted)
                    Text(trusted ? "Trusted" : "Trust")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(trusted ? theme.onAccent : theme.ink)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(trusted ? theme.accent : theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(trusted ? "Stop trusting \(name)" : "Trust \(name)")
            .accessibilityAddTraits(trusted ? [.isSelected] : [])
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
