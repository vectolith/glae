import SwiftUI

/// Upload target: dashed rounded area with an upload glyph, a title and a muted hint.
public struct VLFileDrop: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let hint: String

    public init(title: String = "Drop a file", hint: String = "PNG, JPG, GIF, SVG or MP4") {
        self.title = title
        self.hint = hint
    }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            Image(systemName: "arrow.up.circle")
                .vlFont(VLIcon.large, weight: .regular)
                .foregroundStyle(theme.inkMuted)
            Text(title).vlFont(VLTypography.body, weight: .semibold).foregroundStyle(theme.ink)
            Text(hint).vlFont(VLTypography.caption).foregroundStyle(theme.inkMuted)
        }
        .frame(maxWidth: .infinity, minHeight: 140)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(theme.line, style: StrokeStyle(lineWidth: VLStroke.hairline, dash: [6, 6]))
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(title). \(hint)")
    }
}
