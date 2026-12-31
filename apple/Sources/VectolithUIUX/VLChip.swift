import SwiftUI

/// Filter pill with a leading icon: filled white when selected, glass outline when not, 44pt tall.
public struct VLChip: View {
    @Environment(\.vlTheme) private var theme
    public enum Icon { case grid, image, music, tag }
    private let title: String
    private let icon: Icon
    private let selected: Bool
    private let onTap: (() -> Void)?

    public init(
        title: String,
        icon: Icon = .tag,
        selected: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.title = title
        self.icon = icon
        self.selected = selected
        self.onTap = onTap
    }

    private var symbol: String {
        switch icon {
        case .grid: return "square.grid.2x2"
        case .image: return "photo"
        case .music: return "music.note"
        case .tag: return "tag"
        }
    }

    public var body: some View {
        Group {
            if let onTap {
                Button(action: onTap) { label }.buttonStyle(.plain)
            } else {
                label
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(title)
        .accessibilityAddTraits(selected ? [.isButton, .isSelected] : [.isButton])
    }

    private var label: some View {
        HStack(spacing: 5) {
            Image(systemName: symbol).font(.system(size: 11, weight: .semibold))
            Text(title).font(.system(size: 12, weight: .semibold)).lineLimit(1)
        }
        .foregroundStyle(selected ? theme.onAccent : theme.ink)
        .padding(.horizontal, 12)
        .frame(minHeight: 44)
        .background {
            if selected {
                Capsule().fill(theme.accent)
            } else {
                Color.clear
                    .glassEffect(VLGlass.regular(theme, interactive: onTap != nil), in: Capsule())
                    .overlay { Capsule().strokeBorder(theme.glassEdge, lineWidth: VLStroke.hairline) }
            }
        }
    }
}
