import SwiftUI

/// Quiet footnote line with an optional numbered marker and inline link.
public struct VLFootnote: View {
    @Environment(\.vlTheme) private var theme
    private let text: String
    private let marker: String?
    private let linkTitle: String?
    private let onLink: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ text: String = "Prices include tax.",
        marker: String? = nil,
        linkTitle: String? = nil,
        onLink: (() -> Void)? = nil
    ) {
        self.text = text
        self.marker = marker
        self.linkTitle = linkTitle
        self.onLink = onLink
    }

    public var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: VLSpace.s1) {
            if let marker {
                Text(marker)
                    .font(.system(size: captionSize - 2, weight: .semibold))
                    .foregroundStyle(theme.inkFaint)
                    .baselineOffset(4)
                    .accessibilityLabel("Footnote \(marker)")
            }
            Text(text)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
                .fixedSize(horizontal: false, vertical: true)
            if let linkTitle, let onLink {
                Button(action: onLink) {
                    Text(linkTitle)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .underline()
                        .frame(minHeight: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(linkTitle)
            }
            Spacer(minLength: 0)
        }
    }
}
