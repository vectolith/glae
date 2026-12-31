import SwiftUI

/// Row for a token, collection or setting: leading icon, name, subtitle, trailing value and a 44pt minimum height.
public struct VLListRow<Leading: View>: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let subtitle: String?
    private let trailing: String?
    private let enabled: Bool
    private let onTap: (() -> Void)?
    private let leading: Leading

    public init(
        title: String,
        subtitle: String? = nil,
        trailing: String? = nil,
        enabled: Bool = true,
        onTap: (() -> Void)? = nil,
        @ViewBuilder leading: () -> Leading
    ) {
        self.title = title
        self.subtitle = subtitle
        self.trailing = trailing
        self.enabled = enabled
        self.onTap = onTap
        self.leading = leading()
    }

    private var isActive: Bool { isEnabled && enabled }

    private var rowContent: some View {
        HStack(spacing: 12) {
            leading
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.system(size: VLTypography.body, weight: .semibold)).foregroundStyle(theme.ink)
                if let subtitle {
                    Text(subtitle).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                }
            }
            Spacer(minLength: 8)
            if let trailing {
                Text(trailing).font(.system(size: VLTypography.body)).foregroundStyle(theme.ink)
            }
        }
        .padding(.vertical, 8)
        .frame(minHeight: 44)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
    }

    public var body: some View {
        Group {
            if let onTap {
                Button(action: onTap) { rowContent }.buttonStyle(.plain)
            } else {
                rowContent
            }
        }
        .disabled(!isActive)
        .opacity(isActive ? 1 : VLOpacity.disabled)
    }
}
