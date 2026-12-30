import SwiftUI

/// Contact card with avatar, name, role, company, contact actions and expandable details.
public struct VLContactCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var open: Bool
    private let name: String
    private let role: String
    private let company: String
    private let email: String
    private let phone: String?
    private let onEmail: (() -> Void)?
    private let onCall: (() -> Void)?
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Maya Rivera",
        role: String = "Product Designer",
        company: String = "GLÆ Studio",
        email: String = "maya@example.com",
        phone: String? = nil,
        expanded: Bool = false,
        onEmail: (() -> Void)? = nil,
        onCall: (() -> Void)? = nil,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.role = role
        self.company = company
        self.email = email
        self.phone = phone
        self.onEmail = onEmail
        self.onCall = onCall
        self.onToggle = onToggle
        self._open = State(initialValue: expanded)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                HStack(spacing: VLSpace.s3) {
                    ZStack {
                        Circle().fill(theme.surfaceRaised)
                        Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                        Text(String(name.prefix(1)))
                            .font(.system(size: 18, weight: .semibold))
                            .foregroundStyle(theme.ink)
                    }
                    .frame(width: 52, height: 52)
                    .accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(name)
                            .font(.system(size: titleSize * 0.8, weight: .semibold))
                            .foregroundStyle(theme.ink)
                        Text("\(role) · \(company)")
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                    }
                    Spacer(minLength: VLSpace.s2)
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { open.toggle() }
                        onToggle?(open)
                    } label: {
                        Image(systemName: open ? "chevron.up" : "chevron.down")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(open ? "Hide details" : "Show details")
                }
                if open {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(email)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkBody)
                        if let phone {
                            Text(phone)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                        }
                    }
                    .transition(.opacity)
                }
                HStack(spacing: VLSpace.s2) {
                    Button { onEmail?() } label: {
                        Text("Email")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Email \(name)")
                    if let onCall {
                        Button(action: onCall) {
                            Text("Call")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(theme.surfaceRaised, in: Capsule())
                                .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("Call \(name)")
                    }
                }
            }
            .padding(VLSpace.s4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
