import SwiftUI

/// Outline panel: a list of symbols in the current file with icons and selection highlighting.
public struct VLOutlinePanel: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var current: String?
    private let title: String
    private let symbols: [String]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Outline",
        symbols: [String] = ["VLSymbol", "VLIconView", "VLBrandMark", "VLButton", "VLCard"],
        selected: String? = nil,
        onSelect: ((String) -> Void)? = nil
    ) {
        self.title = title
        self.symbols = symbols
        self.onSelect = onSelect
        self._current = State(initialValue: selected)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.viewList, size: VLIcon.small, tint: theme.inkMuted)
                Text(title.uppercased())
                    .font(.system(size: captionSize - 1, weight: .semibold))
                    .tracking(0.6)
                    .foregroundStyle(theme.inkMuted)
                Spacer()
            }
            .padding(.horizontal, VLSpace.s3)
            .frame(minHeight: 36)
            ForEach(symbols, id: \.self) { symbol in
                let selected = current == symbol
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { current = symbol }
                    onSelect?(symbol)
                } label: {
                    HStack(spacing: VLSpace.s2) {
                        VLIconView(.code, size: VLIcon.small, tint: selected ? theme.onAccent : theme.inkMuted)
                        Text(symbol)
                            .font(.system(size: captionSize, weight: .semibold, design: .monospaced))
                            .foregroundStyle(selected ? theme.onAccent : theme.ink)
                            .lineLimit(1)
                        Spacer()
                        if selected { VLIconView(.check, size: VLIcon.small, tint: theme.onAccent) }
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(selected ? theme.accent : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Symbol \(symbol)")
                .accessibilityAddTraits(selected ? [.isSelected] : [])
            }
        }
        .padding(.vertical, VLSpace.s1)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
