import SwiftUI

/// Immunisation record row: vaccine name, dose and date with a done, due or overdue status and a
/// mark-done action.
public struct VLVaccineRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    public enum Status { case done, due, overdue }
    @State private var current: Status
    private let name: String
    private let dose: String
    private let date: String
    private let onLog: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "Hepatitis B",
        dose: String = "Dose 2 of 3",
        date: String = "12 Jan 2027",
        status: Status = .due,
        onLog: (() -> Void)? = nil
    ) {
        self.name = name
        self.dose = dose
        self.date = date
        self.onLog = onLog
        self._current = State(initialValue: status)
    }

    private var symbol: VLSymbol {
        switch current {
        case .done: return .checkCircle
        case .due: return .clock
        case .overdue: return .warning
        }
    }

    private var tone: Color {
        switch current {
        case .done: return theme.accent
        case .due: return theme.inkMuted
        case .overdue: return theme.danger
        }
    }

    private var label: String {
        switch current {
        case .done: return "Done"
        case .due: return "Due"
        case .overdue: return "Overdue"
        }
    }

    public var body: some View {
        HStack(alignment: .center, spacing: VLSpace.s3) {
            VLIconView(symbol, size: VLIcon.large, tint: tone)
                .frame(width: 40, height: 40)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Text("\(dose) · \(date)")
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
            }
            Spacer(minLength: VLSpace.s2)
            if current == .done {
                Text(label)
                    .font(.system(size: captionSize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .padding(.horizontal, VLSpace.s2)
                    .frame(minHeight: 32)
                    .background(theme.surfaceRaised, in: Capsule())
                    .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            } else {
                Button {
                    current = .done
                    onLog?()
                } label: {
                    Text("Mark done")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.onAccent)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.accent, in: Capsule())
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Mark \(name) \(dose) done")
            }
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(name), \(dose), \(date), \(label)")
    }
}
