import SwiftUI

/// Floating Liquid Glass navigation pill for any app: a row of 2 or more destinations, each with an
/// icon and optional label, optional count badge or notification dot, one selected item and
/// disabled items. Scales from 2 to 7 items, icon-only or labelled, on 44pt targets.
public struct VLBottomNav: View {
    @Environment(\.vlTheme) private var theme
    public struct Item: Identifiable {
        public let id: String
        public let title: String
        public let systemImage: String
        public var badge: String?
        public var showsDot: Bool
        public var isEnabled: Bool

        public init(
            id: String? = nil,
            title: String,
            systemImage: String,
            badge: String? = nil,
            showsDot: Bool = false,
            isEnabled: Bool = true
        ) {
            self.id = id ?? title
            self.title = title
            self.systemImage = systemImage
            self.badge = badge
            self.showsDot = showsDot
            self.isEnabled = isEnabled
        }
    }

    public enum Style { case automatic, iconOnly, labeled }

    private let items: [Item]
    @Binding private var selection: Int
    private let style: Style
    @Namespace private var pill
    @Environment(\.isEnabled) private var isEnabled

    public init(items: [Item], selection: Binding<Int>, style: Style = .automatic) {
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
                        .disabled(!item.isEnabled || !isEnabled)
                        .opacity(item.isEnabled && isEnabled ? 1 : VLOpacity.disabled)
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
    private func itemLabel(_ item: Item, selected: Bool) -> some View {
        VStack(spacing: 2) {
            ZStack(alignment: .topTrailing) {
                Image(systemName: item.systemImage)
                    .font(.system(size: VLIcon.medium, weight: selected ? .semibold : .regular))
                    .frame(width: 24, height: 24)
                if item.showsDot, (item.badge ?? "").isEmpty {
                    Circle()
                        .fill(theme.accent)
                        .frame(width: 6, height: 6)
                        .overlay { Circle().strokeBorder(theme.canvas, lineWidth: VLStroke.hairline) }
                        .offset(x: 2, y: -1)
                }
                if let badge = item.badge, !badge.isEmpty {
                    Text(badge)
                        .font(.system(size: 9, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, 4)
                        .frame(minWidth: 15, minHeight: 15)
                        .background(theme.surfaceRaised, in: Capsule())
                        .overlay { Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
                        .offset(x: 8, y: -5)
                }
            }
            if showsLabels {
                Text(item.title)
                    .font(.system(size: VLTypography.caption - 2, weight: selected ? .semibold : .regular))
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)
            }
        }
        .foregroundStyle(selected ? theme.ink : theme.inkMuted)
        .padding(.horizontal, showsLabels ? VLSpace.s3 : VLSpace.s2)
        .frame(minWidth: 44, minHeight: 44)
        .background {
            if selected {
                Color.clear
                    .glassEffect(Glass.regular.tint(theme.glassFillHoverTop).interactive(), in: Capsule())
                    .glassEffectID("nav-pill", in: pill)
            }
        }
        .contentShape(Capsule())
    }

    private func accessibilityValue(for item: Item) -> String {
        if !item.isEnabled { return "Unavailable" }
        if let badge = item.badge, !badge.isEmpty { return "\(badge) new" }
        return item.showsDot ? "New" : ""
    }
}

private struct VLBottomNavPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.94 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
