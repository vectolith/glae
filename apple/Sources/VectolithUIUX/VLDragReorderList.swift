import SwiftUI

/// Reorderable list with drag handles and move up / move down controls.
public struct VLDragReorderList: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var items: [String]
    private let onMove: ((Int, Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        items: [String] = ["Write the spec", "Build the SwiftUI view", "Build the Compose view", "Update the showcase"],
        onMove: ((Int, Int) -> Void)? = nil
    ) {
        self.items = items
        self.onMove = onMove
        self._items = State(initialValue: items)
    }

    private func move(_ index: Int, by delta: Int) {
        let target = index + delta
        guard items.indices.contains(index), items.indices.contains(target) else { return }
        withAnimation(reduceMotion ? nil : VLMotion.easing) {
            items.swapAt(index, target)
        }
        onMove?(index, target)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(spacing: 0) {
                ForEach(Array(items.enumerated()), id: \.element) { index, item in
                    HStack(spacing: VLSpace.s2) {
                        Text("≡")
                            .font(.system(size: 16))
                            .foregroundStyle(theme.inkMuted)
                            .accessibilityHidden(true)
                        Text(item)
                            .font(.system(size: bodySize))
                            .foregroundStyle(theme.ink)
                            .lineLimit(1)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        Button {
                            move(index, by: -1)
                        } label: {
                            Image(systemName: "chevron.up")
                                .frame(width: 44, height: 44)
                                .foregroundStyle(index == 0 ? theme.inkFaint : theme.ink)
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled || index == 0)
                        .accessibilityLabel("Move \(item) up")
                        Button {
                            move(index, by: 1)
                        } label: {
                            Image(systemName: "chevron.down")
                                .frame(width: 44, height: 44)
                                .foregroundStyle(index == items.count - 1 ? theme.inkFaint : theme.ink)
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled || index == items.count - 1)
                        .accessibilityLabel("Move \(item) down")
                    }
                    .frame(minHeight: 44)
                    .padding(.horizontal, VLSpace.s3)
                    if index < items.count - 1 {
                        Divider().overlay(theme.line)
                    }
                }
            }
            .padding(.vertical, VLSpace.s1)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
