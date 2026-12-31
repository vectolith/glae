import SwiftUI

/// Row of single-character boxes for one-time codes with auto-advancing focus.
public struct VLOTPField: View {
    @Environment(\.vlTheme) private var theme
    private let length: Int
    @Binding private var code: String
    private let error: Bool
    @FocusState private var focusedIndex: Int?

    public init(
        code: Binding<String>,
        length: Int = 6,
        error: Bool = false
    ) {
        self.length = length
        self._code = code
        self.error = error
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                ForEach(0..<length, id: \.self) { index in
                    let chars = Array(code)
                    let value = index < chars.count ? String(chars[index]) : ""
                    TextField("", text: Binding(
                        get: { value },
                        set: { next in
                            let digit = String(next.last(where: \.isNumber) ?? Character(""))
                            var current = Array(code)
                            while current.count < index { current.append(" ") }
                            if current.count == index { current.append(Character(digit)) }
                            else if digit.isEmpty { current.remove(at: index) }
                            else { current[index] = Character(digit) }
                            code = String(current).replacingOccurrences(of: " ", with: "")
                            focusedIndex = digit.isEmpty ? max(0, index - 1) : min(length - 1, index + 1)
                        }
                    ))
                    .keyboardType(.numberPad)
                    .textContentType(.oneTimeCode)
                    .multilineTextAlignment(.center)
                    .font(.system(size: VLTypography.title, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .frame(width: 44, height: 52)
                    .background { VLGlassSurface(.surface, radius: VLRadius.medium) { Color.clear } }
                    .overlay {
                        RoundedRectangle(cornerRadius: VLRadius.medium)
                            .strokeBorder(error ? theme.danger : (focusedIndex == index ? theme.accent : Color.clear), lineWidth: focusedIndex == index ? 2 : 1)
                    }
                    .focused($focusedIndex, equals: index)
                    .accessibilityLabel("Digit \(index + 1) of \(length)")
                    .accessibilityValue(value.isEmpty ? "Empty" : value)
                }
            }
        }
        .onAppear { focusedIndex = 0 }
    }
}
