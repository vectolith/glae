import SwiftUI

/// Tabbed code block: language tabs over a monospaced code panel with a copy button that confirms
/// with a check.
public struct VLCodeTabs: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var index = 0
    @State private var copied = false
    private let titles: [String]
    private let codes: [String]
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        titles: [String] = ["Swift", "Kotlin"],
        codes: [String] = ["let button = VLButton(\"Continue\") { }", "VLButton(title = \"Continue\", onClick = { })"],
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.titles = titles
        self.codes = codes
        self.onSelect = onSelect
    }

    private var active: Int { codes.isEmpty ? 0 : min(max(index, 0), codes.count - 1) }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s1) {
                ForEach(titles.indices, id: \.self) { tab in
                    let isOn = tab == active
                    Button {
                        index = tab
                        copied = false
                        onSelect?(tab)
                    } label: {
                        VStack(spacing: 4) {
                            Text(titles[tab])
                                .font(.system(size: captionSize, weight: isOn ? .semibold : .medium))
                                .foregroundStyle(isOn ? theme.ink : theme.inkMuted)
                            Rectangle()
                                .fill(isOn ? theme.accent : theme.line)
                                .frame(height: VLStroke.underline)
                        }
                        .padding(.horizontal, VLSpace.s2)
                        .frame(minHeight: 44)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(titles[tab])
                    .accessibilityAddTraits(isOn ? [.isSelected] : [])
                }
                Spacer(minLength: VLSpace.s2)
                Button {
                    copied = true
                } label: {
                    VLIconView(copied ? .check : .copy, size: VLIcon.medium, tint: copied ? theme.accent : theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(copied ? "Copied" : "Copy code")
            }
            if codes.isEmpty {
                Text("No code")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .frame(maxWidth: .infinity, minHeight: 72)
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    Text(codes[active])
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkBody)
                        .padding(VLSpace.s3)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                .accessibilityLabel("\(titles.isEmpty ? "Code" : (active < titles.count ? titles[active] : "Code")) sample: \(codes[active])")
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
