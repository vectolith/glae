import SwiftUI

/// Subscription row with service name, status pill, renewal detail, price and a manage action.
public struct VLSubscriptionRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    public enum Status { case active, trial, cancelled }
    private let name: String
    private let detail: String
    private let price: String
    private let status: Status
    private let onManage: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "GLÆ Plus",
        detail: String = "Renews Jan 12",
        price: String = "$4.99 / month",
        status: Status = .active,
        onManage: (() -> Void)? = nil
    ) {
        self.name = name
        self.detail = detail
        self.price = price
        self.status = status
        self.onManage = onManage
    }

    private var statusLabel: String {
        switch status {
        case .active: return "Active"
        case .trial: return "Trial"
        case .cancelled: return "Cancelled"
        }
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(spacing: VLSpace.s3) {
                VStack(alignment: .leading, spacing: 3) {
                    HStack(spacing: VLSpace.s2) {
                        Text(name)
                            .font(.system(size: bodySize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text(statusLabel)
                            .font(.system(size: captionSize - 1, weight: .semibold))
                            .foregroundStyle(status == .cancelled ? theme.danger : theme.ink)
                            .padding(.horizontal, VLSpace.s2)
                            .padding(.vertical, 2)
                            .background(theme.surfaceRaised, in: Capsule())
                            .overlay(Capsule().strokeBorder(status == .cancelled ? theme.danger.opacity(0.5) : theme.line, lineWidth: VLStroke.hairline))
                    }
                    Text(detail)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    Text(price)
                        .font(.system(size: captionSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkBody)
                }
                Spacer(minLength: VLSpace.s2)
                Button { onManage?() } label: {
                    Text("Manage")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                        .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Manage \(name) subscription")
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
    }
}
