import SwiftUI

/// Storage meter: used and total space with a segmented usage bar, per-category legend and a
/// clear-cache action.
public struct VLStorageMeter: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let used: Double
    private let total: Double
    private let unit: String
    private let segments: [String]
    private let segmentValues: [Double]
    private let actionTitle: String
    private let onAction: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        used: Double = 128,
        total: Double = 256,
        unit: String = "GB",
        segments: [String] = ["Photos", "Apps", "Documents", "Cache"],
        segmentValues: [Double] = [54, 38, 12, 24],
        actionTitle: String = "Clear cache",
        onAction: (() -> Void)? = nil
    ) {
        self.used = max(used, 0)
        self.total = max(total, 1)
        self.unit = unit
        self.segments = segments
        self.segmentValues = segmentValues
        self.actionTitle = actionTitle
        self.onAction = onAction
    }

    private var fraction: Double { min(max(used / total, 0), 1) }
    private func value(_ index: Int) -> Double { index < segmentValues.count ? max(segmentValues[index], 0) : 0 }
    private var filledSum: Double { max(segmentValues.reduce(0, +), 1) }
    private var nearlyFull: Bool { fraction >= 0.9 }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(alignment: .firstTextBaseline) {
                Text("Storage")
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer()
                Text("\(Int(used)) \(unit) of \(Int(total)) \(unit)")
                    .font(.system(size: captionSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(nearlyFull ? theme.danger : theme.inkMuted)
            }
            GeometryReader { geo in
                HStack(spacing: 2) {
                    ForEach(Array(segments.enumerated()), id: \.offset) { index, name in
                        let share = value(index) / total
                        RoundedRectangle(cornerRadius: 2, style: .continuous)
                            .fill(index == segments.count - 1 ? theme.lineStrong : theme.accent.opacity(1 - Double(index) * 0.18))
                            .frame(width: max(2, geo.size.width * CGFloat(share)))
                            .accessibilityLabel("\(name) \(Int(value(index))) \(unit)")
                    }
                    Spacer(minLength: 0)
                }
            }
            .frame(height: 12)
            .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: 4, style: .continuous))
            VStack(alignment: .leading, spacing: VLSpace.s1) {
                ForEach(Array(segments.enumerated()), id: \.offset) { index, name in
                    HStack(spacing: VLSpace.s2) {
                        Circle().fill(index == segments.count - 1 ? theme.lineStrong : theme.ink).frame(width: 8, height: 8)
                        Text(name)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                        Spacer()
                        Text("\(Int(value(index))) \(unit)")
                            .font(.system(size: captionSize))
                            .monospacedDigit()
                            .foregroundStyle(theme.inkMuted)
                    }
                    .frame(minHeight: 24)
                }
            }
            if !actionTitle.isEmpty {
                Button {
                    onAction?()
                } label: {
                    Text(actionTitle)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(actionTitle)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
