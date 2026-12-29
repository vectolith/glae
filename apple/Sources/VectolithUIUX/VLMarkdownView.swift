import SwiftUI

/// Read-only markdown renderer: headings, paragraphs, lists, quotes, code spans and links in the
/// type scale, with hairline rules and selectable text.
public struct VLMarkdownView: View {
    private let source: String
    private let compact: Bool

    public init(_ source: String, compact: Bool = false) {
        self.source = source
        self.compact = compact
    }

    private var lines: [String] { source.components(separatedBy: "\n") }
    private var bodySize: CGFloat { compact ? VLTypography.caption : VLTypography.body }

    private func inline(_ text: String) -> AttributedString {
        var result = (try? AttributedString(markdown: text, options: .init(interpretedSyntax: .inlineOnlyPreservingWhitespace))) ?? AttributedString(text)
        for run in result.runs where run.link != nil {
            result[run.range].foregroundColor = VLColor.white
            result[run.range].underlineStyle = .single
        }
        return result
    }

    @ViewBuilder
    private func block(_ raw: String) -> some View {
        let trimmed = raw.trimmingCharacters(in: .whitespaces)
        if trimmed.hasPrefix("### ") {
            Text(inline(String(trimmed.dropFirst(4))))
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(VLColor.white)
        } else if trimmed.hasPrefix("## ") {
            Text(inline(String(trimmed.dropFirst(3))))
                .font(.system(size: VLTypography.title, weight: .semibold))
                .foregroundStyle(VLColor.white)
        } else if trimmed.hasPrefix("# ") {
            Text(inline(String(trimmed.dropFirst(2))))
                .font(.system(size: compact ? VLTypography.title : VLTypography.display, weight: .semibold))
                .foregroundStyle(VLColor.white)
        } else if trimmed.hasPrefix("- ") || trimmed.hasPrefix("* ") {
            HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
                Text("\u{2022}").font(.system(size: bodySize)).foregroundStyle(VLColor.mute)
                Text(inline(String(trimmed.dropFirst(2)))).font(.system(size: bodySize)).foregroundStyle(VLColor.body)
            }
        } else if trimmed.hasPrefix("> ") {
            HStack(spacing: VLSpace.s2) {
                Rectangle().fill(VLColor.line).frame(width: 2)
                Text(inline(String(trimmed.dropFirst(2)))).font(.system(size: bodySize)).foregroundStyle(VLColor.mute)
            }
        } else if trimmed == "---" {
            Rectangle().fill(VLColor.line).frame(height: VLStroke.hairline)
        } else if trimmed.isEmpty {
            Spacer(minLength: VLSpace.s1)
        } else {
            Text(inline(trimmed))
                .font(.system(size: bodySize))
                .foregroundStyle(VLColor.body)
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            ForEach(lines.indices, id: \.self) { index in
                block(lines[index])
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(compact ? VLSpace.s2 : VLSpace.s4)
        .background(VLColor.black, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(VLColor.line, lineWidth: VLStroke.hairline))
        .textSelection(.enabled)
        .accessibilityElement(children: .contain)
    }
}
