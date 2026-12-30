import SwiftUI

/// Diff view for a changed file: header with counts and a collapsible list of add, remove and context lines.
public struct VLDiffView: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var collapsed: Bool
    private let filename: String
    private let additions: String
    private let deletions: String
    private let lines: [String]
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        filename: String = "Sources/App.swift",
        additions: String = "2",
        deletions: String = "1",
        lines: [String] = ["+ let theme = VLTheme()", "- let color = Color.black", "  import SwiftUI", "+ VLButton(\"Continue\") { }"],
        collapsed: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.filename = filename
        self.additions = additions
        self.deletions = deletions
        self.lines = lines
        self.onToggle = onToggle
        self._collapsed = State(initialValue: collapsed)
    }

    private func tint(_ line: String) -> Color {
        if line.hasPrefix("+") { return theme.syntaxString }
        if line.hasPrefix("-") { return theme.syntaxComment }
        return theme.inkBody
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { collapsed.toggle() }
                onToggle?(collapsed)
            } label: {
                HStack(spacing: VLSpace.s2) {
                    VLIconView(.gitDiff, size: VLIcon.medium, tint: theme.inkMuted)
                    Text(filename)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    Spacer()
                    Text("+\(additions)")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.syntaxSuccess)
                    Text("-\(deletions)")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.danger)
                    VLIconView(collapsed ? .chevronRight : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(filename), \(additions) added, \(deletions) removed")
            .accessibilityHint(collapsed ? "Expands the diff" : "Collapses the diff")
            if !collapsed {
                VStack(alignment: .leading, spacing: 0) {
                    ForEach(Array(lines.enumerated()), id: \.offset) { index, line in
                        Text(line)
                            .font(.system(size: captionSize, design: .monospaced))
                            .foregroundStyle(tint(line))
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(.horizontal, VLSpace.s3)
                            .padding(.vertical, 4)
                            .background(line.hasPrefix("+") ? theme.surfaceRaised : theme.surface)
                    }
                }
                .padding(.bottom, VLSpace.s1)
            }
        }
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
