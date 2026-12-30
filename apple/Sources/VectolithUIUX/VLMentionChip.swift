import SwiftUI

/// Chip naming a person in a message, with an at-sign icon, handle and optional verified badge.
public struct VLMentionChip: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: Bool
    private let name: String
    private let verified: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        name: String = "ada",
        verified: Bool = true,
        selected: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.name = name
        self.verified = verified
        self.onTap = onTap
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { selected.toggle() }
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s1) {
                VLIconView(.alternateEmail, size: VLIcon.medium, tint: selected ? theme.onAccent : theme.inkMuted)
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(selected ? theme.onAccent : theme.ink)
                if verified {
                    VLIconView(.verified, size: VLIcon.small, tint: selected ? theme.onAccent : theme.ink)
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 36)
            .background(selected ? theme.accent : theme.surfaceRaised, in: Capsule())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("Mention \(name)")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }
}
