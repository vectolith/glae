import SwiftUI

/// Small status capsule with a leading dot and a short label.
public struct VLStatusPill: View {
    @Environment(\.vlTheme) private var theme
    public enum Status { case live, pending, error, neutral }
    private let status: Status
    private let label: String

    public init(_ label: String, status: Status = .neutral) {
        self.label = label
        self.status = status
    }

    private var dot: Color {
        switch status {
        case .live: return theme.ink
        case .pending: return theme.inkMuted
        case .error: return theme.danger
        case .neutral: return theme.inkFaint
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            Circle().fill(dot).frame(width: 6, height: 6)
            Text(label).font(.system(size: VLTypography.caption, weight: .semibold)).foregroundStyle(theme.ink)
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(minHeight: 26)
        .background { Color.clear.glassEffect(VLGlass.regular(theme), in: Capsule()) }
        .overlay(Capsule().stroke(status == .error ? theme.danger.opacity(0.5) : theme.glassEdge, lineWidth: VLStroke.hairline))
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(label), \(statusLabel)")
    }

    private var statusLabel: String {
        switch status {
        case .live: return "live"
        case .pending: return "pending"
        case .error: return "error"
        case .neutral: return "status"
        }
    }
}
