import SwiftUI

/// Five-point survey scale with endpoint labels, a selectable value and a skip action.
public struct VLSurveyScale: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var value: Int?
    @State private var skipped = false
    private let question: String
    private let lowLabel: String
    private let highLabel: String
    private let onSelect: ((Int) -> Void)?
    private let onSkip: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        question: String = "How easy was setup?",
        lowLabel: String = "Very hard",
        highLabel: String = "Very easy",
        onSelect: ((Int) -> Void)? = nil,
        onSkip: (() -> Void)? = nil
    ) {
        self.question = question
        self.lowLabel = lowLabel
        self.highLabel = highLabel
        self.onSelect = onSelect
        self.onSkip = onSkip
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                if skipped {
                    Text("Question skipped")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                } else {
                    Text(question)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    HStack(spacing: VLSpace.s1) {
                        ForEach(1...5, id: \.self) { n in
                            Button {
                                value = n
                                onSelect?(n)
                            } label: {
                                Text("\(n)")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .monospacedDigit()
                                    .foregroundStyle(value == n ? theme.onAccent : theme.ink)
                                    .frame(maxWidth: .infinity, minHeight: 44)
                                    .background(value == n ? theme.accent : theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("\(n) of 5, \(n <= 2 ? lowLabel : (n >= 4 ? highLabel : "neutral"))")
                            .accessibilityAddTraits(value == n ? [.isSelected] : [])
                        }
                    }
                    HStack {
                        Text(lowLabel)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                        Spacer()
                        Text(highLabel)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    HStack {
                        Text(value.map { "Selected \($0) of 5" } ?? "Pick a number")
                            .font(.system(size: captionSize, weight: value == nil ? .regular : .semibold))
                            .foregroundStyle(value == nil ? theme.inkMuted : theme.ink)
                        Spacer()
                        Button {
                            onSkip?()
                            skipped = true
                        } label: {
                            Text("Skip")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(minHeight: 44)
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Skip question")
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
