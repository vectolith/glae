import SwiftUI

/// Split bill: a total and per-person share with a paid toggle per person, settling the bill once
/// everyone has paid.
public struct VLSplitBillRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var paidState: [Bool]
    private let title: String
    private let total: String
    private let perPerson: String
    private let people: [String]
    private let onToggle: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Dinner at Nok",
        total: String = "$84.00",
        perPerson: String = "$28.00",
        people: [String] = ["Ada", "Tunde", "You"],
        paid: [Bool] = [true, false, false],
        onToggle: ((Int) -> Void)? = nil
    ) {
        self.title = title
        self.total = total
        self.perPerson = perPerson
        self.people = people
        self.onToggle = onToggle
        self._paidState = State(initialValue: paid)
    }

    private var settled: Bool { !paidState.isEmpty && paidState.allSatisfy { $0 } }
    private var paidCount: Int { paidState.filter { $0 }.count }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(alignment: .firstTextBaseline, spacing: VLSpace.s2) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    Text("\(total) total · \(perPerson) each")
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer(minLength: VLSpace.s2)
                Text(settled ? "Settled" : "\(paidCount) of \(people.count) paid")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(settled ? theme.accent : theme.inkMuted)
            }
            ForEach(people.indices, id: \.self) { index in
                let isPaid = index < paidState.count && paidState[index]
                Button {
                    if index < paidState.count {
                        paidState[index].toggle()
                    }
                    onToggle?(index)
                } label: {
                    HStack(spacing: VLSpace.s2) {
                        VLIconView(isPaid ? .checkCircle : .radioOutline, size: VLIcon.medium, tint: isPaid ? theme.accent : theme.inkMuted)
                        Text(people[index])
                            .font(.system(size: bodySize))
                            .foregroundStyle(isPaid ? theme.inkBody : theme.ink)
                            .lineLimit(1)
                        Spacer(minLength: VLSpace.s2)
                        Text(isPaid ? "Paid" : perPerson)
                            .font(.system(size: captionSize, weight: isPaid ? .medium : .semibold))
                            .monospacedDigit()
                            .foregroundStyle(isPaid ? theme.inkMuted : theme.ink)
                    }
                    .padding(.horizontal, VLSpace.s2)
                    .frame(minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("\(people[index]), \(isPaid ? "paid" : "owes \(perPerson)")")
                .accessibilityAddTraits(isPaid ? [.isSelected] : [])
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
