import SwiftUI

/// Safe area inset container: pins a native Liquid Glass bar to the leading, trailing, top or
/// bottom safe edge with a hairline separator, keeping scrolling content clear of it.
public struct VLSafeAreaInset<Content: View, Bar: View>: View {
    @Environment(\.vlTheme) private var theme
    public enum Edge: String { case top, bottom, leading, trailing }
    private let edge: Edge
    private let visible: Bool
    private let content: Content
    private let bar: Bar

    public init(
        edge: Edge = .bottom,
        visible: Bool = true,
        @ViewBuilder bar: () -> Bar,
        @ViewBuilder content: () -> Content
    ) {
        self.edge = edge
        self.visible = visible
        self.content = content()
        self.bar = bar()
    }

    private var barView: some View {
        bar
            .padding(.horizontal, edge == .top || edge == .bottom ? VLSpace.s3 : VLSpace.s2)
            .padding(.vertical, edge == .top || edge == .bottom ? VLSpace.s2 : VLSpace.s3)
            .frame(maxWidth: edge == .top || edge == .bottom ? .infinity : nil)
            .glassEffect(VLGlass.regular(theme), in: Rectangle())
            .overlay(
                Rectangle()
                    .fill(theme.line)
                    .frame(width: edge == .top || edge == .bottom ? nil : VLStroke.hairline, height: edge == .top || edge == .bottom ? VLStroke.hairline : nil),
                alignment: edge == .top ? .bottom : edge == .bottom ? .top : edge == .leading ? .trailing : .leading
            )
    }

    public var body: some View {
        switch edge {
        case .top:
            content.safeAreaInset(edge: .top, spacing: 0) { if visible { barView } }
        case .bottom:
            content.safeAreaInset(edge: .bottom, spacing: 0) { if visible { barView } }
        case .leading:
            content.safeAreaInset(edge: .leading, spacing: 0) { if visible { barView } }
        case .trailing:
            content.safeAreaInset(edge: .trailing, spacing: 0) { if visible { barView } }
        }
    }
}
