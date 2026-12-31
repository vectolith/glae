import SwiftUI

/// Media picker strip: square thumbnails with a remove control on each, an add tile and a count label.
public struct VLMediaGallery: View {
    @Environment(\.vlTheme) private var theme
    private let items: [String]
    private let editable: Bool
    private let onRemove: (Int) -> Void
    private let onAdd: () -> Void

    public init(items: [String], editable: Bool = true, onRemove: @escaping (Int) -> Void = { _ in }, onAdd: @escaping () -> Void = {}) {
        self.items = items
        self.editable = editable
        self.onRemove = onRemove
        self.onAdd = onAdd
    }

    private var tile: some View {
        RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
            .fill(theme.surfaceRaised)
            .frame(width: 88, height: 88)
            .overlay(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
    }

    private var addTile: some View {
        Button(action: onAdd) {
            VLGlassSurface(.surface, radius: VLRadius.large, interactive: true) {
                Image(systemName: "plus")
                    .font(.system(size: VLIcon.medium, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .frame(width: 88, height: 88)
            }
            .overlay(
                RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                    .strokeBorder(theme.line, style: StrokeStyle(lineWidth: VLStroke.hairline, dash: [4, 4]))
            )
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Add media")
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            if items.isEmpty {
                VStack(spacing: VLSpace.s2) {
                    addTile
                    Text("No media yet")
                        .font(.system(size: VLTypography.caption))
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(maxWidth: .infinity)
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: VLSpace.s2) {
                        ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                            ZStack(alignment: .topTrailing) {
                                tile.overlay(
                                    Text(String(item.prefix(1)).uppercased())
                                        .font(.system(size: VLTypography.title, weight: .semibold))
                                        .foregroundStyle(theme.inkMuted)
                                )
                                if editable {
                                    Button { onRemove(index) } label: {
                                        ZStack {
                                            Color.clear
                                                .glassEffect(VLGlass.clear(theme, interactive: true), in: Circle())
                                                .overlay(Circle().strokeBorder(theme.glassEdge, lineWidth: VLStroke.hairline))
                                                .frame(width: 28, height: 28)
                                            VLIconView(.close, size: VLIcon.small, weight: .bold, tint: theme.ink)
                                        }
                                        .frame(width: 44, height: 44)
                                        .contentShape(Rectangle())
                                    }
                                    .buttonStyle(.plain)
                                    .accessibilityLabel("Remove \(item)")
                                }
                            }
                            .accessibilityElement(children: .contain)
                            .accessibilityLabel(item)
                        }
                        if editable { addTile }
                    }
                }
            }
            if !items.isEmpty {
                Text("\(items.count) \(items.count == 1 ? "item" : "items")")
                    .font(.system(size: VLTypography.numeric, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)
            }
        }
    }
}
