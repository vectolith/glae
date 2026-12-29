import SwiftUI

/// Row for a token, collection or setting: leading icon, name, subtitle, trailing value and a 44pt minimum height.
public struct VLListRow<Leading: View, Trailing: View>: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let subtitle: String?
    private let leading: Leading
    private let trailing: Trailing

    public init(
        title: String,
        subtitle: String? = nil,
        @ViewBuilder leading: () -> Leading,
        @ViewBuilder trailing: () -> Trailing
    ) {
        self.title = title
        self.subtitle = subtitle
        self.leading = leading()
        self.trailing = trailing()
    }

    public var body: some View {
        HStack(spacing: 12) {
            leading
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.system(size: VLTypography.body, weight: .semibold)).foregroundStyle(theme.ink)
                if let subtitle {
                    Text(subtitle).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                }
            }
            Spacer(minLength: 8)
            trailing
        }
        .padding(.vertical, 8)
        .frame(minHeight: 44)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
    }
}
