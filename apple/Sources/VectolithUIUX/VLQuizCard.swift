import SwiftUI

/// Quiz question card with answer options, a check action and correct or incorrect feedback.
public struct VLQuizCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Int?
    @State private var checked = false
    private let question: String
    private let options: [String]
    private let correctIndex: Int
    private let onCheck: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        question: String = "Which component shows a short message over the screen?",
        options: [String] = ["Popover", "Toast", "Sheet"],
        correctIndex: Int = 1,
        onCheck: ((Bool) -> Void)? = nil
    ) {
        self.question = question
        self.options = options
        self.correctIndex = correctIndex
        self.onCheck = onCheck
    }

    private var isCorrect: Bool { selected == correctIndex }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                Text(question)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                ForEach(Array(options.enumerated()), id: \.offset) { i, option in
                    Button {
                        guard !checked else { return }
                        selected = i
                    } label: {
                        HStack {
                            Text(option)
                                .font(.system(size: captionSize, weight: selected == i ? .semibold : .regular))
                                .foregroundStyle(theme.ink)
                            Spacer()
                            if checked && i == correctIndex {
                                Image(systemName: "checkmark")
                                    .foregroundStyle(theme.ink)
                                    .accessibilityHidden(true)
                            } else if checked && selected == i {
                                Image(systemName: "xmark")
                                    .foregroundStyle(theme.danger)
                                    .accessibilityHidden(true)
                            }
                        }
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                                .strokeBorder(selected == i ? theme.accent : theme.line, lineWidth: selected == i ? VLStroke.underline : VLStroke.hairline)
                        )
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || checked)
                    .accessibilityLabel(option)
                    .accessibilityAddTraits(selected == i ? [.isSelected] : [])
                }
                if checked {
                    Text(isCorrect ? "Correct — nice work" : "Not quite — the answer is \(options.indices.contains(correctIndex) ? options[correctIndex] : "")")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(isCorrect ? theme.ink : theme.danger)
                        .accessibilityLabel(isCorrect ? "Correct answer" : "Incorrect answer")
                }
                HStack(spacing: VLSpace.s2) {
                    if checked {
                        Button {
                            selected = nil
                            checked = false
                        } label: {
                            Text("Try again")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                                .background(theme.surfaceRaised, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Try again")
                    } else {
                        Button {
                            guard selected != nil else { return }
                            checked = true
                            onCheck?(isCorrect)
                        } label: {
                            Text("Check answer")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.onAccent)
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                                .background(selected == nil ? theme.inkMuted : theme.accent, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled || selected == nil)
                        .accessibilityLabel("Check answer")
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
