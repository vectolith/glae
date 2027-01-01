import SwiftUI

/// Square artwork tile with rounded edges and a hairline border.
public struct VLImageTile: View {
    @Environment(\.vlTheme) private var theme
    private let url: String?

    public init(url: String? = nil) {
        self.url = url
    }

    public var body: some View {
        Color.clear
            .aspectRatio(1, contentMode: .fit)
            .overlay {
                if let url, let parsed = URL(string: url) {
                    AsyncImage(url: parsed) { image in image.resizable().scaledToFill() } placeholder: { Color.clear }
                }
            }
            .background(theme.surfaceRaised)
            .clipShape(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                    .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
            }
            .clipped()
            .accessibilityLabel(url == nil ? "Image placeholder" : "Image")
    }
}
