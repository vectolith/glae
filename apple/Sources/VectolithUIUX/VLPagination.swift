import SwiftUI

/// Page stepper with previous/next buttons and numbered page pills.
public struct VLPagination: View {
    @Binding private var page: Int
    private let totalPages: Int
    private let compact: Bool

    public init(page: Binding<Int>, totalPages: Int, compact: Bool = false) {
        self._page = page
        self.totalPages = max(1, totalPages)
        self.compact = compact
    }

    private var visiblePages: [Int] {
        let span = compact ? 1 : 2
        return Array(max(1, page - span)...min(totalPages, page + span))
    }

    public var body: some View {
        HStack(spacing: VLSpace.s1) {
            arrow("chevron.left", label: "Previous page", enabled: page > 1) { page -= 1 }
            if !compact {
                ForEach(visiblePages, id: \.self) { value in
                    Button { withAnimation(VLMotion.easing) { page = value } } label: {
                        Text("\(value)")
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .monospacedDigit()
                            .frame(minWidth: 44, minHeight: 44)
                            .foregroundStyle(value == page ? VLColor.black : VLColor.white)
                            .background(value == page ? VLColor.white : Color.clear, in: Capsule())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Page \(value)")
                    .accessibilityAddTraits(value == page ? [.isSelected] : [])
                }
            } else {
                Text("Page \(page) of \(totalPages)")
                    .font(.system(size: VLTypography.caption, weight: .semibold)).monospacedDigit()
                    .foregroundStyle(VLColor.white).frame(minHeight: 44)
                    .accessibilityLabel("Page \(page) of \(totalPages)")
            }
            arrow("chevron.right", label: "Next page", enabled: page < totalPages) { page += 1 }
        }
    }

    private func arrow(_ glyph: String, label: String, enabled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: glyph)
                .font(.system(size: VLIcon.small, weight: .semibold))
                .foregroundStyle(VLColor.white)
                .frame(minWidth: 44, minHeight: 44)
                .background(Color.white.opacity(0.06), in: Circle())
                .overlay(Circle().strokeBorder(VLColor.line, lineWidth: 1))
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(label)
    }
}
