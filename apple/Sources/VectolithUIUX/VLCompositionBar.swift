import SwiftUI

/// Stacked composition bar: one proportional bar split by share, a legend with percentages and a
/// selected segment shown in the accent.
public struct VLCompositionBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Int?
    private let title: String
    private let labels: [String]
    private let values: [Int]
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Traffic sources",
        labels: [String] = ["Direct", "Search", "Social", "Email"],
        values: [Int] = [52, 31, 12, 5],
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.title = title
        self.labels = labels
        self.values = values
        self.onSelect = onSelect
    }

    private var total: Double { Double(max(values.reduce(0, +), 1)) }

    private func tone(_ index: Int) -> Color {
        switch index % 5 {
        case 0: return theme.accent
        case 1: return theme.ink.opacity(0.65)
        case 2: return theme.inkMuted
        case 3: return theme.inkFaint
        default: return theme.lineStrong
        }
    }

    private func percent(_ index: Int) -> Int {
        Int(((Double(values[index]) / total) * 100).rounded())
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            Text(title)
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(theme.ink)
            if values.isEmpty {
                Text("No data")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .frame(maxWidth: .infinity, minHeight: 80)
            } else {
                GeometryReader { geo in
                    let gap: CGFloat = CGFloat(max(values.count - 1, 0)) * 2
                    let usable = max(geo.size.width - gap, 0)
                    HStack(spacing: 2) {
                        ForEach(values.indices, id: \.self) { index in
                            let isOn = selected == index
                            Capsule()
                                .fill(tone(index))
                                .frame(width: max(4, usable * CGFloat(Double(values[index]) / total)))
                                .opacity(selected == nil || isOn ? 1 : 0.4)
                        }
                    }
                }
                .frame(height: 14)
                .accessibilityHidden(true)
                VStack(spacing: VLSpace.s1) {
                    ForEach(values.indices, id: \.self) { index in
                        let isOn = selected == index
                        let name = index < labels.count ? labels[index] : "Segment \(index + 1)"
                        Button {
                            selected = isOn ? nil : index
                            onSelect?(index)
                        } label: {
                            HStack(spacing: VLSpace.s2) {
                                Circle()
                                    .fill(tone(index))
                                    .frame(width: 10, height: 10)
                                Text(name)
                                    .font(.system(size: captionSize, weight: isOn ? .semibold : .regular))
                                    .foregroundStyle(isOn ? theme.ink : theme.inkMuted)
                                    .lineLimit(1)
                                Spacer(minLength: VLSpace.s2)
                                Text("\(values[index]) · \(percent(index))%")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .monospacedDigit()
                                    .foregroundStyle(isOn ? theme.ink : theme.inkMuted)
                            }
                            .padding(.vertical, 4)
                            .frame(minHeight: 44)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("\(name), \(values[index]), \(percent(index)) percent")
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
