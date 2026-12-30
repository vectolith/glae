import SwiftUI

/// Log viewer with level filter chips and a monospace list of timestamped log lines.
public struct VLLogViewer: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var filter: String = "All"
    private let entries: [String]
    private let onFilter: ((String) -> Void)?
    private let levels = ["All", "Info", "Warn", "Error"]
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        entries: [String] = ["12:04:01 INFO  build started", "12:04:03 WARN  cache cold", "12:04:07 ERROR deploy failed", "12:04:09 INFO  retry queued"],
        onFilter: ((String) -> Void)? = nil
    ) {
        self.entries = entries
        self.onFilter = onFilter
    }

    private var visible: [String] {
        filter == "All" ? entries : entries.filter { $0.contains(filter.uppercased()) }
    }

    private func tint(_ line: String) -> Color {
        if line.contains("ERROR") { return theme.danger }
        if line.contains("WARN") { return theme.ink }
        return theme.inkBody
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: VLSpace.s2) {
                    ForEach(levels, id: \.self) { level in
                        let active = filter == level
                        Button {
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { filter = level }
                            onFilter?(level)
                        } label: {
                            Text(level)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(active ? theme.onAccent : theme.ink)
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                                .background(active ? theme.accent : theme.surfaceRaised, in: Capsule())
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("Show \(level) logs")
                        .accessibilityAddTraits(active ? [.isSelected] : [])
                    }
                }
            }
            VStack(alignment: .leading, spacing: 4) {
                ForEach(Array(visible.enumerated()), id: \.offset) { _, line in
                    Text(line)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(tint(line))
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                if visible.isEmpty {
                    Text("No \(filter.lowercased()) logs")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
