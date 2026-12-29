import SwiftUI

/// Square box that fills white with a check mark when on, with a 44pt row and accessibility state.
public struct VLCheckbox: View {
    @Environment(\.vlTheme) private var theme
    private let label: String?
    @Binding private var isOn: Bool
    @Environment(\.isEnabled) private var isEnabled

    public init(_ label: String? = nil, isOn: Binding<Bool>) {
        self.label = label
        self._isOn = isOn
    }

    public var body: some View {
        Button {
            withAnimation(.easeOut(duration: VLMotion.fast)) { isOn.toggle() }
        } label: {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .fill(isOn ? theme.accent : Color.clear)
                        .frame(width: 22, height: 22)
                        .overlay {
                            RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                .strokeBorder(isOn ? Color.clear : theme.lineStrong, lineWidth: 1)
                        }
                    if isOn {
                        Image(systemName: "checkmark")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundStyle(theme.onAccent)
                    }
                }
                if let label {
                    Text(label).font(.system(size: VLTypography.body)).foregroundStyle(theme.ink)
                }
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label ?? "Checkbox")
        .accessibilityValue(isOn ? "Checked" : "Unchecked")
        .accessibilityAddTraits(isOn ? [.isButton, .isSelected] : [.isButton])
        .accessibilityAction { isOn.toggle() }
    }
}
