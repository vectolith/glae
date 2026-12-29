import SwiftUI

/// Overlapping circular avatars with a count badge for the people beyond the visible limit.
/// Supports compact sizing, pressed and focused feedback, a disabled state and an empty state.
public struct VLAvatarStack: View {
    @Environment(\.vlTheme) private var theme
    private let initials: [String]
    private let maxVisible: Int
    private let compact: Bool
    private let enabled: Bool
    private let onTap: ((Int) -> Void)?

    @State private var focusedIndex: Int?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .caption) private var numericSize: CGFloat = VLTypography.numeric

    public init(
        _ initials: [String],
        maxVisible: Int = 3,
        compact: Bool = false,
        enabled: Bool = true,
        onTap: ((Int) -> Void)? = nil
    ) {
        self.initials = initials
        self.maxVisible = maxVisible
        self.compact = compact
        self.enabled = enabled
        self.onTap = onTap
    }

    private var visible: [String] { Array(initials.prefix(maxVisible)) }
    private var overflow: Int { max(0, initials.count - maxVisible) }
    private var diameter: CGFloat { compact ? 24 : 32 }
    private var overlap: CGFloat { compact ? -8 : -10 }
    private var interactive: Bool { onTap != nil && enabled }

    private var combinedLabel: String {
        let names = visible.map { $0.prefix(1).uppercased() }.joined(separator: ", ")
        return overflow > 0 ? "\(initials.count) people: \(names), plus \(overflow) more" : "\(initials.count) people: \(names)"
    }

    public var body: some View {
        Group {
            if initials.isEmpty {
                HStack(spacing: VLSpace.s2) {
                    Circle()
                        .strokeBorder(theme.line, style: StrokeStyle(lineWidth: VLStroke.hairline, dash: [3, 3]))
                        .frame(width: diameter, height: diameter)
                        .overlay {
                            Image(systemName: "person")
                                .font(.system(size: VLIcon.small, weight: .medium))
                                .foregroundStyle(theme.inkMuted)
                        }
                    Text("No people")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel("No people")
            } else {
                HStack(spacing: overlap) {
                    ForEach(visible.indices, id: \.self) { index in
                        avatar(visible[index], index: index)
                    }
                    if overflow > 0 {
                        Text("+\(overflow)")
                            .font(.system(size: numericSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.ink)
                            .lineLimit(1)
                            .frame(width: diameter, height: diameter)
                            .background(theme.surfaceRaised, in: Circle())
                            .overlay { Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline) }
                            .accessibilityLabel("\(overflow) more")
                    }
                }
                .accessibilityElement(children: interactive ? .contain : .ignore)
                .accessibilityLabel(interactive ? "" : combinedLabel)
            }
        }
        .opacity(interactive || onTap == nil ? 1 : VLOpacity.disabled)
        .accessibilityHidden(!enabled && onTap != nil)
    }

    @ViewBuilder
    private func avatar(_ name: String, index: Int) -> some View {
        let circle = Text(name.prefix(1).uppercased())
            .font(.system(size: compact ? captionSize : numericSize, weight: .semibold))
            .foregroundStyle(theme.ink)
            .frame(width: diameter, height: diameter)
            .background(theme.surfaceRaised, in: Circle())
            .overlay {
                Circle().strokeBorder(
                    focusedIndex == index && interactive ? theme.accent : theme.line,
                    lineWidth: focusedIndex == index && interactive ? VLFocus.width : VLStroke.hairline
                )
            }
            .contentShape(Circle())

        if let onTap {
            Button { onTap(index) } label: {
                circle
            }
            .buttonStyle(VLAvatarStackPressStyle())
            .focused($focusedIndex, equals: index)
            .disabled(!enabled)
            .accessibilityLabel("\(name), person \(index + 1) of \(initials.count)")
            .accessibilityAddTraits(.isButton)
        } else {
            circle
                .accessibilityHidden(true)
        }
    }
}

private struct VLAvatarStackPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.93 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
