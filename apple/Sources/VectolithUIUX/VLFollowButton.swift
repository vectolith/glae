import SwiftUI

/// Follow toggle button: Follow with a person-plus icon, Following with a check mark.
public struct VLFollowButton: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var following: Bool
    private let name: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        name: String = "GLÆ Studio",
        following: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.onToggle = onToggle
        self._following = State(initialValue: following)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { following.toggle() }
            onToggle?(following)
        } label: {
            HStack(spacing: VLSpace.s1) {
                VLIconView(following ? .check : .personAdd, size: VLIcon.medium, tint: following ? theme.ink : theme.onAccent)
                Text(following ? "Following" : "Follow")
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(following ? theme.ink : theme.onAccent)
            }
            .padding(.horizontal, VLSpace.s4)
            .frame(minHeight: 44)
            .background(following ? AnyShapeStyle(theme.surfaceRaised) : AnyShapeStyle(theme.accent), in: Capsule())
            .overlay(Capsule().stroke(theme.line, lineWidth: following ? VLStroke.hairline : 0))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(following ? "Following \(name), tap to unfollow" : "Follow \(name)")
        .accessibilityAddTraits(following ? [.isSelected] : [])
    }
}
