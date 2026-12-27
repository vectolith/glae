import SwiftUI

/// Footer line centred under the content: a muted legal line and an optional note.
public struct VLFooter: View {
    private let text: String
    private let note: String?

    public init(_ text: String, note: String? = nil) {
        self.text = text
        self.note = note
    }

    public var body: some View {
        VStack(spacing: 4) {
            Text(text).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.mute)
            if let note {
                Text(note).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.faint)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, VLSpace.s4)
        .overlay(alignment: .top) { VLColor.line.frame(height: VLStroke.hairline) }
    }
}
