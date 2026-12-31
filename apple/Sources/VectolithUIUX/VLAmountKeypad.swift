import SwiftUI

/// Amount keypad: a currency amount display with digits, decimal point and backspace on a keypad grid.
public struct VLAmountKeypad: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var amount: String
    private let currency: String
    private let maxDecimals: Int
    private let onChange: ((String) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title

    public init(
        amount: String = "24.00",
        currency: String = "$",
        maxDecimals: Int = 2,
        onChange: ((String) -> Void)? = nil
    ) {
        self.currency = currency
        self.maxDecimals = max(maxDecimals, 0)
        self.onChange = onChange
        self._amount = State(initialValue: amount)
    }

    private let keys: [[String]] = [["1", "2", "3"], ["4", "5", "6"], ["7", "8", "9"], [".", "0", "backspace"]]

    private func press(_ key: String) {
        var next = amount
        if key == "backspace" {
            if !next.isEmpty { next.removeLast() }
        } else if key == "." {
            if !next.contains(".") {
                next = next.isEmpty ? "0." : next + "."
            }
        } else {
            let parts = next.split(separator: ".", omittingEmptySubsequences: false)
            if parts.count > 1 {
                if parts[1].count < maxDecimals { next.append(key) }
            } else if next == "0" {
                next = key
            } else if next.count < 8 {
                next.append(key)
            }
        }
        amount = next
        onChange?(next)
    }

    public var body: some View {
        VStack(spacing: VLSpace.s3) {
            Text(currency + (amount.isEmpty ? "0" : amount))
                .font(.system(size: titleSize, weight: .semibold, design: .monospaced))
                .monospacedDigit()
                .foregroundStyle(amount.isEmpty ? theme.inkMuted : theme.ink)
                .frame(maxWidth: .infinity, minHeight: 56)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .accessibilityLabel("Amount \(currency)\(amount.isEmpty ? "0" : amount)")
            VStack(spacing: VLSpace.s2) {
                ForEach(Array(keys.enumerated()), id: \.offset) { _, row in
                    HStack(spacing: VLSpace.s2) {
                        ForEach(row, id: \.self) { key in
                            Button {
                                withAnimation(reduceMotion ? nil : VLMotion.easing) { press(key) }
                            } label: {
                                Group {
                                    if key == "backspace" {
                                        VLIconView(.backspace, size: VLIcon.medium, tint: theme.ink)
                                    } else {
                                        Text(key)
                                            .font(.system(size: VLTypography.title, weight: .semibold, design: .monospaced))
                                            .foregroundStyle(theme.ink)
                                    }
                                }
                                .frame(maxWidth: .infinity, minHeight: 52)
                                .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(!isEnabled)
                            .accessibilityLabel(key == "backspace" ? "Delete digit" : (key == "." ? "Decimal point" : key))
                        }
                    }
                }
            }
        }
        .padding(VLSpace.s3)
        .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
