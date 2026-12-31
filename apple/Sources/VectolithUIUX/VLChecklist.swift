import SwiftUI

/// Tick list: a check circle beside each item, filled white when done and a hairline ring when
/// not. Each row is a 44pt toggle with pressed, focused and disabled states.
public typealias VLChecklistItem = VLChecklist.Item

public struct VLChecklist: View {
    @Environment(\.vlTheme) private var theme
    public struct Item: Identifiable {
        public let id = UUID()
        public let text: String
        public let done: Bool
        public init(_ text: String, done: Bool = false) {
            self.text = text
            self.done = done
        }
    }

    private let items: [VLChecklistItem]
    private let compact: Bool
    private let enabled: Bool
    private let emptyMessage: String
    private let onToggle: ((Int, Bool) -> Void)?
    @State private var states: [Bool]
    @FocusState private var focusedIndex: Int?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        items: [VLChecklistItem],
        compact: Bool = false,
        enabled: Bool = true,
        emptyMessage: String = "Nothing to do",
        onToggle: ((Int, Bool) -> Void)? = nil
    ) {
        self.items = items
        self.compact = compact
        self.enabled = enabled
        self.emptyMessage = emptyMessage
        self.onToggle = onToggle
        self._states = State(initialValue: items.map(\.done))
    }

    private var circleSize: CGFloat { compact ? 18 : 22 }
    private var font: CGFloat { compact ? captionSize : bodySize }

    public var body: some View {
        Group {
            if items.isEmpty {
                Text(emptyMessage)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.vertical, VLSpace.s3)
                    .accessibilityLabel(emptyMessage)
            } else {
                VStack(alignment: .leading, spacing: compact ? 2 : VLSpace.s1) {
                    ForEach(Array(items.enumerated()), id: \.element.id) { index, item in
                        row(item, index: index)
                    }
                }
            }
        }
    }

    @ViewBuilder
    private func row(_ item: Item, index: Int) -> some View {
        let done = index < states.count ? states[index] : item.done
        let label = HStack(spacing: VLSpace.s2) {
            ZStack {
                Circle()
                    .fill(done ? theme.accent : Color.clear)
                Circle()
                    .strokeBorder(done ? Color.clear : theme.line, lineWidth: VLStroke.hairline)
                if done {
                    Image(systemName: "checkmark")
                        .font(.system(size: circleSize * 0.5, weight: .bold))
                        .foregroundStyle(theme.onAccent)
                }
            }
            .frame(width: circleSize, height: circleSize)
            .overlay {
                if focusedIndex == index {
                    Circle().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-VLFocus.offset)
                }
            }
            Text(item.text)
                .font(.system(size: font))
                .foregroundStyle(done ? theme.inkMuted : theme.inkBody)
                .strikethrough(done, color: theme.inkMuted)
                .fixedSize(horizontal: false, vertical: true)
            Spacer(minLength: 0)
        }
        .padding(.vertical, compact ? 4 : 6)
        .frame(minHeight: 44, alignment: .leading)
        .contentShape(Rectangle())

        Button {
            guard enabled else { return }
            if index < states.count {
                states[index].toggle()
                onToggle?(index, states[index])
            } else {
                onToggle?(index, !item.done)
            }
        } label: {
            label
        }
        .buttonStyle(VLChecklistRowStyle())
        .focused($focusedIndex, equals: index)
        .disabled(!enabled)
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(item.text)
        .accessibilityValue(done ? "Done" : "Not done")
        .accessibilityAddTraits(done ? [.isButton, .isSelected] : .isButton)
        .accessibilityHint("Double tap to toggle")
    }
}

private struct VLChecklistRowStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.7 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
