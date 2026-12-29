import SwiftUI

/// Inline glass notice across the width: icon, title, one line of body text, an optional action
/// with a loading state and a 44pt dismiss control.
public struct VLBanner: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let message: String?
    private let systemImage: String
    private let warning: Bool
    private let success: Bool
    private let actionTitle: String?
    private let actionLoading: Bool
    private let enabled: Bool
    private let onAction: (() -> Void)?
    private let onDismiss: (() -> Void)?

    @FocusState private var actionFocused: Bool
    @FocusState private var dismissFocused: Bool
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ title: String,
        message: String? = nil,
        systemImage: String = "info.circle",
        warning: Bool = false,
        actionTitle: String? = nil,
        onAction: (() -> Void)? = nil,
        onDismiss: (() -> Void)? = nil,
        success: Bool = false,
        actionLoading: Bool = false,
        enabled: Bool = true
    ) {
        self.title = title
        self.message = message
        self.systemImage = systemImage
        self.warning = warning
        self.success = success
        self.actionTitle = actionTitle
        self.actionLoading = actionLoading
        self.enabled = enabled
        self.onAction = onAction
        self.onDismiss = onDismiss
    }

    private var symbol: String {
        if systemImage != "info.circle" { return systemImage }
        if success { return "checkmark.circle" }
        return warning ? "exclamationmark.triangle" : "info.circle"
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(alignment: .top, spacing: 10) {
                Image(systemName: symbol)
                    .font(.system(size: VLIcon.medium, weight: .medium))
                    .foregroundStyle(warning ? theme.danger : theme.ink)
                    .accessibilityHidden(true)

                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .fixedSize(horizontal: false, vertical: true)
                    if let message {
                        Text(message)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                            .fixedSize(horizontal: false, vertical: true)
                    }
                }
                .accessibilityElement(children: .combine)
                .accessibilityLabel(message.map { "\(title). \($0)" } ?? title)

                Spacer(minLength: VLSpace.s2)

                if let actionTitle, let onAction {
                    Button {
                        if !actionLoading { onAction() }
                    } label: {
                        HStack(spacing: 4) {
                            if actionLoading {
                                ProgressView()
                                    .scaleEffect(0.7)
                                    .tint(theme.ink)
                                    .accessibilityHidden(true)
                            }
                            Text(actionTitle)
                                .font(.system(size: captionSize, weight: .semibold))
                                .lineLimit(1)
                        }
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, 12)
                        .frame(minHeight: 44)
                        .background(theme.ink.opacity(0.10), in: Capsule())
                        .overlay {
                            Capsule().strokeBorder(
                                actionFocused ? theme.accent : theme.line,
                                lineWidth: actionFocused ? VLFocus.width : VLStroke.hairline
                            )
                        }
                    }
                    .buttonStyle(VLBannerPressStyle())
                    .focused($actionFocused)
                    .disabled(!enabled || actionLoading)
                    .opacity(enabled ? 1 : VLOpacity.disabled)
                    .accessibilityLabel(actionTitle)
                    .accessibilityValue(actionLoading ? "Loading" : "")
                    .accessibilityHint("Banner action")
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
                    .accessibilityHint("Dismisses the banner")
                }
            }
            .padding(.vertical, 4)
            .padding(.horizontal, VLSpace.s3)
            .padding(.leading, 4)
        }
        .accessibilityElement(children: .contain)
    }
}

private struct VLBannerPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .opacity(configuration.isPressed ? 0.85 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
