import SwiftUI

/// Review comment: author, file and line reference, comment body and a resolve toggle.
public struct VLReviewComment: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var resolved: Bool
    private let author: String
    private let location: String
    private let body: String
    private let onResolve: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        author: String = "maya",
        location: String = "Sources/App.swift:42",
        body: String = "Clamp the typed value before updating the binding.",
        resolved: Bool = false,
        onResolve: ((Bool) -> Void)? = nil
    ) {
        self.author = author
        self.location = location
        self.body = body
        self.onResolve = onResolve
        self._resolved = State(initialValue: resolved)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.chat, size: VLIcon.small, tint: theme.inkMuted)
                Text(author)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Text(location)
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
                Spacer()
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { resolved.toggle() }
                    onResolve?(resolved)
                } label: {
                    Text(resolved ? "Resolved" : "Resolve")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(resolved ? theme.onAccent : theme.ink)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                        .background(resolved ? theme.accent : theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(resolved ? "Reopen comment" : "Resolve comment")
                .accessibilityAddTraits(resolved ? [.isSelected] : [])
            }
            Text(body)
                .font(.system(size: bodySize))
                .foregroundStyle(resolved ? theme.inkMuted : theme.inkBody)
                .strikethrough(false)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? (resolved ? 0.7 : 1) : VLOpacity.disabled)
    }
}
