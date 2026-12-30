import SwiftUI

/// Repository card: name, description, language, stars and forks with a star toggle.
public struct VLRepoCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var starred: Bool
    private let owner: String
    private let name: String
    private let summary: String
    private let language: String
    private let stars: Int
    private let forks: Int
    private let onStar: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "glae",
        owner: String = "vectolith",
        summary: String = "Black and white Liquid Glass components for Apple and Android",
        language: String = "Kotlin",
        stars: Int = 1240,
        forks: Int = 84,
        starred: Bool = false,
        onStar: ((Bool) -> Void)? = nil
    ) {
        self.owner = owner
        self.name = name
        self.summary = summary
        self.language = language
        self.stars = stars
        self.forks = forks
        self.onStar = onStar
        self._starred = State(initialValue: starred)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.code, size: VLIcon.medium, tint: theme.inkMuted)
                Text("\(owner)/\(name)")
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Spacer()
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { starred.toggle() }
                    onStar?(starred)
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        VLIconView(starred ? .star : .starOutline, size: VLIcon.small, tint: starred ? theme.onAccent : theme.ink)
                        Text("\(stars + (starred ? 1 : 0))")
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(starred ? theme.onAccent : theme.ink)
                    }
                    .padding(.horizontal, VLSpace.s2)
                    .frame(minHeight: 44)
                    .background(starred ? theme.accent : theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(starred ? "Unstar repository" : "Star repository")
                .accessibilityValue("\(stars + (starred ? 1 : 0)) stars")
            }
            Text(summary)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkBody)
                .lineLimit(2)
            HStack(spacing: VLSpace.s3) {
                HStack(spacing: 4) {
                    Circle().fill(theme.inkMuted).frame(width: 8, height: 8)
                    Text(language)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                HStack(spacing: 4) {
                    VLIconView(.fork, size: VLIcon.small, tint: theme.inkMuted)
                    Text("\(forks)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
