import SwiftUI

/// Numeric field with optional minus/plus steppers, clamped range and tabular digits.
public struct VLNumberField: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    @Binding private var value: Int
    private let range: ClosedRange<Int>
    private let step: Int
    private let showsStepper: Bool
    @Environment(\.isEnabled) private var isEnabled
    @FocusState private var focused: Bool
    @State private var text: String

    public init(_ label: String, value: Binding<Int>, range: ClosedRange<Int> = 0...999,
                step: Int = 1, showsStepper: Bool = true) {
        self.label = label
        self._value = value
        self.range = range
        self.step = step
        self.showsStepper = showsStepper
        self._text = State(initialValue: String(value.wrappedValue))
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Text(label).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
            HStack(spacing: VLSpace.s2) {
                if showsStepper {
                    stepButton("minus", "Decrease \(label)") { commit(value - step) }
                        .disabled(!isEnabled || value <= range.lowerBound)
                }
                TextField("0", text: $text)
                    .keyboardType(.numberPad)
                    .focused($focused)
                    .font(.system(size: VLTypography.body, weight: .semibold))
                    .monospacedDigit()
                    .multilineTextAlignment(.center)
                    .foregroundStyle(theme.ink)
                    .frame(minWidth: 44, minHeight: 44)
                    .accessibilityLabel(label)
                    .accessibilityValue("\(value)")
                    .onChange(of: text) { _, next in
                        if let n = Int(next) { value = min(range.upperBound, max(range.lowerBound, n)) }
                    }
                    .onSubmit { commit(Int(text) ?? value) }
                if showsStepper {
                    stepButton("plus", "Increase \(label)") { commit(value + step) }
                        .disabled(!isEnabled || value >= range.upperBound)
                }
            }
            .padding(.horizontal, VLSpace.s2)
            .background { VLGlassSurface(.pill, interactive: true) { Color.clear } }
            .overlay(Capsule().stroke(focused ? theme.lineStrong : Color.clear, lineWidth: 1))
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }

    private func stepButton(_ symbol: String, _ hint: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: VLIcon.medium, weight: .semibold))
                .foregroundStyle(theme.ink)
                .frame(minWidth: 44, minHeight: 44)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(hint)
    }

    private func commit(_ next: Int) {
        value = min(range.upperBound, max(range.lowerBound, next))
        text = String(value)
    }
}
