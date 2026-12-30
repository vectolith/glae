import SwiftUI

/// Dependency row: package name, current and latest versions, update badge and an update action.
public struct VLDependencyRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var current: String
    private let name: String
    private let latest: String
    private let scope: String
    private let onUpdate: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "gradle",
        current: String = "8.7",
        latest: String = "8.9",
        scope: String = "build tool",
        onUpdate: ((String) -> Void)? = nil
    ) {
        self.name = name
        self.latest = latest
        self.scope = scope
        self.onUpdate = onUpdate
        self._current = State(initialValue: current)
    }

    private var outdated: Bool { current != latest }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VLIconView(.package, size: VLIcon.medium, tint: theme.inkMuted)
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                    .foregroundStyle(theme.ink)
                Text("\(current) → \(latest) · \(scope)")
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            if outdated {
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { current = latest }
                    onUpdate?(latest)
                } label: {
                    Text("Update")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Update \(name) to \(latest)")
            } else {
                HStack(spacing: VLSpace.s1) {
                    VLIconView(.checkCircle, size: VLIcon.small, tint: theme.inkMuted)
                    Text("Up to date")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(minHeight: 44)
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s1)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
