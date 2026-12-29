import SwiftUI

/// Monospaced code panel with a language label, optional line numbers and a copy control.
public struct VLCodeBlock: View {
    private let code: String
    private let language: String
    private let numbered: Bool
    private let disabled: Bool
    @State private var copied = false

    public init(_ code: String, language: String = "text", numbered: Bool = false, disabled: Bool = false) {
        self.code = code
        self.language = language
        self.numbered = numbered
        self.disabled = disabled
    }

    private var lines: [String] { code.components(separatedBy: "\n") }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text(language.uppercased())
                    .font(.system(size: VLTypography.caption, weight: .semibold))
                    .kerning(1.2)
                    .foregroundStyle(VLColor.mute)
                Spacer(minLength: VLSpace.s2)
                Button {
                    UIPasteboard.general.string = code
                    withAnimation(.easeOut(duration: VLMotion.fast)) { copied = true }
                } label: {
                    Image(systemName: copied ? "checkmark" : "doc.on.doc")
                        .font(.system(size: VLIcon.small, weight: .semibold))
                        .foregroundStyle(copied ? VLColor.black : VLColor.white)
                        .frame(width: 44, height: 44)
                        .background(copied ? VLColor.white : Color.white.opacity(0.08), in: Circle())
                        .overlay(Circle().strokeBorder(copied ? Color.clear : VLColor.line, lineWidth: 1))
                }
                .buttonStyle(.plain)
                .disabled(disabled)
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
                                    .foregroundStyle(VLColor.mute)
                            }
                        }
                        .accessibilityHidden(true)
                    }
                    Text(code)
                        .font(.system(size: VLTypography.numeric, design: .monospaced))
                        .foregroundStyle(VLColor.white)
                        .textSelection(.enabled)
                        .fixedSize(horizontal: true, vertical: false)
                }
                .padding(.horizontal, VLSpace.s3)
                .padding(.bottom, VLSpace.s3)
            }
        }
        .background(VLColor.black)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(VLColor.line, lineWidth: 1))
        .opacity(disabled ? VLOpacity.disabled : 1)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Code block, \(language)")
    }
}
