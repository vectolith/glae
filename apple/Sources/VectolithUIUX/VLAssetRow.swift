import SwiftUI

/// Asset row with a symbol tile, name, quantity, fiat value and 24-hour change.
public struct VLAssetRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let symbol: String
    private let name: String
    private let quantity: String
    private let value: String
    private let change: String
    private let up: Bool
    private let flat: Bool
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        symbol: String = "GL",
        name: String = "GLÆ Token",
        quantity: String = "12.50",
        value: String = "$1,240.00",
        change: String = "+3.1%",
        up: Bool = true,
        flat: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.symbol = symbol
        self.name = name
        self.quantity = quantity
        self.value = value
        self.change = change
        self.up = up
        self.flat = flat
        self.onTap = onTap
    }

    private var changeColor: Color {
        if flat { return theme.inkMuted }
        return up ? theme.inkBody : theme.danger
    }

    public var body: some View {
        Button {
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    Circle().fill(theme.surfaceRaised)
                    Text(symbol)
                        .font(.system(size: captionSize, weight: .bold))
                        .foregroundStyle(theme.ink)
                }
                .frame(width: 40, height: 40)
                .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text("\(quantity) \(symbol)")
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                VStack(alignment: .trailing, spacing: 2) {
                    Text(value)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    HStack(spacing: 2) {
                        if !flat {
                            VLIconView(up ? .trendingUp : .arrowDownRight, size: VLIcon.small, tint: changeColor)
                        }
                        Text(change)
                            .font(.system(size: captionSize))
                            .monospacedDigit()
                            .foregroundStyle(changeColor)
                    }
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s2)
            .frame(minHeight: 56)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(name), \(quantity) \(symbol), \(value), \(change)")
    }
}
