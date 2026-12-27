import SwiftUI

/// Account chip: glass capsule with the wallet avatar, a short address and a chevron.
public struct VLAccountChip: View {
    private let address: String
    private let open: Bool
    private let action: () -> Void

    public init(_ address: String, open: Bool = false, action: @escaping () -> Void) {
        self.address = address
        self.open = open
        self.action = action
    }

    private var short: String {
        guard address.count > 10 else { return address }
        return "\(address.prefix(4))…\(address.suffix(4))"
    }

    public var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Circle().fill(VLColor.surface2).frame(width: 18, height: 18)
                    .overlay { Circle().strokeBorder(VLColor.line, lineWidth: 1) }
                Text(short).font(.system(size: VLTypography.caption, weight: .semibold)).monospaced().foregroundStyle(VLColor.white)
                Image(systemName: "chevron.down")
                    .font(.system(size: 9, weight: .semibold))
                    .foregroundStyle(VLColor.mute)
                    .rotationEffect(.degrees(open ? 180 : 0))
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 34)
            .background(.thinMaterial, in: Capsule())
            .overlay { Capsule().strokeBorder(VLColor.line, lineWidth: VLStroke.hairline) }
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Account \(short)")
    }
}
