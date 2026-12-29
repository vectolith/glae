import SwiftUI

/// Pill track of options with one active segment filled white.
public struct VLSegmentedControl: View {
    private let items: [String]
    @Binding private var selection: Int
    @Namespace private var namespace

    public init(items: [String], selection: Binding<Int>) {
        self.items = items
        self._selection = selection
    }

    public var body: some View {
        HStack(spacing: 2) {
            ForEach(items.indices, id: \.self) { index in
                Button {
                    withAnimation(.easeOut(duration: VLMotion.normal)) { selection = index }
                } label: {
                    Text(items[index])
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(selection == index ? VLColor.black : VLColor.mute)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 7)
                        .background {
                            if selection == index {
                                Capsule().fill(VLColor.white).matchedGeometryEffect(id: "vl.segment", in: namespace)
                            }
                        }
                }
                .buttonStyle(.plain)
            }
        }
        .padding(3)
        .background { Capsule().fill(VLColor.surface2) }
        .overlay { Capsule().strokeBorder(VLColor.line, lineWidth: 1) }
    }
}
