import SwiftUI

/// Row that slides to reveal one trailing action, destructive or neutral.
public struct VLSwipeAction<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let destructive: Bool
    private let onAction: () -> Void
    private let content: Content
    @State private var revealed = false

    public init(
        _ title: String,
        onAction: @escaping () -> Void,
        destructive: Bool = false,
        @ViewBuilder content: () -> Content
    ) {
        self.title = title
        self.destructive = destructive
        self.onAction = onAction
        self.content = content()
    }

    public var body: some View {
        content
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(theme.canvas)
            .offset(x: revealed ? -92 : 0)
            .gesture(
                DragGesture(minimumDistance: 12).onEnded { gesture in
                    withAnimation(.easeOut(duration: VLMotion.normal)) {
                        if gesture.translation.width < -30 { revealed = true }
                        if gesture.translation.width > 30 { revealed = false }
                    }
                }
            )
            .overlay(alignment: .trailing) {
                Button {
                    withAnimation(.easeOut(duration: VLMotion.normal)) { revealed = false }
                    onAction()
                } label: {
                    Text(title)
                        .vlFont(VLTypography.caption, weight: .semibold)
                        .foregroundStyle(destructive ? theme.danger : theme.ink)
                        .frame(width: 92)
                        .frame(maxHeight: .infinity)
                        .background(theme.surfaceRaised)
                }
                .buttonStyle(.plain)
                .opacity(revealed ? 1 : 0)
                .accessibilityLabel(title)
            }
            .clipShape(RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
    }
}
