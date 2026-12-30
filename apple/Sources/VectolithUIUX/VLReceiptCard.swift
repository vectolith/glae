import SwiftUI

/// Receipt card with merchant, date, itemized lines, total and a share action.
public struct VLReceiptCard: View {
    @Environment(\.vlTheme) private var theme
    private let merchant: String
    private let date: String
    private let lines: [String]
    private let total: String
    private let onShare: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title

    public init(
        merchant: String = "GLÆ Store",
        date: String = "Dec 30, 2026",
        lines: [String] = ["2 items · $84.00", "Tax · $6.50"],
        total: String = "$90.50",
        onShare: (() -> Void)? = nil
    ) {
        self.merchant = merchant
        self.date = date
        self.lines = lines
        self.total = total
        self.onShare = onShare
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack(alignment: .top) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(merchant)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(date)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Spacer()
                    if let onShare {
                        Button(action: onShare) {
                            Image(systemName: "square.and.arrow.up")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(width: 44, height: 44)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Share receipt")
                    }
                }
                VStack(spacing: VLSpace.s1) {
                    ForEach(Array(lines.enumerated()), id: \.offset) { _, line in
                        Text(line)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
                Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                HStack {
                    Text("Total")
                        .font(.system(size: titleSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Text(total)
                        .font(.system(size: titleSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                }
            }
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Receipt from \(merchant), \(date), total \(total)")
    }
}
