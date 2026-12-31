import SwiftUI

/// Round or extended Liquid Glass floating action button.
public struct VLFloatingActionButton: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let label: String?
    private let onTap: () -> Void
    private let enabled: Bool

    public init(label: String? = nil, onTap: @escaping () -> Void, enabled: Bool = true) {
        self.label = label
        self.onTap = onTap
        self.enabled = enabled
    }

    private var isActive: Bool { isEnabled && enabled }

    public var body: some View {
        Button(action: onTap) {
            HStack(spacing: VLSpace.s2) {
                Image(systemName: "plus").font(.system(size: VLIcon.large, weight: .semibold))
                if let label {
                    Text(label).font(.system(size: VLTypography.body, weight: .semibold))
                }
            }
            .foregroundStyle(theme.ink)
            .padding(.horizontal, label == nil ? 0 : VLSpace.s4)
            .frame(minWidth: 56, minHeight: 56)
            .background { VLGlassSurface(.pill, interactive: true) { Color.clear } }
        }
        .buttonStyle(FABStyle())
        .disabled(!isActive)
        .opacity(isActive ? 1 : VLOpacity.disabled)
        .accessibilityLabel(label ?? "Add")
    }
}

private struct FABStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.94 : 1)
            .animation(VLMotion.easing, value: configuration.isPressed)
    }
}
