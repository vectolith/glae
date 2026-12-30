import SwiftUI

/// Measurement field: a decimal value with a trailing unit selector.
public struct VLUnitField: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String
    @Binding private var value: Double
    private let unit: String
    private let units: [String]
    private let onUnitChange: (String) -> Void
    @State private var draft: String = ""
    @FocusState private var focused: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ label: String,
        value: Binding<Double>,
        unit: String = "kg",
        units: [String] = ["kg", "lb"],
        onUnitChange: @escaping (String) -> Void = { _ in }
    ) {
        self.label = label
        self._value = value
        self.unit = unit
        self.units = units
        self.onUnitChange = onUnitChange
        self._draft = State(initialValue: String(format: "%g", value.wrappedValue))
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
            HStack(spacing: 0) {
                TextField("0", text: $draft)
                    #if os(iOS)
                    .keyboardType(.decimalPad)
                    #endif
                    .focused($focused)
                    .font(.system(size: bodySize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .padding(.leading, VLSpace.s4)
                    .onChange(of: draft) { _, next in commit(next) }
                    .accessibilityLabel(label)
                    .accessibilityValue("\(String(format: "%g", value)) \(unit)")
                Rectangle()
                    .fill(theme.line)
                    .frame(width: VLStroke.hairline, height: 24)
                Menu {
                    ForEach(units, id: \.self) { option in
                        Button(option) { onUnitChange(option) }
                    }
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        Text(unit)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Image(systemName: "chevron.up.chevron.down")
                            .font(.system(size: VLIcon.small))
                            .foregroundStyle(theme.inkMuted)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minWidth: 64, minHeight: 44)
                    .contentShape(Rectangle())
                }
                .disabled(units.count < 2)
                .accessibilityLabel("Unit \(unit)")
                .accessibilityHint("Choose a unit")
            }
            .frame(minHeight: 48)
            .background {
                VLGlassSurface(.pill, interactive: focused) { Color.clear }
            }
            .overlay {
                Capsule().strokeBorder(focused ? theme.accent : theme.glassEdge, lineWidth: focused ? VLStroke.underline : VLStroke.hairline)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
