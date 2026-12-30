import SwiftUI

/// Inline information panel with an icon, title, body text and optional action and dismiss controls.
public struct VLInfoPanel: View {
    @Environment(\.vlTheme) private var theme
    public enum Tone { case info, tip, warning }
    @State private var dismissed = false
    private let title: String
    private let body: String
    private let tone: Tone
    private let actionTitle: String?
    private let dismissible: Bool
    private let onAction: (() -> Void)?
    private let onDismiss: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Heads up",
        body: String = "Your trial ends in 3 days.",
        tone: Tone = .info,
        actionTitle: String? = nil,
        dismissible: Bool = true,
        onAction: (() -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.title = title
        self.body = body
        self.tone = tone
        self.actionTitle = actionTitle
        self.dismissible = dismissible
        self.onAction = onAction
        self.onDismiss = onDismiss
    }

    private var glyph: String {
        switch tone {
        case .info: return "i"
        case .tip: return "★"
        case .warning: return "!"
        }
    }

    private var toneColor: Color { tone == .warning ? theme.danger : theme.ink }

    public var body: some View {
        if !dismissed {
            VLGlassSurface(.surface) {
                HStack(alignment: .top, spacing: VLSpace.s3) {
                    Text(glyph)
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(tone == .warning ? theme.onDanger : theme.onAccent)
                        .frame(width: 24, height: 24)
                        .background(tone == .warning ? theme.danger : theme.accent, in: Circle())
                        .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(title)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(body)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                            .fixedSize(horizontal: false, vertical: true)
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
                            .padding(.top, VLSpace.s1)
                            .accessibilityLabel(actionTitle)
                        }
                    }
                    Spacer(minLength: VLSpace.s2)
                    if dismissible {
                        Button {
                            dismissed = true
                            onDismiss?()
                        } label: {
                            Image(systemName: "xmark")
                                .font(.system(size: 11, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(width: 44, height: 44)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Dismiss")
                    }
                }
                .padding(VLSpace.s3)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
    }
}
