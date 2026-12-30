import SwiftUI

/// File card with a type icon, name, size and a selection toggle.
public struct VLFileCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var selected: Bool
    private let name: String
    private let kind: String
    private let size: String
    private let onSelect: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        name: String = "showcase-spec.pdf",
        kind: String = "PDF",
        size: String = "2.4 MB",
        selected: Bool = false,
        onSelect: ((Bool) -> Void)? = nil
    ) {
        self.name = name
        self.kind = kind
        self.size = size
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
    }

    public var body: some View {
        Button {
            selected.toggle()
            onSelect?(selected)
        } label: {
            HStack(spacing: VLSpace.s3) {
                RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous)
                    .fill(theme.surfaceRaised)
                    .frame(width: 44, height: 44)
                    .overlay(Text(kind).font(.system(size: captionSize - 1, weight: .bold)).foregroundStyle(theme.ink))
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text(name)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    Text("\(kind) · \(size)")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                Spacer()
                Image(systemName: selected ? "checkmark.circle.fill" : "circle")
                    .foregroundStyle(selected ? theme.accent : theme.inkMuted)
                    .accessibilityHidden(true)
            }
            .padding(VLSpace.s3)
            .frame(minHeight: 64)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .strokeBorder(selected ? theme.accent : theme.line, lineWidth: selected ? VLStroke.underline : VLStroke.hairline)
            )
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .accessibilityLabel("\(name), \(kind), \(size)")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
