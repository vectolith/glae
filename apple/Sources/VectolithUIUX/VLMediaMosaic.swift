import SwiftUI

/// Media mosaic grid of image tiles with an overflow count and a selectable tile.
public struct VLMediaMosaic: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Int?
    private let tiles: Int
    private let overflow: Int
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        tiles: Int = 3,
        overflow: Int = 3,
        selectedIndex: Int? = nil,
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.tiles = max(1, tiles)
        self.overflow = max(0, overflow)
        self.onSelect = onSelect
        self._selected = State(initialValue: selectedIndex)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s1) {
                ForEach(0..<tiles, id: \.self) { i in
                    Button {
                        selected = i
                        onSelect?(i)
                    } label: {
                        RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                            .fill(selected == i ? theme.accent : theme.surfaceRaised)
                            .frame(maxWidth: .infinity, minHeight: 76)
                            .overlay(
                                Text("\(i + 1)")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(selected == i ? theme.onAccent : theme.inkMuted)
                            )
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Media tile \(i + 1)")
                    .accessibilityAddTraits(selected == i ? [.isSelected] : [])
                }
                if overflow > 0 {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                        .frame(width: 56).frame(minHeight: 76)
                        .overlay(Text("+\(overflow)").font(.system(size: captionSize, weight: .semibold)).foregroundStyle(theme.ink))
                        .accessibilityLabel("\(overflow) more media items")
                }
            }
            Text(selected.map { "Tile \($0 + 1) selected" } ?? "Tap a tile to select it")
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
