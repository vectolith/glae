import SwiftUI

/// One node in a tree view: a stable id, a title and its children.
public struct VLTreeNode: Identifiable {
    public let id: String
    public let title: String
    public let children: [VLTreeNode]

    public init(id: String, title: String, children: [VLTreeNode] = []) {
        self.id = id
        self.title = title
        self.children = children
    }
}

/// Collapsible tree: nested rows with a disclosure chevron, indentation per depth, single
/// selection and a leaf or branch icon on 44pt rows.
public struct VLTreeView: View {
    @Environment(\.vlTheme) private var theme
    private let roots: [VLTreeNode]
    @State private var expanded: Set<String>
    @State private var selected: String?

    public init(roots: [VLTreeNode], initiallyExpanded: Set<String> = [], selected: String? = nil) {
        self.roots = roots
        self._expanded = State(initialValue: initiallyExpanded)
        self._selected = State(initialValue: selected)
    }

    private struct Row: Identifiable {
        let node: VLTreeNode
        let depth: Int
        var id: String { node.id }
    }

    private func rows(_ nodes: [VLTreeNode], depth: Int) -> [Row] {
        var out: [Row] = []
        for node in nodes {
            out.append(Row(node: node, depth: depth))
            if expanded.contains(node.id) { out.append(contentsOf: rows(node.children, depth: depth + 1)) }
        }
        return out
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ForEach(rows(roots, depth: 0)) { row in
                let leaf = row.node.children.isEmpty
                let open = expanded.contains(row.node.id)
                let on = selected == row.node.id
                HStack(spacing: VLSpace.s2) {
                    if leaf {
                        Image(systemName: "doc")
                            .font(.system(size: VLIcon.small))
                            .foregroundStyle(theme.inkMuted)
                            .frame(width: 28)
                            .accessibilityHidden(true)
                    } else {
                        Button {
                            withAnimation(.easeOut(duration: VLMotion.fast)) {
                                if open { expanded.remove(row.node.id) } else { expanded.insert(row.node.id) }
                            }
                        } label: {
                            Image(systemName: open ? "chevron.down" : "chevron.right")
                                .font(.system(size: VLIcon.small, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(width: 28, height: 44)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(open ? "Collapse \(row.node.title)" : "Expand \(row.node.title)")
                    }
                    Text(row.node.title)
                        .font(.system(size: VLTypography.body, weight: on ? .semibold : .regular))
                        .foregroundStyle(on ? theme.ink : theme.inkBody)
                        .lineLimit(1)
                    Spacer(minLength: 0)
                }
                .padding(.leading, CGFloat(row.depth) * 16)
                .padding(.trailing, VLSpace.s3)
                .frame(minHeight: 44)
                .background(on ? theme.surfaceRaised : Color.clear)
                .contentShape(Rectangle())
                .onTapGesture { selected = row.node.id }
                .accessibilityElement(children: .contain)
                .accessibilityAddTraits(on ? [.isSelected] : [])
            }
        }
    }
}
