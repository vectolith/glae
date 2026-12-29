import SwiftUI

/// Page header: an uppercase eyebrow, a large title, an optional one-paragraph lead and optional
/// back and trailing actions with 44pt targets, plus a loading placeholder.
public struct VLPageHeader: View {
    @Environment(\.vlTheme) private var theme
    private let eyebrow: String
    private let title: String
    private let lead: String?
    private let backTitle: String
    private let onBack: (() -> Void)?
    private let actionTitle: String?
    private let enabled: Bool
    private let loading: Bool
    private let onAction: (() -> Void)?

    @FocusState private var backFocused: Bool
    @FocusState private var actionFocused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .largeTitle) private var displaySize: CGFloat = VLTypography.display
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        eyebrow: String,
        title: String,
        lead: String? = nil,
        backTitle: String = "Back",
        onBack: (() -> Void)? = nil,
        actionTitle: String? = nil,
        enabled: Bool = true,
        loading: Bool = false,
        onAction: (() -> Void)? = nil
    ) {
        self.eyebrow = eyebrow
        self.title = title
        self.lead = lead
        self.backTitle = backTitle
        self.onBack = onBack
        self.actionTitle = actionTitle
        self.enabled = enabled
        self.loading = loading
        self.onAction = onAction
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                if let onBack {
                    Button(action: onBack) {
                        HStack(spacing: 4) {
                            Image(systemName: "chevron.left")
                                .font(.system(size: VLIcon.small, weight: .semibold))
                            Text(backTitle)
                                .font(.system(size: bodySize, weight: .medium))
                        }
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                        .overlay {
                            if backFocused {
                                Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(2)
                            }
                        }
                    }
                    .buttonStyle(VLPageHeaderPressStyle())
                    .focused($backFocused)
                    .disabled(!enabled)
                    .accessibilityLabel(backTitle)
                }
                Spacer(minLength: 0)
                if let actionTitle, let onAction {
                    Button(action: onAction) {
                        Text(actionTitle)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(theme.ink.opacity(0.08), in: Capsule())
                            .overlay {
                                Capsule().strokeBorder(
                                    actionFocused ? theme.accent : theme.line,
                                    lineWidth: actionFocused ? VLFocus.width : VLStroke.hairline
                                )
                            }
                    }
                    .buttonStyle(VLPageHeaderPressStyle())
                    .focused($actionFocused)
                    .disabled(!enabled || loading)
                    .accessibilityLabel(actionTitle)
                }
            }
            if loading {
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    Capsule().fill(theme.line).frame(width: 72, height: 10)
                    Capsule().fill(theme.line).frame(width: 190, height: 24)
                    Capsule().fill(theme.line).frame(maxWidth: 280, minHeight: 12, maxHeight: 12)
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel("Loading")
            } else {
                VStack(alignment: .leading, spacing: VLSpace.s3) {
                    if !eyebrow.isEmpty {
                        Text(eyebrow.uppercased())
                            .font(.system(size: captionSize, weight: .semibold))
                            .tracking(1.6)
                            .foregroundStyle(theme.inkMuted)
                    }
                    Text(title)
                        .font(.system(size: displaySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .fixedSize(horizontal: false, vertical: true)
                        .accessibilityAddTraits(.isHeader)
                    if let lead {
                        Text(lead)
                            .font(.system(size: bodySize))
                            .foregroundStyle(theme.inkBody)
                            .fixedSize(horizontal: false, vertical: true)
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
    }
}

private struct VLPageHeaderPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.65 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
