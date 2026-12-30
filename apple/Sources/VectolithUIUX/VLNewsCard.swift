import SwiftUI

/// News article card with source, headline, summary, timestamp and a bookmark action.
public struct VLNewsCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var saved: Bool
    private let source: String
    private let headline: String
    private let summary: String
    private let time: String
    private let onOpen: (() -> Void)?
    private let onBookmark: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        source: String = "The Wire",
        headline: String = "City transit adds late-night routes",
        summary: String = "Three new lines run until 2am from Monday, with night fares capped.",
        time: String = "2h",
        bookmarked: Bool = false,
        onOpen: (() -> Void)? = nil,
        onBookmark: ((Bool) -> Void)? = nil
    ) {
        self.source = source
        self.headline = headline
        self.summary = summary
        self.time = time
        self.onOpen = onOpen
        self.onBookmark = onBookmark
        self._saved = State(initialValue: bookmarked)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                HStack(spacing: VLSpace.s2) {
                    Text(source.uppercased())
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .tracking(0.6)
                        .foregroundStyle(theme.inkMuted)
                    Text("· \(time)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    Spacer()
                    Button {
                        saved.toggle()
                        onBookmark?(saved)
                    } label: {
                        Image(systemName: saved ? "bookmark.fill" : "bookmark")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(saved ? theme.accent : theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(.plain)
                    .disabled(!isEnabled)
                    .accessibilityLabel(saved ? "Remove bookmark" : "Bookmark article")
                    .accessibilityAddTraits(saved ? [.isSelected] : [])
                }
                Text(headline)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(2)
                Text(summary)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkBody)
                    .lineLimit(2)
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.bottom, VLSpace.s3)
            .padding(.top, VLSpace.s1)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .contentShape(Rectangle())
        .onTapGesture { if isEnabled { onOpen?() } }
    }
}
