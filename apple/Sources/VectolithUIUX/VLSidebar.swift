import SwiftUI

/// One row in a sidebar.
public struct VLSidebarItem: Identifiable, Hashable {
    public let id: String
    public let title: String
    public let systemImage: String
    public let badge: String?

    public init(_ title: String, systemImage: String, id: String? = nil, badge: String? = nil) {
        self.id = id ?? title
        self.title = title
        self.systemImage = systemImage
        self.badge = badge
    }
}

/// Vertical glass navigation rail.
public struct VLSidebar: View {
    @Environment(\.vlTheme) private var theme
    private let items: [VLSidebarItem]
    @Binding private var selection: String
    private let title: String?

    public init(
        items: [VLSidebarItem],
        selection: Binding<String>,
        title: String? = nil
    ) {
        self.title = title
        self.items = items
        self._selection = selection
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s1) {
                if let title {
                    Text(title)
                        .font(.system(size: VLTypography.caption, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .padding(.horizontal, VLSpace.s3)
                        .padding(.top, VLSpace.s3)
                        .accessibilityAddTraits(.isHeader)
                }
                ForEach(items) { item in
                    let on = item.id == selection
                    Button { withAnimation(VLMotion.easing) { selection = item.id } } label: {
                        HStack(spacing: VLSpace.s2) {
                            Image(systemName: item.systemImage)
                                .font(.system(size: VLIcon.medium, weight: .semibold))
                                .frame(width: 20)
                            Text(item.title).font(.system(size: VLTypography.body, weight: on ? .semibold : .regular))
                            Spacer(minLength: 0)
                            if let badge = item.badge {
                                Text(badge)
                                    .font(.system(size: VLTypography.caption, weight: .semibold)).monospacedDigit()
                                    .padding(.horizontal, 6).padding(.vertical, 2)
                                    .background(on ? theme.scrim.opacity(0.15) : theme.ink.opacity(0.08), in: Capsule())
                            }
                        }
                        .foregroundStyle(on ? theme.onAccent : theme.ink)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
                        .background(on ? theme.accent : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(item.title + (item.badge.map { ", \($0) items" } ?? ""))
                    .accessibilityAddTraits(on ? [.isSelected] : [])
                }
                Spacer(minLength: 0)
            }
            .padding(VLSpace.s2)
        }
    }
}
