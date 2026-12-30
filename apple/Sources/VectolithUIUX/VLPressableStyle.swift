import SwiftUI

/// Shared pressed feedback for GLÆ controls: a slight scale and dim using the theme motion token.
public struct VLPressableStyle: ButtonStyle {
    public init() {}

    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.72 : 1)
            .scaleEffect(configuration.isPressed ? 0.98 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
