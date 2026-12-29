import SwiftUI

/// Inline banner shown while the device is offline, with the last sync time and a retry action.
public struct VLOfflineBanner: View {
    public enum State { case hidden, offline, reconnecting }
    private let state: State
    private let lastSync: String?
    private let onRetry: (() -> Void)?

    public init(state: State = .offline, lastSync: String? = nil, onRetry: (() -> Void)? = nil) {
        self.state = state
        self.lastSync = lastSync
        self.onRetry = onRetry
    }

    public var body: some View {
        if state != .hidden {
            VLGlassSurface(.bar) {
                HStack(spacing: VLSpace.s3) {
                    Group {
                        if state == .reconnecting {
                            ProgressView().tint(VLColor.white).scaleEffect(0.8)
                        } else {
                            Image(systemName: "wifi.slash")
                                .font(.system(size: VLIcon.medium, weight: .semibold))
                                .foregroundStyle(VLColor.danger)
                        }
                    }
                    .frame(width: 20)
                    .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 1) {
                        Text(state == .reconnecting ? "Reconnecting\u{2026}" : "You're offline")
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(VLColor.white)
                        if let lastSync {
                            Text("Last synced \(lastSync)")
                                .font(.system(size: VLTypography.caption))
                                .foregroundStyle(VLColor.mute)
                        }
                    }
                    Spacer(minLength: VLSpace.s2)
                    if state == .offline, let onRetry {
                        Button("Retry") { onRetry() }
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(VLColor.black)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(VLColor.white, in: Capsule())
                            .buttonStyle(.plain)
                            .accessibilityLabel("Retry connection")
                    }
                }
                .padding(.horizontal, VLSpace.s3)
                .padding(.vertical, VLSpace.s2)
                .frame(minHeight: 44)
            }
            .accessibilityElement(children: .combine)
            .accessibilityLabel(state == .reconnecting ? "Reconnecting" : "You're offline" + (lastSync.map { ", last synced \($0)" } ?? ""))
        }
    }
}
