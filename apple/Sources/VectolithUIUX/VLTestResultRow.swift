import SwiftUI

/// Test result row with a status icon, test name, duration and expandable failure message.
public struct VLTestResultRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded = false
    private let name: String
    private let suite: String
    private let status: String
    private let duration: String
    private let message: String
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "testIconMap",
        suite: String = "icons",
        status: String = "failed",
        duration: String = "12 ms",
        message: String = "Expected 104 icons, found 105"
    ) {
        self.name = name
        self.suite = suite
        self.status = status
        self.duration = duration
        self.message = message
    }

    private var symbol: VLSymbol {
        if status == "failed" { return .closeCircle }
        if status == "skipped" { return .remove }
        return .checkCircle
    }

    private var tint: Color {
        if status == "failed" { return theme.danger }
        if status == "skipped" { return theme.inkMuted }
        return theme.ink
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Button {
                guard status == "failed" else { return }
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
            } label: {
                HStack(spacing: VLSpace.s2) {
                    VLIconView(symbol, size: VLIcon.medium, tint: tint)
                    VStack(alignment: .leading, spacing: 1) {
                        Text(name)
                            .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                            .foregroundStyle(theme.ink)
                        Text(suite)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Spacer()
                    Text(duration)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                    if status == "failed" {
                        VLIconView(expanded ? .chevronUp : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                    }
                }
                .frame(minHeight: 44)
                .contentShape(Rectangle())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled || status != "failed")
            .accessibilityLabel("\(name), \(status), \(duration)")
            .accessibilityHint(status == "failed" ? (expanded ? "Hides the failure message" : "Shows the failure message") : "")
            if expanded && status == "failed" {
                Text(message)
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.danger)
                    .padding(VLSpace.s3)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s1)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
