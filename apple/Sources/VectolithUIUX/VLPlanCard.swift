import SwiftUI

/// Pricing plan card with name, price, billing period, feature list, featured badge and a select button.
public struct VLPlanCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Bool
    private let name: String
    private let price: String
    private let period: String
    private let features: [String]
    private let featured: Bool
    private let onSelect: (() -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Pro",
        price: String = "$9",
        period: String = "/ month",
        features: [String] = ["Unlimited projects", "Priority support", "Custom themes"],
        featured: Bool = false,
        selected: Bool = false,
        onSelect: (() -> Void)? = nil
    ) {
        self.name = name
        self.price = price
        self.period = period
        self.features = features
        self.featured = featured
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack {
                    Text(name)
                        .font(.system(size: titleSize * 0.8, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    if featured {
                        Text("Popular")
                            .font(.system(size: captionSize - 2, weight: .bold))
                            .foregroundStyle(theme.onAccent)
                            .padding(.horizontal, VLSpace.s2)
                            .padding(.vertical, 3)
                            .background(theme.accent, in: Capsule())
                    }
                }
                HStack(alignment: .firstTextBaseline, spacing: 2) {
                    Text(price)
                        .font(.system(size: titleSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Text(period)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    ForEach(features, id: \.self) { feature in
                        HStack(spacing: VLSpace.s2) {
                            Image(systemName: "checkmark")
                                .font(.system(size: 10, weight: .bold))
                                .foregroundStyle(theme.ink)
                                .accessibilityHidden(true)
                            Text(feature)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                        }
                    }
                }
                Button {
                    selected = true
                    onSelect?()
                } label: {
                    HStack(spacing: 4) {
                        if selected { VLIconView(.check, size: VLIcon.small, tint: theme.ink) }
                        Text(selected ? "Selected" : "Choose \(name)")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(selected ? theme.ink : theme.onAccent)
                    }
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background(selected ? theme.surfaceRaised : theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(selected ? "\(name) plan selected" : "Choose \(name) plan")
                .accessibilityAddTraits(selected ? [.isSelected] : [])
            }
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .overlay(
            RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                .strokeBorder(selected ? theme.accent : Color.clear, lineWidth: VLStroke.underline)
        )
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
