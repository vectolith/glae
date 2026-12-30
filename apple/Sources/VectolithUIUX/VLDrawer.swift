import SwiftUI

/// Side drawer over a scrim: glass panel sliding in from the leading or trailing edge with a
/// title, a 44pt close control and modal accessibility.
public struct VLDrawer<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    public enum Side { case left, right }

    private let title: String
    private let open: Bool
    private let side: Side
    private let onClose: () -> Void
    private let content: Content

    @FocusState private var closeFocused: Bool
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @Namespace private var glass

    public init(
        title: String,
        open: Bool,
        side: Side = .left,
        onClose: @escaping () -> Void,
        @ViewBuilder content: () -> Content
    ) {
        self.title = title
        self.open = open
        self.side = side
        self.onClose = onClose
        self.content = content()
    }

    private var alignment: Alignment { side == .left ? .leading : .trailing }
    private var edge: Edge { side == .left ? .leading : .trailing }

    public var body: some View {
        ZStack(alignment: alignment) {
            if open {
                theme.scrim.opacity(VLOpacity.scrim)
                    .ignoresSafeArea()
                    .contentShape(Rectangle())
                    .onTapGesture(perform: onClose)
                    .accessibilityLabel("Close \(title)")
                    .accessibilityAddTraits(.isButton)
                    .accessibilityAction { onClose() }
                    .transition(.opacity)
                    .zIndex(Double(VLZ.sheetScrim))

                GlassEffectContainer(spacing: VLSpace.s2) {
                    VLGlassSurface(.surface) {
                        VStack(alignment: .leading, spacing: VLSpace.s3) {
                            HStack {
                                Text(title)
                                    .font(.system(size: titleSize, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                    .accessibilityAddTraits(.isHeader)
                                Spacer()
                                Button(action: onClose) {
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
                                .accessibilityHint("Closes the drawer")
                            }
                            content
                            Spacer(minLength: 0)
                        }
                        .padding(VLSpace.s4)
                        .frame(maxWidth: 320, maxHeight: .infinity, alignment: .topLeading)
                    }
                    .overlay(alignment: side == .left ? .trailing : .leading) {
                        theme.line.frame(width: VLStroke.hairline)
                    }
                    .glassEffectID("drawer", in: glass)
                }
                .transition(.move(edge: edge))
                .zIndex(Double(VLZ.sheet))
                .accessibilityElement(children: .contain)
                .accessibilityAddTraits(.isModal)
                .accessibilityAction(.escape, onClose)
            }
        }
        .animation(.timingCurve(0.2, 0, 0, 1, duration: VLMotion.normal), value: open)
    }
}
