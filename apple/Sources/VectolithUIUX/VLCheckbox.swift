import SwiftUI

/// Square glass box that fills white with a check mark when on, with a label beside it.
public struct VLCheckbox: View {
    private let label: String?
    @Binding private var isOn: Bool
    @Environment(\.isEnabled) private var isEnabled

    public init(_ label: String? = nil, isOn: Binding<Bool>) {
        self.label = label
        self._isOn = isOn
    }

    public var body: some View {
        Button { isOn.toggle() } label: {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .fill(isOn ? VLColor.white : Color.clear)
                        .frame(width: 20, height: 20)
                        .overlay {
                            RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                .strokeBorder(isOn ? Color.clear : VLColor.line, lineWidth: 1)
                        }
                    if isOn {
                        Image(systemName: "checkmark")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundStyle(VLColor.black)
                    }
                }
                if let label {
                    Text(label).font(.system(size: VLTypography.body)).foregroundStyle(VLColor.white)
                }
                Spacer(minLength: 0)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .animation(.easeOut(duration: VLMotion.fast), value: isOn)
    }
}
