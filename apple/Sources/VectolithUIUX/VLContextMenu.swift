import SwiftUI

/// One row in a context menu.
public struct VLContextMenuItem {
    public let title: String
    public let systemImage: String
    public let destructive: Bool
    public let action: () -> Void

    public init(_ title: String, systemImage: String, destructive: Bool = false, action: @escaping () -> Void = {}) {
        self.title = title
        self.systemImage = systemImage
        self.destructive = destructive
        self.action = action
    }
}

/// Floating Liquid Glass menu of long-press actions with leading icons and a hairline between rows.
public struct VLContextMenu: View {
    @Environment(\.vlTheme) private var theme
    private let items: [VLContextMenuItem]
    @Namespace private var glass

    public init(items: [VLContextMenuItem]) {
        self.items = items
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s2) {
            VLGlassSurface(.surface) {
                VStack(spacing: 0) {
                    ForEach(items.indices, id: \.self) { index in
                        if index > 0 {
                            Rectangle().fill(theme.line).frame(height: 1)
                        }
                        Button {
                            items[index].action()
                        } label: {
                            HStack(spacing: 10) {
                                Image(systemName: items[index].systemImage)
                                    .vlFont(14)
                                    .foregroundStyle(items[index].destructive ? theme.danger : theme.ink)
                                    .frame(width: 20)
                                Text(items[index].title)
                                    .vlFont(13)
                                    .foregroundStyle(items[index].destructive ? theme.danger : theme.ink)
                                Spacer(minLength: VLSpace.s2)
                            }
                            .padding(.horizontal, 14)
                            .padding(.vertical, 11)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .glassEffectID("menu", in: glass)
            .glassEffectTransition(.materialize)
        }
        .frame(maxWidth: 240)
        .accessibilityElement(children: .contain)
        .accessibilityAddTraits(.isModal)
    }
}
