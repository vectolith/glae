import SwiftUI

/// Onboarding callout pointing at a control: a glass bubble with a pointer, step counter, title,
/// one line of body, step dots and skip and next actions.
public struct VLCoachMark: View {
    public enum Pointer: String { case top, bottom }
    private let step: Int
    private let total: Int
    private let title: String
    private let message: String
    private let pointer: Pointer
    private let nextTitle: String
    private let onNext: () -> Void
    private let onSkip: () -> Void

    public init(step: Int, total: Int, title: String, message: String, pointer: Pointer = .top, nextTitle: String = "Next", onNext: @escaping () -> Void, onSkip: @escaping () -> Void) {
        self.step = max(1, min(step, max(total, 1)))
        self.total = max(total, 1)
        self.title = title
        self.message = message
        self.pointer = pointer
        self.nextTitle = nextTitle
        self.onNext = onNext
        self.onSkip = onSkip
    }

    private var isLast: Bool { step >= total }

    private var diamond: some View {
        Rectangle()
            .fill(VLColor.surface2)
            .frame(width: 12, height: 12)
            .overlay(Rectangle().strokeBorder(VLColor.line, lineWidth: VLStroke.hairline))
            .rotationEffect(.degrees(45))
            .accessibilityHidden(true)
    }

    public var body: some View {
        VStack(spacing: 0) {
            if pointer == .top { diamond.offset(y: 6) }
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                HStack(spacing: VLSpace.s2) {
                    Text("Step \(step) of \(total)")
                        .font(.system(size: VLTypography.caption, weight: .semibold))
                        .foregroundStyle(VLColor.mute)
                        .monospacedDigit()
                    Spacer(minLength: 0)
                    HStack(spacing: 5) {
                        ForEach(0..<total, id: \.self) { index in
                            Circle()
                                .fill(index < step ? VLColor.white : VLColor.line)
                                .frame(width: 6, height: 6)
                        }
                    }
                    .accessibilityHidden(true)
                }
                Text(title)
                    .font(.system(size: VLTypography.body, weight: .semibold))
                    .foregroundStyle(VLColor.white)
                Text(message)
                    .font(.system(size: VLTypography.caption))
                    .foregroundStyle(VLColor.body)
                    .fixedSize(horizontal: false, vertical: true)
                HStack(spacing: VLSpace.s2) {
                    Button(action: onSkip) {
                        Text("Skip")
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(VLColor.mute)
                            .frame(minWidth: 44, minHeight: 44)
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Skip")
                    Spacer(minLength: 0)
                    Button(action: onNext) {
                        Text(isLast ? "Done" : nextTitle)
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(VLColor.black)
                            .padding(.horizontal, VLSpace.s4)
                            .frame(minHeight: 44)
                            .background(VLColor.white, in: Capsule())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(isLast ? "Done" : nextTitle)
                }
            }
            .padding(VLSpace.s4)
            .background(VLColor.surface2, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(VLColor.line, lineWidth: VLStroke.hairline))
            .shadow(color: Color.black.opacity(0.35), radius: 14, x: 0, y: 6)
            if pointer == .bottom { diamond.offset(y: -6) }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Step \(step) of \(total), \(title)")
    }
}
