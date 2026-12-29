import SwiftUI

/// Small keycap showing one keyboard key or shortcut.
public struct VLKbd: View {
    @Environment(\.vlTheme) private var theme
    private let keys: [String]

    public init(_ keys: String...) {
        self.keys = keys
    }

    public var body: some View {
        HStack(spacing: VLSpace.s1) {
            ForEach(keys, id: \.self) { key in
                Text(key)
                    .font(.system(size: VLTypography.caption, weight: .semibold, design: .monospaced))
                    .foregroundStyle(theme.inkBody)
                    .padding(.horizontal, VLSpace.s2)
                    .frame(minWidth: 24, minHeight: 24)
                    .background(theme.ink.opacity(0.06), in: RoundedRectangle(cornerRadius: VLRadius.small))
                    .overlay(RoundedRectangle(cornerRadius: VLRadius.small).stroke(theme.line, lineWidth: 1))
                    .accessibilityLabel(key)
            }
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel("Shortcut " + keys.joined(separator: " "))
    }
}
