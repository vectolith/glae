import SwiftUI

/// Horizontal emoji reaction bar with a glass track, 44pt targets and a selected state.
public struct VLReactionBar: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let reactions: [String]
    private let selected: String?
    private let onPick: (String) -> Void
    @ScaledMetric(relativeTo: .body) private var emojiSize: CGFloat = 18

    public init(
        _ reactions: [String] = ["👍", "❤️", "😂", "🎉", "🔥"],
        selected: String? = nil,
        onPick: @escaping (String) -> Void = { _ in }
    ) {
        self.reactions = reactions
        self.selected = selected
        self.onPick = onPick
    }

    private func spoken(_ emoji: String) -> String {
        switch emoji {
        case "👍": return "Like"
        case "❤️": return "Love"
        case "😂": return "Haha"
        case "🎉": return "Celebrate"
        case "🔥": return "Fire"
        default: return "Reaction"
        }
    }

    public var body: some View {
        HStack(spacing: VLSpace.s1) {
            ForEach(reactions, id: \.self) { emoji in
                let isOn = emoji == selected
                Button {
                    onPick(emoji)
                } label: {
                    Text(emoji)
                        .font(.system(size: emojiSize))
                        .frame(width: 44, height: 44)
                        .background {
                            Circle().fill(isOn ? theme.accent.opacity(0.20) : Color.clear)
                        }
                        .overlay {
                            Circle().strokeBorder(isOn ? theme.accent : Color.clear, lineWidth: VLStroke.underline)
                        }
                        .contentShape(Circle())
                }
                .buttonStyle(VLPressableStyle())
                .accessibilityLabel(spoken(emoji))
                .accessibilityAddTraits(isOn ? [.isSelected] : [])
            }
        }
        .padding(.horizontal, VLSpace.s2)
        .background { VLGlassSurface(.pill) { Color.clear } }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
