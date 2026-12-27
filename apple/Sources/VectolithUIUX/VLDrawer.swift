import SwiftUI

/// Side drawer over a scrim: glass panel sliding in from the leading edge with a title and a close control.
public struct VLDrawer<Content: View>: View {
    private let title: String
    private let open: Bool
    private let onClose: () -> Void
    private let content: Content

    public init(title: String, open: Bool, onClose: @escaping () -> Void, @ViewBuilder content: () -> Content) {
        self.title = title
        self.open = open
        self.onClose = onClose
        self.content = content()
    }

    public var body: some View {
        ZStack(alignment: .leading) {
            if open {
                Color.black.opacity(VLOpacity.scrim).ignoresSafeArea().onTapGesture(perform: onClose)
                VStack(alignment: .leading, spacing: VLSpace.s3) {
                    HStack {
                        Text(title).font(.system(size: VLTypography.title, weight: .semibold)).foregroundStyle(VLColor.white)
                        Spacer()
                        Button(action: onClose) {
                            Image(systemName: "xmark").font(.system(size: VLIcon.medium, weight: .semibold)).foregroundStyle(VLColor.mute)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Close")
                    }
                    content
                    Spacer(minLength: 0)
                }
                .padding(VLSpace.s4)
                .frame(maxWidth: 320, maxHeight: .infinity, alignment: .topLeading)
                .background(.ultraThinMaterial)
                .overlay(alignment: .trailing) { VLColor.line.frame(width: VLStroke.hairline) }
                .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
                .transition(.move(edge: .leading))
            }
        }
        .animation(.easeOut(duration: VLMotion.normal), value: open)
    }
}
