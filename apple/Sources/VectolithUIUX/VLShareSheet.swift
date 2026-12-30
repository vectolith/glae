import SwiftUI

/// Share sheet with an item preview, a row of share destinations and secondary actions such as copy link and cancel.
public struct VLShareSheet: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var picked: String?
    @State private var status: String
    private let title: String
    private let subtitle: String
    private let targets: [String]
    private let onShare: ((String) -> Void)?
    private let onCopyLink: (() -> Void)?
    private let onCancel: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "GLÆ — Components",
        subtitle: String = "glae.pages.dev · 24 items",
        targets: [String] = ["Copy", "Messages", "Mail", "Save"],
        onShare: ((String) -> Void)? = nil,
        onCopyLink: (() -> Void)? = nil,
        onCancel: (() -> Void)? = nil
    ) {
        self.title = title
        self.subtitle = subtitle
        self.targets = targets
        self.onShare = onShare
        self.onCopyLink = onCopyLink
        self.onCancel = onCancel
        self._status = State(initialValue: subtitle)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack(spacing: VLSpace.s3) {
                    RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                        .fill(theme.surfaceRaised)
                        .frame(width: 44, height: 44)
                        .overlay(Text("Æ").font(.system(size: bodySize, weight: .semibold)).foregroundStyle(theme.ink))
                        .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(title)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(status)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Spacer()
                }
                Divider().overlay(theme.line)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: VLSpace.s3) {
                        ForEach(targets, id: \.self) { target in
                            Button {
                                withAnimation(reduceMotion ? nil : VLMotion.easing) {
                                    picked = target
                                    status = "Shared to \(target)"
                                }
                                onShare?(target)
                            } label: {
                                VStack(spacing: VLSpace.s1) {
                                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                                        .fill(picked == target ? theme.accent : theme.surfaceRaised)
                                        .frame(width: 52, height: 52)
                                        .overlay(Text(String(target.prefix(1)))
                                            .font(.system(size: bodySize, weight: .semibold))
                                            .foregroundStyle(picked == target ? theme.onAccent : theme.ink))
                                    Text(target)
                                        .font(.system(size: captionSize))
                                        .foregroundStyle(theme.inkBody)
                                        .lineLimit(1)
                                }
                                .frame(minWidth: 56, minHeight: 44)
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("Share to \(target)")
                            .accessibilityAddTraits(picked == target ? [.isSelected] : [])
                        }
                    }
                }
                Divider().overlay(theme.line)
                HStack(spacing: VLSpace.s2) {
                    Button {
                        status = "Link copied"
                        onCopyLink?()
                    } label: {
                        Text("Copy link")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Copy link")
                    Spacer()
                    Button {
                        status = "Cancelled"
                        onCancel?()
                    } label: {
                        Text("Cancel")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Cancel share")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .allowsHitTesting(isEnabled)
    }
}
