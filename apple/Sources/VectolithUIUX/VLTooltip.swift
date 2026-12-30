import SwiftUI

/// Small arrow bubble naming a control; shows on long-press or focus and dismisses on tap-away.
public struct VLTooltip<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let text: String
    private let content: Content
    @State private var showing = false
    @Namespace private var glass

    public init(_ text: String, @ViewBuilder content: () -> Content) {
        self.text = text
        self.content = content()
    }

    public var body: some View {
        content
            .onLongPressGesture(minimumDuration: 0.3) {
                withAnimation(VLMotion.fast) { showing = true }
            }
            .overlay(alignment: .bottom) {
                if showing {
                    GlassEffectContainer(spacing: VLSpace.s1) {
                        VStack(spacing: -1) {
                            VLGlassSurface(.surface, radius: VLRadius.medium) {
                                Text(text)
                                    .font(.system(size: VLTypography.caption))
                                    .foregroundStyle(theme.ink)
                                    .padding(.horizontal, VLSpace.s3)
                                    .padding(.vertical, VLSpace.s2)
                            }
                            .glassEffectID("tooltip", in: glass)
                            .glassEffectTransition(.materialize)
                            .accessibilityLabel(text)
                            Image(systemName: "arrowtriangle.down.fill")
                                .font(.system(size: 8))
                                .foregroundStyle(theme.glassFillTop)
                        }
                        .offset(y: 44)
                        .transition(.opacity)
                        .onTapGesture { withAnimation(VLMotion.fast) { showing = false } }
                    }
                }
            }
            .accessibilityHint("Long-press for \(text)")
    }
}
