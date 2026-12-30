import SwiftUI

/// Package card: package name, version, license, download count and an install toggle.
public struct VLPackageCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var installed: Bool
    private let name: String
    private let version: String
    private let license: String
    private let downloads: String
    private let onInstall: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "glae",
        version: String = "1.0.0",
        license: String = "MIT",
        downloads: String = "12.4k",
        installed: Bool = false,
        onInstall: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.version = version
        self.license = license
        self.downloads = downloads
        self.onInstall = onInstall
        self._installed = State(initialValue: installed)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.package, size: VLIcon.medium, tint: theme.ink)
                VStack(alignment: .leading, spacing: 1) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold, design: .monospaced))
                        .foregroundStyle(theme.ink)
                    Text("v\(version) · \(license)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { installed.toggle() }
                    onInstall?(installed)
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        if installed { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                        Text(installed ? "Installed" : "Install")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(installed ? theme.onAccent : theme.ink)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(installed ? theme.accent : theme.surfaceRaised, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(installed ? "Uninstall \(name)" : "Install \(name)")
                .accessibilityAddTraits(installed ? [.isSelected] : [])
            }
            HStack(spacing: VLSpace.s1) {
                VLIconView(.download, size: VLIcon.small, tint: theme.inkMuted)
                Text("\(downloads) downloads")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
