import SwiftUI

/// Single-choice select field: glass capsule showing the current value, with a menu of options.
public struct VLSelect<Item: Identifiable>: View {
    private let label: String
    private let options: [Item]
    private let optionLabel: (Item) -> String
    @Binding private var selection: Item.ID?
    private let error: String?
    @Environment(\.isEnabled) private var isEnabled
    @State private var open = false

    public init(_ label: String, options: [Item], selection: Binding<Item.ID?>, error: String? = nil,
                optionLabel: @escaping (Item) -> String) {
        self.label = label
        self.options = options
        self._selection = selection
        self.error = error
        self.optionLabel = optionLabel
    }

    private var current: Item? { options.first { $0.id == selection } }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            Text(label).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.mute)
            Button {
                withAnimation(VLMotion.easing) { open.toggle() }
            } label: {
                HStack {
                    Text(current.map(optionLabel) ?? "Choose")
                        .font(.system(size: VLTypography.body))
                        .foregroundStyle(current == nil ? VLColor.mute : VLColor.white)
                    Spacer()
                    Image(systemName: open ? "chevron.up" : "chevron.down").font(.system(size: VLIcon.small))
                        .foregroundStyle(VLColor.mute)
                }
                .padding(.horizontal, VLSpace.s4)
                .frame(minHeight: 44)
                .background { VLGlassSurface(.pill) { Color.clear } }
                .overlay(Capsule().stroke(error != nil ? VLColor.danger : Color.clear, lineWidth: 1))
            }
            .buttonStyle(.plain)
            .disabled(!isEnabled)
            .opacity(isEnabled ? 1 : VLOpacity.disabled)
            .accessibilityLabel("\(label): \(current.map(optionLabel) ?? "none")")
            .accessibilityHint("Opens options")
            if let error {
                Text(error).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.danger)
            }
            if open {
                VStack(spacing: 0) {
                    ForEach(options) { option in
                        Button {
                            selection = option.id
                            withAnimation(VLMotion.easing) { open = false }
                        } label: {
                            HStack {
                                Text(optionLabel(option)).font(.system(size: VLTypography.caption))
                                Spacer()
                                if selection == option.id { Image(systemName: "checkmark") }
                            }
                            .foregroundStyle(VLColor.white)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                        }
                        .buttonStyle(.plain)
                        .accessibilityAddTraits(selection == option.id ? [.isSelected] : [])
                    }
                }
                .background { VLGlassSurface(.surface) { Color.clear } }
            }
        }
        .animation(VLMotion.easing, value: open)
    }
}
