import SwiftUI

/// Payment card face: brand mark, masked number, holder name and expiry on a rounded card with a
/// frozen overlay toggled on tap.
public struct VLCardFace: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var frozen: Bool
    private let brand: VLBrand
    private let last4: String
    private let holder: String
    private let expiry: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title

    public init(
        brand: VLBrand = .visa,
        last4: String = "4242",
        holder: String = "A. SHITTU",
        expiry: String = "08/29",
        frozenInitially: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.brand = brand
        self.last4 = last4
        self.holder = holder
        self.expiry = expiry
        self.onToggle = onToggle
        self._frozen = State(initialValue: frozenInitially)
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : .easeOut(duration: VLMotion.fast)) { frozen.toggle() }
            onToggle?(frozen)
        } label: {
            ZStack {
                VStack(alignment: .leading, spacing: VLSpace.s4) {
                    HStack {
                        VLBrandMark(brand, height: 22, labelled: false)
                        Spacer(minLength: VLSpace.s2)
                        Text(frozen ? "Frozen" : "Active")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Text("•••• •••• •••• \(last4)")
                        .font(.system(size: titleSize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                    HStack(alignment: .bottom, spacing: VLSpace.s4) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Card holder")
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkMuted)
                            Text(holder)
                                .font(.system(size: bodySize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .lineLimit(1)
                        }
                        Spacer(minLength: VLSpace.s2)
                        VStack(alignment: .trailing, spacing: 2) {
                            Text("Expires")
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkMuted)
                            Text(expiry)
                                .font(.system(size: bodySize, weight: .semibold))
                                .monospacedDigit()
                                .foregroundStyle(theme.ink)
                        }
                    }
                }
                .padding(VLSpace.s4)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
                if frozen {
                    RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                        .fill(theme.scrim.opacity(VLOpacity.thumb))
                    VStack(spacing: VLSpace.s2) {
                        VLIconView(.lock, size: VLIcon.large, tint: theme.ink)
                        Text("Frozen · tap to unfreeze")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                    }
                }
            }
            .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.lineStrong, lineWidth: VLStroke.hairline))
            .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
            .contentShape(Rectangle())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(brand.displayName) ending \(last4), \(holder), expires \(expiry)")
        .accessibilityValue(frozen ? "Frozen" : "Active")
        .accessibilityHint("Toggles the card freeze")
        .accessibilityAddTraits(.isButton)
    }
}
