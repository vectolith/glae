import SwiftUI

/// Round or extended Liquid Glass floating action button.
public struct VLFloatingActionButton: View {
    @Environment(\.vlTheme) private var theme
    private let title: String?
    private let systemImage: String
    private let action: () -> Void
    @Environment(\.isEnabled) private var isEnabled

    public init(_ systemImage: String, title: String? = nil, action: @escaping () -> Void) {
        self.systemImage = systemImage
        self.title = title
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            HStack(spacing: VLSpace.s2) {
                Image(systemName: systemImage).font(.system(size: VLIcon.large, weight: .semibold))
                if let title {
                    Text(title).font(.system(size: VLTypography.body, weight: .semibold))
                }
            }
            .foregroundStyle(theme.ink)
            .padding(.horizontal, title == nil ? 0 : VLSpace.s4)
            .frame(minWidth: 56, minHeight: 56)
            .background { VLGlassSurface(.pill) { Color.clear } }
            .shadow(color: theme.scrim.opacity(0.42), radius: 15, y: 10)
        }
        .buttonStyle(FABStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel(title ?? systemImage.replacingOccurrences(of: ".fill", with: ""))
    }
}

private struct FABStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.94 : 1)
            .animation(VLMotion.easing, value: configuration.isPressed)
    }
}
