import SwiftUI

/// Two-option toggle built as a two-segment pill: a white thumb slides to the active option, with
/// optional leading icons, 44pt targets and selected traits.
public struct VLSegmentedToggle: View {
    @Environment(\.vlTheme) private var theme
    private let options: [String]
    private let icons: [VLSymbol]
    @Binding private var selection: Int
    @Namespace private var thumb
    @Environment(\.isEnabled) private var isEnabled

    public init(
        options: [String],
        selection: Binding<Int>,
        icons: [VLSymbol] = []
    ) {
        self.options = options
        self.icons = icons
        self._selection = selection
    }

    public var body: some View {
        HStack(spacing: 0) {
            ForEach(options.indices, id: \.self) { index in
                let on = index == selection
                Button {
                    withAnimation(.easeOut(duration: VLMotion.normal)) { selection = index }
                } label: {
                    HStack(spacing: 6) {
                        if index < icons.count {
                            VLIconView(icons[index], size: VLIcon.medium, tint: on ? theme.onAccent : theme.inkMuted)
                        }
                        Text(options[index])
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .lineLimit(1)
                    }
                    .foregroundStyle(on ? theme.onAccent : theme.inkMuted)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .background {
                        if on {
                            Capsule().fill(theme.accent).matchedGeometryEffect(id: "vl.segtoggle", in: thumb)
                        }
                    }
                    .contentShape(Capsule())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(options[index])
                .accessibilityAddTraits(on ? [.isButton, .isSelected] : [.isButton])
            }
        }
        .padding(3)
        .background(Capsule().fill(theme.surfaceRaised))
        .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
