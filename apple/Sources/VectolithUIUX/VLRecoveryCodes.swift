import SwiftUI

/// Recovery codes: a two-column grid of one-time backup codes with a copy-all button that confirms
/// with a check and a copied label.
public struct VLRecoveryCodes: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var copied = false
    private let title: String
    private let codes: [String]
    private let copiedLabel: String
    private let onCopy: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        title: String = "Backup codes",
        codes: [String] = ["4F2K-9QMA", "7XPD-2LRT", "J8WN-5VBC", "Q3ZK-8HFM", "B6TR-1YUE", "M9CA-4WSD"],
        copiedLabel: String = "Copied",
        onCopy: (() -> Void)? = nil
    ) {
        self.title = title
        self.codes = codes
        self.copiedLabel = copiedLabel
        self.onCopy = onCopy
    }

    private var columns: [GridItem] { Array(repeating: GridItem(.flexible(), spacing: VLSpace.s2), count: 2) }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.key, size: VLIcon.medium, tint: theme.inkMuted)
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer(minLength: VLSpace.s2)
                Button {
                    copied = true
                    onCopy?()
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        VLIconView(copied ? .check : .copy, size: VLIcon.small, tint: copied ? theme.ink : theme.onAccent)
                        Text(copied ? copiedLabel : "Copy all")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(copied ? theme.ink : theme.onAccent)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(copied ? theme.surfaceRaised : theme.accent, in: Capsule())
                    .overlay(Capsule().strokeBorder(copied ? theme.line : theme.accent, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(copied ? copiedLabel : "Copy all codes")
            }
            if codes.isEmpty {
                Text("No codes left")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            } else {
                LazyVGrid(columns: columns, spacing: VLSpace.s2) {
                    ForEach(codes, id: \.self) { code in
                        Text(code)
                            .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                            .foregroundStyle(theme.ink)
                            .frame(maxWidth: .infinity, minHeight: 40)
                            .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    }
                }
            }
            Text("Each code works once. Keep them somewhere safe.")
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
