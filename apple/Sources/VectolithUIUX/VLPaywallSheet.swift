import SwiftUI

/// Paywall sheet with trial offer, feature list, plan switch and start / restore actions.
public struct VLPaywallSheet: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var plan: String
    @State private var started = false
    private let title: String
    private let features: [String]
    private let monthlyPrice: String
    private let annualPrice: String
    private let onStart: ((String) -> Void)?
    private let onRestore: (() -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "GLÆ Pro",
        features: [String] = ["Every component, every platform", "Theme presets", "Priority updates"],
        monthlyPrice: String = "$4 / month",
        annualPrice: String = "$32 / year",
        startPlan: String = "annual",
        onStart: ((String) -> Void)? = nil,
        onRestore: (() -> Void)? = nil
    ) {
        self.title = title
        self.features = features
        self.monthlyPrice = monthlyPrice
        self.annualPrice = annualPrice
        self.onStart = onStart
        self.onRestore = onRestore
        self._plan = State(initialValue: startPlan)
    }

    private var price: String { plan == "annual" ? annualPrice : monthlyPrice }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                if started {
                    Text("Trial started — \(plan) plan")
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                } else {
                    Text(title)
                        .font(.system(size: titleSize * 0.9, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    VStack(alignment: .leading, spacing: VLSpace.s2) {
                        ForEach(features, id: \.self) { feature in
                            HStack(spacing: VLSpace.s2) {
                                Image(systemName: "checkmark").font(.system(size: 10, weight: .bold)).foregroundStyle(theme.ink).accessibilityHidden(true)
                                Text(feature).font(.system(size: captionSize)).foregroundStyle(theme.inkBody)
                            }
                        }
                    }
                    HStack(spacing: VLSpace.s2) {
                        ForEach(["monthly", "annual"], id: \.self) { option in
                            Button {
                                withAnimation(reduceMotion ? nil : VLMotion.easing) { plan = option }
                            } label: {
                                Text(option == "annual" ? "Annual" : "Monthly")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(plan == option ? theme.onAccent : theme.ink)
                                    .frame(maxWidth: .infinity, minHeight: 44)
                                    .background(plan == option ? theme.accent : theme.surfaceRaised, in: Capsule())
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("\(option) plan")
                            .accessibilityAddTraits(plan == option ? [.isSelected] : [])
                        }
                    }
                    Text(price)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    Button {
                        onStart?(plan)
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { started = true }
                    } label: {
                        Text("Start free trial")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Start free trial")
                    HStack {
                        Button {
                            onRestore?()
                        } label: {
                            Text("Restore purchases")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(minHeight: 44)
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Restore purchases")
                        Spacer()
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
