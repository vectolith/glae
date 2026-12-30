import SwiftUI

/// Agenda row with a time column, event bar, title, location and a current highlight.
public struct VLAgendaRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let time: String
    private let title: String
    private let location: String
    private let current: Bool
    private let past: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        time: String = "10:00",
        title: String = "Design review",
        location: String = "Room 2",
        current: Bool = true,
        past: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.time = time
        self.title = title
        self.location = location
        self.current = current
        self.past = past
        self.onTap = onTap
    }

    public var body: some View {
        Button {
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s3) {
                Text(time)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(current ? theme.ink : theme.inkMuted)
                    .frame(width: 52, alignment: .leading)
                RoundedRectangle(cornerRadius: 2)
                    .fill(current ? theme.accent : theme.line)
                    .frame(width: 3, height: 36)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(past ? theme.inkMuted : theme.ink)
                        .strikethrough(past)
                    HStack(spacing: 4) {
                        VLIconView(.mapPin, size: VLIcon.small, tint: theme.inkMuted)
                        Text(location)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                }
                Spacer()
                if current {
                    Text("Now")
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 3)
                        .background(theme.accent, in: Capsule())
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s2)
            .frame(minHeight: 56)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(time), \(title), \(location)\(current ? ", now" : "")")
    }
}
