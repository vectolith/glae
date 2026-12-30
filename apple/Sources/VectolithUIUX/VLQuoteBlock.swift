import SwiftUI

/// Pull quote block with a quotation mark, quote text, attribution and an optional cite action.
public struct VLQuoteBlock: View {
    @Environment(\.vlTheme) private var theme
    private let text: String
    private let attribution: String
    private let citeTitle: String?
    private let onCite: (() -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        text: String = "Simplicity is the ultimate sophistication.",
        attribution: String = "GLÆ Manifesto",
        citeTitle: String? = nil,
        onCite: (() -> Void)? = nil
    ) {
        self.text = text
        self.attribution = attribution
        self.citeTitle = citeTitle
        self.onCite = onCite
    }

    public var body: some View {
        HStack(alignment: .top, spacing: VLSpace.s3) {
            RoundedRectangle(cornerRadius: VLRadius.small)
                .fill(theme.accent)
                .frame(width: 2)
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                Text("“")
                    .font(.system(size: titleSize * 1.6, weight: .bold))
                    .foregroundStyle(theme.inkMuted)
                    .frame(height: 16, alignment: .top)
                    .accessibilityHidden(true)
                Text(text)
                    .font(.system(size: bodySize, weight: .medium))
                    .italic()
                    .foregroundStyle(theme.ink)
                    .fixedSize(horizontal: false, vertical: true)
                HStack(spacing: VLSpace.s2) {
                    Text("— \(attribution)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    if let citeTitle, let onCite {
                        Button(action: onCite) {
                            Text(citeTitle)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s2)
                                .frame(minHeight: 44)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(citeTitle)
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(text) — \(attribution)")
    }
}
