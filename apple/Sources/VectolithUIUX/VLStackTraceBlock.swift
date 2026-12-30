import SwiftUI

/// Error stack trace block with exception message, location, frame list and copy button.
public struct VLStackTraceBlock: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var copied = false
    @State private var expanded = true
    private let message: String
    private let location: String
    private let frames: [String]
    private let onCopy: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        message: String = "TypeError: cannot read property 'theme'",
        location: String = "App.swift:42",
        frames: [String] = ["App.view(_:) · App.swift:42", "App.body · App.swift:18", "SwiftUI · run()"],
        onCopy: (() -> Void)? = nil
    ) {
        self.message = message
        self.location = location
        self.frames = frames
        self.onCopy = onCopy
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(alignment: .top, spacing: VLSpace.s2) {
                VLIconView(.bug, size: VLIcon.medium, tint: theme.danger)
                VStack(alignment: .leading, spacing: 2) {
                    Text(message)
                        .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.danger)
                    Text(location)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { copied = true }
                    onCopy?()
                } label: {
                    VLIconView(copied ? .check : .copy, size: VLIcon.medium, tint = copied ? theme.ink : theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(copied ? "Trace copied" : "Copy stack trace")
            }
            if expanded {
                VStack(alignment: .leading, spacing: 3) {
                    ForEach(Array(frames.enumerated()), id: \.offset) { index, frame in
                        Text("\(index + 1)  \(frame)")
                            .font(.system(size: captionSize, design: .monospaced))
                            .foregroundStyle(index == 0 ? theme.ink : theme.inkBody)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
                .padding(VLSpace.s3)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            }
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { expanded.toggle() }
            } label: {
                Text(expanded ? "Hide frames" : "Show \(frames.count) frames")
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.inkMuted)
                    .frame(minHeight: 44)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(expanded ? "Hide stack frames" : "Show stack frames")
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.danger.opacity(0.35), lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
