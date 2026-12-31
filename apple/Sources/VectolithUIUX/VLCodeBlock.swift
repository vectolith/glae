import SwiftUI

/// Monospaced code panel with a language label, optional line numbers and a copy control.
/// Syntax roles take the shared syntax colour tokens so both platforms render the same tones.
public struct VLCodeBlock: View {
    @Environment(\.vlTheme) private var theme
    private let code: String
    private let language: String
    private let numbered: Bool
    private let enabled: Bool
    @State private var copied = false

    private static let keywords: Set<String> = ["let","var","func","return","if","else","for","in","while","struct","class","enum","case","switch","guard","import","public","private","static","true","false","nil","try","await","async","throw","init","self","extension","protocol","const","fun","val"]

    public init(
        code: String,
        language: String = "text",
        numbered: Bool = false,
        enabled: Bool = true
    ) {
        self.code = code
        self.language = language
        self.numbered = numbered
        self.enabled = enabled
    }

    private var lines: [String] { code.components(separatedBy: "\n") }

    private func wordTone(_ word: String) -> Color {
        if Self.keywords.contains(word) { return theme.syntaxKeyword }
        if let f = word.first, f.isUppercase { return theme.syntaxType }
        return theme.syntaxPlain
    }

    private func highlight(_ source: String) -> AttributedString {
        var result = AttributedString()
        let chars = Array(source)
        var i = 0
        func append(_ text: String, _ color: Color) {
            var part = AttributedString(text)
            part.foregroundColor = color
            result += part
        }
        while i < chars.count {
            let ch = chars[i]
            if ch == "\"" {
                var j = i + 1
                while j < chars.count && chars[j] != "\"" && chars[j] != "\n" { j += 1 }
                if j < chars.count && chars[j] == "\"" { j += 1 }
                append(String(chars[i..<j]), theme.syntaxString)
                i = j
            } else if ch == "/" && i + 1 < chars.count && chars[i + 1] == "/" {
                var j = i
                while j < chars.count && chars[j] != "\n" { j += 1 }
                append(String(chars[i..<j]), theme.syntaxComment)
                i = j
            } else if ch.isNumber {
                var j = i
                while j < chars.count && (chars[j].isNumber || chars[j] == ".") { j += 1 }
                append(String(chars[i..<j]), theme.syntaxNumber)
                i = j
            } else if ch.isLetter || ch == "_" {
                var j = i
                while j < chars.count && (chars[j].isLetter || chars[j].isNumber || chars[j] == "_") { j += 1 }
                append(String(chars[i..<j]), wordTone(String(chars[i..<j])))
                i = j
            } else if "(){}[],.:;".contains(ch) {
                append(String(ch), theme.syntaxPunctuation)
                i += 1
            } else {
                append(String(ch), theme.syntaxPlain)
                i += 1
            }
        }
        return result
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text(language.uppercased())
                    .font(.system(size: VLTypography.caption, weight: .semibold))
                    .kerning(1.2)
                    .foregroundStyle(theme.syntaxPrompt)
                Spacer(minLength: VLSpace.s2)
                Button {
                    VLClipboard.copy(code)
                    withAnimation(.easeOut(duration: VLMotion.fast)) { copied = true }
                } label: {
                    Image(systemName: copied ? "checkmark" : "doc.on.doc")
                        .font(.system(size: VLIcon.small, weight: .semibold))
                        .foregroundStyle(copied ? theme.onAccent : theme.ink)
                        .frame(width: 44, height: 44)
                        .background {
                            if copied {
                                Circle().fill(theme.accent)
                            } else {
                                Color.clear.glassEffect(VLGlass.regular(theme, interactive: true), in: Circle())
                            }
                        }
                        .overlay(Circle().strokeBorder(copied ? Color.clear : theme.glassEdge, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(.plain)
                .disabled(!enabled)
                .accessibilityLabel(copied ? "Copied" : "Copy code")
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.top, VLSpace.s2)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(alignment: .top, spacing: VLSpace.s3) {
                    if numbered {
                        VStack(alignment: .trailing, spacing: 2) {
                            ForEach(lines.indices, id: \.self) { index in
                                Text("\(index + 1)")
                                    .font(.system(size: VLTypography.numeric, design: .monospaced))
                                    .foregroundStyle(theme.syntaxComment)
                            }
                        }
                        .accessibilityHidden(true)
                    }
                    Text(highlight(code))
                        .font(.system(size: VLTypography.numeric, design: .monospaced))
                        .textSelection(.enabled)
                        .fixedSize(horizontal: true, vertical: false)
                }
                .padding(.horizontal, VLSpace.s3)
                .padding(.bottom, VLSpace.s3)
            }
        }
        .background(theme.canvas)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: 1))
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Code block, \(language)")
    }
}
