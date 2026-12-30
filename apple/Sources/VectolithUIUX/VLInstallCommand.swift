import SwiftUI

/// Install command: package-manager tabs, the matching install command in monospace and a copy action.
public struct VLInstallCommand: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var tab: Int = 0
    @State private var copied = false
    private let managers: [String]
    private let commands: [String]
    private let onCopy: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        managers: [String] = ["npm", "pnpm", "yarn"],
        commands: [String] = ["npm install glae", "pnpm add glae", "yarn add glae"],
        onCopy: ((String) -> Void)? = nil
    ) {
        self.managers = managers.isEmpty ? ["npm"] : managers
        self.commands = commands
        self.onCopy = onCopy
    }

    private var activeIndex: Int { min(tab, max(commands.count - 1, 0)) }
    private var activeCommand: String { activeIndex < commands.count ? commands[activeIndex] : "" }

    private func managerLabel(_ index: Int) -> String {
        index < managers.count ? managers[index] : "tab \(index + 1)"
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: VLSpace.s1) {
                ForEach(Array(commands.enumerated()), id: \.offset) { index, _ in
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) {
                            tab = index
                            copied = false
                        }
                    } label: {
                        Text(managerLabel(index))
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(index == tab ? theme.onAccent : theme.inkMuted)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                            .background(index == tab ? theme.accent : Color.clear, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel("\(managerLabel(index)) command")
                    .accessibilityAddTraits(index == tab ? [.isSelected] : [])
                }
                Spacer()
            }
            .padding(.horizontal, VLSpace.s2)
            .padding(.top, VLSpace.s1)
            HStack(spacing: VLSpace.s2) {
                VLIconView(.terminal, size: VLIcon.medium, tint: theme.inkMuted)
                Text(activeCommand)
                    .font(.system(size: captionSize, design: .monospaced))
                    .foregroundStyle(theme.ink)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                Spacer()
                Button {
                    withAnimation(reduceMotion ? nil : VLMotion.easing) { copied = true }
                    onCopy?(activeCommand)
                } label: {
                    VLIconView(copied ? .check : .copy, size: VLIcon.medium, tint: copied ? theme.ink : theme.inkMuted)
                        .frame(width: 44, height: 44)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || activeCommand.isEmpty)
                .accessibilityLabel(copied ? "Command copied" : "Copy command")
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s2)
            .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .padding(VLSpace.s2)
        }
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
