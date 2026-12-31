import SwiftUI

/// Numbered steps: a circled index beside a title and a short body, one per row, with active,
/// done and disabled states and 44pt rows.
public typealias VLStepListStep = VLStepList.Step

public struct VLStepList: View {
    @Environment(\.vlTheme) private var theme
    public struct Step: Identifiable {
        public let id = UUID()
        public let title: String
        public let body: String
        public let done: Bool
        public init(title: String, body: String, done: Bool = false) {
            self.title = title
            self.body = body
            self.done = done
        }
    }

    private let steps: [VLStepListStep]
    private let activeIndex: Int?
    private let plain: Bool
    private let enabled: Bool
    private let onTap: ((Int) -> Void)?

    @FocusState private var focusedIndex: Int?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        steps: [VLStepListStep],
        activeIndex: Int? = nil,
        plain: Bool = false,
        enabled: Bool = true,
        onTap: ((Int) -> Void)? = nil
    ) {
        self.steps = steps
        self.activeIndex = activeIndex
        self.plain = plain
        self.enabled = enabled
        self.onTap = onTap
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            ForEach(Array(steps.enumerated()), id: \.element.id) { index, step in
                row(step, index: index)
            }
        }
        .accessibilityElement(children: .contain)
    }

    @ViewBuilder
    private func row(_ step: Step, index: Int) -> some View {
        let active = activeIndex == index
        let content = HStack(alignment: .top, spacing: VLSpace.s3) {
            if !plain {
                ZStack {
                    Circle()
                        .fill(step.done || active ? theme.accent : theme.surfaceRaised)
                    Circle()
                        .strokeBorder(step.done || active ? Color.clear : theme.line, lineWidth: VLStroke.hairline)
                    if step.done {
                        Image(systemName: "checkmark")
                            .font(.system(size: 10, weight: .bold))
                            .foregroundStyle(theme.onAccent)
                    } else {
                        Text("\(index + 1)")
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(active ? theme.onAccent : theme.ink)
                    }
                }
                .frame(width: 26, height: 26)
                .overlay {
                    if focusedIndex == index {
                        Circle().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-VLFocus.offset)
                    }
                }
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(step.title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(step.done ? theme.inkMuted : theme.ink)
                    .fixedSize(horizontal: false, vertical: true)
                Text(step.body)
                    .font(.system(size: captionSize))
                    .foregroundStyle(step.done ? theme.inkFaint : theme.inkBody)
                    .fixedSize(horizontal: false, vertical: true)
            }
            Spacer(minLength: 0)
        }
        .padding(.vertical, VLSpace.s1)
        .frame(minHeight: 44, alignment: .leading)
        .contentShape(Rectangle())

        if let onTap {
            Button { if enabled { onTap(index) } } label: { content }
                .buttonStyle(VLStepListPressStyle())
                .focused($focusedIndex, equals: index)
                .disabled(!enabled)
                .accessibilityLabel("Step \(index + 1) of \(steps.count), \(step.title)")
                .accessibilityValue(step.done ? "Done" : (active ? "Active" : "Not started"))
                .accessibilityHint(step.body)
        } else {
            content
                .accessibilityElement(children: .ignore)
                .accessibilityLabel("Step \(index + 1) of \(steps.count), \(step.title)")
                .accessibilityValue(step.done ? "Done" : (active ? "Active" : "Not started"))
                .accessibilityHint(step.body)
        }
    }
}

private struct VLStepListPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.7 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
