import SwiftUI

/// Password strength meter: a four-segment score bar, a strength label and the requirement
/// checklist with met and unmet rows, plus an optional generate action.
public struct VLPasswordStrength: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    public enum Strength { case weak, fair, good, strong }
    private let strength: Strength
    private let requirements: [String]
    private let met: [Bool]
    private let onGenerate: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        strength: Strength = .fair,
        requirements: [String] = ["8+ characters", "Upper and lowercase", "A number", "A symbol"],
        met: [Bool] = [true, true, false, false],
        onGenerate: (() -> Void)? = nil
    ) {
        self.strength = strength
        self.requirements = requirements
        self.met = met
        self.onGenerate = onGenerate
    }

    private var score: Int {
        switch strength {
        case .weak: return 1
        case .fair: return 2
        case .good: return 3
        case .strong: return 4
        }
    }

    private var label: String {
        switch strength {
        case .weak: return "Weak"
        case .fair: return "Fair"
        case .good: return "Good"
        case .strong: return "Strong"
        }
    }

    private var tone: Color { strength == .weak ? theme.danger : theme.accent }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.lock, size: VLIcon.medium, tint: theme.inkMuted)
                Text("Password strength")
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer(minLength: VLSpace.s2)
                Text(label)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(tone)
            }
            HStack(spacing: VLSpace.s1) {
                ForEach(0..<4, id: \.self) { index in
                    Capsule()
                        .fill(index < score ? tone : theme.line)
                        .frame(height: 6)
                        .frame(maxWidth: .infinity)
                }
            }
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("Password strength \(label), \(score) of 4")
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                ForEach(requirements.indices, id: \.self) { index in
                    let ok = index < met.count && met[index]
                    HStack(spacing: VLSpace.s2) {
                        VLIconView(ok ? .check : .close, size: VLIcon.small, tint: ok ? theme.ink : theme.inkMuted)
                        Text(requirements[index])
                            .font(.system(size: captionSize))
                            .foregroundStyle(ok ? theme.inkBody : theme.inkMuted)
                        Spacer(minLength: 0)
                    }
                    .accessibilityElement(children: .ignore)
                    .accessibilityLabel("\(requirements[index]), \(ok ? "met" : "not met")")
                }
            }
            if let onGenerate {
                Button(action: onGenerate) {
                    HStack(spacing: VLSpace.s2) {
                        VLIconView(.sparkle, size: VLIcon.small, tint: theme.ink)
                        Text("Suggest strong password")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(theme.surfaceRaised, in: Capsule())
                    .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Suggest strong password")
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
