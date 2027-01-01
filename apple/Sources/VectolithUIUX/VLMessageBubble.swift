import SwiftUI

/// Chat bubble: a glass pill on the leading side for received messages, filled white on the trailing side for sent ones.
public struct VLMessageBubble: View {
    @Environment(\.vlTheme) private var theme
    private let text: String
    private let sent: Bool

    public init(_ text: String, sent: Bool = false) {
        self.text = text
        self.sent = sent
    }

    public var body: some View {
        HStack {
            if sent { Spacer(minLength: 40) }
            if sent {
                bubbleText
                    .foregroundStyle(theme.onAccent)
                    .background {
                        RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).fill(theme.accent)
                    }
            } else {
                VLGlassSurface(.surface) {
                    bubbleText.foregroundStyle(theme.ink)
                }
            }
            if !sent { Spacer(minLength: 40) }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(sent ? "You said: \(text)" : "They said: \(text)")
    }

    private var bubbleText: some View {
        Text(text)
            .vlFont(VLTypography.body)
            .padding(.horizontal, VLSpace.s4)
            .padding(.vertical, VLSpace.s3)
    }
}
