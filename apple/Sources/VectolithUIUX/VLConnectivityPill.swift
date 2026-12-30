import SwiftUI

/// Connectivity status pill with a colored dot and a short label for online, weak or offline.
public struct VLConnectivityPill: View {
    @Environment(\.vlTheme) private var theme
    public enum State { case online, weak, offline }
    private let state: State
    private let label: String?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(_ state: State = .online, label: String? = nil) {
        self.state = state
        self.label = label
    }

    private var tone: Color {
        switch state {
        case .online: return theme.accent
        case .weak: return theme.inkMuted
        case .offline: return theme.danger
        }
    }

    private var spoken: String {
        switch state {
        case .online: return "Online"
        case .weak: return "Weak signal"
        case .offline: return "Offline"
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            Circle()
                .fill(tone)
                .frame(width: 7, height: 7)
            Text(label ?? spoken)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.ink)
                .lineLimit(1)
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(minHeight: 30)
        .background { VLGlassSurface(.pill) { Color.clear } }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label.map { "\($0), \(spoken.lowercased())" } ?? spoken)
    }
}
