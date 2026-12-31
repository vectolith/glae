import SwiftUI

/// Minus and plus glass buttons around a numeric value for small step changes, on 44pt targets.
public struct VLStepper: View {
    @Environment(\.vlTheme) private var theme
    private let title: String?
    @Binding private var value: Int
    private let range: ClosedRange<Int>

    public init(
        value: Binding<Int>,
        _ title: String? = nil,
        range: ClosedRange<Int> = 0...99
    ) {
        self.title = title
        self._value = value
        self.range = range
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s1) {
            HStack(spacing: VLSpace.s3) {
                if let title {
                    Text(title).font(.system(size: VLTypography.body)).foregroundStyle(theme.ink)
                    Spacer(minLength: VLSpace.s2)
                }
                stepButton("minus", label: "Decrease \(title ?? "value")", enabled: value > range.lowerBound) {
                    value = max(range.lowerBound, value - 1)
                }
                Text("\(value)")
                    .font(.system(size: VLTypography.body, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .frame(minWidth: 28)
                    .accessibilityLabel("Value \(value)")
                stepButton("plus", label: "Increase \(title ?? "value")", enabled: value < range.upperBound) {
                    value = min(range.upperBound, value + 1)
                }
            }
        }
        .animation(.easeOut(duration: VLMotion.fast), value: value)
    }

    private func stepButton(_ systemName: String, label: String, enabled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: systemName)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(theme.ink)
                .frame(width: 44, height: 44)
                .background { VLGlassSurface(.pill, interactive: true) { Color.clear } }
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(label)
    }
}
