import SwiftUI

/// Product wordmark: an optional glyph beside the name in the heading face.
public struct VLWordmark: View {
    private let name: String
    private let glyph: String?

    public init(_ name: String, glyph: String? = nil) {
        self.name = name
        self.glyph = glyph
    }

    public var body: some View {
        HStack(spacing: 6) {
            if let glyph {
                Image(systemName: glyph)
                    .font(.system(size: VLIcon.medium, weight: .bold))
                    .foregroundStyle(VLColor.white)
            }
            Text(name)
                .font(.system(size: VLTypography.title, weight: .bold))
                .foregroundStyle(VLColor.white)
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(name)
    }
}
