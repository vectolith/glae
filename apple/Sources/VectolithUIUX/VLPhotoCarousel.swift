import SwiftUI

/// Photo pager: a framed gradient stage with counter, dots and 44pt previous and next controls.
public struct VLPhotoCarousel: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let count: Int
    private let index: Int
    private let height: CGFloat
    private let onIndexChange: (Int) -> Void
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ count: Int,
        index: Int = 0,
        height: CGFloat = 180,
        onIndexChange: @escaping (Int) -> Void = { _ in }
    ) {
        self.count = max(count, 1)
        self.index = index
        self.height = height
        self.onIndexChange = onIndexChange
    }

    private var current: Int { min(max(index, 0), count - 1) }

    private func go(_ delta: Int) {
        let next = (current + delta + count) % count
        onIndexChange(next)
    }

    public var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: [theme.surfaceRaised, theme.ink.opacity(0.16)],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
            Image(systemName: "photo")
                .font(.system(size: 30))
                .foregroundStyle(theme.inkMuted)
                .accessibilityHidden(true)
            VStack {
                HStack {
                    Spacer()
                    Text("\(current + 1) / \(count)")
                        .font(.system(size: captionSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 4)
                        .background(theme.scrim.opacity(0.55), in: Capsule())
                        .padding(VLSpace.s2)
                }
                Spacer()
                HStack(spacing: 5) {
                    ForEach(0..<count, id: \.self) { dot in
                        Circle()
                            .fill(dot == current ? theme.ink : theme.ink.opacity(0.35))
                            .frame(width: 6, height: 6)
                    }
                }
                .padding(.bottom, VLSpace.s3)
            }
            if count > 1 {
                HStack {
                    navButton("chevron.left", label: "Previous image") { go(-1) }
                    Spacer()
                    navButton("chevron.right", label: "Next image") { go(1) }
                }
                .padding(.horizontal, VLSpace.s2)
            }
        }
        .frame(height: height)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Image \(current + 1) of \(count)")
    }

    private func navButton(_ symbol: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: VLIcon.medium, weight: .semibold))
                .foregroundStyle(theme.ink)
                .frame(width: 44, height: 44)
                .background {
                    VLGlassSurface(.pill, interactive: true) { Color.clear }
                }
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .accessibilityLabel(label)
    }
}
