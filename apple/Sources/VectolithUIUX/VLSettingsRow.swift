import SwiftUI

/// Settings row with an optional glyph tile, detail line, value, toggle or chevron accessory.
public struct VLSettingsRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let detail: String?
    private let icon: String
    private let value: String?
    private let destructive: Bool
    private let showsChevron: Bool
    private let isOn: Binding<Bool>?
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ title: String,
        detail: String? = nil,
        icon: String = "",
        value: String? = nil,
        destructive: Bool = false,
        showsChevron: Bool = true,
        isOn: Binding<Bool>? = nil,
        onTap: (() -> Void)? = nil
    ) {
        self.title = title
        self.detail = detail
        self.icon = icon
        self.value = value
        self.destructive = destructive
        self.showsChevron = showsChevron
        self.isOn = isOn
        self.onTap = onTap
    }

    @ViewBuilder private var rowContent: some View {
        HStack(spacing: VLSpace.s3) {
            if !icon.isEmpty {
                Text(icon)
                    .font(.system(size: VLTypography.caption, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .frame(width: 32, height: 32)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                    .overlay {
                        RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                            .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                    }
                    .accessibilityHidden(true)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .regular))
                    .foregroundStyle(destructive ? theme.danger : theme.ink)
                if let detail {
                    Text(detail)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                        .lineLimit(2)
                }
            }
            Spacer(minLength: VLSpace.s2)
            if let value {
                Text(value)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
            }
            if let isOn {
                Button {
                    isOn.wrappedValue.toggle()
                } label: {
                    ZStack(alignment: isOn.wrappedValue ? .trailing : .leading) {
                        Capsule()
                            .fill(isOn.wrappedValue ? theme.accent : theme.lineStrong)
                            .frame(width: 46, height: 28)
                        Circle()
                            .fill(isOn.wrappedValue ? theme.onAccent : theme.ink)
                            .frame(width: 22, height: 22)
                            .padding(3)
                    }
                    .frame(width: 52, height: 44)
                    .animation(.easeOut(duration: VLMotion.fast), value: isOn.wrappedValue)
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel(title)
                .accessibilityValue(isOn.wrappedValue ? "On" : "Off")
                .accessibilityAddTraits(isOn.wrappedValue ? [.isSelected] : [])
            } else if showsChevron && onTap != nil {
                Image(systemName: "chevron.right")
                    .font(.system(size: VLIcon.small, weight: .semibold))
                    .foregroundStyle(theme.inkMuted)
                    .accessibilityHidden(true)
            }
        }
        .padding(.horizontal, VLSpace.s4)
        .frame(minHeight: 56)
        .contentShape(Rectangle())
    }

    public var body: some View {
        Group {
            if let onTap {
                Button(action: onTap) { rowContent }
                    .buttonStyle(VLPressableStyle())
            } else {
                rowContent
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
