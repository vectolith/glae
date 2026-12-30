import SwiftUI

/// Refund status: amount, refund method and progress steps from requested to refunded, with
/// expandable details.
public struct VLRefundStatus: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded = false
    private let amount: String
    private let method: String
    private let steps: [String]
    private let currentStep: Int
    private let details: String
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        amount: String = "$64.00",
        method: String = "Visa •••• 4242",
        steps: [String] = ["Requested", "Approved", "Refunded"],
        currentStep: Int = 1,
        details: String = "Refund ID rf_2041 · 3–5 business days"
    ) {
        self.amount = amount
        self.method = method
        self.steps = steps
        self.currentStep = currentStep
        self.details = details
    }

    private var activeStep: Int {
        guard !steps.isEmpty else { return 0 }
        return min(max(currentStep, 0), steps.count - 1)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
                VLIconView(.receipt, size: VLIcon.medium, tint: theme.ink)
                VStack(alignment: .leading, spacing: 1) {
                    Text("Refund \(amount)")
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Text(method)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                Text(steps.isEmpty ? "" : steps[activeStep])
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(activeStep == steps.count - 1 ? theme.onAccent : theme.ink)
                    .padding(.horizontal, VLSpace.s2)
                    .padding(.vertical, 3)
                    .background(activeStep == steps.count - 1 ? theme.accent : theme.surfaceRaised, in: Capsule())
            }
            HStack(spacing: 0) {
                ForEach(Array(steps.enumerated()), id: \.offset) { index, label in
                    let done = index <= activeStep
                    VStack(spacing: VLSpace.s1) {
                        ZStack {
                            Circle()
                                .fill(done ? theme.accent : theme.surfaceRaised)
                                .frame(width: 24, height: 24)
                            if done { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                        }
                        Text(label)
                            .font(.system(size: captionSize, weight: done ? .semibold : .regular))
                            .foregroundStyle(done ? theme.ink : theme.inkMuted)
                    }
                    .frame(maxWidth: .infinity)
                    .accessibilityElement(children: .combine)
                    .accessibilityLabel("\(label)\(index < activeStep ? ", done" : index == activeStep ? ", current" : "")")
                }
            }
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
            } label: {
                HStack(spacing: VLSpace.s1) {
                    Text(expanded ? "Hide details" : "View details")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    VLIconView(expanded ? .chevronUp : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                }
                .frame(minHeight: 44)
                .contentShape(Rectangle())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(expanded ? "Hide refund details" : "View refund details")
            .accessibilityValue(expanded ? "Expanded" : "Collapsed")
            if expanded {
                Text(details)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkBody)
                    .padding(VLSpace.s3)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
