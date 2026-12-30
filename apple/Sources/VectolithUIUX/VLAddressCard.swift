import SwiftUI

/// Address card: label, recipient, address lines and a default badge with a select action.
public struct VLAddressCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var isDefault: Bool
    private let label: String
    private let recipient: String
    private let lines: [String]
    private let onSelect: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "Home",
        recipient: String = "Ganiyu Shittu",
        lines: [String] = ["128 King Street", "Jacksonville, FL 32202"],
        isDefault: Bool = false,
        onSelect: ((Bool) -> Void)? = nil
    ) {
        self.label = label
        self.recipient = recipient
        self.lines = lines
        self.onSelect = onSelect
        self._isDefault = State(initialValue: isDefault)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.home, size: VLIcon.medium, tint: theme.inkMuted)
                Text(label)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer()
                if isDefault {
                    Text("Default")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 3)
                        .background(theme.accent, in: Capsule())
                }
            }
            Text(recipient)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.ink)
            Text(lines.joined(separator: "\n"))
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkBody)
                .fixedSize(horizontal: false, vertical: true)
            if !isDefault {
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { isDefault = true }
                    onSelect?(true)
                } label: {
                    Text("Set as default")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Set \(label) as default address")
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(isDefault ? theme.lineStrong : theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
