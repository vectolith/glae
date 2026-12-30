import SwiftUI

/// Status dot for online, away, busy and offline presence with optional caption.
public struct VLPresenceDot: View {
    @Environment(\.vlTheme) private var theme
    public enum Status { case online, away, busy, offline }
    private let status: Status
    private let label: String?
    private let size: CGFloat
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(_ status: Status = .online, label: String? = nil, size: CGFloat = 10) {
        self.status = status
        self.label = label
        self.size = size
    }

    private var tone: Color {
        switch status {
        case .online: return theme.accent
        case .away: return theme.inkMuted
        case .busy: return theme.danger
        case .offline: return theme.inkFaint
        }
    }

    private var spoken: String {
        switch status {
        case .online: return "Online"
        case .away: return "Away"
        case .busy: return "Busy"
        case .offline: return "Offline"
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            ZStack {
                Circle().fill(theme.canvas).frame(width: size + 4, height: size + 4)
                Circle().fill(tone).frame(width: size, height: size)
            }
            if let label {
                Text(label)
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(theme.inkBody)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label.map { "\($0), \(spoken.lowercased())" } ?? spoken)
    }
}
