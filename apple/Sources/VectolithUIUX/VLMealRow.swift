import SwiftUI

/// Meal log row: meal name and description with calories and macros, and a Log button that switches
/// to a logged state.
public struct VLMealRow: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var logged: Bool
    private let title: String
    private let items: String
    private let calories: String
    private let protein: String
    private let carbs: String
    private let fat: String
    private let onLog: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Lunch",
        items: String = "Rice, beans and plantain",
        calories: String = "520 kcal",
        protein: String = "21 g",
        carbs: String = "64 g",
        fat: String = "14 g",
        loggedInitially: Bool = false,
        onLog: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.items = items
        self.calories = calories
        self.protein = protein
        self.carbs = carbs
        self.fat = fat
        self.onLog = onLog
        self._logged = State(initialValue: loggedInitially)
    }

    public var body: some View {
        HStack(alignment: .center, spacing: VLSpace.s3) {
            VLIconView(.fire, size: VLIcon.large, tint: logged ? theme.accent : theme.inkMuted)
                .frame(width: 40, height: 40)
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                Text(items)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .lineLimit(1)
                Text("\(calories) · P \(protein) · C \(carbs) · F \(fat)")
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkBody)
                    .lineLimit(1)
            }
            Spacer(minLength: VLSpace.s2)
            Button {
                logged.toggle()
                onLog?(logged)
            } label: {
                HStack(spacing: VLSpace.s1) {
                    VLIconView(logged ? .check : .add, size: VLIcon.small, tint: logged ? theme.ink : theme.onAccent)
                    Text(logged ? "Logged" : "Log")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(logged ? theme.ink : theme.onAccent)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(logged ? theme.surfaceRaised : theme.accent, in: Capsule())
                .overlay(Capsule().strokeBorder(logged ? theme.line : theme.accent, lineWidth: VLStroke.hairline))
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel(logged ? "\(title) logged, tap to undo" : "Log \(title)")
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
