import SwiftUI

/// In-app rating prompt with five stars, a short question and not now / submit actions.
public struct VLRatingPrompt: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var rating = 0
    @State private var sent = false
    @State private var dismissed = false
    private let question: String
    private let onRate: ((Int) -> Void)?
    private let onDismiss: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        question: String = "Enjoying GLÆ?",
        onRate: ((Int) -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.question = question
        self.onRate = onRate
        self.onDismiss = onDismiss
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                if dismissed {
                    Text("Prompt dismissed")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                } else if sent {
                    Text("Thanks for rating \(rating) of 5")
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                } else {
                    Text(question)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    HStack(spacing: VLSpace.s1) {
                        ForEach(1...5, id: \.self) { star in
                            Button {
                                withAnimation(reduceMotion ? nil : VLMotion.easing) { rating = star }
                            } label: {
                                Text(star <= rating ? "★" : "☆")
                                    .font(.system(size: 22))
                                    .foregroundStyle(star <= rating ? theme.ink : theme.inkFaint)
                                    .frame(width: 44, height: 44)
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("\(star) star\(star == 1 ? "" : "s")")
                            .accessibilityAddTraits(star == rating ? [.isSelected] : [])
                        }
                    }
                    HStack(spacing: VLSpace.s2) {
                        Button {
                            onRate?(rating)
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { sent = true }
                        } label: {
                            Text("Submit")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.onAccent)
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                                .background(rating == 0 ? theme.inkMuted : theme.accent, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled || rating == 0)
                        .accessibilityLabel("Submit rating")
                        Spacer()
                        Button {
                            onDismiss?()
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { dismissed = true }
                        } label: {
                            Text("Not now")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Not now")
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
