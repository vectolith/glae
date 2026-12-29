import SwiftUI

/// One step in a breadcrumb trail.
public struct VLBreadcrumbItem: Identifiable, Hashable {
    public let id: String
    public let title: String

    public init(_ title: String, id: String? = nil) {
        self.title = title
        self.id = id ?? title
    }
}

/// Horizontal path trail ending in the current page.
public struct VLBreadcrumb: View {
    @Environment(\.vlTheme) private var theme
    private let items: [VLBreadcrumbItem]
    private let onSelect: (VLBreadcrumbItem) -> Void

    public init(_ items: [VLBreadcrumbItem], onSelect: @escaping (VLBreadcrumbItem) -> Void = { _ in }) {
        self.items = items
        self.onSelect = onSelect
    }

    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: VLSpace.s1) {
                ForEach(Array(items.enumerated()), id: \.element.id) { index, item in
                    let current = index == items.count - 1
                    if index > 0 {
                        Image(systemName: "chevron.right")
                            .font(.system(size: VLIcon.small, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .accessibilityHidden(true)
                    }
                    Button {
                        if !current { onSelect(item) }
                    } label: {
                        Text(item.title)
                            .font(.system(size: VLTypography.caption, weight: current ? .semibold : .regular))
                            .foregroundStyle(current ? theme.ink : theme.inkBody)
                            .lineLimit(1)
                            .padding(.horizontal, VLSpace.s2)
                            .frame(minHeight: 44)
                    }
                    .buttonStyle(.plain)
                    .disabled(current)
                    .accessibilityLabel(current ? "\(item.title), current page" : "Go to \(item.title)")
                    .accessibilityAddTraits(current ? [.isSelected] : [])
                }
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Breadcrumb")
    }
}
