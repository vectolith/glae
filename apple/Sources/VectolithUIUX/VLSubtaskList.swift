import SwiftUI

/// Subtask list: checklist items with completion progress and toggles.
public struct VLSubtaskList: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var checked: [Bool]
    private let items: [String]
    private let onToggle: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        items: [String] = ["Draft outline", "Write copy", "Review with team"],
        done: [Bool] = [true, false, false],
        onToggle: ((Int) -> Void)? = nil
    ) {
        self.items = items
        self.onToggle = onToggle
        let initial = items.indices.map { index in index < done.count ? done[index] : false }
        self._checked = State(initialValue: initial)
    }

    private var completed: Int { checked.filter { $0 }.count }

    private func toggle(_ index: Int) {
        guard index < checked.count else { return }
        checked[index].toggle()
        onToggle?(index)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text("\(completed) of \(items.count) done")
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                let isDone = index < checked.count && checked[index]
                Button { toggle(index) } label: {
                    HStack(spacing: VLSpace.s2) {
                        ZStack {
                            RoundedRectangle(cornerRadius: 6, style: .continuous)
                                .fill(isDone ? theme.accent : Color.clear)
                                .frame(width: 22, height: 22)
                            RoundedRectangle(cornerRadius: 6, style: .continuous)
                                .stroke(isDone ? theme.accent : theme.lineStrong, lineWidth: VLStroke.underline)
                                .frame(width: 22, height: 22)
                            if isDone { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                        }
                        Text(item)
                            .font(.system(size: bodySize, weight: .medium))
                            .foregroundStyle(isDone ? theme.inkMuted : theme.ink)
                            .strikethrough(isDone)
                            .multilineTextAlignment(.leading)
                        Spacer()
                    }
                    .frame(minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(item)
                .accessibilityValue(isDone ? "Done" : "Not done")
                .accessibilityAddTraits(isDone ? [.isSelected] : [])
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
