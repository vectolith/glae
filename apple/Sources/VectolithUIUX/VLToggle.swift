import SwiftUI

/// On/off switch in the black and white palette: a glass track with a sliding white knob.
public struct VLToggle: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    @Binding private var isOn: Bool
    @Environment(\.isEnabled) private var isEnabled

    public init(_ label: String, isOn: Binding<Bool>) {
        self.label = label
        self._isOn = isOn
    }

    public var body: some View {
        Button {
            withAnimation(VLMotion.easing) { isOn.toggle() }
        } label: {
            HStack(spacing: VLSpace.s3) {
                Text(label)
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(theme.ink)
                    .multilineTextAlignment(.leading)
                Spacer(minLength: VLSpace.s2)
                ZStack(alignment: isOn ? .trailing : .leading) {
                    Capsule()
                        .fill(isOn ? theme.accent : theme.surfaceRaised)
                        .overlay(Capsule().strokeBorder(isOn ? Color.clear : theme.line, lineWidth: 1))
                        .frame(width: 52, height: 32)
                    Circle()
                        .fill(isOn ? theme.canvas : theme.inkMuted)
                        .frame(width: 26, height: 26)
                        .shadow(color: theme.glassShadow.opacity(0.25), radius: 2, y: 1)
                        .padding(3)
                }
            }
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label)
        .accessibilityValue(isOn ? "On" : "Off")
        .accessibilityAddTraits(.isButton)
        .accessibilityAddTraits(isOn ? .isSelected : [])
        .accessibilityAction { isOn.toggle() }
    }
}
