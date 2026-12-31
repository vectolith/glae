import SwiftUI

/// Account chip: glass capsule with an avatar, a short handle and a chevron.
public struct VLAccountChip: View {
    @Environment(\.vlTheme) private var theme
    private let address: String
    private let open: Bool
    private let onAction: () -> Void

    public init(address: String, open: Bool = false, onAction: @escaping () -> Void) {
        self.address = address
        self.open = open
        self.onAction = onAction
    }

    private var short: String {
        guard address.count > 10 else { return address }
        return "\(address.prefix(4))\u{2026}\(address.suffix(4))"
    }

    public var body: some View {
        Button(action: onAction) {
            VLGlassSurface(.pill, interactive: true) {
                HStack(spacing: 6) {
                    Circle().fill(theme.surfaceRaised).frame(width: 18, height: 18)
                        .overlay { Circle().strokeBorder(theme.line, lineWidth: 1) }
                    Text(short).font(.system(size: VLTypography.caption, weight: .semibold)).monospaced().foregroundStyle(theme.ink)
                    Image(systemName: "chevron.down")
                        .font(.system(size: 9, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .rotationEffect(.degrees(open ? 180 : 0))
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Account \(short)")
    }
}
