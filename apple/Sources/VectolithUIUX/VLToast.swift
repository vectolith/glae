import SwiftUI

/// Small floating glass capsule confirming an action: leading icon plus one short line, with an
/// optional 44pt action and dismiss control.
public struct VLToast: View {
    @Environment(\.vlTheme) private var theme
    public enum Kind { case success, error, sent }
    private let text: String
    private let kind: Kind
    private let visible: Bool
    private let actionTitle: String?
    private let onAction: (() -> Void)?
    private let onDismiss: (() -> Void)?

    @FocusState private var actionFocused: Bool
    @FocusState private var dismissFocused: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @Namespace private var glass

    public init(
        _ text: String,
        kind: Kind = .success,
        visible: Bool = true,
        actionTitle: String? = nil,
        onAction: (() -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.text = text
        self.kind = kind
        self.visible = visible
        self.actionTitle = actionTitle
        self.onAction = onAction
        self.onDismiss = onDismiss
    }

    private var symbol: String {
        switch kind {
        case .success: return "checkmark.circle"
        case .error: return "xmark.circle"
        case .sent: return "arrow.up"
        }
    }

    private var tint: Color { kind == .error ? theme.danger : theme.ink }

    public var body: some View {
        if visible {
            GlassEffectContainer(spacing: VLSpace.s2) {
                VLGlassSurface(.pill, interactive: actionTitle != nil) {
                    HStack(spacing: VLSpace.s2) {
                        Image(systemName: symbol)
                            .font(.system(size: VLIcon.medium, weight: .semibold))
                            .foregroundStyle(tint)
                            .accessibilityHidden(true)
                        Text(text)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(tint)
                            .lineLimit(2)
                        if let actionTitle, let onAction {
                            Button(action: onAction) {
                                Text(actionTitle)
                                    .font(.system(size: bodySize, weight: .semibold))
                                    .foregroundStyle(tint)
                                    .underline()
                                    .padding(.horizontal, VLSpace.s2)
                                    .frame(minHeight: 44)
                                    .epsilonOverlay(focused: actionFocused, theme: theme)
                            }
                            .buttonStyle(VLToastPressStyle())
                            .focused($actionFocused)
                            .accessibilityLabel(actionTitle)
                        }
                        if let onDismiss {
                            Button(action: onDismiss) {
                                Image(systemName: "xmark")
                                    .font(.system(size: VLIcon.small, weight: .semibold))
                                    .foregroundStyle(theme.inkMuted)
                                    .frame(width: 44, height: 44)
                                    .overlay {
                                        if dismissFocused {
                                            Circle().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(4)
                                        }
                                    }
                            }
                            .buttonStyle(.plain)
                            .focused($dismissFocused)
                            .accessibilityLabel("Dismiss")
                        }
                    }
                    .padding(.leading, VLSpace.s4)
                    .padding(.trailing, onDismiss != nil || actionTitle != nil ? 2 : VLSpace.s4)
                    .frame(minHeight: 44)
                }
                .overlay { Capsule().strokeBorder(kind == .error ? theme.danger.opacity(0.5) : Color.clear, lineWidth: VLStroke.hairline) }
                .glassEffectID("toast", in: glass)
                .glassEffectTransition(.materialize)
            }
            .accessibilityElement(children: .contain)
            .accessibilityLabel(text)
            .transition(.opacity.combined(with: .scale(scale: 0.96)))
        }
    }
}

private extension View {
    @ViewBuilder
    func epsilonOverlay(focused: Bool, theme: VLTheme) -> some View {
        if focused {
            self.overlay { Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(2) }
        } else {
            self
        }
    }
}

private struct VLToastPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.65 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
