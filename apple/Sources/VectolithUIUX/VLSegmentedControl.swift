import SwiftUI

/// Pill track of options with one active segment filled white, 44pt targets and selected traits.
public struct VLSegmentedControl: View {
    private let items: [String]
    @Binding private var selection: Int
    @Namespace private var namespace
    @Environment(\.isEnabled) private var isEnabled

    public init(items: [String], selection: Binding<Int>) {
        self.items = items
        self._selection = selection
    }

    public var body: some View {
        HStack(spacing: 2) {
            ForEach(items.indices, id: \.self) { index in
                let on = selection == index
                Button {
                    withAnimation(.easeOut(duration: VLMotion.normal)) { selection = index }
                } label: {
                    Text(items[index])
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(on ? VLColor.black : VLColor.mute)
                        .lineLimit(1)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background {
                            if on {
                                Capsule().fill(VLColor.white).matchedGeometryEffect(id: "vl.segment", in: namespace)
                            }
                        }
                }
                .buttonStyle(.plain)
                .accessibilityLabel(items[index])
                .accessibilityAddTraits(on ? [.isButton, .isSelected] : [.isButton])
            }
        }
        .padding(3)
        .background { Capsule().fill(VLColor.surface2) }
        .overlay { Capsule().strokeBorder(VLColor.line, lineWidth: 1) }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
