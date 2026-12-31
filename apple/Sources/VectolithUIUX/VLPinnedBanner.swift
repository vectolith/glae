import SwiftUI

/// Pinned message banner: a push-pin icon, the pinned note on one line that expands to the full text
/// on tap and collapses again.
public struct VLPinnedBanner: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var expanded: Bool
    private let title: String
    private let message: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Pinned message",
        message: String = "Meet at the north gate at 6, bring the projector",
        expandedInitially: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.message = message
        self.onToggle = onToggle
        self._expanded = State(initialValue: expandedInitially)
    }

    public var body: some View {
        Button {
            expanded.toggle()
            onToggle?(expanded)
        } label: {
            HStack(alignment: .top, spacing: VLSpace.s2) {
                VLIconView(.pushPin, size: VLIcon.medium, tint: theme.accent)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.accent)
                    Text(message)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkBody)
                        .lineLimit(expanded ? nil : 1)
                        .multilineTextAlignment(.leading)
                }
                Spacer(minLength: VLSpace.s2)
                VLIconView(expanded ? .chevronUp : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
            }
            .padding(VLSpace.s3)
            .frame(minHeight: 44)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            .contentShape(Rectangle())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(title): \(message)")
        .accessibilityValue(expanded ? "Expanded" : "Collapsed")
        .accessibilityHint(expanded ? "Collapses the pinned message" : "Shows the whole pinned message")
    }
}
