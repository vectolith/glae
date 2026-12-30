import SwiftUI

/// Command palette: a search field over a filtered list of commands with icons, shortcut hints
/// and keyboard-style selection.
public struct VLCommandPalette: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var query: String = ""
    @State private var selected: Int = 0
    private let placeholder: String
    private let commands: [String]
    private let shortcuts: [String]
    private let onRun: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        placeholder: String = "Type a command",
        commands: [String] = ["New file", "Search components", "Toggle theme", "Open settings", "Copy link"],
        shortcuts: [String] = ["⌘N", "⌘F", "⌘T", "⌘,", "⌘C"],
        onRun: ((String) -> Void)? = nil
    ) {
        self.placeholder = placeholder
        self.commands = commands
        self.shortcuts = shortcuts
        self.onRun = onRun
    }

    private var results: [Int] {
        let q = query.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if q.isEmpty { return Array(commands.indices) }
        return commands.indices.filter { commands[$0].lowercased().contains(q) }
    }

    private func shortcut(_ index: Int) -> String {
        index < shortcuts.count ? shortcuts[index] : ""
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: VLSpace.s2) {
                VLIconView(.search, size: VLIcon.medium, tint: theme.inkMuted)
                TextField(placeholder, text: $query)
                    .font(.system(size: bodySize))
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .accessibilityLabel("Command search")
                    .onChange(of: query) { _, _ in selected = 0 }
                if !query.isEmpty {
                    Button { query = "" } label: {
                        VLIconView(.closeCircle, size: VLIcon.medium, tint: theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("Clear search")
                }
            }
            .padding(.horizontal, VLSpace.s3)
            .overlay(Rectangle().fill(theme.line).frame(height: VLStroke.hairline), alignment: .bottom)
            let visible = results
            if visible.isEmpty {
                VStack(spacing: VLSpace.s2) {
                    VLIconView(.search, size: VLIcon.large, tint: theme.inkFaint)
                    Text("No matching commands")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                .frame(maxWidth: .infinity, minHeight: 88)
                .accessibilityLabel("No matching commands")
            } else {
                VStack(alignment: .leading, spacing: 0) {
                    ForEach(Array(visible.enumerated()), id: \.offset) { position, index in
                        let isSelected = position == selected
                        Button {
                            withAnimation(reduceMotion ? nil : VLMotion.easing) { selected = position }
                            onRun?(commands[index])
                        } label: {
                            HStack(spacing: VLSpace.s2) {
                                VLIconView(.terminal, size: VLIcon.small, tint: isSelected ? theme.onAccent : theme.inkMuted)
                                Text(commands[index])
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(isSelected ? theme.onAccent : theme.ink)
                                    .lineLimit(1)
                                Spacer()
                                if !shortcut(index).isEmpty {
                                    Text(shortcut(index))
                                        .font(.system(size: captionSize, design: .monospaced))
                                        .foregroundStyle(isSelected ? theme.onAccent : theme.inkMuted)
                                }
                            }
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(isSelected ? theme.accent : Color.clear, in: RoundedRectangle(cornerRadius: VLRadius.small, style: .continuous))
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("\(commands[index])\(shortcut(index).isEmpty ? "" : ", shortcut \(shortcut(index))")")
                        .accessibilityAddTraits(isSelected ? [.isSelected] : [])
                    }
                }
                .padding(VLSpace.s1)
            }
        }
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
