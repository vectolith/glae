import SwiftUI

/// Conversation row: avatar with presence, name, last message, time, pin and unread count.
public struct VLChatListItem: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let name: String
    private let message: String
    private let time: String
    private let unread: Int
    private let online: Bool
    private let muted: Bool
    private let pinned: Bool
    private let selected: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ name: String,
        message: String,
        time: String = "",
        unread: Int = 0,
        online: Bool = false,
        muted: Bool = false,
        pinned: Bool = false,
        selected: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.name = name
        self.message = message
        self.time = time
        self.unread = unread
        self.online = online
        self.muted = muted
        self.pinned = pinned
        self.selected = selected
        self.onTap = onTap
    }

    private var initial: String {
        String(name.trimmingCharacters(in: .whitespaces).prefix(1)).uppercased()
    }

    private var content: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack(alignment: .bottomTrailing) {
                Text(initial)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .frame(width: 48, height: 48)
                    .background(theme.surfaceRaised, in: Circle())
                    .overlay { Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
                Circle()
                    .fill(online ? theme.accent : theme.inkFaint)
                    .frame(width: 12, height: 12)
                    .overlay { Circle().strokeBorder(theme.canvas, lineWidth: 2) }
                    .accessibilityHidden(true)
            }
            VStack(alignment: .leading, spacing: 3) {
                HStack(spacing: VLSpace.s1) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(muted ? theme.inkMuted : theme.ink)
                        .lineLimit(1)
                    if pinned {
                        Image(systemName: "pin.fill")
                            .font(.system(size: 9))
                            .foregroundStyle(theme.inkMuted)
                            .accessibilityLabel("Pinned")
                    }
                    Spacer(minLength: VLSpace.s2)
                    if !time.isEmpty {
                        Text(time)
                            .font(.system(size: captionSize))
                            .monospacedDigit()
                            .foregroundStyle(theme.inkMuted)
                    }
                }
                HStack(spacing: VLSpace.s2) {
                    Text(message)
                        .font(.system(size: captionSize))
                        .foregroundStyle(muted ? theme.inkFaint : theme.inkMuted)
                        .lineLimit(1)
                    Spacer(minLength: VLSpace.s2)
                    if unread > 0 {
                        Text(unread > 99 ? "99+" : "\(unread)")
                            .font(.system(size: 10, weight: .bold))
                            .monospacedDigit()
                            .foregroundStyle(theme.onAccent)
                            .padding(.horizontal, 6)
                            .frame(minWidth: 20, minHeight: 20)
                            .background(theme.accent, in: Capsule())
                    }
                }
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(minHeight: 68)
        .background {
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .fill(selected ? theme.ink.opacity(0.08) : Color.clear)
        }
        .contentShape(Rectangle())
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(name)\(pinned ? ", pinned" : ""), \(message)\(unread > 0 ? ", \(unread) unread" : ""), \(online ? "online" : "offline")")
    }

    public var body: some View {
        Group {
            if let onTap {
                Button(action: onTap) { content }
                    .buttonStyle(VLPressableStyle())
            } else {
                content
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
