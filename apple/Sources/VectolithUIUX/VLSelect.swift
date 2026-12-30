import SwiftUI

/// Single-choice select field: glass capsule showing the current value, with a menu of options.
public struct VLSelect<Item: Identifiable>: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    private let options: [Item]
    private let optionLabel: (Item) -> String
    @Binding private var selection: Item.ID?
    private let error: String?
    @Environment(\.isEnabled) private var isEnabled
    @State private var open = false
    @Namespace private var glass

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
        GlassEffectContainer(spacing: VLSpace.s2) {
            VStack(alignment: .leading, spacing: VLSpace.s1) {
                Text(label).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                Button {
                    withAnimation(VLMotion.easing) { open.toggle() }
                } label: {
                    HStack {
                        Text(current.map(optionLabel) ?? "Choose")
                            .font(.system(size: VLTypography.body))
                            .foregroundStyle(current == nil ? theme.inkMuted : theme.ink)
                        Spacer()
                        Image(systemName: open ? "chevron.up" : "chevron.down").font(.system(size: VLIcon.small))
                            .foregroundStyle(theme.inkMuted)
                    }
                    .padding(.horizontal, VLSpace.s4)
                    .frame(minHeight: 44)
                    .background {
                        VLGlassSurface(.pill, interactive: true) { Color.clear }
                            .glassEffectID("anchor", in: glass)
                    }
                    .overlay(Capsule().stroke(error != nil ? theme.danger : Color.clear, lineWidth: 1))
                }
                .buttonStyle(.plain)
                .disabled(!isEnabled)
                .opacity(isEnabled ? 1 : VLOpacity.disabled)
                .accessibilityLabel("\(label): \(current.map(optionLabel) ?? "none")")
                .accessibilityHint("Opens options")
                if let error {
                    Text(error).font(.system(size: VLTypography.caption)).foregroundStyle(theme.danger)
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
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                            }
                            .buttonStyle(.plain)
                            .accessibilityAddTraits(selection == option.id ? [.isSelected] : [])
                        }
                    }
                    .background {
                        VLGlassSurface(.surface) { Color.clear }
                            .glassEffectID("menu", in: glass)
                            .glassEffectTransition(.materialize)
                    }
                }
            }
        }
        .animation(VLMotion.easing, value: open)
    }
}
