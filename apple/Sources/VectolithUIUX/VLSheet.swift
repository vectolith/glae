import SwiftUI

/// Liquid Glass bottom sheet over a scrim, with a grabber, a title row, a 44pt close control and
/// modal accessibility.
public struct VLSheet<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var isPresented: Bool
    private let title: String
    private let showClose: Bool
    private let content: Content

    @FocusState private var closeFocused: Bool
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @Namespace private var glass

    public init(title: String, isPresented: Binding<Bool>, showClose: Bool = true, @ViewBuilder content: () -> Content) {
        self.title = title
        self._isPresented = isPresented
        self.showClose = showClose
        self.content = content()
    }

    private func dismiss() {
        withAnimation(.timingCurve(0.2, 0, 0, 1, duration: VLMotion.normal)) {
            isPresented = false
        }
    }

    public var body: some View {
        ZStack(alignment: .bottom) {
            if isPresented {
                theme.scrim.opacity(VLOpacity.scrim)
                    .ignoresSafeArea()
                    .onTapGesture(perform: dismiss)
                    .accessibilityLabel("Close \(title)")
                    .accessibilityAddTraits(.isButton)
                    .accessibilityAction { dismiss() }
                    .transition(.opacity)
                    .zIndex(Double(VLZ.sheetScrim))

                GlassEffectContainer(spacing: VLSpace.s2) {
                    VLGlassSurface(.surface) {
                        VStack(spacing: VLSpace.s3) {
                            Capsule()
                                .fill(theme.inkMuted)
                                .frame(width: 36, height: 4)
                                .padding(.top, VLSpace.s2)
                                .accessibilityHidden(true)
                            HStack(spacing: VLSpace.s2) {
                                Text(title)
                                    .font(.system(size: titleSize, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                    .accessibilityAddTraits(.isHeader)
                                Spacer()
                                if showClose {
                                    Button(action: dismiss) {
                                        Image(systemName: "xmark")
                                            .font(.system(size: VLIcon.medium, weight: .semibold))
                                            .foregroundStyle(theme.inkMuted)
                                            .frame(width: 44, height: 44)
                                            .overlay {
                                                if closeFocused {
                                                    Circle().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(4)
                                                }
                                            }
                                    }
                                    .buttonStyle(.plain)
                                    .focused($closeFocused)
                                    .accessibilityLabel("Close")
                                    .accessibilityHint("Closes the sheet")
                                }
                            }
                            content
                        }
                        .padding(.horizontal, VLSpace.s4)
                        .padding(.bottom, VLSpace.s6)
                    }
                    .glassEffectID("sheet", in: glass)
                    .glassEffectTransition(.materialize)
                }
                .transition(.move(edge: .bottom))
                .zIndex(Double(VLZ.sheet))
                .accessibilityElement(children: .contain)
                .accessibilityAddTraits(.isModal)
                .accessibilityAction(.escape, dismiss)
            }
        }
        .animation(.timingCurve(0.2, 0, 0, 1, duration: VLMotion.normal), value: isPresented)
    }
}
