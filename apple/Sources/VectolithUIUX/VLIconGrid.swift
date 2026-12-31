import SwiftUI

/// One icon entry in an icon grid: a display name and its semantic icon.
public struct VLIconGridItem: Hashable {
    public let name: String
    public let icon: VLSymbol
    public init(name: String, icon: VLSymbol) {
        self.name = name
        self.icon = icon
    }
}

/// Grid of developer icons from the shared icon map, each tile a button with glyph and name.
public struct VLIconGrid: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: String?
    private let icons: [VLIconGridItem]
    private let enabled: Bool
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        icons: [VLIconGridItem] = [
            VLIconGridItem(name: "terminal", icon: .terminal),
            VLIconGridItem(name: "code", icon: .code),
            VLIconGridItem(name: "gitBranch", icon: .gitBranch),
            VLIconGridItem(name: "gitCommit", icon: .gitCommit),
            VLIconGridItem(name: "gitMerge", icon: .gitMerge),
            VLIconGridItem(name: "gitDiff", icon: .gitDiff),
            VLIconGridItem(name: "bug", icon: .bug),
            VLIconGridItem(name: "build", icon: .build),
            VLIconGridItem(name: "science", icon: .science),
            VLIconGridItem(name: "package", icon: .package),
            VLIconGridItem(name: "rocket", icon: .rocket),
            VLIconGridItem(name: "container", icon: .container),
            VLIconGridItem(name: "database", icon: .database),
            VLIconGridItem(name: "server", icon: .server),
            VLIconGridItem(name: "cloud", icon: .cloud),
            VLIconGridItem(name: "webhook", icon: .webhook),
            VLIconGridItem(name: "api", icon: .api),
            VLIconGridItem(name: "lockOpen", icon: .lockOpen),
            VLIconGridItem(name: "memory", icon: .memory),
            VLIconGridItem(name: "wifi", icon: .wifi),
            VLIconGridItem(name: "network", icon: .network),
            VLIconGridItem(name: "pipeline", icon: .pipeline),
            VLIconGridItem(name: "checklist", icon: .checklist),
            VLIconGridItem(name: "key", icon: .key)
        ],
        enabled: Bool = true,
        onSelect: ((String) -> Void)? = nil
    ) {
        self.icons = icons
        self.enabled = enabled
        self.onSelect = onSelect
    }

    private let columns = [GridItem(.adaptive(minimum: 68), spacing: VLSpace.s2)]
    private var isActive: Bool { isEnabled && enabled }

    public var body: some View {
        LazyVGrid(columns: columns, spacing: VLSpace.s2) {
            ForEach(icons, id: \.name) { item in
                let active = selected == item.name
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = item.name }
                    onSelect?(item.name)
                } label: {
                    VStack(spacing: VLSpace.s1) {
                        VLIconView(item.icon, size: VLIcon.large, tint: theme.ink)
                        Text(item.name).font(.system(size: captionSize)).foregroundStyle(theme.inkMuted).lineLimit(1)
                    }
                    .frame(maxWidth: .infinity, minHeight: 68)
                    .background(active ? theme.surfaceRaised : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.medium))
                }
                .buttonStyle(.plain)
                .accessibilityLabel(item.name)
                .accessibilityAddTraits(active ? [.isSelected] : [])
            }
        }
        .disabled(!isActive)
        .opacity(isActive ? 1 : VLOpacity.disabled)
    }
}
