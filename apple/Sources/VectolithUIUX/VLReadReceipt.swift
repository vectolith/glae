import SwiftUI

/// Read receipt: message delivery state with check marks, timestamp and a tap to cycle state.
public struct VLReadReceipt: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var status: String
    private let time: String
    private let onTap: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        status: String = "Read",
        time: String = "09:41",
        onTap: ((String) -> Void)? = nil
    ) {
        self.time = time
        self.onTap = onTap
        self._status = State(initialValue: status)
    }

    private let states = ["Sent", "Delivered", "Read"]

    private var currentIndex: Int {
        states.firstIndex { $0.lowercased() == status.lowercased() } ?? states.count - 1
    }

    private var symbol: VLSymbol {
        currentIndex >= 2 ? .verified : (currentIndex == 1 ? .checkCircle : .check)
    }

    private func cycle() {
        let next = states[(currentIndex + 1) % states.count]
        withAnimation(reduceMotion ? nil : VLMotion.easing) { status = next }
        onTap?(next)
    }

    public var body: some View {
        Button(action: cycle) {
            HStack(spacing: VLSpace.s1) {
                Text(time)
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkMuted)
                VLIconView(symbol, size: VLIcon.small, tint: currentIndex >= 2 ? theme.ink : theme.inkMuted)
                Text(status)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 44)
            .background(theme.surfaceRaised, in: Capsule())
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(status) at \(time)")
        .accessibilityHint("Cycles the delivery state")
    }
}
