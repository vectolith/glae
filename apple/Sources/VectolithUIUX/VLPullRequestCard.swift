import SwiftUI

/// Pull request card with number, title, branches, checks summary and merge action.
public struct VLPullRequestCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var merged: Bool
    private let number: String
    private let title: String
    private let source: String
    private let target: String
    private let checks: String
    private let diffStat: String
    private let onMerge: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        number: String = "#42",
        title: String = "Add icon system",
        source: String = "feat/icons",
        target: String = "main",
        checks: String = "3/3 passed",
        diffStat: String = "+240 -18",
        merged: Bool = false,
        onMerge: (() -> Void)? = nil
    ) {
        self.number = number
        self.title = title
        self.source = source
        self.target = target
        self.checks = checks
        self.diffStat = diffStat
        self.onMerge = onMerge
        self._merged = State(initialValue: merged)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                HStack(spacing: VLSpace.s2) {
                    VLIconView(.gitMerge, size: VLIcon.medium, tint = merged ? theme.inkMuted : theme.ink)
                    Text(number)
                        .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(merged ? theme.inkMuted : theme.ink)
                        .lineLimit(1)
                    Spacer()
                    Text(merged ? "Merged" : "Open")
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(merged ? theme.inkMuted : theme.onAccent)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 3)
                        .background(merged ? theme.surfaceRaised : theme.accent, in: Capsule())
                }
                HStack(spacing: VLSpace.s1) {
                    Text(source)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkBody)
                    VLIconView(.arrowForward, size: VLIcon.small, tint: theme.inkMuted)
                    Text(target)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkBody)
                    Spacer()
                    Text(diffStat)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                }
                HStack(spacing: VLSpace.s2) {
                    HStack(spacing: 4) {
                        VLIconView(.checkCircle, size: VLIcon.small, tint = theme.ink)
                        Text(checks)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                    }
                    Spacer()
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { merged = true }
                        onMerge?()
                    } label: {
                        Text(merged ? "Merged" : "Merge")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(merged ? theme.inkMuted : theme.onAccent)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(merged ? theme.surfaceRaised : theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || merged)
                    .accessibilityLabel(merged ? "Pull request merged" : "Merge pull request \(number)")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
