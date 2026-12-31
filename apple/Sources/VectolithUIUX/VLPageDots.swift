import SwiftUI

/// Page indicator dots with the active page elongated.
public struct VLPageDots: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var page: Int
    private let count: Int

    public init(count: Int, page: Binding<Int>) {
        self.count = count
        self._page = page
    }

    public var body: some View {
        HStack(spacing: VLSpace.s2) {
            ForEach(0..<count, id: \.self) { index in
                Button {
                    withAnimation(VLMotion.easing) { page = index }
                } label: {
                    Capsule()
                        .fill(index == page ? theme.accent : theme.inkMuted.opacity(VLOpacity.thumb))
                        .frame(width: index == page ? 22 : 8, height: 8)
                        .frame(minWidth: 44, minHeight: 44, alignment: .center)
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Page \(index + 1) of \(count)")
                .accessibilityAddTraits(index == page ? [.isSelected] : [])
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Page navigation")
    }
}
