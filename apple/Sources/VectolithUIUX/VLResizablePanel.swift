import SwiftUI

/// Panel whose width is adjusted by dragging a hairline handle.
public struct VLResizablePanel<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var width: CGFloat
    private let minWidth: CGFloat
    private let maxWidth: CGFloat
    private let content: Content
    @State private var startWidth: CGFloat?
    @State private var dragging = false

    public init(width: Binding<CGFloat>, minWidth: CGFloat = 220, maxWidth: CGFloat = 520, @ViewBuilder content: () -> Content) {
        self._width = width
        self.minWidth = minWidth
        self.maxWidth = maxWidth
        self.content = content()
    }

    public var body: some View {
        HStack(spacing: 0) {
            content.frame(width: width).frame(maxHeight: .infinity)
            Rectangle()
                .fill(dragging ? theme.accent : theme.lineStrong)
                .frame(width: VLFocus.width)
                .frame(maxHeight: .infinity)
                .padding(.horizontal, 8)
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 1)
                        .onChanged { value in
                            if startWidth == nil { startWidth = width }
                            dragging = true
                            width = min(maxWidth, max(minWidth, (startWidth ?? width) + value.translation.width))
                        }
                        .onEnded { _ in
                            dragging = false
                            startWidth = nil
                        }
                )
                .animation(.easeOut(duration: VLMotion.fast), value: dragging)
                .accessibilityElement()
                .accessibilityLabel("Resize panel")
                .accessibilityValue("\(Int(width)) points")
                .accessibilityAdjustableAction { direction in
                    switch direction {
                    case .increment: width = min(maxWidth, width + 20)
                    case .decrement: width = max(minWidth, width - 20)
                    @unknown default: break
                    }
                }
        }
    }
}
