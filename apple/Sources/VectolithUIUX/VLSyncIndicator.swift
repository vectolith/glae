import SwiftUI

/// Compact sync status row with a state glyph and label.
public struct VLSyncIndicator: View {
    @Environment(\.vlTheme) private var theme
    public enum State { case syncing, synced, offline, error }
    private let state: State
    private let detail: String?
    @State private var spin = false

    public init(_ state: State, detail: String? = nil) {
        self.state = state
        self.detail = detail
    }

    private var glyph: String {
        switch state {
        case .syncing: return "arrow.triangle.2.circlepath"
        case .synced: return "checkmark.circle"
        case .offline: return "wifi.slash"
        case .error: return "exclamationmark.circle"
        }
    }

    private var label: String {
        switch state {
        case .syncing: return "Syncing\u{2026}"
        case .synced: return "Synced"
        case .offline: return "Offline"
        case .error: return "Sync failed"
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            Image(systemName: glyph)
                .font(.system(size: VLIcon.medium, weight: .semibold))
                .rotationEffect(.degrees(state == .syncing && spin ? 360 : 0))
                .animation(state == .syncing ? .linear(duration: VLMotion.loop / 6).repeatForever(autoreverses: false) : .default, value: spin)
                .foregroundStyle(state == .error ? theme.danger : theme.ink)
            VStack(alignment: .leading, spacing: 1) {
                Text(label).font(.system(size: VLTypography.caption, weight: .semibold)).foregroundStyle(theme.ink)
                if let detail {
                    Text(detail).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                }
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(minHeight: 44)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label + (detail.map { ", \($0)" } ?? ""))
        .onAppear { spin = state == .syncing }
        .onChange(of: state) { newState in spin = newState == .syncing }
    }
}
