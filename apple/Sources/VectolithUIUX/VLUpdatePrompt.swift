import SwiftUI

/// Update prompt with version number, a release note list and later / update actions.
public struct VLUpdatePrompt: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var dismissed = false
    @State private var downloading = false
    @State private var ready = false
    private let version: String
    private let notes: [String]
    private let onLater: (() -> Void)?
    private let onUpdate: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        version: String = "Version 1.1.0",
        notes: [String] = ["New components and layouts", "Faster showcase search", "Bug fixes and polish"],
        onLater: (() -> Void)? = nil,
        onUpdate: (() -> Void)? = nil
    ) {
        self.version = version
        self.notes = notes
        self.onLater = onLater
        self.onUpdate = onUpdate
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                if dismissed {
                    Text("Update postponed")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                } else {
                    Text("Update available")
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(version)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                    VStack(alignment: .leading, spacing: VLSpace.s1) {
                        ForEach(notes, id: \.self) { note in
                            HStack(alignment: .top, spacing: VLSpace.s2) {
                                Text("•").foregroundStyle(theme.inkMuted).accessibilityHidden(true)
                                Text(note)
                                    .font(.system(size: captionSize))
                                    .foregroundStyle(theme.inkBody)
                            }
                        }
                    }
                    if downloading {
                        VStack(alignment: .leading, spacing: VLSpace.s2) {
                            ProgressView()
                                .tint(theme.accent)
                            Text(ready ? "Update ready — restart to apply" : "Downloading update…")
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                        }
                        .accessibilityElement(children: .combine)
                        .accessibilityLabel(ready ? "Update ready" : "Downloading update")
                    }
                    HStack(spacing: VLSpace.s2) {
                        Button {
                            onUpdate?()
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { downloading = true }
                            DispatchQueue.main.asyncAfter(deadline: .now() + VLMotion.normal * 4) { ready = true }
                        } label: {
                            HStack(spacing: 4) {
                                if ready { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                                Text(ready ? "Update ready" : (downloading ? "Downloading…" : "Update"))
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(theme.onAccent)
                            }
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                                .background(downloading ? theme.inkMuted : theme.accent, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled || downloading)
                        .accessibilityLabel("Update now")
                        Spacer()
                        Button {
                            onLater?()
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { dismissed = true }
                        } label: {
                            Text("Later")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.inkMuted)
                                .frame(minHeight: 44)
                                .padding(.horizontal, VLSpace.s3)
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(downloading)
                        .accessibilityLabel("Remind me later")
                    }
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
