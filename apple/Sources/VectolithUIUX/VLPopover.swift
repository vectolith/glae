import SwiftUI

/// Small Liquid Glass bubble with an arrow, one line of text and an optional 44pt action;
/// opens and closes with the shared motion tokens.
public struct VLPopover: View {
    @Environment(\.vlTheme) private var theme
    private let text: String
    private let actionTitle: String?
    private let onAction: (() -> Void)?
    private let arrowUp: Bool
    private let isPresented: Bool
    private let enabled: Bool

    @FocusState private var actionFocused: Bool
    @Namespace private var glass
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        _ text: String,
        actionTitle: String? = nil,
        onAction: (() -> Void)? = nil,
        arrowUp: Bool = true,
        isPresented: Bool = true,
        enabled: Bool = true
    ) {
        self.text = text
        self.actionTitle = actionTitle
        self.onAction = onAction
        self.arrowUp = arrowUp
        self.isPresented = isPresented
        self.enabled = enabled
    }

    public var body: some View {
        if isPresented {
            VStack(alignment: .leading, spacing: 0) {
                if arrowUp { arrow }
                GlassEffectContainer(spacing: VLSpace.s2) {
                    VLGlassSurface(.surface) {
                        VStack(alignment: .leading, spacing: VLSpace.s2) {
                            Text(text)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.ink)
                                .fixedSize(horizontal: false, vertical: true)
                            if let actionTitle, let onAction {
                                Button {
                                    if enabled { onAction() }
                                } label: {
                                    Text(actionTitle)
                                        .font(.system(size: bodySize, weight: .semibold))
                                        .foregroundStyle(theme.ink)
                                        .padding(.horizontal, VLSpace.s3)
                                        .frame(minHeight: 44)
                                        .frame(minWidth: 44)
                                        .background(theme.ink.opacity(0.08), in: Capsule())
                                        .overlay {
                                            Capsule().strokeBorder(
                                                actionFocused ? theme.accent : theme.line,
                                                lineWidth: actionFocused ? VLFocus.width : VLStroke.hairline
                                            )
                                        }
                                }
                                .buttonStyle(VLPopoverPressStyle())
                                .focused($actionFocused)
                                .disabled(!enabled)
                                .opacity(enabled ? 1 : VLOpacity.disabled)
                                .accessibilityLabel(actionTitle)
                            }
                        }
                        .padding(VLSpace.s3)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .glassEffectID("popover", in: glass)
                    .glassEffectTransition(.materialize)
                }
                if !arrowUp { arrow }
            }
            .frame(maxWidth: 220, alignment: .leading)
            .accessibilityElement(children: .contain)
            .accessibilityLabel(text)
            .transition(.opacity.combined(with: .scale(scale: 0.96, anchor: arrowUp ? .top : .bottom)))
        }
    }

    private var arrow: some View {
        VLTriangle()
            .fill(theme.glassFillTop)
            .frame(width: 14, height: 7)
            .padding(.leading, VLSpace.s6)
            .rotationEffect(arrowUp ? .degrees(0) : .degrees(180))
            .accessibilityHidden(true)
    }
}

struct VLTriangle: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.midX, y: rect.minY))
        path.addLine(to: CGPoint(x: rect.maxX, y: rect.maxY))
        path.addLine(to: CGPoint(x: rect.minX, y: rect.maxY))
        path.closeSubpath()
        return path
    }
}

private struct VLPopoverPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
