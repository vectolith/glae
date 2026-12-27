import SwiftUI

/// Upload target: dashed rounded area with an upload glyph, a title and a muted hint.
public struct VLFileDrop: View {
    private let title: String
    private let hint: String

    public init(title: String = "Drop a file", hint: String = "PNG, JPG, GIF, SVG or MP4") {
        self.title = title
        self.hint = hint
    }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            Image(systemName: "arrow.up.circle")
                .font(.system(size: VLIcon.large, weight: .regular))
                .foregroundStyle(VLColor.mute)
            Text(title).font(.system(size: VLTypography.body, weight: .semibold)).foregroundStyle(VLColor.white)
            Text(hint).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.mute)
        }
        .frame(maxWidth: .infinity, minHeight: 140)
        .background(VLColor.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(VLColor.line, style: StrokeStyle(lineWidth: VLStroke.hairline, dash: [6, 6]))
        }
    }
}
