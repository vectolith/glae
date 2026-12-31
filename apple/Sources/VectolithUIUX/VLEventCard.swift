import SwiftUI

/// Event card with a date block, title, venue, attendee count and an RSVP action.
public struct VLEventCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var going: Bool
    private let day: String
    private let month: String
    private let title: String
    private let venue: String
    private let attendees: Int
    private let full: Bool
    private let onRsvp: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        day: String = "12",
        month: String = "JAN",
        title: String = "Design Systems Meetup",
        venue: String = "GLÆ Hall · 6:30 PM",
        attendees: Int = 48,
        going: Bool = false,
        full: Bool = false,
        onRsvp: ((Bool) -> Void)? = nil
    ) {
        self.day = day
        self.month = month
        self.title = title
        self.venue = venue
        self.attendees = attendees
        self.full = full
        self.onRsvp = onRsvp
        self._going = State(initialValue: going)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(spacing: VLSpace.s3) {
                VStack(spacing: 0) {
                    Text(day)
                        .font(.system(size: titleSize * 0.85, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Text(month.uppercased())
                        .font(.system(size: captionSize - 2, weight: .bold))
                        .tracking(0.6)
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(width: 52, height: 52)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                .accessibilityHidden(true)

                VStack(alignment: .leading, spacing: 3) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    Text(venue)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                        .lineLimit(1)
                    Text("\(attendees + (going ? 1 : 0)) going")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer(minLength: VLSpace.s2)
                Button {
                    going.toggle()
                    onRsvp?(going)
                } label: {
                    HStack(spacing: 4) {
                        if going { VLIconView(.check, size: VLIcon.small, tint: theme.ink) }
                        Text(full && !going ? "Full" : (going ? "Going" : "RSVP"))
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(going ? theme.ink : theme.onAccent)
                    }
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(going ? theme.surfaceRaised : theme.accent, in: Capsule())
                        .overlay(Capsule().strokeBorder(going ? theme.line : Color.clear, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || (full && !going))
                .accessibilityLabel(going ? "Going, double tap to cancel" : (full ? "Event is full" : "RSVP to \(title)"))
                .accessibilityAddTraits(going ? [.isSelected] : [])
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
