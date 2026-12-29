import SwiftUI

/// Terminal panel: monospaced log lines on the dark surface inside a hairline rounded box.
/// Lines are toned by role: prompt, command, output, success and error, all from the syntax tokens.
public struct VLTerminal: View {
    @Environment(\.vlTheme) private var theme
    public enum Kind { case prompt, output, success, error }
    public struct Line { public let text: String; public let kind: Kind
        public init(_ text: String, kind: Kind = .output) { self.text = text; self.kind = kind } }
    private let lines: [Line]
    private let title: String

    public init(_ raw: [String], title: String = "Terminal") {
        self.lines = raw.map { text in
            let trimmed = text.trimmingCharacters(in: .whitespaces)
            if trimmed.hasPrefix("$ ") || trimmed.hasPrefix("> ") { return Line(text, kind: .prompt) }
            if trimmed.hasPrefix("\u{2713}") || trimmed.lowercased().hasPrefix("ok ") || trimmed.lowercased().hasPrefix("done") { return Line(text, kind: .success) }
            if trimmed.hasPrefix("\u{2717}") || trimmed.lowercased().hasPrefix("error") || trimmed.lowercased().hasPrefix("failed") { return Line(text, kind: .error) }
            return Line(text, kind: .output)
        }
        self.title = title
    }

    public init(_ lines: [Line], title: String = "Terminal") {
        self.lines = lines
        self.title = title
    }

    private func tone(_ kind: Kind) -> Color {
        switch kind {
        case .prompt: return theme.syntaxPlain
        case .output: return theme.syntaxPunctuation
        case .success: return theme.syntaxSuccess
        case .error: return theme.syntaxError
        }
    }

    @ViewBuilder
    private func body(for line: Line) -> some View {
        if line.kind == .prompt, let first = line.text.first {
            HStack(alignment: .top, spacing: 6) {
                Text(String(first)).foregroundStyle(theme.syntaxPrompt)
                Text(line.text.dropFirst().trimmingCharacters(in: .whitespaces))
                    .foregroundStyle(theme.syntaxPlain)
            }
            .font(.system(size: VLTypography.caption, design: .monospaced))
            .frame(maxWidth: .infinity, alignment: .leading)
        } else {
            Text(line.text)
                .font(.system(size: VLTypography.caption, design: .monospaced))
                .foregroundStyle(tone(line.kind))
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text(title.uppercased())
                .font(.system(size: 10, weight: .semibold))
                .tracking(1.2)
                .foregroundStyle(theme.syntaxPrompt)
            ForEach(Array(lines.enumerated()), id: \.offset) { _, line in
                body(for: line)
            }
        }
        .padding(VLSpace.s3)
        .background(theme.canvas, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel(title)
    }
}
