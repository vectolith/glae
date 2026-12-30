import SwiftUI

/// Small caption below a list or form section with an optional link action and note or error tone.
public struct VLSectionFooter: View {
    @Environment(\.vlTheme) private var theme
    public enum Tone { case note, error }
    private let text: String
    private let actionTitle: String?
    private let tone: Tone
    private let onAction: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ text: String = "Used to personalise your feed.",
        actionTitle: String? = nil,
        tone: Tone = .note,
        onAction: (() -> Void)? = nil
    ) {
        self.text = text
        self.actionTitle = actionTitle
        self.tone = tone
        self.onAction = onAction
    }

    public var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
            Text(text)
                .font(.system(size: captionSize))
                .foregroundStyle(tone == .error ? theme.danger : theme.inkMuted)
                .fixedSize(horizontal: false, vertical: true)
            if let actionTitle, let onAction {
                Button(action: onAction) {
                    Text(actionTitle)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .frame(minHeight: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(actionTitle)
            }
            Spacer(minLength: 0)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
    }
}
