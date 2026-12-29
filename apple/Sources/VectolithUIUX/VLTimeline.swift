import SwiftUI

/// One event on a timeline.
public struct VLTimelineEvent: Identifiable {
    public let id: UUID
    public let title: String
    public let detail: String?
    public let time: String
    public let done: Bool
    public let active: Bool

    public init(id: UUID = UUID(), title: String, detail: String? = nil, time: String, done: Bool = false, active: Bool = false) {
        self.id = id
        self.title = title
        self.detail = detail
        self.time = time
        self.done = done
        self.active = active
    }
}

/// Vertical event rail with a hairline connector, dots, titles and timestamps.
public struct VLTimeline: View {
    @Environment(\.vlTheme) private var theme
    private let events: [VLTimelineEvent]
    private let compact: Bool

    public init(_ events: [VLTimelineEvent], compact: Bool = false) {
        self.events = events
        self.compact = compact
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ForEach(Array(events.enumerated()), id: \.element.id) { index, event in
                HStack(alignment: .top, spacing: VLSpace.s3) {
                    VStack(spacing: 0) {
                        Circle()
                            .fill(event.active || event.done ? theme.accent : theme.surfaceRaised)
                            .frame(width: compact ? 8 : 10, height: compact ? 8 : 10)
                            .overlay(Circle().stroke(event.active || event.done ? Color.clear : theme.lineStrong, lineWidth: 1))
                        if index < events.count - 1 {
                            Rectangle().fill(theme.line).frame(width: 1).frame(maxHeight: .infinity)
                        }
                    }
                    .frame(width: 12)
                    .padding(.top, 5)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(event.title)
                            .font(.system(size: compact ? VLTypography.caption : VLTypography.body, weight: .semibold))
                            .foregroundStyle(event.active || event.done ? theme.ink : theme.inkBody)
                        if let detail = event.detail, !compact {
                            Text(detail).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                        }
                        Text(event.time)
                            .font(.system(size: VLTypography.caption)).monospacedDigit()
                            .foregroundStyle(theme.inkMuted)
                    }
                    .padding(.bottom, index < events.count - 1 ? (compact ? VLSpace.s3 : VLSpace.s4) : 0)
                    Spacer(minLength: 0)
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel("\(event.title), \(event.time)" + (event.detail.map { ", \($0)" } ?? "") + (event.active ? ", current" : event.done ? ", done" : ""))
            }
        }
    }
}
