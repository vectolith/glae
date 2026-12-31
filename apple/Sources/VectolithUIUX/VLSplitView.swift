import SwiftUI

/// Two-pane layout: sidebar and detail separated by a hairline, stacked when compact.
public struct VLSplitView<Side: View, Detail: View>: View {
    @Environment(\.vlTheme) private var theme
    private let sidebarWidth: CGFloat
    private let compact: Bool
    private let side: Side
    private let detail: Detail
    @Environment(\.horizontalSizeClass) private var sizeClass

    public init(
        sidebarWidth: CGFloat = 280,
        compact: Bool = false,
        @ViewBuilder sidebar: () -> Side,
        @ViewBuilder detail: () -> Detail
    ) {
        self.sidebarWidth = sidebarWidth
        self.compact = compact
        self.side = sidebar()
        self.detail = detail()
    }

    public var body: some View {
        if compact || sizeClass == .compact {
            VStack(spacing: 0) { side; detail }
        } else {
            HStack(spacing: 0) {
                side.frame(width: sidebarWidth)
                Rectangle().fill(theme.line).frame(width: 1).accessibilityHidden(true)
                detail.frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            }
        }
    }
}
