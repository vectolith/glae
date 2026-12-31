import SwiftUI

/// Accordion of questions and answers: one section open at a time, with a chevron that turns and a
/// toggle callback.
public struct VLAccordion: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var open: Int?
    private let items: [String]
    private let bodies: [String]
    private let onToggle: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        items: [String] = ["How do refunds work?", "Can I change my order?", "When does it ship?"],
        bodies: [String] = [
            "Refunds go back to the original payment method within 5 working days.",
            "Orders can be changed until they are packed; open the order to edit items.",
            "Orders placed before 2pm ship the same working day."
        ],
        openIndex: Int = 0,
        onToggle: ((Int) -> Void)? = nil
    ) {
        self.items = items
        self.bodies = bodies
        self.onToggle = onToggle
        self._open = State(initialValue: openIndex >= 0 && openIndex < items.count ? openIndex : nil)
    }

    public var body: some View {
        VStack(spacing: 0) {
            ForEach(items.indices, id: \.self) { index in
                let isOpen = open == index
                VStack(alignment: .leading, spacing: 0) {
                    Button {
                        withAnimation(reduceMotion ? nil : .easeOut(duration: VLMotion.fast)) {
                            open = isOpen ? nil : index
                        }
                        onToggle?(index)
                    } label: {
                        HStack(spacing: VLSpace.s2) {
                            Text(items[index])
                                .font(.system(size: bodySize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .multilineTextAlignment(.leading)
                            Spacer(minLength: VLSpace.s2)
                            VLIconView(isOpen ? .chevronUp : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                        }
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 52)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(items[index])
                    .accessibilityValue(isOpen ? "Expanded" : "Collapsed")
                    .accessibilityHint(isOpen ? "Collapses the answer" : "Shows the answer")
                    if isOpen && index < bodies.count {
                        Text(bodies[index])
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(.horizontal, VLSpace.s3)
                            .padding(.bottom, VLSpace.s3)
                            .transition(.opacity)
                    }
                }
                if index < items.count - 1 {
                    Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                }
            }
        }
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
