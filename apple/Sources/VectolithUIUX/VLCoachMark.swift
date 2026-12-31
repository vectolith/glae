import SwiftUI

/// Onboarding callout pointing at a control: a glass bubble with a pointer, step counter, title,
/// one line of body, step dots and skip and next actions.
public struct VLCoachMark: View {
    @Environment(\.vlTheme) private var theme
    public enum Pointer: String { case top, bottom }
    private let step: Int
    private let total: Int
    private let title: String
    private let message: String
    private let pointerTop: Bool
    private let nextTitle: String
    private let onNext: () -> Void
    private let onSkip: () -> Void
    @Namespace private var glass

    public init(
        step: Int,
        total: Int,
        title: String,
        message: String,
        onNext: @escaping () -> Void,
        onSkip: @escaping () -> Void,
        pointerTop: Bool = true,
        nextTitle: String = "Next"
    ) {
        self.step = max(1, min(step, max(total, 1)))
        self.total = max(total, 1)
        self.title = title
        self.message = message
        self.onNext = onNext
        self.onSkip = onSkip
        self.pointerTop = pointerTop
        self.nextTitle = nextTitle
    }

    private var isLast: Bool { step >= total }

    private var diamond: some View {
        Rectangle()
            .fill(theme.glassFillTop)
            .frame(width: 12, height: 12)
            .overlay(Rectangle().strokeBorder(theme.glassEdge, lineWidth: VLStroke.hairline))
            .rotationEffect(.degrees(45))
            .accessibilityHidden(true)
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s2) {
            VStack(spacing: 0) {
                if pointerTop { diamond.offset(y: 6) }
                VLGlassSurface(.surface) {
                    VStack(alignment: .leading, spacing: VLSpace.s2) {
                        HStack(spacing: VLSpace.s2) {
                            Text("Step \(step) of \(total)")
                                .font(.system(size: VLTypography.caption, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .monospacedDigit()
                            Spacer(minLength: 0)
                            HStack(spacing: 5) {
                                ForEach(0..<total, id: \.self) { index in
                                    Circle()
                                        .fill(index < step ? theme.accent : theme.line)
                                        .frame(width: 6, height: 6)
                                }
                            }
                            .accessibilityHidden(true)
                        }
                        Text(title)
                            .font(.system(size: VLTypography.body, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(message)
                            .font(.system(size: VLTypography.caption))
                            .foregroundStyle(theme.inkBody)
                            .fixedSize(horizontal: false, vertical: true)
                        HStack(spacing: VLSpace.s2) {
                            Button(action: onSkip) {
                                Text("Skip")
                                    .font(.system(size: VLTypography.caption, weight: .semibold))
                                    .foregroundStyle(theme.inkMuted)
                                    .frame(minWidth: 44, minHeight: 44)
                            }
                            .buttonStyle(.plain)
                            .accessibilityLabel("Skip")
                            Spacer(minLength: 0)
                            Button(action: onNext) {
                                Text(isLast ? "Done" : nextTitle)
                                    .font(.system(size: VLTypography.caption, weight: .semibold))
                                    .foregroundStyle(theme.onAccent)
                                    .padding(.horizontal, VLSpace.s4)
                                    .frame(minHeight: 44)
                                    .background(theme.accent, in: Capsule())
                            }
                            .buttonStyle(.plain)
                            .accessibilityLabel(isLast ? "Done" : nextTitle)
                        }
                    }
                    .padding(VLSpace.s4)
                }
                .glassEffectID("coach", in: glass)
                if !pointerTop { diamond.offset(y: -6) }
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Step \(step) of \(total), \(title)")
    }
}
