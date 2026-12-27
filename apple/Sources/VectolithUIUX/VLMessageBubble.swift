import SwiftUI

/// Chat bubble: a glass pill on the leading side for received messages, filled white on the trailing side for sent ones.
public struct VLMessageBubble: View {
    private let text: String
    private let sent: Bool

    public init(_ text: String, sent: Bool = false) {
        self.text = text
        self.sent = sent
    }

    public var body: some View {
        HStack {
            if sent { Spacer(minLength: 40) }
            Text(text)
                .font(.system(size: VLTypography.body))
                .foregroundStyle(sent ? VLColor.black : VLColor.white)
                .padding(.horizontal, VLSpace.s4)
                .padding(.vertical, VLSpace.s3)
                .background {
                    if sent {
                        RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).fill(VLColor.white)
                    } else {
                        RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).fill(.thinMaterial)
                    }
                }
                .overlay {
                    if !sent {
                        RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(VLColor.line, lineWidth: VLStroke.hairline)
                    }
                }
            if !sent { Spacer(minLength: 40) }
        }
    }
}
