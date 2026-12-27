import SwiftUI

/// Stat tile: a small label over a tabular value on the glass surface.
public struct VLStatTile: View {
    private let label: String
    private let value: String

    public init(label: String, value: String) {
        self.label = label
        self.value = value
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.mute)
            Text(value).font(.system(size: VLTypography.title, weight: .semibold)).monospacedDigit().foregroundStyle(VLColor.white)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(VLSpace.s3)
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
        .overlay { RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous).strokeBorder(VLColor.line, lineWidth: VLStroke.hairline) }
        .accessibilityElement(children: .combine)
    }
}
