import SwiftUI

/// Assistant identity: round avatar with an idle float, the name and a short status line.
public struct VLMascot: View {
    @Environment(\.vlTheme) private var theme
    private let name: String
    private let status: String
    private let glyph: String
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var float = false

    public init(name: String, status: String = "", glyph: String = "circle.hexagongrid.fill") {
        self.name = name
        self.status = status
        self.glyph = glyph
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            Image(systemName: glyph)
                .font(.system(size: VLIcon.large, weight: .semibold))
                .foregroundStyle(theme.ink)
                .frame(width: 40, height: 40)
                .background(theme.surfaceRaised, in: Circle())
                .overlay { Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
                .offset(y: float ? -2 : 2)
            VStack(alignment: .leading, spacing: 2) {
                Text(name).font(.system(size: VLTypography.body, weight: .semibold)).foregroundStyle(theme.ink)
                if !status.isEmpty {
                    Text(status).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                }
            }
            Spacer(minLength: 0)
        }
        .onAppear {
            guard !reduceMotion else { return }
            withAnimation(.easeInOut(duration: VLMotion.loop / 9).repeatForever(autoreverses: true)) { float = true }
        }
    }
}
