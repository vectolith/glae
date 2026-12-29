import SwiftUI

/// Footer line centred under the content: a muted legal line, an optional note and an optional
/// link action with a 44pt target, above a hairline.
public struct VLFooter: View {
    @Environment(\.vlTheme) private var theme
    private let text: String
    private let note: String?
    private let compact: Bool
    private let linkTitle: String?
    private let linkEnabled: Bool
    private let onLink: (() -> Void)?

    @FocusState private var linkFocused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ text: String,
        note: String? = nil,
        compact: Bool = false,
        linkTitle: String? = nil,
        linkEnabled: Bool = true,
        onLink: (() -> Void)? = nil
    ) {
        self.text = text
        self.note = note
        self.compact = compact
        self.linkTitle = linkTitle
        self.linkEnabled = linkEnabled
        self.onLink = onLink
    }

    public var body: some View {
        VStack(spacing: compact ? 2 : VLSpace.s1) {
            Text(text)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
            if let note {
                Text(note)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkFaint)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
            }
            if let linkTitle, let onLink {
                Button(action: onLink) {
                    Text(linkTitle)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(linkEnabled ? theme.ink : theme.inkMuted)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                        .frame(minWidth: 44)
                        .overlay {
                            if linkFocused {
                                Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(4)
                            }
                        }
                }
                .buttonStyle(VLFooterPressStyle())
                .focused($linkFocused)
                .disabled(!linkEnabled)
                .opacity(linkEnabled ? 1 : VLOpacity.disabled)
                .accessibilityLabel(linkTitle)
                .accessibilityHint("Footer link")
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, compact ? VLSpace.s2 : VLSpace.s4)
        .overlay(alignment: .top) {
            theme.line.frame(height: VLStroke.hairline)
        }
        .accessibilityElement(children: .contain)
    }
}

private struct VLFooterPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.65 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
