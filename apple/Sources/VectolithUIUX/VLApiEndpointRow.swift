import SwiftUI

/// API endpoint row with method pill, route path, status and latency, and a copy action.
public struct VLApiEndpointRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var copied = false
    private let method: String
    private let path: String
    private let status: String
    private let latency: String
    private let onCopy: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        method: String = "GET",
        path: String = "/v1/components",
        status: String = "200",
        latency: String = "42 ms",
        onCopy: (() -> Void)? = nil
    ) {
        self.method = method
        self.path = path
        self.status = status
        self.latency = latency
        self.onCopy = onCopy
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { copied = true }
            onCopy?()
        } label: {
            HStack(spacing: VLSpace.s2) {
                Text(method)
                    .font(.system(size: captionSize - 1, weight: .bold))
                    .foregroundStyle(theme.onAccent)
                    .padding(.horizontal, VLSpace.s2)
                    .padding(.vertical, 3)
                    .background(theme.accent, in: Capsule())
                Text(path)
                    .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Spacer()
                Text(status)
                    .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                    .foregroundStyle(status.hasPrefix("2") ? theme.syntaxSuccess : theme.danger)
                Text(latency)
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)
                VLIconView(copied ? .check : .copy, size: VLIcon.small, tint = theme.inkMuted)
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 44)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(method) \(path), status \(status), \(latency)")
        .accessibilityHint(copied ? "Path copied" : "Copies the path")
    }
}
