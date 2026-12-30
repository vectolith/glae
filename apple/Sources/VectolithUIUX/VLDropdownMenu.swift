import SwiftUI

/// Anchor that opens a floating Liquid Glass menu with selectable actions.
public struct VLDropdownMenu<Item: Identifiable>: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let items: [Item]
    private let label: (Item) -> String
    private let onSelect: (Item) -> Void
    @Binding private var selection: Item.ID?
    @State private var open = false
    @Environment(\.isEnabled) private var isEnabled
    @Namespace private var glass

    public init(_ title: String, items: [Item], selection: Binding<Item.ID?>? = nil,
                label: @escaping (Item) -> String, onSelect: @escaping (Item) -> Void) {
        self.title = title
        self.items = items
        if let selection { self._selection = selection } else { self._selection = .constant(nil) }
        self.label = label
        self.onSelect = onSelect
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s2) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                Button {
                    withAnimation(VLMotion.easing) { open.toggle() }
                } label: {
                    HStack(spacing: VLSpace.s2) {
                        Text(title).font(.system(size: VLTypography.body, weight: .semibold))
                        Image(systemName: "chevron.down").font(.system(size: VLIcon.small, weight: .semibold))
                            .rotationEffect(.degrees(open ? 180 : 0))
                    }
                    .foregroundStyle(theme.ink)
                    .padding(.horizontal, VLSpace.s4)
                    .frame(minHeight: 44)
                    .background {
                        VLGlassSurface(.pill, interactive: true) { Color.clear }
                            .glassEffectID("anchor", in: glass)
                    }
                }
                .buttonStyle(.plain)
                .disabled(!isEnabled)
                .opacity(isEnabled ? 1 : VLOpacity.disabled)
                .accessibilityLabel("\(title), menu")
                if open {
                    VStack(spacing: 0) {
                        ForEach(items) { item in
                            Button {
                                selection = item.id
                                onSelect(item)
                                withAnimation(VLMotion.easing) { open = false }
                            } label: {
                                HStack {
                                    Text(label(item)).font(.system(size: VLTypography.caption))
                                    Spacer()
                                    if selection == item.id { Image(systemName: "checkmark").font(.system(size: VLIcon.small, weight: .semibold)) }
                                }
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                            }
                            .buttonStyle(.plain)
                            .accessibilityAddTraits(selection == item.id ? [.isSelected] : [])
                            if item.id != items.last?.id { Divider().overlay(theme.line) }
                        }
                    }
                    .frame(minWidth: 200)
                    .background {
                        VLGlassSurface(.surface) { Color.clear }
                            .glassEffectID("menu", in: glass)
                            .glassEffectTransition(.materialize)
                    }
                    .transition(.opacity.combined(with: .move(edge: .top)))
                }
            }
        }
        .animation(VLMotion.easing, value: open)
    }
}
