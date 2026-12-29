import SwiftUI

/// Glass top bar for any app: leading content on the left, actions on the right, one hairline under it.
public struct VLTopBar<Leading: View, Trailing: View>: View {
    @Environment(\.vlTheme) private var theme
    private let leading: Leading
    private let trailing: Trailing
    private let compact: Bool
    private let scrolled: Bool

    public init(
        compact: Bool = false,
        scrolled: Bool = false,
        @ViewBuilder leading: () -> Leading,
        @ViewBuilder trailing: () -> Trailing
    ) {
        self.leading = leading()
        self.trailing = trailing()
        self.compact = compact
        self.scrolled = scrolled
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            leading
            Spacer(minLength: VLSpace.s2)
            trailing
        }
        .padding(.horizontal, VLSpace.s4)
        .frame(minHeight: compact ? 44 : 52)
        .background {
            ZStack {
                Rectangle().fill(.ultraThinMaterial)
                LinearGradient(
                    colors: [
                        theme.ink.opacity(scrolled ? 0.09 : 0.05),
                        theme.ink.opacity(0.02)
                    ],
                    startPoint: .top, endPoint: .bottom
                )
            }
        }
        .overlay(alignment: .top) { theme.ink.opacity(0.12).frame(height: VLStroke.hairline) }
        .overlay(alignment: .bottom) { theme.line.frame(height: VLStroke.hairline) }
        .zIndex(Double(VLZ.header))
        .animation(.easeOut(duration: VLMotion.fast), value: scrolled)
    }
}
