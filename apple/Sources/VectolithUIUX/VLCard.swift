import SwiftUI

/// Content card on the black canvas: hairline border or the Liquid Glass surface.
/// Interactive cards carry pressed, focused, selected and disabled states; loading shows a spinner.
public struct VLCard<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let glass: Bool
    private let selected: Bool
    private let enabled: Bool
    private let loading: Bool
    private let onTap: (() -> Void)?
    private let content: Content

    @FocusState private var focused: Bool

    public init(
        glass: Bool = false,
        selected: Bool = false,
        enabled: Bool = true,
        loading: Bool = false,
        onTap: (() -> Void)? = nil,
        @ViewBuilder content: () -> Content
    ) {
        self.glass = glass
        self.selected = selected
        self.enabled = enabled
        self.loading = loading
        self.onTap = onTap
        self.content = content()
    }

    public var body: some View {
        Group {
            if let onTap {
                Button { onTap() } label: { surface }
                    .buttonStyle(VLCardPressStyle())
                    .focused($focused)
                    .disabled(!enabled || loading)
                    .accessibilityValue(loading ? "Loading" : (selected ? "Selected" : ""))
                    .accessibilityAddTraits(selected ? [.isButton, .isSelected] : .isButton)
            } else {
                surface
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .animation(.easeOut(duration: VLMotion.fast), value: selected)
    }

    @ViewBuilder
    private var surface: some View {
        let surfaceBody = content
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
            .overlay {
                if loading {
                    ZStack {
                        theme.surface.opacity(glass ? 0.55 : 0.7)
                        ProgressView().tint(theme.ink).accessibilityLabel("Loading")
                    }
                    .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
                }
            }
        if glass {
            VLGlassSurface(.surface, interactive: onTap != nil) { surfaceBody }
                .overlay {
                    RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                        .strokeBorder(borderColor, lineWidth: focused ? VLFocus.width : (selected ? VLStroke.underline : 0))
                        .padding(focused ? -VLFocus.offset : 0)
                }
        } else {
            surfaceBody
                .background(theme.surface)
                .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
                .overlay {
                    RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                        .strokeBorder(focused ? theme.accent : (selected ? theme.accent : theme.line), lineWidth: focused ? VLFocus.width : (selected ? VLStroke.underline : VLStroke.hairline))
                }
        }
    }

    private var borderColor: Color {
        if focused { return theme.ink }
        return selected ? theme.lineStrong : theme.line
    }
}

private struct VLCardPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.985 : 1)
            .opacity(configuration.isPressed ? 0.9 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
