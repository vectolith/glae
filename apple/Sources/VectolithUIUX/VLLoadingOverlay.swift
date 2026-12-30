import SwiftUI

/// Loading overlay with a spinner or progress bar, a status message and a cancel action over dimmed content.
public struct VLLoadingOverlay: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    private let message: String
    private let progress: Double?
    private let visible: Bool
    private let onCancel: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        message: String = "Uploading…",
        progress: Double? = nil,
        visible: Bool = true,
        onCancel: (() -> Void)? = nil
    ) {
        self.message = message
        self.progress = progress.map { min(1, max(0, $0)) }
        self.visible = visible
        self.onCancel = onCancel
    }

    public var body: some View {
        if visible {
            ZStack {
                Rectangle()
                    .fill(theme.scrim.opacity(VLOpacity.scrim))
                    .accessibilityHidden(true)
                VLGlassSurface(.surface) {
                    VStack(spacing: VLSpace.s3) {
                        if let progress {
                            GeometryReader { geo in
                                ZStack(alignment: .leading) {
                                    Capsule().fill(theme.line)
                                    Capsule().fill(theme.accent).frame(width: max(0, geo.size.width * progress))
                                }
                            }
                            .frame(width: 160, height: 6)
                            .accessibilityHidden(true)
                            Text("\(Int((progress * 100).rounded()))%")
                                .font(.system(size: captionSize, weight: .semibold))
                                .monospacedDigit()
                                .foregroundStyle(theme.inkMuted)
                        } else {
                            ProgressView()
                                .progressViewStyle(.circular)
                                .tint(theme.accent)
                                .accessibilityHidden(true)
                        }
                        Text(message)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .multilineTextAlignment(.center)
                        if let onCancel {
                            Button(action: onCancel) {
                                Text("Cancel")
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                    .padding(.horizontal, VLSpace.s4)
                                    .frame(minHeight: 44)
                                    .background(theme.surfaceRaised, in: Capsule())
                                    .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("Cancel \(message)")
                        }
                    }
                    .padding(VLSpace.s4)
                    .frame(minWidth: 220)
                }
            }
            .accessibilityElement(children: .contain)
            .accessibilityAddTraits(.isModal)
        }
    }
}
