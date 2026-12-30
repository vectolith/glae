import SwiftUI

/// Commit row with a commit icon, short hash, message, author, time and status.
public struct VLCommitRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var copied = false
    private let hash: String
    private let message: String
    private let author: String
    private let time: String
    private let status: String
    private let onCopy: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        hash: String = "b3f9a1c",
        message: String = "Add icon map checks",
        author: String = "VECTOLITH",
        time: String = "2h ago",
        status: String = "passed",
        onCopy: (() -> Void)? = nil
    ) {
        self.hash = hash
        self.message = message
        self.author = author
        self.time = time
        self.status = status
        self.onCopy = onCopy
    }

    private var statusSymbol: VLSymbol {
        if status == "failed" { return .closeCircle }
        if status == "running" { return .sync }
        return .checkCircle
    }

    private var statusTint: Color {
        if status == "failed" { return theme.danger }
        if status == "running" { return theme.inkMuted }
        return theme.ink
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(theme.surfaceRaised)
                VLIconView(.gitCommit, size: VLIcon.medium, tint: theme.inkMuted)
            }
            .frame(width: 36, height: 36)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(message)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                HStack(spacing: 4) {
                    Text(hash)
                        .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.inkBody)
                    Text("·")
                        .foregroundStyle(theme.inkFaint)
                    Text("\(author) · \(time)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
            }
            Spacer()
            VLIconView(statusSymbol, size: VLIcon.medium, tint: statusTint)
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { copied = true }
                onCopy?()
            } label: {
                VLIconView(copied ? .check : .copy, size: VLIcon.medium, tint: theme.inkMuted)
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(copied ? "Hash copied" : "Copy commit hash \(hash)")
        }
        .padding(.leading, VLSpace.s3)
        .padding(.trailing, VLSpace.s1)
        .padding(.vertical, VLSpace.s1)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
