import SwiftUI

/// Reorderable row of filter chips with drag handles, selection and move actions.
public struct VLSortableChipRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var items: [String]
    @State private var selected: Int
    private let onSelect: ((Int) -> Void)?
    private let onMove: ((Int, Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        items: [String] = ["Recent", "Photos", "Notes"],
        selected: Int = 0,
        onSelect: ((Int) -> Void)? = nil,
        onMove: ((Int, Int) -> Void)? = nil
    ) {
        self.onSelect = onSelect
        self.onMove = onMove
        self._items = State(initialValue: items)
        self._selected = State(initialValue: selected)
    }

    private func move(_ from: Int, _ to: Int) {
        guard items.indices.contains(from), to >= 0, to < items.count, from != to else { return }
        withAnimation(reduceMotion ? nil : VLMotion.easing) {
            let moved = items[from]
            items.remove(at: from)
            items.insert(moved, at: to)
            if selected == from { selected = to }
            else if from < selected && to >= selected { selected -= 1 }
            else if from > selected && to <= selected { selected += 1 }
        }
        onMove?(from, to)
    }

    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: VLSpace.s2) {
                ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                    let on = index == selected
                    Button {
                        selected = index
                        onSelect?(index)
                    } label: {
                        HStack(spacing: VLSpace.s1) {
                            Image(systemName: "line.3.horizontal")
                                .font(.system(size: 10, weight: .semibold))
                                .foregroundStyle(on ? theme.onAccent.opacity(0.7) : theme.inkMuted)
                            Text(item)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(on ? theme.onAccent : theme.ink)
                        }
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(on ? theme.accent : theme.surfaceRaised, in: Capsule())
                        .overlay(Capsule().strokeBorder(on ? Color.clear : theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("\(item), position \(index + 1) of \(items.count)")
                    .accessibilityAddTraits(on ? [.isSelected] : [])
                    .accessibilityAction(named: "Move left") { move(index, index - 1) }
                    .accessibilityAction(named: "Move right") { move(index, index + 1) }
                    .gesture(
                        DragGesture(minimumDistance: 12)
                            .onEnded { value in
                                if value.translation.width < -24 { move(index, index + 1) }
                                else if value.translation.width > 24 { move(index, index - 1) }
                            }
                    )
                }
            }
            .padding(.vertical, VLSpace.s1)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
