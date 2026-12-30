import SwiftUI

/// Currency amount field: a fixed symbol, decimal input and optional error line.
public struct VLCurrencyField: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    @Binding private var value: Double
    private let currency: String
    private let error: String?
    @State private var draft: String = ""
    @FocusState private var focused: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ label: String,
        value: Binding<Double>,
        currency: String = "$",
        error: String? = nil
    ) {
        self.label = label
        self._value = value
        self.currency = currency
        self.error = error
        self._draft = State(initialValue: String(format: "%.2f", value.wrappedValue))
    }

    private var edgeColor: Color {
        if error != nil { return theme.danger }
        return focused ? theme.accent : theme.glassEdge
    }

    private func commit(_ next: String) {
        let cleaned = next.filter { $0.isNumber || $0 == "." }
        draft = cleaned
        if let parsed = Double(cleaned) {
            value = max(0, parsed)
        } else if cleaned.isEmpty {
            value = 0
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Text(label)
                .font(.system(size: captionSize, weight: .medium))
                .foregroundStyle(theme.inkMuted)
            HStack(spacing: VLSpace.s2) {
                Text(currency)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.inkMuted)
                    .accessibilityHidden(true)
                TextField("0.00", text: $draft)
                    #if os(iOS)
                    .keyboardType(.decimalPad)
                    #endif
                    .focused($focused)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .onChange(of: draft) { _, next in commit(next) }
                    .onChange(of: value) { _, next in
                        if !focused { draft = String(format: "%.2f", next) }
                    }
                    .onSubmit {
                        draft = String(format: "%.2f", value)
                    }
                    .accessibilityLabel(label)
                    .accessibilityValue("\(currency)\(String(format: "%.2f", value))")
            }
            .padding(.horizontal, VLSpace.s4)
            .frame(minHeight: 48)
            .background {
                VLGlassSurface(.pill, interactive: focused) { Color.clear }
            }
            .overlay {
                Capsule().strokeBorder(edgeColor, lineWidth: error != nil || focused ? VLStroke.underline : VLStroke.hairline)
            }
            if let error {
                Text(error)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.danger)
                    .accessibilityLabel("Error: \(error)")
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
