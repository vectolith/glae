import SwiftUI

/// Multi-select checklist: a titled glass card of toggleable rows with a selected count.
public struct VLMultiSelectList: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let title: String
    private let options: [String]
    private let selected: [String]
    private let onSelectionChange: ([String]) -> Void
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ title: String,
        options: [String],
        selected: [String],
        onSelectionChange: @escaping ([String]) -> Void = { _ in }
    ) {
        self.title = title
        self.options = options
        self.selected = selected
        self.onSelectionChange = onSelectionChange
    }

    private func toggle(_ option: String) {
        var next = selected
        if let index = next.firstIndex(of: option) {
            next.remove(at: index)
        } else {
            next.append(option)
        }
        onSelectionChange(next)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack {
                Text(title)
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(theme.inkMuted)
                Spacer()
                Text("\(selected.count) of \(options.count) selected")
                    .font(.system(size: captionSize))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkMuted)
            }
            VStack(spacing: 0) {
                ForEach(options, id: \.self) { option in
                    let isOn = selected.contains(option)
                    Button {
                        toggle(option)
                    } label: {
                        HStack(spacing: VLSpace.s3) {
                            ZStack {
                                RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                    .fill(isOn ? theme.accent : Color.clear)
                                    .frame(width: 22, height: 22)
                                RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                                    .strokeBorder(isOn ? Color.clear : theme.lineStrong, lineWidth: VLStroke.hairline)
                                    .frame(width: 22, height: 22)
                                if isOn {
                                    Image(systemName: "checkmark")
                                        .font(.system(size: 11, weight: .bold))
                                        .foregroundStyle(theme.onAccent)
                                }
                            }
                            Text(option)
                                .font(.system(size: bodySize))
                                .foregroundStyle(theme.ink)
                            Spacer()
                        }
                        .padding(.horizontal, VLSpace.s4)
                        .frame(minHeight: 44)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel(option)
                    .accessibilityValue(isOn ? "Selected" : "Not selected")
                    .accessibilityAddTraits(isOn ? [.isSelected] : [])
                    if option != options.last {
                        Divider().overlay(theme.line).padding(.leading, VLSpace.s4)
                    }
                }
            }
            .padding(.vertical, VLSpace.s1)
            .background { VLGlassSurface(.surface) { Color.clear } }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
