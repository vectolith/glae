import SwiftUI

/// Anchor that opens a floating Liquid Glass menu with selectable actions.
public struct VLDropdownMenu: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let items: [String]
    private let selectedIndex: Int?
    private let onSelect: (Int) -> Void
    private let enabled: Bool
    @State private var open = false
    @Environment(\.isEnabled) private var isEnabled
    @Namespace private var glass

    public init(
        title: String,
        items: [String],
        selectedIndex: Int? = nil,
        onSelect: @escaping (Int) -> Void,
        enabled: Bool = true
    ) {
        self.title = title
        self.items = items
        self.selectedIndex = selectedIndex
        self.onSelect = onSelect
        self.enabled = enabled
    }

    private var isActive: Bool { isEnabled && enabled }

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
                .disabled(!isActive)
                .opacity(isActive ? 1 : VLOpacity.disabled)
                .accessibilityLabel("\(title), menu")
                if open {
                    VStack(spacing: 0) {
                        ForEach(items.indices, id: \.self) { index in
                            Button {
                                onSelect(index)
                                withAnimation(VLMotion.easing) { open = false }
                            } label: {
                                HStack {
                                    Text(items[index]).font(.system(size: VLTypography.caption))
                                    Spacer()
                                    if selectedIndex == index { Image(systemName: "checkmark").font(.system(size: VLIcon.small, weight: .semibold)) }
                                }
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                            }
                            .buttonStyle(.plain)
                            .accessibilityAddTraits(selectedIndex == index ? [.isSelected] : [])
                            if index != items.count - 1 { Divider().overlay(theme.line) }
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
