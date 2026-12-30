import SwiftUI

/// Hashtag chip with a hash icon, tag name and an optional trending marker.
public struct VLHashtagChip: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Bool
    private let tag: String
    private let trending: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        tag: String = "design",
        trending: Bool = false,
        selected: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.tag = tag
        self.trending = trending
        self.onTap = onTap
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { selected.toggle() }
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s1) {
                VLIconView(.numbers, size: VLIcon.small, tint: selected ? theme.onAccent : theme.inkMuted)
                Text(tag)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(selected ? theme.onAccent : theme.ink)
                if trending {
                    VLIconView(.fire, size: VLIcon.small, tint: selected ? theme.onAccent : theme.ink)
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 36)
            .background(selected ? theme.accent : theme.surfaceRaised, in: Capsule())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(trending ? "Trending hashtag \(tag)" : "Hashtag \(tag)")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }
}
