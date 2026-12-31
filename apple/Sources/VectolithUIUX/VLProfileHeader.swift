import SwiftUI

/// Profile header: avatar, name with an optional verified mark, handle, bio, stats row and actions.
public struct VLProfileHeader: View {
    @Environment(\.vlTheme) private var theme
    private let name: String
    private let handle: String
    private let bio: String
    private let initial: String
    private let verified: Bool
    private let stats: [(String, String)]
    private let primaryTitle: String
    private let secondaryTitle: String?
    private let compact: Bool
    private let loading: Bool
    private let onPrimary: () -> Void
    private let onSecondary: (() -> Void)?

    public init(
        name: String,
        handle: String,
        initial: String,
        bio: String = "",
        verified: Bool = false,
        stats: [(String, String)] = [],
        primaryTitle: String = "Follow",
        secondaryTitle: String? = "Message",
        compact: Bool = false,
        loading: Bool = false,
        onPrimary: @escaping () -> Void,
        onSecondary: (() -> Void)? = nil
    ) {
        self.name = name
        self.handle = handle
        self.bio = bio
        self.initial = initial
        self.verified = verified
        self.stats = stats
        self.primaryTitle = primaryTitle
        self.secondaryTitle = secondaryTitle
        self.compact = compact
        self.loading = loading
        self.onPrimary = onPrimary
        self.onSecondary = onSecondary
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    Circle().fill(theme.surfaceRaised)
                    Circle().strokeBorder(theme.line, lineWidth: 1)
                    Text(initial)
                        .font(.system(size: compact ? 15 : 20, weight: .bold))
                        .foregroundStyle(theme.ink)
                }
                .frame(width: compact ? 44 : 64, height: compact ? 44 : 64)
                .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    HStack(spacing: VLSpace.s1) {
                        Text(name)
                            .font(.system(size: VLTypography.title, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .lineLimit(1)
                        if verified {
                            VLVerifiedMark(size: VLIcon.medium)
                        }
                    }
                    Text(handle)
                        .font(.system(size: VLTypography.caption))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer(minLength: 0)
            }
            if !compact && !bio.isEmpty {
                Text(bio)
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(theme.inkBody)
                    .fixedSize(horizontal: false, vertical: true)
            }
            if !stats.isEmpty {
                HStack(spacing: VLSpace.s4) {
                    ForEach(stats.indices, id: \.self) { index in
                        VStack(alignment: .leading, spacing: 2) {
                            Text(stats[index].1)
                                .font(.system(size: VLTypography.numeric, weight: .semibold))
                                .monospacedDigit()
                                .foregroundStyle(theme.ink)
                            Text(stats[index].0)
                                .font(.system(size: VLTypography.caption))
                                .foregroundStyle(theme.inkMuted)
                        }
                    }
                }
                .accessibilityElement(children: .combine)
            }
            HStack(spacing: VLSpace.s2) {
                Button {
                    onPrimary()
                } label: {
                    HStack(spacing: VLSpace.s2) {
                        if loading {
                            ProgressView().tint(theme.onAccent).scaleEffect(0.8)
                        }
                        Text(primaryTitle).font(.system(size: 13, weight: .semibold))
                    }
                    .foregroundStyle(theme.onAccent)
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .background(theme.accent, in: Capsule())
                }
                .buttonStyle(.plain)
                .disabled(loading)
                .accessibilityLabel(primaryTitle)
                .accessibilityValue(loading ? "Loading" : "")
                if let secondaryTitle, let onSecondary {
                    Button { onSecondary() } label: {
                        VLGlassSurface(.pill, interactive: true) {
                            Text(secondaryTitle)
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(maxWidth: .infinity, minHeight: 44)
                        }
                    }
                    .buttonStyle(.plain)
                    .disabled(loading)
                    .opacity(loading ? VLOpacity.disabled : 1)
                    .accessibilityLabel(secondaryTitle)
                }
            }
        }
        .padding(VLSpace.s4)
        .accessibilityElement(children: .contain)
    }
}
