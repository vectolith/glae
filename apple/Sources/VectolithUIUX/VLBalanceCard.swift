import SwiftUI

/// Balance card with an account label, a large balance, a hide/show toggle and a change indicator.
public struct VLBalanceCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var hidden: Bool
    private let label: String
    private let amount: String
    private let change: String
    private let up: Bool
    private let onToggleHidden: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .title) private var amountSize: CGFloat = VLTypography.title + 8
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "Main balance",
        amount: String = "$4,280.50",
        change: String = "+2.4% this month",
        up: Bool = true,
        hidden: Bool = false,
        onToggleHidden: ((Bool) -> Void)? = nil
    ) {
        self.label = label
        self.amount = amount
        self.change = change
        self.up = up
        self.onToggleHidden = onToggleHidden
        self._hidden = State(initialValue: hidden)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack(spacing: VLSpace.s2) {
                    VLIconView(.wallet, size: VLIcon.medium, tint: theme.inkMuted)
                    Text(label)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                    Spacer()
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { hidden.toggle() }
                        onToggleHidden?(hidden)
                    } label: {
                        VLIconView(hidden ? .visibilityOff : .visibility, size: VLIcon.large, tint: theme.ink)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(hidden ? "Show balance" : "Hide balance")
                    .accessibilityAddTraits(hidden ? [.isSelected] : [])
                }
                Text(hidden ? "••••••" : amount)
                    .font(.system(size: amountSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
                    .accessibilityLabel(hidden ? "Balance hidden" : "Balance \(amount)")
                HStack(spacing: VLSpace.s1) {
                    VLIconView(up ? .trendingUp : .arrowDownRight, size: VLIcon.small, tint: up ? theme.ink : theme.danger)
                    Text(change)
                        .font(.system(size: captionSize))
                        .foregroundStyle(up ? theme.inkBody : theme.danger)
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
