import SwiftUI

/// Person row with avatar, name, subtitle, presence dot, selection and a trailing action.
public struct VLPersonRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Bool
    private let name: String
    private let subtitle: String
    private let online: Bool
    private let actionTitle: String?
    private let onTap: (() -> Void)?
    private let onAction: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Maya Rivera",
        subtitle: String = "@maya · Designer",
        online: Bool = true,
        selected: Bool = false,
        actionTitle: String? = nil,
        onTap: (() -> Void)? = nil,
        onAction: (() -> Void)? = nil
    ) {
        self.name = name
        self.subtitle = subtitle
        self.online = online
        self.actionTitle = actionTitle
        self.onTap = onTap
        self.onAction = onAction
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s3) {
                ZStack(alignment: .bottomTrailing) {
                    ZStack {
                        Circle().fill(theme.surfaceRaised)
                        Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                        Text(String(name.prefix(1)))
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(theme.ink)
                    }
                    .frame(width: 40, height: 40)
                    Circle()
                        .fill(online ? theme.accent : theme.inkFaint)
                        .frame(width: 10, height: 10)
                        .overlay(Circle().strokeBorder(theme.canvas, lineWidth: 2))
                }
                .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 1) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    Text(subtitle)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                        .lineLimit(1)
                }
                Spacer(minLength: VLSpace.s2)
            }
            .contentShape(Rectangle())
            .onTapGesture {
                guard isEnabled else { return }
                selected.toggle()
                onTap?()
            }
            if let actionTitle, let onAction {
                Button(action: onAction) {
                    Text(actionTitle)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                        .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("\(actionTitle) \(name)")
            }
        }
        .padding(.horizontal, VLSpace.s3)
        .frame(maxWidth: .infinity, minHeight: 56)
        .background(selected ? theme.surfaceRaised : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.medium))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("\(name), \(subtitle), \(online ? "online" : "offline")")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }
}
