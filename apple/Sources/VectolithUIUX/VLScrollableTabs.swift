import SwiftUI

/// Horizontally scrolling tab strip: any number of tabs with an optional count badge on each, an
/// underline on the active tab and 44pt targets, scrolled into view when selected.
public struct VLScrollableTabs: View {
    @Environment(\.vlTheme) private var theme
    private let tabs: [String]
    private let counts: [String?]
    private let disabled: Set<Int>
    @Binding private var selection: Int

    public init(_ tabs: [String], selection: Binding<Int>, counts: [String?] = [], disabled: Set<Int> = []) {
        self.tabs = tabs
        self.counts = counts
        self.disabled = disabled
        self._selection = selection
    }

    public var body: some View {
        ScrollViewReader { proxy in
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: VLSpace.s6) {
                    ForEach(tabs.indices, id: \.self) { index in
                        let on = index == selection
                        let off = disabled.contains(index)
                        Button {
                            withAnimation(.easeOut(duration: VLMotion.normal)) { selection = index }
                        } label: {
                            VStack(spacing: 4) {
                                HStack(spacing: 5) {
                                    Text(tabs[index])
                                        .font(.system(size: 13, weight: on ? .semibold : .regular))
                                        .foregroundStyle(on ? theme.ink : theme.inkMuted)
                                        .lineLimit(1)
                                    if index < counts.count, let count = counts[index], !count.isEmpty {
                                        Text(count)
                                            .font(.system(size: VLTypography.numeric, weight: .semibold))
                                            .monospacedDigit()
                                            .foregroundStyle(on ? theme.onAccent : theme.inkMuted)
                                            .padding(.horizontal, 6)
                                            .padding(.vertical, 1)
                                            .background(on ? theme.accent : theme.surfaceRaised, in: Capsule())
                                    }
                                }
                                Capsule()
                                    .fill(on ? theme.accent : Color.clear)
                                    .frame(width: 24, height: VLStroke.underline)
                            }
                            .frame(minHeight: 44, alignment: .bottom)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                        .disabled(off)
                        .opacity(off ? VLOpacity.disabled : 1)
                        .id(index)
                        .accessibilityLabel(tabs[index])
                        .accessibilityAddTraits(on ? [.isButton, .isSelected] : [.isButton])
                    }
                }
                .padding(.horizontal, VLSpace.s4)
            }
            .onChange(of: selection) { _, next in
                withAnimation(.easeOut(duration: VLMotion.normal)) {
                    proxy.scrollTo(next, anchor: .center)
                }
            }
        }
    }
}
