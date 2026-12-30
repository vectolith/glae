import SwiftUI

/// Delivery tracking card with a carrier, status steps and an estimated arrival line.
public struct VLTrackingCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var current: Int
    private let carrier: String
    private let eta: String
    private let steps: [String]
    private let onAdvance: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        carrier: String = "GLÆ Express",
        eta: String = "Arrives tomorrow by 6 pm",
        steps: [String] = ["Label created", "Shipped", "In transit", "Delivered"],
        current: Int = 2,
        onAdvance: ((Int) -> Void)? = nil
    ) {
        self.carrier = carrier
        self.eta = eta
        self.steps = steps
        self.current = current
        self.onAdvance = onAdvance
        self._current = State(initialValue: min(current, max(0, steps.count - 1)))
    }

    private var delivered: Bool { current >= steps.count - 1 }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(carrier)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(delivered ? "Delivered" : eta)
                            .font(.system(size: captionSize))
                            .foregroundStyle(delivered ? theme.inkBody : theme.inkMuted)
                    }
                    Spacer()
                    Text(delivered ? "DELIVERED" : "IN TRANSIT")
                        .font(.system(size: captionSize - 1, weight: .bold))
                        .foregroundStyle(delivered ? theme.onAccent : theme.ink)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 3)
                        .background(delivered ? theme.accent : theme.surfaceRaised, in: Capsule())
                }
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    ForEach(Array(steps.enumerated()), id: \.offset) { i, step in
                        HStack(spacing: VLSpace.s2) {
                            Circle()
                                .fill(i <= current ? theme.accent : theme.line)
                                .frame(width: 8, height: 8)
                                .accessibilityHidden(true)
                            Text(step)
                                .font(.system(size: captionSize, weight: i == current ? .semibold : .regular))
                                .foregroundStyle(i <= current ? theme.ink : theme.inkMuted)
                            Spacer()
                            if i < current {
                                Image(systemName: "checkmark").font(.system(size: 10, weight: .bold)).foregroundStyle(theme.inkMuted).accessibilityHidden(true)
                            }
                        }
                    }
                }
                if !delivered {
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { current = min(current + 1, steps.count - 1) }
                        onAdvance?(current)
                    } label: {
                        Text("Advance status")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Advance delivery status")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
