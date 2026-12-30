import SwiftUI

/// Build status card: status badge, branch, commit, duration and a rerun action.
public struct VLBuildStatusBadge: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var status: String
    private let branch: String
    private let commit: String
    private let duration: String
    private let onRerun: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        status: String = "Passed",
        branch: String = "main",
        commit: String = "dfe1f52",
        duration: String = "1m 42s",
        onRerun: (() -> Void)? = nil
    ) {
        self.branch = branch
        self.commit = commit
        self.duration = duration
        self.onRerun = onRerun
        self._status = State(initialValue: status)
    }

    private var lower: String { status.lowercased() }
    private var symbol: VLSymbol {
        if lower == "failed" { return .error }
        if lower == "running" { return .sync }
        return .checkCircle
    }
    private var tint: Color {
        if lower == "failed" { return theme.danger }
        if lower == "running" { return theme.inkMuted }
        return theme.ink
    }
    private var running: Bool { lower == "running" }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VLIconView(symbol, size: VLIcon.medium, tint: tint)
            VStack(alignment: .leading, spacing: 2) {
                Text(status)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(tint)
                Text("\(branch) · \(commit) · \(duration)")
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { status = "Running" }
                onRerun?()
            } label: {
                Text(running ? "Running" : "Rerun")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(running ? theme.inkMuted : theme.onAccent)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(running ? theme.surfaceRaised : theme.accent, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled || running)
            .accessibilityLabel(running ? "Build running" : "Rerun build")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
    }
}
