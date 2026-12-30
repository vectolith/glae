import SwiftUI

/// Search suggestion row with a leading icon, highlighted match, category label and recent-search state.
public struct VLSearchSuggestionRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let query: String
    private let suggestion: String
    private let category: String
    private let recent: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        query: String = "gl",
        suggestion: String = "glass surface",
        category: String = "Components",
        recent: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.query = query
        self.suggestion = suggestion
        self.category = category
        self.recent = recent
        self.onTap = onTap
    }

    private var highlighted: Text {
        guard !query.isEmpty, suggestion.lowercased().hasPrefix(query.lowercased()) else {
            return Text(suggestion).foregroundColor(theme.ink)
        }
        let prefix = String(suggestion.prefix(query.count))
        let rest = String(suggestion.dropFirst(query.count))
        return Text(prefix).fontWeight(.semibold).foregroundColor(theme.ink) + Text(rest).foregroundColor(theme.inkBody)
    }

    public var body: some View {
        Button { onTap?() } label: {
            HStack(spacing: VLSpace.s3) {
                Image(systemName: recent ? "clock" : "magnifyingglass")
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(theme.inkMuted)
                    .frame(width: 20)
                    .accessibilityHidden(true)
                highlighted
                    .font(.system(size: bodySize))
                    .lineLimit(1)
                Spacer(minLength: VLSpace.s2)
                Text(category)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
                Image(systemName: "arrow.up.left")
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundStyle(theme.inkMuted)
                    .accessibilityHidden(true)
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(maxWidth: .infinity, minHeight: 44)
            .background(theme.surfaceRaised.opacity(0.55), in: RoundedRectangle(cornerRadius: VLRadius.medium))
            .contentShape(Rectangle())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(suggestion), \(category)")
    }
}
