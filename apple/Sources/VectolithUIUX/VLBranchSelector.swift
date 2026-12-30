import SwiftUI

/// Branch selector button that expands to a list of git branches.
public struct VLBranchSelector: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded: Bool
    @State private var selected: String
    private let branches: [String]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        branches: [String] = ["main", "feat/icons", "fix/ci"],
        selected: String = "main",
        expanded: Bool = false,
        onSelect: ((String) -> Void)? = nil
    ) {
        self.branches = branches
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
        self._expanded = State(initialValue: expanded)
    }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
            } label: {
                HStack(spacing: VLSpace.s2) {
                    VLIconView(.gitBranch, size: VLIcon.medium, tint: theme.inkMuted)
                    Text(selected)
                        .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    VLIconView(expanded ? .chevronUp : .chevronUpDown, size: VLIcon.small, tint: theme.inkMuted)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("Branch \(selected)")
            .accessibilityHint(expanded ? "Collapses the branch list" : "Expands the branch list")
            if expanded {
                VStack(spacing: 0) {
                    ForEach(branches, id: \.self) { branch in
                        Button {
                            selected = branch
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded = false }
                            onSelect?(branch)
                        } label: {
                            HStack(spacing: VLSpace.s2) {
                                VLIconView(.gitBranch, size: VLIcon.small, tint: theme.inkMuted)
                                Text(branch)
                                    .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                                    .foregroundStyle(theme.ink)
                                Spacer()
                                if branch == selected {
                                    VLIconView(.check, size: VLIcon.small, tint: theme.ink)
                                }
                            }
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Branch \(branch)")
                        .accessibilityAddTraits(branch == selected ? [.isSelected] : [])
                    }
                }
                .padding(.vertical, VLSpace.s1)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
