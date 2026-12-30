import SwiftUI

/// Glass toolbar with a leading title, optional back control and trailing action buttons.
public struct VLToolbarBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let actions: [String]
    private let backTitle: String?
    private let onBack: (() -> Void)?
    private let onAction: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Library",
        actions: [String] = ["Share", "Filter"],
        backTitle: String? = nil,
        onBack: (() -> Void)? = nil,
        onAction: ((Int) -> Void)? = nil
    ) {
        self.title = title
        self.actions = actions
        self.backTitle = backTitle
        self.onBack = onBack
        self.onAction = onAction
    }

    public var body: some View {
        VLGlassSurface(.pill) {
            HStack(spacing: VLSpace.s2) {
                if let backTitle, let onBack {
                    Button(action: onBack) {
                        HStack(spacing: 2) {
                            Image(systemName: "chevron.left")
                                .font(.system(size: 12, weight: .semibold))
                            Text(backTitle)
                                .font(.system(size: captionSize, weight: .semibold))
                                .lineLimit(1)
                        }
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Back to \(backTitle)")
                }
                Text(title)
                    .font(.system(size: titleSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
                    .accessibilityAddTraits(.isHeader)
                Spacer(minLength: VLSpace.s2)
                ForEach(Array(actions.enumerated()), id: \.offset) { index, action in
                    Button { onAction?(index) } label: {
                        Text(action)
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .padding(.horizontal, VLSpace.s2)
                            .frame(minHeight: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(action)
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s1)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
