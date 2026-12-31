import SwiftUI

/// Star rating control with adjustable accessibility value and keyboard-friendly buttons.
public struct VLRating: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var value: Int
    private let maximum: Int
    @Environment(\.isEnabled) private var isEnabled

    public init(value: Binding<Int>, maximum: Int = 5) {
        self._value = value
        self.maximum = maximum
    }

    public var body: some View {
        HStack(spacing: VLSpace.s1) {
            ForEach(1...maximum, id: \.self) { star in
                Button {
                    withAnimation(VLMotion.fast) {
                        value = star
                    }
                } label: {
                    Image(systemName: star <= value ? "star.fill" : "star")
                        .font(.system(size: VLIcon.large))
                        .foregroundStyle(star <= value ? theme.ink : theme.inkMuted)
                        .frame(minWidth: 44, minHeight: 44)
                }
                .buttonStyle(.plain)
                .accessibilityLabel("\(star) star\(star == 1 ? "" : "s")")
                .accessibilityAddTraits(star <= value ? [.isSelected] : [])
            }
        }
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Rating")
        .accessibilityValue("\(value) of \(maximum)")
        .accessibilityAdjustableAction { direction in
            switch direction {
            case .increment: value = min(maximum, value + 1)
            case .decrement: value = max(0, value - 1)
            @unknown default: break
            }
        }
    }
}
