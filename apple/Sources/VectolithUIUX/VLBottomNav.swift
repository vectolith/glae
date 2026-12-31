import SwiftUI

/// One destination in a navigation bar: icon, label and optional badge, dot or disabled state.
public struct VLNavItem: Identifiable {
    public let id: String
    public let title: String
    public let icon: VLSymbol
    public var badge: String?
    public var showDot: Bool
    public var enabled: Bool

    public init(
        id: String? = nil,
        title: String,
        icon: VLSymbol,
        badge: String? = nil,
        showDot: Bool = false,
        enabled: Bool = true
    ) {
        self.id = id ?? title
        self.title = title
        self.icon = icon
        self.badge = badge
        self.showDot = showDot
        self.enabled = enabled
    }
}

/// Floating Liquid Glass navigation pill for any app: a row of 2 or more destinations, each with an
/// icon and optional label, optional count badge or notification dot, one selected item and
/// disabled items. Scales from 2 to 7 items, icon-only or labelled, on 44pt targets.
public struct VLBottomNav: View {
    @Environment(\.vlTheme) private var theme
    public typealias Item = VLNavItem
    public enum Style { case automatic, iconOnly, labeled }

    private let items: [VLNavItem]
    @Binding private var selection: Int
    private let style: Style
    @Namespace private var pill
    @Environment(\.isEnabled) private var isEnabled

    public init(items: [VLNavItem], selection: Binding<Int>, style: Style = .automatic) {
        self.items = items
        self._selection = selection
        self.style = style
    }

    private var showsLabels: Bool {
        switch style {
        case .labeled: return true
        case .iconOnly: return false
        case .automatic: return items.count <= 5
        }
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s1) {
            VLGlassSurface(.pill) {
                HStack(spacing: VLSpace.s1) {
                    ForEach(Array(items.enumerated()), id: \.element.id) { index, item in
                        let selected = selection == index
                        Button {
                            withAnimation(.easeOut(duration: VLMotion.fast)) { selection = index }
                        } label: {
                            itemLabel(item, selected: selected)
                        }
                        .buttonStyle(VLBottomNavPressStyle())
                        .disabled(!item.enabled || !isEnabled)
                        .opacity(item.enabled && isEnabled ? 1 : VLOpacity.disabled)
                        .accessibilityLabel(item.title)
                        .accessibilityValue(accessibilityValue(for: item))
                        .accessibilityAddTraits(selected ? [.isButton, .isSelected] : .isButton)
                    }
                }
                .padding(6)
            }
        }
    }

    @ViewBuilder
    private func itemLabel(_ item: VLNavItem, selected: Bool) -> some View {
        HStack(spacing: 6) {
            ZStack(alignment: .topTrailing) {
                VLIconView(item.icon, size: VLIcon.medium, tint: theme.ink)
                if item.showDot, (item.badge ?? "").isEmpty {
                    Circle().fill(theme.danger).frame(width: 7, height: 7).offset(x: 2, y: -2)
                }
                if let badge = item.badge, !badge.isEmpty {
                    Text(badge)
                        .font(.system(size: 9, weight: .bold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, 4)
                        .frame(minWidth: 16, minHeight: 16)
                        .background(theme.danger, in: Capsule())
                        .offset(x: 8, y: -6)
                }
            }
            if showsLabels {
                Text(item.title)
                    .font(.system(size: VLTypography.caption, weight: selected ? .semibold : .regular))
                    .foregroundStyle(selected ? theme.ink : theme.inkMuted)
                    .lineLimit(1)
            }
        }
        .padding(.horizontal, showsLabels ? 12 : 10)
        .frame(minWidth: 44, minHeight: 44)
        .background {
            if selected {
                Capsule().fill(theme.ink.opacity(0.10))
            }
        }
    }

    private func accessibilityValue(for item: VLNavItem) -> String {
        if !item.enabled { return "Unavailable" }
        if let badge = item.badge, !badge.isEmpty { return "\(badge) new" }
        return item.showDot ? "New" : ""
    }
}

private struct VLBottomNavPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.94 : 1)
            .animation(VLMotion.easing, value: configuration.isPressed)
    }
}
