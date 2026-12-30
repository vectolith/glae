import SwiftUI

/// Missed call row with a call icon, caller name, missed time and a callback button.
public struct VLMissedCallRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var calling: Bool = false
    private let name: String
    private let detail: String
    private let missed: Bool
    private let onCall: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Ada",
        detail: String = "Missed · Today, 09:12",
        missed: Bool = true,
        onCall: (() -> Void)? = nil
    ) {
        self.name = name
        self.detail = detail
        self.missed = missed
        self.onCall = onCall
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(theme.surfaceRaised)
                VLIconView(.call, size: VLIcon.medium, tint: missed ? theme.danger : theme.ink)
            }
            .frame(width: 40, height: 40)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Text(calling ? "Calling…" : detail)
                    .font(.system(size: captionSize))
                    .foregroundStyle(missed && !calling ? theme.danger : theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { calling.toggle() }
                onCall?()
            } label: {
                ZStack {
                    Circle().fill(calling ? theme.accent : theme.surfaceRaised)
                    VLIconView(.call, size: VLIcon.medium, tint: calling ? theme.onAccent : theme.ink)
                }
                .frame(width: 44, height: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(calling ? "Cancel call to \(name)" : "Call \(name) back")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
