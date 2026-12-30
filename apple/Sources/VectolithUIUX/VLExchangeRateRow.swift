import SwiftUI

/// Exchange rate row with a currency pair, the rate and a swap control.
public struct VLExchangeRateRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var swapped: Bool
    private let base: String
    private let quote: String
    private let rate: String
    private let inverse: String
    private let updated: String
    private let onSwap: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        base: String = "USD",
        quote: String = "EUR",
        rate: String = "0.92",
        inverse: String = "1.09",
        updated: String = "Updated 2m ago",
        swapped: Bool = false,
        onSwap: ((Bool) -> Void)? = nil
    ) {
        self.base = base
        self.quote = quote
        self.rate = rate
        self.inverse = inverse
        self.updated = updated
        self.onSwap = onSwap
        self._swapped = State(initialValue: swapped)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            VStack(alignment: .leading, spacing: 2) {
                Text("\(swapped ? quote : base) / \(swapped ? base : quote)")
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Text("1 \(swapped ? quote : base) = \(swapped ? inverse : rate) \(swapped ? base : quote)")
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkBody)
                Text(updated)
                    .font(.system(size: captionSize - 1))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { swapped.toggle() }
                onSwap?(swapped)
            } label: {
                ZStack {
                    Circle().fill(theme.surfaceRaised)
                    VLIconView(.swapHoriz, size: VLIcon.medium, tint: theme.ink)
                }
                .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(swapped ? "Swap back to \(base) to \(quote)" : "Swap to \(quote) to \(base)")
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
