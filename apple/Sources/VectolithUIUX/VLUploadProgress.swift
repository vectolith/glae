import SwiftUI

/// Upload progress card with a file name, progress bar, percentage and pause / cancel controls.
public struct VLUploadProgress: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var progress: Double
    @State private var paused = false
    @State private var cancelled = false
    private let fileName: String
    private let size: String
    private let onPause: ((Bool) -> Void)?
    private let onCancel: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        fileName: String = "release-notes.pdf",
        size: String = "4.2 MB",
        progress: Double = 0.62,
        onPause: ((Bool) -> Void)? = nil,
        onCancel: (() -> Void)? = nil
    ) {
        self.fileName = fileName
        self.size = size
        self.onPause = onPause
        self.onCancel = onCancel
        self._progress = State(initialValue: max(0, min(progress, 1)))
    }

    private var complete: Bool { progress >= 1 }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                if cancelled {
                    HStack {
                        Text("Upload cancelled")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                        Spacer()
                        Button {
                            cancelled = false
                            paused = false
                        } label: {
                            Text("Retry")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(minHeight: 44)
                        }
                        .buttonStyle(VLPressableStyle())
                        .accessibilityLabel("Retry upload")
                    }
                } else {
                    HStack {
                        Text(fileName)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .lineLimit(1)
                        Spacer()
                        Text(complete ? "Done" : "\(Int(progress * 100))%")
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.inkBody)
                    }
                    ProgressView(value: progress)
                        .tint(theme.accent)
                        .accessibilityLabel("Upload progress")
                        .accessibilityValue("\(Int(progress * 100)) percent")
                    HStack {
                        Text(size)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                        Spacer()
                        if !complete {
                            Button {
                                paused.toggle()
                                onPause?(paused)
                            } label: {
                                Text(paused ? "Resume" : "Pause")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                    .frame(minHeight: 44)
                                    .padding(.horizontal, VLSpace.s2)
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(!isEnabled)
                            .accessibilityLabel(paused ? "Resume upload" : "Pause upload")
                            Button {
                                withAnimation(reduceMotion ? nil : VLMotion.easing) { cancelled = true }
                                onCancel?()
                            } label: {
                                Text("Cancel")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(theme.inkMuted)
                                    .frame(minHeight: 44)
                                    .padding(.horizontal, VLSpace.s2)
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(!isEnabled)
                            .accessibilityLabel("Cancel upload")
                        }
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
