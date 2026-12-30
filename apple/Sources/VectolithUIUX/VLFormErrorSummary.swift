import SwiftUI

/// Form error summary listing invalid fields with fix controls and a dismiss action.
public struct VLFormErrorSummary: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var resolved: Set<Int> = []
    @State private var dismissed = false
    private let errors: [String]
    private let onFix: ((Int) -> Void)?
    private let onDismiss: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        errors: [String] = ["Email is required", "Password is too short", "Terms must be accepted"],
        onFix: ((Int) -> Void)? = nil,
        onDismiss: (() -> Void)? = nil
    ) {
        self.errors = errors
        self.onFix = onFix
        self.onDismiss = onDismiss
    }

    private var allResolved: Bool { !errors.isEmpty && resolved.count == errors.count }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                if dismissed {
                    Text("Errors dismissed")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                } else {
                    HStack {
                        Text(allResolved ? "All errors resolved" : "\(errors.count - resolved.count) fields need attention")
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(allResolved ? theme.ink : theme.danger)
                        Spacer()
                        Button {
                            onDismiss?()
                            dismissed = true
                        } label: {
                            Text("Dismiss")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(minHeight: 44)
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Dismiss errors")
                    }
                    ForEach(Array(errors.enumerated()), id: \.offset) { i, message in
                        HStack(spacing: VLSpace.s2) {
                            Image(systemName: resolved.contains(i) ? "checkmark.circle" : "exclamationmark.circle")
                                .foregroundStyle(resolved.contains(i) ? theme.ink : theme.danger)
                                .accessibilityHidden(true)
                            Text(message)
                                .font(.system(size: captionSize))
                                .strikethrough(resolved.contains(i))
                                .foregroundStyle(resolved.contains(i) ? theme.inkMuted : theme.ink)
                            Spacer()
                            if !resolved.contains(i) {
                                Button {
                                    resolved.insert(i)
                                    onFix?(i)
                                } label: {
                                    Text("Fix")
                                        .font(.system(size: captionSize, weight: .semibold))
                                        .foregroundStyle(theme.ink)
                                        .frame(minWidth: 44, minHeight: 44)
                                }
                                .buttonStyle(VLPressableStyle())
                                .accessibilityLabel("Fix \(message)")
                            }
                        }
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
