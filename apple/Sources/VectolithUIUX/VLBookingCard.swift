import SwiftUI

/// Booking card with service, date, location, status and reschedule and cancel actions.
public struct VLBookingCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var status: String
    private let service: String
    private let whenText: String
    private let whereText: String
    private let onReschedule: (() -> Void)?
    private let onCancel: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        service: String = "Studio session",
        whenText: String = "Fri, 3 Jan · 10:00",
        whereText: String = "Room 204",
        status: String = "Confirmed",
        onReschedule: (() -> Void)? = nil,
        onCancel: (() -> Void)? = nil
    ) {
        self.service = service
        self.whenText = whenText
        self.whereText = whereText
        self.onReschedule = onReschedule
        self.onCancel = onCancel
        self._status = State(initialValue: status)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack {
                    Text(service)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Text(status)
                        .font(.system(size: captionSize - 1, weight: .semibold))
                        .foregroundStyle(status == "Cancelled" ? theme.danger : theme.onAccent)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 3)
                        .background(status == "Cancelled" ? theme.surfaceRaised : theme.accent, in: Capsule())
                }
                HStack(spacing: VLSpace.s2) {
                    VLIconView(.calendar, size: VLIcon.medium, tint: theme.inkMuted)
                    Text(whenText)
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkBody)
                }
                HStack(spacing: VLSpace.s2) {
                    VLIconView(.mapPin, size: VLIcon.medium, tint: theme.inkMuted)
                    Text(whereText)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkBody)
                }
                HStack(spacing: VLSpace.s2) {
                    Button {
                        if status == "Cancelled" { return }
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { status = "Rescheduled" }
                        onReschedule?()
                    } label: {
                        Text("Reschedule")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || status == "Cancelled")
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { status = "Cancelled" }
                        onCancel?()
                    } label: {
                        Text("Cancel")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(status == "Cancelled" ? theme.inkMuted : theme.danger)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || status == "Cancelled")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
