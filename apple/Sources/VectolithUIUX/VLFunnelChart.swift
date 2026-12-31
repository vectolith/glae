import SwiftUI

/// Conversion funnel: proportional bars per stage with counts, their share of the top stage and a
/// selected stage shown in the accent.
public struct VLFunnelChart: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Int?
    private let title: String
    private let stages: [String]
    private let values: [Int]
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Checkout funnel",
        stages: [String] = ["Viewed", "Added to cart", "Checkout", "Purchased"],
        values: [Int] = [12400, 3210, 980, 412],
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.title = title
        self.stages = stages
        self.values = values
        self.onSelect = onSelect
    }

    private var top: Double { Double(max(values.first ?? 1, 1)) }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            Text(title)
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(theme.ink)
            if values.isEmpty {
                Text("No funnel data")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .frame(maxWidth: .infinity, minHeight: 120)
            } else {
                VStack(spacing: VLSpace.s2) {
                    ForEach(values.indices, id: \.self) { index in
                        let fraction = max(0.08, min(1, Double(values[index]) / top))
                        let share = Int(((Double(values[index]) / top) * 100).rounded())
                        let isOn = selected == index
                        let name = index < stages.count ? stages[index] : "Stage \(index + 1)"
                        Button {
                            selected = isOn ? nil : index
                            onSelect?(index)
                        } label: {
                            VStack(alignment: .leading, spacing: 4) {
                                HStack(spacing: VLSpace.s2) {
                                    Text(name)
                                        .font(.system(size: captionSize, weight: .medium))
                                        .foregroundStyle(isOn ? theme.ink : theme.inkMuted)
                                        .lineLimit(1)
                                    Spacer(minLength: VLSpace.s2)
                                    Text("\(values[index]) · \(share)%")
                                        .font(.system(size: captionSize, weight: .semibold))
                                        .monospacedDigit()
                                        .foregroundStyle(isOn ? theme.ink : theme.inkMuted)
                                }
                                GeometryReader { geo in
                                    ZStack(alignment: .center) {
                                        Capsule().fill(theme.line)
                                        Capsule()
                                            .fill(isOn ? theme.accent : theme.ink.opacity(0.45))
                                            .frame(width: geo.size.width * CGFloat(fraction))
                                    }
                                }
                                .frame(height: 22)
                            }
                            .padding(.vertical, 4)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("\(name), \(values[index]), \(share) percent of top")
                        .accessibilityAddTraits(isOn ? [.isSelected] : [])
                    }
                }
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
