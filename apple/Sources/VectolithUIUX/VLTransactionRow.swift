import SwiftUI

/// Transaction row with a category icon, merchant name, date and signed amount.
public struct VLTransactionRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let subtitle: String
    private let amount: String
    private let incoming: Bool
    private let pending: Bool
    private let icon: VLSymbol
    private let onTap: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Coffee Lab",
        subtitle: String = "Today · 09:24",
        amount: String = "-$4.80",
        incoming: Bool = false,
        pending: Bool = false,
        icon: VLSymbol = .receipt,
        onTap: (() -> Void)? = nil
    ) {
        self.title = title
        self.subtitle = subtitle
        self.amount = amount
        self.incoming = incoming
        self.pending = pending
        self.icon = icon
        self.onTap = onTap
    }

    private var accessibilityText: String {
        pending ? "\(title), \(subtitle), \(amount), pending" : "\(title), \(subtitle), \(amount)"
    }

    public var body: some View {
        Button {
            onTap?()
        } label: {
            HStack(spacing: VLSpace.s3) {
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                    VLIconView(icon, size: VLIcon.medium, tint: incoming ? theme.ink : theme.inkMuted)
                }
                .frame(width: 40, height: 40)
                .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(subtitle)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                VStack(alignment: .trailing, spacing: 2) {
                    Text(amount)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(incoming ? theme.ink : (pending ? theme.inkMuted : theme.inkBody))
                    if pending {
                        Text("Pending")
                            .font(.system(size: captionSize - 1, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .padding(.horizontal, VLSpace.s2)
                            .padding(.vertical, 2)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s2)
            .frame(minHeight: 44)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel(accessibilityText)
    }
}
