import SwiftUI

/// Permission row with an icon tile, permission name, explanation and a grant switch.
public struct VLPermissionRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var granted: Bool
    private let title: String
    private let detail: String
    private let icon: VLSymbol
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Notifications",
        detail: String = "Alerts, sounds and badges",
        icon: VLSymbol = .notifications,
        granted: Bool = true,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.detail = detail
        self.icon = icon
        self.onToggle = onToggle
        self._granted = State(initialValue: granted)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                VLIconView(icon, size: VLIcon.medium, tint: theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Text(detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { granted.toggle() }
                onToggle?(granted)
            } label: {
                ZStack(alignment: granted ? .trailing : .leading) {
                    Capsule()
                        .fill(granted ? theme.accent : theme.surfaceRaised)
                        .frame(width: 52, height: 32)
                        .overlay(Capsule().stroke(theme.line, lineWidth: VLStroke.hairline))
                    Circle()
                        .fill(granted ? theme.onAccent : theme.inkMuted)
                        .frame(width: 26, height: 26)
                        .padding(3)
                }
                .frame(width: 52, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(title), \(granted ? "granted" : "denied")")
            .accessibilityAddTraits(.isButton)
            .accessibilityValue(granted ? "On" : "Off")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
