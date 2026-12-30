import SwiftUI

/// Section header that pins to the top of a scrolling list and condenses once content scrolls under it.
public struct VLStickyHeader: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let subtitle: String?
    private let actionTitle: String?
    private let condensed: Bool
    private let onAction: (() -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Activity",
        subtitle: String? = "12 updates",
        actionTitle: String? = nil,
        condensed: Bool = false,
        onAction: (() -> Void)? = nil
    ) {
        self.title = title
        self.subtitle = subtitle
        self.actionTitle = actionTitle
        self.condensed = condensed
        self.onAction = onAction
    }

    public var body: some View {
        VLGlassSurface(.surface, radius: VLRadius.large) {
            HStack(spacing: VLSpace.s3) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: condensed ? titleSize * 0.82 : titleSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    if let subtitle, !condensed {
                        Text(subtitle)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                            .lineLimit(1)
                    }
                }
                Spacer(minLength: VLSpace.s2)
                if let actionTitle, let onAction {
                    Button(action: onAction) {
                        Text(actionTitle)
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(theme.surfaceRaised, in: Capsule())
                            .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel(actionTitle)
                }
            }
            .padding(.horizontal, VLSpace.s4)
            .padding(.vertical, condensed ? VLSpace.s2 : VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
            .overlay(alignment: .bottom) {
                if condensed {
                    Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                }
            }
        }
        .animation(VLMotion.easing, value: condensed)
        .accessibilityElement(children: .contain)
        .accessibilityAddTraits(condensed ? [.isHeader] : [.isHeader])
    }
}
