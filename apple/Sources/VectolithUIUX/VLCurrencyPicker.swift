import SwiftUI

/// Currency picker that expands to a selectable list of currencies.
public struct VLCurrencyPicker: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var expanded: Bool
    @State private var selected: String
    private let label: String
    private let currencies: [(String, String)]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        label: String = "Currency",
        selected: String = "USD",
        currencies: [(String, String)] = [("USD", "US Dollar"), ("EUR", "Euro"), ("GBP", "British Pound"), ("JPY", "Japanese Yen")],
        expanded: Bool = false,
        onSelect: ((String) -> Void)? = nil
    ) {
        self.label = label
        self.currencies = currencies
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
        self._expanded = State(initialValue: expanded)
    }

    private var selectedName: String {
        currencies.first(where: { $0.0 == selected })?.1 ?? selected
    }

    public var body: some View {
        VStack(spacing: VLSpace.s2) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
            } label: {
                HStack(spacing: VLSpace.s3) {
                    ZStack {
                        RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                            .fill(theme.surfaceRaised)
                        VLIconView(.swapHoriz, size: VLIcon.medium, tint: theme.ink)
                    }
                    .frame(width: 40, height: 40)
                    .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(label)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                        Text("\(selected) · \(selectedName)")
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                    }
                    Spacer()
                    VLIconView(expanded ? .chevronUp : .chevronUpDown, size: VLIcon.medium, tint: theme.inkMuted)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 56)
                .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(label), \(selected), \(selectedName)")
            .accessibilityHint(expanded ? "Collapses the list" : "Expands the list")
            if expanded {
                VStack(spacing: 0) {
                    ForEach(currencies, id: \.0) { item in
                        Button {
                            selected = item.0
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded = false }
                            onSelect?(item.0)
                        } label: {
                            HStack(spacing: VLSpace.s2) {
                                Text(item.0)
                                    .font(.system(size: bodySize, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                Text(item.1)
                                    .font(.system(size: captionSize))
                                    .foregroundStyle(theme.inkMuted)
                                Spacer()
                                if item.0 == selected {
                                    VLIconView(.check, size: VLIcon.medium, tint: theme.ink)
                                }
                            }
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("\(item.0), \(item.1)")
                        .accessibilityAddTraits(item.0 == selected ? [.isSelected] : [])
                    }
                }
                .padding(.vertical, VLSpace.s1)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
