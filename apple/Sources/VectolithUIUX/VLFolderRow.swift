import SwiftUI

/// Folder row with a disclosure chevron and nested items that expand and collapse.
public struct VLFolderRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded: Bool
    private let name: String
    private let count: Int
    private let children: [String]
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "specs",
        count: Int = 12,
        children: [String] = ["components/", "tokens/", "schemas/"],
        expanded: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.count = count
        self.children = children
        self.onToggle = onToggle
        self._expanded = State(initialValue: expanded)
    }

    public var body: some View {
        VStack(spacing: 0) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
                onToggle?(expanded)
            } label: {
                HStack(spacing: VLSpace.s3) {
                    Image(systemName: expanded ? "chevron.down" : "chevron.right")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(width: 20)
                        .accessibilityHidden(true)
                    Image(systemName: "folder")
                        .foregroundStyle(theme.ink)
                        .accessibilityHidden(true)
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Text("\(count) items")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(minHeight: 44)
                .contentShape(Rectangle())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(name) folder, \(count) items, \(expanded ? "expanded" : "collapsed")")
            if expanded {
                VStack(alignment: .leading, spacing: 0) {
                    ForEach(children, id: \.self) { child in
                        HStack(spacing: VLSpace.s2) {
                            Text(child)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                            Spacer()
                        }
                        .padding(.leading, 32)
                        .frame(minHeight: 44)
                    }
                }
                .transition(.opacity)
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
