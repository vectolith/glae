import SwiftUI

/// Story viewer with segmented progress bars, tap to advance, a pause toggle and a close control.
public struct VLStoryViewer: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var index = 0
    @State private var paused = false
    private let segments: Int
    private let captions: [String]
    private let onClose: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        segments: Int = 3,
        captions: [String] = ["Morning light", "Studio desk", "New components"],
        onClose: (() -> Void)? = nil
    ) {
        self.segments = max(1, segments)
        self.captions = captions
        self.onClose = onClose
    }

    private var ended: Bool { index >= segments }

    private func advance() {
        withAnimation(reduceMotion ? nil : VLMotion.easing) {
            index = min(index + 1, segments)
        }
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack(spacing: VLSpace.s1) {
                    ForEach(0..<segments, id: \.self) { i in
                        Capsule()
                            .fill(i < index ? theme.accent : (i == index ? theme.inkMuted : theme.line))
                            .frame(height: 3)
                            .accessibilityHidden(true)
                    }
                }
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                    Text(ended ? "Story ended" : (captions.indices.contains(index) ? captions[index] : "Story"))
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(ended ? theme.inkMuted : theme.ink)
                }
                .frame(maxWidth: .infinity, minHeight: 150)
                .contentShape(Rectangle())
                .onTapGesture {
                    guard !paused, !ended, isEnabled else { return }
                    advance()
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(ended ? "Story ended" : "Story \(index + 1) of \(segments)")
                .accessibilityAddTraits(.isButton)
                .accessibilityAction { advance() }
                HStack(spacing: VLSpace.s2) {
                    Button {
                        paused.toggle()
                    } label: {
                        Text(paused ? "Play" : "Pause")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(ended)
                    .accessibilityLabel(paused ? "Resume story" : "Pause story")
                    Button {
                        advance()
                    } label: {
                        Text("Next")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(ended)
                    .accessibilityLabel("Next story")
                    Spacer()
                    Button {
                        onClose?()
                        index = segments
                    } label: {
                        Image(systemName: "xmark")
                            .frame(minWidth: 44, minHeight: 44)
                            .foregroundStyle(theme.inkMuted)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Close story")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
