import SwiftUI

/// Round token icon with the ticker initial and an optional chain badge at the bottom corner.
public struct VLTokenIcon: View {
    private let symbol: String
    private let badge: String?

    public init(_ symbol: String, badge: String? = nil) {
        self.symbol = symbol
        self.badge = badge
    }

    public var body: some View {
        ZStack(alignment: .bottomTrailing) {
            Text(String(symbol.prefix(1)).uppercased())
                .font(.system(size: VLTypography.caption, weight: .bold))
                .foregroundStyle(VLColor.white)
                .frame(width: 28, height: 28)
                .background(VLColor.surface2, in: Circle())
                .overlay { Circle().strokeBorder(VLColor.line, lineWidth: VLStroke.hairline) }
            if let badge {
                Text(String(badge.prefix(1)).uppercased())
                    .font(.system(size: 7, weight: .bold))
                    .foregroundStyle(VLColor.white)
                    .frame(width: 12, height: 12)
                    .background(VLColor.black, in: Circle())
                    .overlay { Circle().strokeBorder(VLColor.line, lineWidth: 1) }
                    .offset(x: 2, y: 2)
            }
        }
        .accessibilityLabel(symbol)
    }
}
