import SwiftUI

/// Inset grouped list of selectable rows with an optional header, footer and separators.
public struct VLGroupedList: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Int?
    private let header: String?
    private let rows: [String]
    private let footer: String?
    private let onSelect: ((Int) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        header: String? = "Account",
        rows: [String] = ["Profile", "Notifications", "Privacy"],
        footer: String? = nil,
        selected: Int? = nil,
        onSelect: ((Int) -> Void)? = nil
    ) {
        self.header = header
        self.rows = rows
        self.footer = footer
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            if let header {
                Text(header.uppercased())
                    .font(.system(size: captionSize, weight: .semibold))
                    .tracking(0.6)
                    .foregroundStyle(theme.inkMuted)
                    .padding(.horizontal, VLSpace.s2)
            }
            VLGlassSurface(.surface) {
                VStack(spacing: 0) {
                    if rows.isEmpty {
                        Text("Nothing here yet")
                            .font(.system(size: bodySize))
                            .foregroundStyle(theme.inkMuted)
                            .frame(maxWidth: .infinity, minHeight: 56)
                            .padding(.horizontal, VLSpace.s4)
                    } else {
                        ForEach(Array(rows.enumerated()), id: \.offset) { index, row in
                            let on = index == selected
                            Button {
                                selected = index
                                onSelect?(index)
                            } label: {
                                HStack {
                                    Text(row)
                                        .font(.system(size: bodySize, weight: on ? .semibold : .regular))
                                        .foregroundStyle(theme.ink)
                                    Spacer()
                                    if on {
                                        Image(systemName: "checkmark")
                                            .font(.system(size: 12, weight: .bold))
                                            .foregroundStyle(theme.ink)
                                    } else {
                                        Image(systemName: "chevron.right")
                                            .font(.system(size: 11, weight: .semibold))
                                            .foregroundStyle(theme.inkMuted)
                                    }
                                }
                                .padding(.horizontal, VLSpace.s4)
                                .frame(minHeight: 44)
                                .background(on ? theme.surfaceRaised : Color.clear)
                                .contentShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                            .disabled(!isEnabled)
                            .accessibilityAddTraits(on ? [.isSelected] : [])
                            if index < rows.count - 1 {
                                Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                                    .padding(.leading, VLSpace.s4)
                            }
                        }
                    }
                }
            }
            if let footer {
                Text(footer)
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
                    .padding(.horizontal, VLSpace.s2)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
