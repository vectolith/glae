import SwiftUI

/// Sort control that opens a menu of sort options with the active choice marked and a direction toggle.
public struct VLSortMenu: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var open = false
    @State private var selected: Int
    @State private var ascending: Bool
    private let options: [String]
    private let onSelect: ((Int, Bool) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body

    public init(
        options: [String] = ["Newest", "Price", "Rating"],
        selected: Int = 0,
        ascending: Bool = true,
        onSelect: ((Int, Bool) -> Void)? = nil
    ) {
        self.options = options
        self.onSelect = onSelect
        self._selected = State(initialValue: selected)
        self._ascending = State(initialValue: ascending)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Button {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { open.toggle() }
            } label: {
                HStack(spacing: VLSpace.s1) {
                    Text("Sort · \(options.indices.contains(selected) ? options[selected] : "Newest")")
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Image(systemName: open ? "chevron.up" : "chevron.down")
                        .font(.system(size: 10, weight: .semibold))
                        .foregroundStyle(theme.inkMuted)
                }
                .padding(.horizontal, VLSpace.s3)
                .frame(minHeight: 44)
                .background(theme.surfaceRaised, in: Capsule())
                .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("Sort by \(options.indices.contains(selected) ? options[selected] : "Newest")")
            .accessibilityHint(open ? "Double tap to close the menu" : "Double tap to choose a sort option")

            if open {
                VStack(spacing: 0) {
                    ForEach(Array(options.enumerated()), id: \.offset) { index, option in
                        Button {
                            selected = index
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { open = false }
                            onSelect?(index, ascending)
                        } label: {
                            HStack {
                                Text(option)
                                    .font(.system(size: bodySize, weight: index == selected ? .semibold : .regular))
                                    .foregroundStyle(theme.ink)
                                Spacer()
                                if index == selected {
                                    Image(systemName: "checkmark")
                                        .font(.system(size: 11, weight: .bold))
                                        .foregroundStyle(theme.ink)
                                }
                            }
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                        .accessibilityAddTraits(index == selected ? [.isSelected] : [])
                        if index < options.count - 1 {
                            Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                        }
                    }
                    Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                    Button {
                        ascending.toggle()
                        onSelect?(selected, ascending)
                    } label: {
                        HStack(spacing: VLSpace.s1) {
                            Image(systemName: ascending ? "arrow.up" : "arrow.down")
                                .font(.system(size: 11, weight: .semibold))
                            Text(ascending ? "Ascending" : "Descending")
                                .font(.system(size: captionSize, weight: .semibold))
                        }
                        .foregroundStyle(theme.ink)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(ascending ? "Sort ascending, double tap to switch" : "Sort descending, double tap to switch")
                }
                .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.medium).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                .transition(.opacity)
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
