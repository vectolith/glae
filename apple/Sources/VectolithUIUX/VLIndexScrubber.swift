import SwiftUI

/// Alphabetical index scrubber: a column of letter targets with the active letter shown in a bubble
/// and the selected letter filled in the accent.
public struct VLIndexScrubber: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var current: String
    private let letters: [String]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        letters: [String] = ["A", "F", "K", "M", "S", "T"],
        active: String = "M",
        onSelect: ((String) -> Void)? = nil
    ) {
        self.letters = letters
        self.onSelect = onSelect
        self._current = State(initialValue: active)
    }

    public var body: some View {
        HStack(alignment: .top, spacing: VLSpace.s4) {
            Text(current.isEmpty ? "–" : current)
                .font(.system(size: titleSize, weight: .semibold))
                .foregroundStyle(theme.ink)
                .frame(width: 56, height: 56)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                .accessibilityLabel("Section \(current)")
            VStack(spacing: 0) {
                ForEach(letters, id: \.self) { letter in
                    let isOn = current == letter
                    Button {
                        current = letter
                        onSelect?(letter)
                    } label: {
                        Text(letter)
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(isOn ? theme.onAccent : theme.inkMuted)
                            .frame(width: 44, height: 44)
                            .background(isOn ? theme.accent : theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous))
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Jump to \(letter)")
                    .accessibilityAddTraits(isOn ? [.isSelected] : [])
                }
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
