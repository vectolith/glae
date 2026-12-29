import SwiftUI

/// Square artwork tile with rounded edges and a hairline border.
public struct VLImageTile: View {
    @Environment(\.vlTheme) private var theme
    private let url: URL?

    public init(url: URL?) {
        self.url = url
    }

    public var body: some View {
        Color.clear
            .aspectRatio(1, contentMode: .fit)
            .overlay {
                if let url {
                    AsyncImage(url: url) { image in image.resizable().scaledToFill() } placeholder: { Color.clear }
                }
            }
            .background(theme.surfaceRaised)
            .clipShape(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                    .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
            }
            .clipped()
    }
}
