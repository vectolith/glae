import SwiftUI

/// Numeric keypad for PIN entry with masked dots and backspace.
public struct VLPinPad: View {
    @Environment(\.vlTheme) private var theme
    private let length: Int
    @Binding private var pin: String
    private let error: Bool
    private let onComplete: (String) -> Void
    @Environment(\.isEnabled) private var isEnabled

    public init(
        pin: Binding<String>,
        length: Int = 4,
        error: Bool = false,
        onComplete: @escaping (String) -> Void
    ) {
        self.length = length
        self._pin = pin
        self.error = error
        self.onComplete = onComplete
    }

    public var body: some View {
        VStack(spacing: VLSpace.s6) {
            HStack(spacing: VLSpace.s3) {
                ForEach(0..<length, id: \.self) { i in
                    Circle()
                        .fill(i < pin.count ? (error ? theme.danger : theme.accent) : Color.clear)
                        .frame(width: 12, height: 12)
                        .overlay(Circle().stroke(theme.lineStrong, lineWidth: 1))
                }
            }
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("PIN, \(pin.count) of \(length) digits entered")
            .accessibilityValue(error ? "Incorrect PIN" : "")

            let keys = ["1","2","3","4","5","6","7","8","9","","0","del"]
            LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 3), spacing: VLSpace.s3) {
                ForEach(keys, id: \.self) { key in
                    if key == "del" {
                        Button { if !pin.isEmpty { pin.removeLast() } } label: {
                            Image(systemName: "delete.left").font(.system(size: VLIcon.large))
                                .frame(maxWidth: .infinity, minHeight: 52)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Delete digit")
                    } else if !key.isEmpty {
                        Button { tap(key) } label: {
                            Text(key).font(.system(size: VLTypography.title, weight: .semibold))
                                .frame(maxWidth: .infinity, minHeight: 52)
                                .background { VLGlassSurface(.pill, interactive: true) { Color.clear } }
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Digit \(key)")
                    } else {
                        Color.clear.frame(minHeight: 52)
                    }
                }
            }
            .foregroundStyle(theme.ink)
        }
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }

    private func tap(_ digit: String) {
        guard pin.count < length else { return }
        pin.append(digit)
        if pin.count == length { onComplete(pin) }
    }
}
