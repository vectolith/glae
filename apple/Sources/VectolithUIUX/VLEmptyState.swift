import SwiftUI

/// Empty list state: a reason icon, one muted line and one 44pt glass button that carries its own
/// icon, with pressed, focused, loading and disabled states.
public struct VLEmptyState: View {
    @Environment(\.vlTheme) private var theme
    public enum Reason { case noResults, noItems, noActivity, allClear }
    public enum Action { case explore, create }

    private let reason: Reason
    private let message: String
    private let actionTitle: String?
    private let action: Action
    private let loading: Bool
    private let enabled: Bool
    private let onAction: (() -> Void)?

    @FocusState private var actionFocused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        reason: Reason,
        message: String,
        actionTitle: String? = nil,
        action: Action = .explore,
        onAction: (() -> Void)? = nil,
        loading: Bool = false,
        enabled: Bool = true
    ) {
        self.reason = reason
        self.message = message
        self.actionTitle = actionTitle
        self.action = action
        self.onAction = onAction
        self.loading = loading
        self.enabled = enabled
    }

    private var symbol: String {
        switch reason {
        case .noResults: return "magnifyingglass"
        case .noItems: return "shippingbox"
        case .noActivity: return "clock"
        case .allClear: return "tray"
        }
    }

    private var actionSymbol: String { action == .create ? "plus" : "safari" }

    public var body: some View {
        VStack(spacing: VLSpace.s3) {
            Image(systemName: symbol)
                .font(.system(size: VLIcon.xlarge, weight: .regular))
                .foregroundStyle(theme.inkMuted)
                .accessibilityHidden(true)
            Text(message)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
            if let actionTitle, let onAction {
                Button {
                    if !loading { onAction() }
                } label: {
                    VLGlassSurface(.pill, interactive: true) {
                        HStack(spacing: 6) {
                            if loading {
                                ProgressView()
                                    .scaleEffect(0.7)
                                    .tint(theme.ink)
                                    .accessibilityHidden(true)
                            } else {
                                Image(systemName: actionSymbol)
                                    .font(.system(size: VLIcon.small, weight: .semibold))
                            }
                            Text(actionTitle)
                                .font(.system(size: bodySize, weight: .semibold))
                        }
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, 18)
                        .frame(minHeight: 44)
                        .frame(minWidth: 44)
                    }
                    .overlay {
                        if actionFocused {
                            Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-VLFocus.offset)
                        }
                    }
                }
                .buttonStyle(VLEmptyStatePressStyle())
                .focused($actionFocused)
                .disabled(!enabled || loading)
                .opacity(enabled ? 1 : VLOpacity.disabled)
                .accessibilityLabel(actionTitle)
                .accessibilityValue(loading ? "Loading" : "")
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, VLSpace.s6)
        .accessibilityElement(children: .contain)
        .accessibilityLabel(message)
    }
}

private struct VLEmptyStatePressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .opacity(configuration.isPressed ? 0.85 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
