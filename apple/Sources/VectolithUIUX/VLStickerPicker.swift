import SwiftUI

/// Sticker picker with category tabs and a tappable sticker grid that previews the selection.
public struct VLStickerPicker: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var category: String
    @State private var picked: String?
    private let categories: [String]
    private let stickers: [String]
    private let onPick: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        categories: [String] = ["Recent", "Faces", "Objects"],
        stickers: [String] = ["★", "●", "◆", "▲", "✦", "✚", "☺", "♡"],
        selected: String? = nil,
        onPick: ((String) -> Void)? = nil
    ) {
        self.categories = categories
        self.stickers = stickers
        self.onPick = onPick
        self._category = State(initialValue: categories.first ?? "Recent")
        self._picked = State(initialValue: selected)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: VLSpace.s2) {
                        ForEach(categories, id: \.self) { item in
                            Button {
                                category = item
                            } label: {
                                Text(item)
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(category == item ? theme.onAccent : theme.ink)
                                    .frame(minHeight: 44)
                                    .padding(.horizontal, VLSpace.s3)
                                    .background(category == item ? theme.accent : theme.surfaceRaised, in: Capsule())
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("\(item) stickers")
                            .accessibilityAddTraits(category == item ? [.isSelected] : [])
                        }
                    }
                }
                if stickers.isEmpty {
                    Text("No stickers in this set")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                        .frame(maxWidth: .infinity, minHeight: 44)
                } else {
                    LazyVGrid(columns: [GridItem(.adaptive(minimum: 52), spacing: VLSpace.s2)], spacing: VLSpace.s2) {
                        ForEach(stickers, id: \.self) { sticker in
                            Button {
                                picked = sticker
                                onPick?(sticker)
                            } label: {
                                Text(sticker)
                                    .font(.system(size: 20))
                                    .foregroundStyle(theme.ink)
                                    .frame(width: 52, height: 52)
                                    .background(picked == sticker ? theme.accent : theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("Sticker \(sticker)")
                            .accessibilityAddTraits(picked == sticker ? [.isSelected] : [])
                        }
                    }
                }
                Text(picked.map { "Selected: \($0)" } ?? "Tap a sticker to pick it")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
