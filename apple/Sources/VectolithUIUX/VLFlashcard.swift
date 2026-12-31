import SwiftUI

/// Flashcard with a question face, a reveal toggle and right / again review buttons.
public struct VLFlashcard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revealed = false
    @State private var reviewed: Bool?
    private let question: String
    private let answer: String
    private let onAgain: (() -> Void)?
    private let onKnow: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        question: String = "What does GLÆ stand for?",
        answer: String = "A black-and-white Liquid Glass component library for SwiftUI and Compose.",
        onAgain: (() -> Void)? = nil,
        onKnow: (() -> Void)? = nil
    ) {
        self.question = question
        self.answer = answer
        self.onAgain = onAgain
        self.onKnow = onKnow
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                Text(revealed ? "ANSWER" : "QUESTION")
                    .font(.system(size: captionSize - 1, weight: .bold))
                    .foregroundStyle(theme.inkMuted)
                    .accessibilityHidden(true)
                Text(revealed ? answer : question)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .frame(maxWidth: .infinity, minHeight: 64, alignment: .leading)
                    .rotation3DEffect(.degrees(revealed ? 0 : 0), axis: (x: 0, y: 1, z: 0))
                    .animation(reduceMotion ? nil : VLMotion.easing, value: revealed)
                if !revealed {
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { revealed = true }
                    } label: {
                        Text("Show answer")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Show answer")
                } else {
                    HStack(spacing: VLSpace.s2) {
                        Button {
                            reviewed = false
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { revealed = false }
                            onAgain?()
                        } label: {
                            Text("Again")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(theme.surfaceRaised, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Review again")
                        Button {
                            reviewed = true
                            onKnow?()
                        } label: {
                            HStack(spacing: 4) {
                                if reviewed == true { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                                Text("Got it")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(theme.onAccent)
                            }
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(theme.accent, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Mark as known")
                        .accessibilityAddTraits(reviewed == true ? [.isSelected] : [])
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .overlay(
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(reviewed == true ? theme.accent : Color.clear, lineWidth: VLStroke.underline)
        )
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
