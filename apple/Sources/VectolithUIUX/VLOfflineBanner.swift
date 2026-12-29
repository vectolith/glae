import SwiftUI

/// Inline banner shown while the device is offline, with the last sync time and a retry action.
public struct VLOfflineBanner: View {
    @Environment(\.vlTheme) private var theme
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
                            ProgressView().tint(theme.ink).scaleEffect(0.8)
                        } else {
                            Image(systemName: "wifi.slash")
                                .font(.system(size: VLIcon.medium, weight: .semibold))
                                .foregroundStyle(theme.danger)
                        }
                    }
                    .frame(width: 20)
                    .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 1) {
                        Text(state == .reconnecting ? "Reconnecting\u{2026}" : "You're offline")
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        if let lastSync {
                            Text("Last synced \(lastSync)")
                                .font(.system(size: VLTypography.caption))
                                .foregroundStyle(theme.inkMuted)
                        }
                    }
                    Spacer(minLength: VLSpace.s2)
                    if state == .offline, let onRetry {
                        Button("Retry") { onRetry() }
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(theme.accent, in: Capsule())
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
