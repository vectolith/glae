import SwiftUI

/// Colour picker: a wrapped grid of swatches with a selected ring and check badge, each painted
/// from its hex value and announced by a colour name.
public struct VLColorPicker: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var current: String
    private let colors: [String]
    private let title: String
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        colors: [String] = ["#111111", "#3A3A3C", "#8E8E93", "#C7C7CC", "#F5F5F3", "#F2E8D5", "#B7C9B1", "#F3B7A1"],
        selected: String = "#111111",
        title: String = "Colour",
        onSelect: ((String) -> Void)? = nil
    ) {
        self.colors = colors
        self.title = title
        self.onSelect = onSelect
        self._current = State(initialValue: selected)
    }

    private func color(_ hex: String) -> Color {
        var s = hex.trimmingCharacters(in: CharacterSet(charactersIn: "#"))
        if s.count == 3 { s = s.map { "\($0)\($0)" }.joined() }
        let digits = Array(s)
        func byte(_ index: Int) -> Double {
            guard index + 1 < digits.count, let v = Int(String(digits[index...index + 1]), radix: 16) else { return 0 }
            return Double(v) / 255.0
        }
        return Color(.sRGB, red: byte(0), green: byte(2), blue: byte(4), opacity: 1)
    }

    private var columns: [GridItem] { Array(repeating: GridItem(.flexible(), spacing: VLSpace.s3), count: 4) }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer(minLength: VLSpace.s2)
                Text(current.uppercased())
                    .font(.system(size: captionSize, weight: .medium))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkMuted)
            }
            LazyVGrid(columns: columns, spacing: VLSpace.s3) {
                ForEach(colors, id: \.self) { hex in
                    let isOn = hex == current
                    Button {
                        current = hex
                        onSelect?(hex)
                    } label: {
                        ZStack(alignment: .bottomTrailing) {
                            Circle()
                                .fill(color(hex))
                                .frame(width: 44, height: 44)
                            if isOn {
                                Circle()
                                    .strokeBorder(theme.accent, lineWidth: 2.5)
                                    .frame(width: 52, height: 52)
                            }
                            if isOn {
                                Circle()
                                    .fill(theme.surfaceRaised)
                                    .frame(width: 20, height: 20)
                                    .overlay(Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                                    .overlay(VLIconView(.check, size: VLIcon.small, tint: theme.ink))
                            }
                        }
                        .frame(width: 52, height: 52)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Colour \(hex)")
                    .accessibilityAddTraits(isOn ? [.isSelected] : [])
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
