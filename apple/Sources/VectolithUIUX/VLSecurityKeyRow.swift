import SwiftUI

/// Security key row with a key icon, name, last-used note and a remove action.
public struct VLSecurityKeyRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var removed = false
    private let name: String
    private let detail: String
    private let onRemove: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(name: String = "GLÆ Key 5", detail: String = "Last used · 2 days ago", onRemove: (() -> Void)? = nil) {
        self.name = name
        self.detail = detail
        self.onRemove = onRemove
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                VLIconView(.key, size: VLIcon.medium, tint: removed ? theme.inkMuted : theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .strikethrough(removed)
                    .foregroundStyle(removed ? theme.inkMuted : theme.ink)
                Text(removed ? "Removed" : detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(removed ? theme.danger : theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { removed = true }
                onRemove?()
            } label: {
                Text(removed ? "Removed" : "Remove")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(removed ? theme.inkMuted : theme.danger)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled || removed)
            .accessibilityLabel(removed ? "\(name) removed" : "Remove \(name)")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
