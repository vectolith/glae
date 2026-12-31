import SwiftUI

/// Seat map: rows of seats across an aisle with taken seats disabled, the selected seat highlighted
/// and a live seat readout.
public struct VLSeatMap: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var current: String
    private let rows: Int
    private let letters: [String]
    private let aisleAfter: Int
    private let taken: [String]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        rows: Int = 8,
        letters: [String] = ["A", "B", "C", "D", "E", "F"],
        aisleAfter: Int = 3,
        taken: [String] = ["1A", "2C", "3B", "4A", "5F", "6C", "7D", "8B"],
        selected: String = "4D",
        onSelect: ((String) -> Void)? = nil
    ) {
        self.rows = rows
        self.letters = letters
        self.aisleAfter = aisleAfter
        self.taken = taken
        self.onSelect = onSelect
        self._current = State(initialValue: selected)
    }

    private func seatState(_ id: String) -> String {
        if taken.contains(id) { return "taken" }
        if current == id { return "selected" }
        return "available"
    }

    private func seat(_ id: String, letter: String) -> some View {
        let state = seatState(id)
        let isTaken = state == "taken"
        let isOn = state == "selected"
        return Button {
            current = id
            onSelect?(id)
        } label: {
            Text(letter)
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(isOn ? theme.onAccent : isTaken ? theme.inkFaint : theme.ink)
                .frame(width: 44, height: 44)
                .background(isOn ? theme.accent : theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(isOn ? theme.accent : theme.line, lineWidth: VLStroke.hairline))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled || isTaken)
        .accessibilityLabel("Seat \(id), \(state)")
        .accessibilityAddTraits(isOn ? [.isSelected] : [])
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: 4) {
                ForEach(letters.indices, id: \.self) { index in
                    if index == aisleAfter {
                        Color.clear.frame(width: 16, height: 1)
                    }
                    Text(letters[index])
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                        .frame(width: 44)
                }
            }
            .accessibilityHidden(true)
            VStack(spacing: 4) {
                ForEach(1...max(rows, 1), id: \.self) { row in
                    HStack(spacing: 4) {
                        ForEach(letters.indices, id: \.self) { index in
                            if index == aisleAfter {
                                Color.clear.frame(width: 16, height: 1)
                            }
                            seat("\(row)\(letters[index])", letter: letters[index])
                        }
                    }
                }
            }
            Text(current.isEmpty ? "Pick a seat" : "Seat \(current)")
                .font(.system(size: captionSize, weight: .semibold))
                .monospacedDigit()
                .foregroundStyle(current.isEmpty ? theme.inkMuted : theme.ink)
                .padding(.top, VLSpace.s1)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
