import SwiftUI

/// Attachment row tile with a kind icon, file name, meta and upload, failed or remove states.
public struct VLAttachmentTile: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    public enum Kind { case file, image, audio }
    public enum UploadState { case done, uploading, failed }
    private let name: String
    private let meta: String
    private let kind: Kind
    private let state: UploadState
    private let onRemove: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ name: String,
        meta: String = "1.2 MB",
        kind: Kind = .file,
        state: UploadState = .done,
        onRemove: (() -> Void)? = nil
    ) {
        self.name = name
        self.meta = meta
        self.kind = kind
        self.state = state
        self.onRemove = onRemove
    }

    private var symbol: String {
        switch kind {
        case .file: return "doc.fill"
        case .image: return "photo.fill"
        case .audio: return "waveform"
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            Image(systemName: symbol)
                .font(.system(size: VLIcon.large))
                .foregroundStyle(theme.inkMuted)
                .frame(width: 40, height: 40)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .overlay {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                }
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Text(state == .uploading ? "Uploading…" : meta)
                    .font(.system(size: captionSize))
                    .foregroundStyle(state == .failed ? theme.danger : theme.inkMuted)
                    .lineLimit(1)
            }
            Spacer(minLength: VLSpace.s2)
            switch state {
            case .uploading:
                Image(systemName: "arrow.up.circle")
                    .font(.system(size: VLIcon.large))
                    .foregroundStyle(theme.inkMuted)
            case .failed:
                Image(systemName: "exclamationmark.circle")
                    .font(.system(size: VLIcon.large))
                    .foregroundStyle(theme.danger)
            case .done:
                if let onRemove {
                    Button(action: onRemove) {
                        Image(systemName: "xmark")
                            .font(.system(size: VLIcon.small, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Remove \(name)")
                }
            }
        }
        .padding(.leading, VLSpace.s3)
        .padding(.trailing, onRemove != nil && state == .done ? VLSpace.s1 : VLSpace.s4)
        .frame(minHeight: 60)
        .background { VLGlassSurface(.surface) { Color.clear } }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
