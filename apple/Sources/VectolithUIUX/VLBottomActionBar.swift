import SwiftUI

/// Fixed bottom bar with a primary action, optional secondary action, loading state and destructive tone.
public struct VLBottomActionBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let primaryTitle: String
    private let secondaryTitle: String?
    private let destructive: Bool
    private let loading: Bool
    private let onPrimary: (() -> Void)?
    private let onSecondary: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        primaryTitle: String = "Continue",
        secondaryTitle: String? = nil,
        destructive: Bool = false,
        loading: Bool = false,
        onPrimary: (() -> Void)? = nil,
        onSecondary: (() -> Void)? = nil
    ) {
        self.primaryTitle = primaryTitle
        self.secondaryTitle = secondaryTitle
        self.destructive = destructive
        self.loading = loading
        self.onPrimary = onPrimary
        self.onSecondary = onSecondary
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(spacing: VLSpace.s2) {
                if let secondaryTitle, let onSecondary {
                    Button(action: onSecondary) {
                        Text(secondaryTitle)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .padding(.horizontal, VLSpace.s4)
                            .frame(minHeight: 52)
                            .background(theme.surfaceRaised, in: Capsule())
                            .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || loading)
                }
                Button { onPrimary?() } label: {
                    HStack(spacing: VLSpace.s2) {
                        if loading {
                            ProgressView()
                                .progressViewStyle(.circular)
                                .tint(destructive ? theme.onDanger : theme.onAccent)
                                .scaleEffect(0.75)
                                .accessibilityHidden(true)
                        }
                        Text(loading ? "Working…" : primaryTitle)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(destructive ? theme.onDanger : theme.onAccent)
                    }
                    .frame(maxWidth: .infinity, minHeight: 52)
                    .background(destructive ? theme.danger : theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || loading)
                .accessibilityLabel(loading ? "Working" : primaryTitle)
                .accessibilityAddTraits(loading ? [.isButton] : [])
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
