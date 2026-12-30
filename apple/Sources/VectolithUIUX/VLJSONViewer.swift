import SwiftUI

/// Collapsible JSON object viewer with key and value rows.
public struct VLJSONViewer: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded: Bool
    private let rootKey: String
    private let pairs: [(String, String)]
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        rootKey: String = "response",
        pairs: [(String, String)] = [("id", "\"gl_1042\""), ("count", "12"), ("ok", "true")],
        expanded: Bool = true
    ) {
        self.rootKey = rootKey
        self.pairs = pairs
        self._expanded = State(initialValue: expanded)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
            } label: {
                HStack(spacing: VLSpace.s1) {
                    VLIconView(expanded ? .unfoldLess : .unfoldMore, size: VLIcon.small, tint: theme.inkMuted)
                    Text(rootKey)
                        .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.ink)
                    Text("{\(pairs.count)}")
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(minHeight: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(rootKey), object with \(pairs.count) entries")
            .accessibilityHint(expanded ? "Collapses the object" : "Expands the object")
            if expanded {
                VStack(alignment: .leading, spacing: 3) {
                    ForEach(Array(pairs.enumerated()), id: \.offset) { index, pair in
                        HStack(alignment: .top, spacing: VLSpace.s2) {
                            Text("\(index + 1)")
                                .font(.system(size: captionSize, design: .monospaced))
                                .foregroundStyle(theme.inkFaint)
                            Text("\(pair.0):")
                                .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                                .foregroundStyle(theme.syntaxKeyword)
                            Text(pair.1)
                                .font(.system(size: captionSize, design: .monospaced))
                                .foregroundStyle(theme.syntaxString)
                            Spacer()
                        }
                    }
                }
                .padding(VLSpace.s3)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
