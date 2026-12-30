import SwiftUI

/// Grid of available meeting time slots with selected and unavailable states.
public struct VLTimeSlotGrid: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var pick: String
    private let slots: [String]
    private let unavailable: [String]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        slots: [String] = ["09:00", "09:30", "10:00", "10:30", "11:00", "11:30"],
        selected: String = "10:00",
        unavailable: [String] = ["09:30"],
        onSelect: ((String) -> Void)? = nil
    ) {
        self.slots = slots
        self.unavailable = unavailable
        self.onSelect = onSelect
        self._pick = State(initialValue: selected)
    }

    private let columns = [GridItem(.adaptive(minimum: 84), spacing: VLSpace.s2)]

    public var body: some View {
        LazyVGrid(columns: columns, spacing: VLSpace.s2) {
            ForEach(slots, id: \.self) { slot in
                let off = unavailable.contains(slot)
                let active = slot == pick
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { pick = slot }
                    onSelect?(slot)
                } label: {
                    Text(slot)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(active ? theme.onAccent : (off ? theme.inkFaint : theme.ink))
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background(active ? theme.accent : theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(off || !isEnabled)
                .opacity(off ? 0.55 : 1)
                .accessibilityLabel(off ? "\(slot), unavailable" : slot)
                .accessibilityAddTraits(active ? [.isSelected] : [])
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
