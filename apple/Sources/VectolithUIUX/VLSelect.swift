import SwiftUI

/// Single-choice select field: glass capsule showing the current value, with a menu of options.
public struct VLSelect: View {
    @Environment(\.vlTheme) private var theme
    private let label: String
    private let options: [String]
    private let selectedIndex: Int?
    private let onSelect: (Int) -> Void
    private let error: String?
    private let enabled: Bool
    @Environment(\.isEnabled) private var isEnabled
    @State private var open = false
    @Namespace private var glass

    public init(
        label: String,
        options: [String],
        selectedIndex: Int? = nil,
        onSelect: @escaping (Int) -> Void,
        error: String? = nil,
        enabled: Bool = true
    ) {
        self.label = label
        self.options = options
        self.selectedIndex = selectedIndex
        self.onSelect = onSelect
        self.error = error
        self.enabled = enabled
    }

    private var currentLabel: String? {
        guard let selectedIndex, options.indices.contains(selectedIndex) else { return nil }
        return options[selectedIndex]
    }
    private var isActive: Bool { isEnabled && enabled }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s2) {
            VStack(alignment: .leading, spacing: VLSpace.s1) {
                Text(label).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                Button {
                    withAnimation(VLMotion.easing) { open.toggle() }
                } label: {
                    HStack {
                        Text(currentLabel ?? "Choose")
                            .font(.system(size: VLTypography.body))
                            .foregroundStyle(currentLabel == nil ? theme.inkMuted : theme.ink)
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
                .disabled(!isActive)
                .opacity(isActive ? 1 : VLOpacity.disabled)
                .accessibilityLabel("\(label): \(currentLabel ?? "none")")
                .accessibilityHint("Opens options")
                if let error {
                    Text(error).font(.system(size: VLTypography.caption)).foregroundStyle(theme.danger)
                }
                if open {
                    VStack(spacing: 0) {
                        ForEach(options.indices, id: \.self) { index in
                            Button {
                                onSelect(index)
                                withAnimation(VLMotion.easing) { open = false }
                            } label: {
                                HStack {
                                    Text(options[index]).font(.system(size: VLTypography.caption))
                                    Spacer()
                                    if selectedIndex == index { Image(systemName: "checkmark") }
                                }
                                .foregroundStyle(theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                            }
                            .buttonStyle(.plain)
                            .accessibilityAddTraits(selectedIndex == index ? [.isSelected] : [])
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
