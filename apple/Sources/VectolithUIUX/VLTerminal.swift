import SwiftUI

/// Terminal panel: monospaced log lines on the dark surface inside a hairline rounded box.
public struct VLTerminal: View {
    private let lines: [String]
    private let title: String

    public init(_ lines: [String], title: String = "Terminal") {
        self.lines = lines
        self.title = title
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text(title.uppercased())
                .font(.system(size: 10, weight: .semibold))
                .tracking(1.2)
                .foregroundStyle(VLColor.mute)
            ForEach(Array(lines.enumerated()), id: \.offset) { _, line in
                Text(line)
                    .font(.system(size: VLTypography.caption, design: .monospaced))
                    .foregroundStyle(VLColor.white)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .padding(VLSpace.s3)
        .background(VLColor.black, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(VLColor.line, lineWidth: VLStroke.hairline)
        }
    }
}
