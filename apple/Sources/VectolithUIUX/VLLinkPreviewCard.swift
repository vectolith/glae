import SwiftUI

/// Link preview card with a thumbnail, domain, title and summary, with a loading skeleton.
public struct VLLinkPreviewCard: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let domain: String
    private let summary: String
    private let loading: Bool
    private let onOpen: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ title: String,
        domain: String,
        summary: String = "",
        loading: Bool = false,
        onOpen: (() -> Void)? = nil
    ) {
        self.title = title
        self.domain = domain
        self.summary = summary
        self.loading = loading
        self.onOpen = onOpen
    }

    private var content: some View {
        HStack(alignment: .top, spacing: VLSpace.s3) {
            ZStack {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surfaceRaised)
                Image(systemName: "link")
                    .font(.system(size: VLIcon.large))
                    .foregroundStyle(theme.inkMuted)
            }
            .frame(width: 60, height: 60)
            .overlay {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(domain.uppercased())
                    .font(.system(size: captionSize, weight: .semibold))
                    .tracking(0.6)
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
                if loading {
                    VStack(alignment: .leading, spacing: 6) {
                        RoundedRectangle(cornerRadius: VLRadius.pill).fill(theme.line).frame(width: 160, height: 10)
                        RoundedRectangle(cornerRadius: VLRadius.pill).fill(theme.line).frame(width: 110, height: 10)
                    }
                    .padding(.top, 2)
                    .accessibilityLabel("Loading preview")
                } else {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                    if !summary.isEmpty {
                        Text(summary)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                            .lineLimit(2)
                            .multilineTextAlignment(.leading)
                    }
                }
            }
            Spacer(minLength: 0)
        }
        .padding(VLSpace.s3)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background { VLGlassSurface(.surface) { Color.clear } }
        .contentShape(Rectangle())
    }

    public var body: some View {
        if let onOpen {
            Button(action: onOpen) { content }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel("\(domain): \(loading ? "loading preview" : title)")
                .accessibilityHint("Opens link")
        } else {
            content
                .accessibilityElement(children: .combine)
        }
    }
}
