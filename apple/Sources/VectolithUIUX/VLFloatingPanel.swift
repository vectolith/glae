import SwiftUI

/// Floating panel with a header, a collapse toggle and body content that sits over the current screen.
public struct VLFloatingPanel: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var collapsed: Bool
    private let title: String
    private let lines: [String]
    private let onToggle: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Inspector",
        lines: [String] = ["Selected: Card", "Tokens: 10", "Last edited: now"],
        collapsed: Bool = false,
        onToggle: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.lines = lines
        self.onToggle = onToggle
        self._collapsed = State(initialValue: collapsed)
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: VLSpace.s2) {
                    Image(systemName: "circle.fill")
                        .font(.system(size: 6))
                        .foregroundStyle(theme.inkMuted)
                        .accessibilityHidden(true)
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Spacer()
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { collapsed.toggle() }
                        onToggle?(collapsed)
                    } label: {
                        Image(systemName: collapsed ? "chevron.up" : "chevron.down")
                            .frame(width: 44, height: 44)
                            .foregroundStyle(theme.ink)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(collapsed ? "Expand panel" : "Collapse panel")
                }
                .padding(.horizontal, VLSpace.s3)
                if !collapsed {
                    Divider().overlay(theme.line)
                    VStack(alignment: .leading, spacing: VLSpace.s2) {
                        ForEach(lines, id: \.self) { line in
                            Text(line)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                        }
                    }
                    .padding(VLSpace.s3)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
