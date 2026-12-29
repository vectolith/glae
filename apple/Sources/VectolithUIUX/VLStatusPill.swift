import SwiftUI

/// Small status capsule with a leading dot and a short label.
public struct VLStatusPill: View {
    public enum Status { case live, pending, error, neutral }
    private let status: Status
    private let label: String

    public init(_ label: String, status: Status = .neutral) {
        self.label = label
        self.status = status
    }

    private var dot: Color {
        switch status {
        case .live: return VLColor.white
        case .pending: return VLColor.mute
        case .error: return VLColor.danger
        case .neutral: return VLColor.faint
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            Circle().fill(dot).frame(width: 6, height: 6)
            Text(label).font(.system(size: VLTypography.caption, weight: .semibold)).foregroundStyle(VLColor.white)
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(minHeight: 26)
        .background(Color.white.opacity(status == .error ? 0.04 : 0.06), in: Capsule())
        .overlay(Capsule().stroke(status == .error ? VLColor.danger.opacity(0.5) : VLColor.line, lineWidth: 1))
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
