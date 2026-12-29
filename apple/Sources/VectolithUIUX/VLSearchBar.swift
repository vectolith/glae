import SwiftUI

/// Glass search field with a magnifier, a clear control and a cancel action while editing.
public struct VLSearchBar: View {
    private let placeholder: String
    @Binding private var text: String
    private let onSubmit: (() -> Void)?
    private let onCancel: (() -> Void)?
    @FocusState private var focused: Bool

    public init(
        _ placeholder: String = "Search",
        text: Binding<String>,
        onSubmit: (() -> Void)? = nil,
        onCancel: (() -> Void)? = nil
    ) {
        self.placeholder = placeholder
        self._text = text
        self.onSubmit = onSubmit
        self.onCancel = onCancel
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            VLGlassSurface(.pill) {
                HStack(spacing: VLSpace.s2) {
                    Image(systemName: "magnifyingglass")
                        .font(.system(size: 14, weight: .medium))
                        .foregroundStyle(VLColor.mute)
                    TextField("", text: $text, prompt: Text(placeholder).foregroundStyle(VLColor.mute))
                        .font(.system(size: 14))
                        .foregroundStyle(VLColor.white)
                        .focused($focused)
                        .submitLabel(.search)
                        .onSubmit { onSubmit?() }
                    if !text.isEmpty {
                        Button { text = "" } label: {
                            Image(systemName: "xmark.circle.fill")
                                .font(.system(size: 14))
                                .foregroundStyle(VLColor.mute)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Clear")
                    }
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 11)
            }
            .frame(minHeight: 44)

            if focused || !text.isEmpty {
                Button("Cancel") {
                    text = ""
                    focused = false
                    onCancel?()
                }
                .font(.system(size: 13))
                .foregroundStyle(VLColor.mute)
                .buttonStyle(.plain)
            }
        }
        .animation(.easeOut(duration: VLMotion.fast), value: focused)
    }
}
