import SwiftUI

/// Radio option: a ring that fills white with a centered dot when selected.
public struct VLRadio: View {
    private let label: String
    private let selected: Bool
    private let action: () -> Void

    public init(_ label: String, selected: Bool, action: @escaping () -> Void) {
        self.label = label
        self.selected = selected
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    Circle()
                        .strokeBorder(selected ? VLColor.white : VLColor.line, lineWidth: selected ? 2 : 1)
                        .frame(width: 20, height: 20)
                    if selected {
                        Circle().fill(VLColor.white).frame(width: 10, height: 10)
                    }
                }
                Text(label)
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(selected ? VLColor.white : VLColor.body)
                Spacer(minLength: 0)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .animation(.easeOut(duration: VLMotion.fast), value: selected)
    }
}
