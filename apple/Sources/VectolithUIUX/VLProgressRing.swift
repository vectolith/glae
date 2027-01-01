import SwiftUI

/// Circular progress: a white arc on a hairline track with a centered label.
public struct VLProgressRing: View {
    @Environment(\.vlTheme) private var theme
    private let value: Double?
    private let size: CGFloat
    private let lineWidth: CGFloat
    private let label: String?
    @State private var spinning = false

    /// value 0...1; nil shows the indeterminate arc.
    public init(value: Double?, size: CGFloat = 64, lineWidth: CGFloat = 6, label: String? = nil) {
        self.value = value
        self.size = size
        self.lineWidth = lineWidth
        self.label = label
    }

    public var body: some View {
        ZStack {
            Circle()
                .stroke(theme.line, lineWidth: lineWidth)
            if let value {
                Circle()
                    .trim(from: 0, to: max(0, min(1, value)))
                    .stroke(theme.accent, style: StrokeStyle(lineWidth: lineWidth, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                    .animation(.easeOut(duration: VLMotion.normal), value: value)
            } else {
                Circle()
                    .trim(from: 0, to: 0.25)
                    .stroke(theme.accent, style: StrokeStyle(lineWidth: lineWidth, lineCap: .round))
                    .rotationEffect(.degrees(spinning ? 360 : 0))
                    .animation(.linear(duration: 1).repeatForever(autoreverses: false), value: spinning)
                    .onAppear { spinning = true }
            }
            if let label {
                Text(label)
                    .vlFont(VLTypography.caption, weight: .semibold)
                    .monospacedDigit()
                    .foregroundStyle(theme.ink)
            }
        }
        .frame(width: size, height: size)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label ?? "Progress")
        .accessibilityValue(value.map { "\(Int(max(0, min(1, $0)) * 100)) percent" } ?? "Loading")
    }
}
