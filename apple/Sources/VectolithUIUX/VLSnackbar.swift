import SwiftUI

/// Bottom action bar: a Liquid Glass surface holding a short message, an optional action and a dismiss control.
public struct VLSnackbar: View {
    @Environment(\.vlTheme) private var theme
    public enum State { case hidden, visible, dismissed }
    private let message: String
    private let actionTitle: String?
    private let state: State
    private let onAction: (() -> Void)?
    private let onDismiss: (() -> Void)?
    @Namespace private var glass

    public init(
        _ message: String,
        actionTitle: String? = nil,
        state: State = .visible,
        onAction: (() -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.message = message
        self.actionTitle = actionTitle
        self.state = state
        self.onAction = onAction
        self.onDismiss = onDismiss
    }

    public var body: some View {
        if state == .visible {
            GlassEffectContainer(spacing: VLSpace.s2) {
                VLGlassSurface(.surface) {
                    HStack(spacing: VLSpace.s3) {
                        Text(message)
                            .font(.system(size: VLTypography.body))
                            .foregroundStyle(theme.ink)
                            .lineLimit(2)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        if let actionTitle {
                            Button(actionTitle) { onAction?() }
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(theme.onAccent)
                                .padding(.horizontal, VLSpace.s4)
                                .frame(minHeight: 44)
                                .background(theme.accent, in: Capsule())
                                .buttonStyle(.plain)
                                .accessibilityLabel(actionTitle)
                        }
                        if let onDismiss {
                            Button { onDismiss() } label: {
                                Image(systemName: "xmark")
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundStyle(theme.inkMuted)
                                    .frame(width: 44, height: 44)
                                    .contentShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                            .accessibilityLabel("Dismiss")
                        }
                    }
                    .padding(.horizontal, VLSpace.s4)
                    .padding(.vertical, VLSpace.s2)
                    .frame(minHeight: 56)
                }
                .glassEffectID("snackbar", in: glass)
                .glassEffectTransition(.materialize)
            }
            .transition(.move(edge: .bottom).combined(with: .opacity))
            .accessibilityElement(children: .contain)
        }
    }
}
