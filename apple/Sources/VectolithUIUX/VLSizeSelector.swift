import SwiftUI

/// Row of size chips with selected and sold-out states.
public struct VLSizeSelector: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var pick: String
    private let label: String
    private let sizes: [String]
    private let soldOut: [String]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "Size",
        sizes: [String] = ["XS", "S", "M", "L", "XL"],
        selected: String = "M",
        soldOut: [String] = ["XS"],
        onSelect: ((String) -> Void)? = nil
    ) {
        self.label = label
        self.sizes = sizes
        self.soldOut = soldOut
        self.onSelect = onSelect
        self._pick = State(initialValue: selected)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text(label)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: VLSpace.s2) {
                    ForEach(sizes, id: \.self) { size in
                        let unavailable = soldOut.contains(size)
                        let active = size == pick
                        Button {
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { pick = size }
                            onSelect?(size)
                        } label: {
                            Text(size)
                                .font(.system(size: bodySize, weight: .semibold))
                                .foregroundStyle(active ? theme.onAccent : (unavailable ? theme.inkFaint : theme.ink))
                                .strikethrough(unavailable)
                                .frame(minWidth: 44, minHeight: 44)
                                .padding(.horizontal, VLSpace.s2)
                                .background(active ? theme.accent : theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(unavailable || !isEnabled)
                        .accessibilityLabel(unavailable ? "\(size), sold out" : size)
                        .accessibilityAddTraits(active ? [.isSelected] : [])
                    }
                }
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
