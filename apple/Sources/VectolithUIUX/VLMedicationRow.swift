import SwiftUI

/// Medication row: pill icon, medicine name, dose and schedule, with a taken toggle that logs the dose.
public struct VLMedicationRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var taken: Bool
    private let name: String
    private let dose: String
    private let schedule: String
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Vitamin D",
        dose: String = "1000 IU",
        schedule: String = "Daily · 08:00",
        taken: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.dose = dose
        self.schedule = schedule
        self.onToggle = onToggle
        self._taken = State(initialValue: taken)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(taken ? theme.accent : theme.surfaceRaised).frame(width: 40, height: 40)
                VLIconView(.monitorHeart, size: VLIcon.medium, tint: taken ? theme.onAccent : theme.ink)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Text("\(dose) · \(schedule)")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { taken.toggle() }
                onToggle?(taken)
            } label: {
                HStack(spacing: VLSpace.s1) {
                    if taken { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                    Text(taken ? "Taken" : "Take")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(taken ? theme.onAccent : theme.ink)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(taken ? theme.accent : theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(taken ? "\(name) taken, tap to undo" : "Mark \(name) taken")
            .accessibilityAddTraits(taken ? [.isSelected] : [])
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
