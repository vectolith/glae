import SwiftUI

/// Keyboard shortcut sheet listing shortcuts grouped by section with key caps.
public struct VLKeyboardShortcutSheet: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var section: String
    private let sections: [String]
    private let keys: [String]
    private let labels: [String]
    private let splitAt: Int
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        sections: [String] = ["General", "Editing"],
        keys: [String] = ["⌘K", "⌘/", "⌘S", "⇧⌘Z"],
        labels: [String] = ["Search components", "Toggle shortcuts", "Save note", "Redo"],
        splitAt: Int = 2
    ) {
        self.sections = sections
        self.keys = keys
        self.labels = labels
        self.splitAt = splitAt
        self._section = State(initialValue: sections.first ?? "General")
    }

    private var indices: [Int] {
        let first = sections.first == section
        return Array(keys.indices).filter { first ? $0 < splitAt : $0 >= splitAt }
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                Text("Keyboard shortcuts")
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                HStack(spacing: VLSpace.s2) {
                    ForEach(sections, id: \.self) { item in
                        Button {
                            section = item
                        } label: {
                            Text(item)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(section == item ? theme.onAccent : theme.ink)
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                                .background(section == item ? theme.accent : theme.surfaceRaised, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("\(item) shortcuts")
                        .accessibilityAddTraits(section == item ? [.isSelected] : [])
                    }
                }
                VStack(spacing: 0) {
                    ForEach(indices, id: \.self) { i in
                        HStack {
                            Text(labels.indices.contains(i) ? labels[i] : "")
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                            Spacer()
                            Text(keys.indices.contains(i) ? keys[i] : "")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s2)
                                .padding(.vertical, 4)
                                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous))
                                .overlay(
                                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                        .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                                )
                        }
                        .frame(minHeight: 44)
                        if i != indices.last { Divider().overlay(theme.line) }
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
