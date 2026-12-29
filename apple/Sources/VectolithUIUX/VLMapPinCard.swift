import SwiftUI

/// Place card: a map tile panel with a pin marker, the place name, address and optional distance,
/// and a directions button.
public struct VLMapPinCard: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let address: String
    private let distance: String?
    private let compact: Bool
    private let onDirections: (() -> Void)?

    public init(title: String, address: String, distance: String? = nil, compact: Bool = false, onDirections: (() -> Void)? = nil) {
        self.title = title
        self.address = address
        self.distance = distance
        self.compact = compact
        self.onDirections = onDirections
    }

    private var map: some View {
        ZStack {
            RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).fill(theme.surfaceRaised)
            GeometryReader { geo in
                Path { path in
                    let step = geo.size.width / 4
                    for i in 1..<4 {
                        path.move(to: CGPoint(x: step * CGFloat(i), y: 0))
                        path.addLine(to: CGPoint(x: step * CGFloat(i), y: geo.size.height))
                    }
                    let vstep = geo.size.height / 3
                    for j in 1..<3 {
                        path.move(to: CGPoint(x: 0, y: vstep * CGFloat(j)))
                        path.addLine(to: CGPoint(x: geo.size.width, y: vstep * CGFloat(j)))
                    }
                }
                .stroke(theme.line, lineWidth: VLStroke.hairline)
            }
            VStack(spacing: 0) {
                Image(systemName: "mappin.circle.fill")
                    .font(.system(size: 26, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Circle().fill(theme.accent).frame(width: 6, height: 6)
            }
            .accessibilityHidden(true)
        }
        .frame(height: compact ? 72 : 120)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
    }

    private var texts: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.system(size: VLTypography.body, weight: .semibold))
                .foregroundStyle(theme.ink)
                .lineLimit(1)
            Text(address)
                .font(.system(size: VLTypography.caption))
                .foregroundStyle(theme.inkBody)
                .lineLimit(compact ? 1 : 2)
            if let distance, !distance.isEmpty {
                Text(distance)
                    .font(.system(size: VLTypography.numeric, design: .monospaced))
                    .foregroundStyle(theme.inkMuted)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder
    private var directions: some View {
        if let onDirections {
            Button(action: onDirections) {
                HStack(spacing: 6) {
                    Image(systemName: "arrow.triangle.turn.up.right.diamond.fill")
                        .font(.system(size: VLIcon.medium, weight: .semibold))
                    Text("Directions").font(.system(size: VLTypography.caption, weight: .semibold))
                }
                .foregroundStyle(theme.onAccent)
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(theme.accent, in: Capsule())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Directions to \(title)")
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            map
            if compact {
                HStack(alignment: .center, spacing: VLSpace.s3) {
                    texts
                    directions
                }
            } else {
                texts
                directions
            }
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .accessibilityElement(children: .contain)
        .accessibilityLabel("\(title), \(address)")
    }
}
