import SwiftUI

/// Radio option: a ring that fills white with a centered dot when selected, on a 44pt row.
public struct VLRadio: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    private let selected: Bool
    private let onSelect: () -> Void
    @Environment(\.isEnabled) private var isEnabled

    public init(label: String, selected: Bool, onSelect: @escaping () -> Void) {
        self.label = label
        self.selected = selected
        self.onSelect = onSelect
    }

    public var body: some View {
        Button(action: onSelect) {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    Circle()
                        .strokeBorder(selected ? theme.accent : theme.lineStrong, lineWidth: selected ? 2 : 1)
                        .frame(width: 22, height: 22)
                    if selected {
                        Circle().fill(theme.accent).frame(width: 10, height: 10)
                    }
                }
                Text(label)
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(selected ? theme.ink : theme.inkBody)
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .animation(.easeOut(duration: VLMotion.fast), value: selected)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label)
        .accessibilityAddTraits(selected ? [.isButton, .isSelected] : [.isButton])
    }
}
