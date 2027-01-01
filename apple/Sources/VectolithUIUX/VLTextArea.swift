import SwiftUI

/// Multiline glass text box with a placeholder and an optional character counter.
public struct VLTextArea: View {
    @Environment(\.vlTheme) private var theme
    private let placeholder: String
    @Binding private var text: String
    private let limit: Int?
    @FocusState private var isFocused: Bool

    public init(
        text: Binding<String>,
        _ placeholder: String = "",
        limit: Int? = nil
    ) {
        self.placeholder = placeholder
        self._text = text
        self.limit = limit
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                ZStack(alignment: .topLeading) {
                    if text.isEmpty {
                        Text(placeholder)
                            .vlFont(VLTypography.body)
                            .foregroundStyle(theme.inkMuted)
                            .padding(.top, 8)
                            .padding(.leading, 5)
                    }
                    TextEditor(text: $text)
                        .vlFont(VLTypography.body)
                        .foregroundStyle(theme.ink)
                        .scrollContentBackground(.hidden)
                        .frame(minHeight: 88)
                        .focused($isFocused)
                        .accessibilityLabel(placeholder)
                }
                if let limit {
                    HStack {
                        Spacer()
                        Text("\(text.count)/\(limit)")
                            .vlFont(VLTypography.caption)
                            .monospacedDigit()
                            .foregroundStyle(text.count > limit ? theme.danger : theme.inkMuted)
                    }
                }
            }
            .padding(VLSpace.s3)
        }
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(isFocused ? theme.lineStrong : Color.clear, lineWidth: 1)
        }
    }
}
