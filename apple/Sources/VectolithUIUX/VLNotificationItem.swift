import SwiftUI

/// Row for one notification: leading avatar or icon, title, body, timestamp and an unread dot.
public struct VLNotificationItem: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let body: String
    private let time: String
    private let initial: String
    private let unread: Bool
    private let actionTitle: String?
    private let onAction: (() -> Void)?
    private let onOpen: (() -> Void)?
    @Environment(\.isEnabled) private var isEnabled

    public init(
        title: String,
        body: String,
        time: String,
        initial: String = "\u{00b7}",
        unread: Bool = false,
        actionTitle: String? = nil,
        onAction: (() -> Void)? = nil,
        onOpen: (() -> Void)? = nil
    ) {
        self.title = title
        self.body = body
        self.time = time
        self.initial = initial
        self.unread = unread
        self.actionTitle = actionTitle
        self.onAction = onAction
        self.onOpen = onOpen
    }

    public var body: some View {
        HStack(alignment: .top, spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(theme.surfaceRaised)
                Circle().strokeBorder(theme.line, lineWidth: 1)
                Text(initial)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(theme.ink)
            }
            .frame(width: 36, height: 36)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: VLSpace.s2) {
                    Text(title)
                        .font(.system(size: VLTypography.body, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    if unread {
                        Circle().fill(theme.accent).frame(width: 8, height: 8)
                            .accessibilityHidden(true)
                    }
                    Spacer(minLength: VLSpace.s2)
                    Text(time)
                        .font(.system(size: VLTypography.caption))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
                Text(body)
                    .font(.system(size: VLTypography.caption))
                    .foregroundStyle(theme.inkBody)
                    .lineLimit(2)
                if let actionTitle, let onAction {
                    Button { onAction() } label: {
                        VLGlassSurface(.pill, interactive: true) {
                            Text(actionTitle)
                                .font(.system(size: VLTypography.caption, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                        }
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(actionTitle)
                }
            }
        }
        .padding(VLSpace.s3)
        .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
        .contentShape(Rectangle())
        .onTapGesture { onOpen?() }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(title), \(body), \(time)" + (unread ? ", unread" : ""))
    }
}
