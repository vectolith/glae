import SwiftUI

/// Uppercase caption above a group of rows, with an optional trailing 44pt action and a hairline
/// under it; carries header semantics.
public struct VLSectionHeader: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let actionTitle: String?
    private let actionEnabled: Bool
    private let onAction: (() -> Void)?

    @FocusState private var actionFocused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(_ title: String, actionTitle: String? = nil, actionEnabled: Bool = true, onAction: (() -> Void)? = nil) {
        self.title = title
        self.actionTitle = actionTitle
        self.actionEnabled = actionEnabled
        self.onAction = onAction
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s1) {
            HStack {
                Text(title.uppercased())
                    .font(.system(size: captionSize, weight: .semibold))
                    .tracking(1.2)
                    .foregroundStyle(theme.inkMuted)
                    .accessibilityAddTraits(.isHeader)
                Spacer(minLength: VLSpace.s2)
                if let actionTitle, let onAction {
                    Button(action: onAction) {
                        Text(actionTitle)
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(actionEnabled ? theme.ink : theme.inkMuted)
                            .padding(.horizontal, VLSpace.s2)
                            .frame(minHeight: 44)
                            .frame(minWidth: 44)
                            .overlay {
                                if actionFocused {
                                    Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(2)
                                }
                            }
                    }
                    .buttonStyle(VLSectionHeaderPressStyle())
                    .focused($actionFocused)
                    .disabled(!actionEnabled)
                    .opacity(actionEnabled ? 1 : VLOpacity.disabled)
                    .accessibilityLabel(actionTitle)
                    .accessibilityHint("Section action for \(title)")
                }
            }
            .padding(.bottom, -10)
            Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
        }
        .padding(.horizontal, VLSpace.s4)
        .accessibilityElement(children: .contain)
    }
}

private struct VLSectionHeaderPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.65 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
