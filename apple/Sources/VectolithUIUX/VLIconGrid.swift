import SwiftUI

/// Grid of developer icons from the shared icon map, each tile a button with glyph and name.
public struct VLIconGrid: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected: String?
    private let icons: [VLSymbol]
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        icons: [VLSymbol] = [.terminal, .code, .gitBranch, .gitCommit, .gitMerge, .gitDiff, .bug, .build, .science, .package, .rocket, .container, .database, .server, .cloud, .webhook, .api, .lockOpen, .memory, .wifi, .network, .pipeline, .checklist, .key],
        onSelect: ((String) -> Void)? = nil
    ) {
        self.icons = icons
        self.onSelect = onSelect
    }

    private let columns = [GridItem(.adaptive(minimum: 68), spacing: VLSpace.s2)]

    public var body: some View {
        LazyVGrid(columns: columns, spacing: VLSpace.s2) {
            ForEach(icons, id: \.self) { icon in
                let active = selected == icon.rawValue
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = icon.rawValue }
                    onSelect?(icon.rawValue)
                } label: {
                    VStack(spacing: VLSpace.s1) {
                        VLIconView(icon, size: VLIcon.large, tint = active ? theme.onAccent : theme.ink)
                        Text(icon.rawValue)
                            .font(.system(size: captionSize - 1))
                            .foregroundStyle(active ? theme.onAccent : theme.inkMuted)
                            .lineLimit(1)
                            .minimumScaleFactor(0.7)
                    }
                    .frame(maxWidth: .infinity, minHeight: 64)
                    .padding(.horizontal, 4)
                    .background(active ? theme.accent : theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel("Icon \(icon.rawValue)")
                .accessibilityAddTraits(active ? [.isSelected] : [])
            }
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
