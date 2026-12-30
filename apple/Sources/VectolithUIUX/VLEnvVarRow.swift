import SwiftUI

/// Environment variable row with a monospace key, masked value, reveal toggle and copy.
public struct VLEnvVarRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revealed = false
    @State private var copied = false
    private let name: String
    private let value: String
    private let onCopy: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(name: String = "API_URL", value: String = "https://api.glae.dev", onCopy: (() -> Void)? = nil) {
        self.name = name
        self.value = value
        self.onCopy = onCopy
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                    .foregroundStyle(theme.ink)
                Text(revealed ? value : String(repeating: "•", count: max(value.count, 6)))
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.inkBody)
                    .lineLimit(1)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { revealed.toggle() }
            } label: {
                VLIconView(revealed ? .visibilityOff : .visibility, size = VLIcon.medium, tint = theme.inkMuted)
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(revealed ? "Hide \(name)" : "Reveal \(name)")
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { copied = true }
                onCopy?()
            } label: {
                VLIconView(copied ? .check : .copy, size: VLIcon.medium, tint = theme.inkMuted)
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(copied ? "\(name) copied" : "Copy \(name)")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s1)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
