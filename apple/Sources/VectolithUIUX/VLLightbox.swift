import SwiftUI

/// Full-screen image viewer with a page counter, previous and next controls and a close action.
public struct VLLightbox: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var index: Int
    @State private var open = true
    private let images: [String]
    private let onClose: (() -> Void)?
    private let onChange: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        images: [String] = ["cover.png", "detail.png", "wide.png"],
        startIndex: Int = 0,
        onClose: (() -> Void)? = nil,
        onChange: ((Int) -> Void)? = nil
    ) {
        self.images = images
        self.onClose = onClose
        self.onChange = onChange
        self._index = State(initialValue: max(0, min(startIndex, max(0, images.count - 1))))
    }

    private func step(_ delta: Int) {
        guard !images.isEmpty else { return }
        withAnimation(reduceMotion ? nil : VLMotion.easing) {
            index = (index + delta + images.count) % images.count
        }
        onChange?(index)
    }

    public var body: some View {
        VStack(spacing: VLSpace.s3) {
            if open {
                VLGlassSurface(.surface) {
                    VStack(spacing: 0) {
                        ZStack {
                            LinearGradient(colors: [theme.surfaceRaised, theme.surface], startPoint: .top, endPoint: .bottom)
                            Text(images.indices.contains(index) ? images[index] : "Image")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                        }
                        .frame(maxWidth: .infinity, minHeight: 180)
                        HStack(spacing: VLSpace.s2) {
                            Button { step(-1) } label: {
                                Image(systemName: "chevron.left")
                                    .frame(minWidth: 44, minHeight: 44)
                                    .foregroundStyle(theme.ink)
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(images.count < 2)
                            .accessibilityLabel("Previous image")
                            Spacer()
                            Text("\(index + 1) / \(max(1, images.count))")
                                .font(.system(size: captionSize, weight: .semibold))
                                .monospacedDigit()
                                .foregroundStyle(theme.inkBody)
                                .accessibilityLabel("Image \(index + 1) of \(images.count)")
                            Spacer()
                            Button { step(1) } label: {
                                Image(systemName: "chevron.right")
                                    .frame(minWidth: 44, minHeight: 44)
                                    .foregroundStyle(theme.ink)
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(images.count < 2)
                            .accessibilityLabel("Next image")
                            Button {
                                withAnimation(reduceMotion ? nil : VLMotion.easing) { open = false }
                                onClose?()
                            } label: {
                                Image(systemName: "xmark")
                                    .frame(minWidth: 44, minHeight: 44)
                                    .foregroundStyle(theme.ink)
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("Close viewer")
                        }
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, VLSpace.s1)
                    }
                }
            } else {
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { open = true }
                } label: {
                    Text("Reopen viewer")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .frame(minHeight: 44)
                        .padding(.horizontal, VLSpace.s3)
                        .background(theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel("Reopen image viewer")
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
