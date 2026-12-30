import SwiftUI

/// Attendee row with an avatar, name, role, organizer badge and RSVP control.
public struct VLAttendeeRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var response: Int
    private let name: String
    private let role: String
    private let organizer: Bool
    private let onRespond: ((String) -> Void)?
    private let states = ["accepted", "pending", "declined"]
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Ada",
        role: String = "Design",
        organizer: Bool = true,
        response: String = "accepted",
        onRespond: ((String) -> Void)? = nil
    ) {
        self.name = name
        self.role = role
        self.organizer = organizer
        self.onRespond = onRespond
        self._response = State(initialValue: states.firstIndex(of: response) ?? 0)
    }

    private var symbol: VLSymbol {
        switch response {
        case 0: return .checkCircle
        case 1: return .clock
        default: return .closeCircle
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            ZStack {
                Circle().fill(theme.surfaceRaised)
                Text(String(name.prefix(1)))
                    .font(.system(size: captionSize, weight: .bold))
                    .foregroundStyle(theme.ink)
            }
            .frame(width: 36, height: 36)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 4) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    if organizer {
                        Text("Organizer")
                            .font(.system(size: captionSize - 1, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .padding(.horizontal, VLSpace.s2)
                            .padding(.vertical, 2)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                }
                Text(role)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            }
            Spacer()
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { response = (response + 1) % 3 }
                onRespond?(states[response])
            } label: {
                HStack(spacing: VLSpace.s1) {
                    VLIconView(symbol, size: VLIcon.medium, tint: response == 2 ? theme.danger : theme.ink)
                    Text(states[response].capitalized)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(response == 2 ? theme.danger : theme.ink)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(theme.surfaceRaised, in: Capsule())
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("\(name), \(states[response]). Tap to change response")
        }
        .padding(.horizontal, VLSpace.s3)
        .padding(.vertical, VLSpace.s2)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
