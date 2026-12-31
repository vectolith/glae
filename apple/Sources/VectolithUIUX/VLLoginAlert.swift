import SwiftUI

/// New sign-in alert: device, location and time of a sign-in with approve and deny buttons that
/// resolve the card to a result line.
public struct VLLoginAlert: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var outcome: Int?
    private let device: String
    private let location: String
    private let time: String
    private let onApprove: (() -> Void)?
    private let onDeny: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        device: String = "MacBook Air",
        location: String = "Lagos, NG",
        time: String = "Today, 14:02",
        onApprove: (() -> Void)? = nil,
        onDeny: (() -> Void)? = nil
    ) {
        self.device = device
        self.location = location
        self.time = time
        self.onApprove = onApprove
        self.onDeny = onDeny
    }

    private var resultText: String? {
        switch outcome {
        case 1: return "Approved. Other sessions were signed out."
        case 2: return "Secured. Every session was signed out and a password reset is on its way."
        default: return nil
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(spacing: VLSpace.s3) {
                VLIconView(.shield, size: VLIcon.large, tint: outcome == 2 ? theme.danger : theme.accent)
                    .frame(width: 40, height: 40)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                    .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                VStack(alignment: .leading, spacing: 2) {
                    Text("New sign-in")
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text("\(device) · \(location)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkBody)
                        .lineLimit(1)
                    Text(time)
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer(minLength: 0)
            }
            if let resultText {
                Text(resultText)
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(theme.ink)
                    .frame(maxWidth: .infinity, alignment: .leading)
            } else {
                HStack(spacing: VLSpace.s2) {
                    Button {
                        outcome = 1
                        onApprove?()
                    } label: {
                        Text("This was me")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("This was me, approve the sign-in")
                    Button {
                        outcome = 2
                        onDeny?()
                    } label: {
                        Text("Not me")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.surfaceRaised, in: Capsule())
                            .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Not me, secure the account")
                }
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
