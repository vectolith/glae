import SwiftUI

/// Floating Liquid Glass tab bar for any app: 2 to 5 destinations plus an overflow menu, each with an
/// icon and an optional label, count badge or notification dot, and one active item.
public struct VLBottomNav: View {
    public struct Item: Identifiable {
        public let id: String
        public let title: String
        public let symbol: String
        public let badge: String?
        public let dot: Bool

        public init(_ title: String, symbol: String, id: String? = nil, badge: String? = nil, dot: Bool = false) {
            self.title = title
            self.symbol = symbol
            self.id = id ?? title
            self.badge = badge
            self.dot = dot
        }
    }

    private let items: [Item]
    @Binding private var selection: Int
    private let showsLabels: Bool
    private let maxTabs: Int
    @Environment(\.isEnabled) private var isEnabled

    public init(items: [Item], selection: Binding<Int>, showsLabels: Bool = true, maxTabs: Int = 5) {
        self.items = items
        self._selection = selection
        self.showsLabels = showsLabels
        self.maxTabs = max(2, maxTabs)
    }

    private var visible: [Int] {
        items.count <= maxTabs ? Array(items.indices) : Array(0..<(maxTabs - 1))
    }

    private var overflow: [Int] {
        items.count <= maxTabs ? [] : Array((maxTabs - 1)..<items.count)
    }

    public var body: some View {
        VLGlassSurface(.pill) {
            HStack(spacing: 4) {
                ForEach(visible, id: \.self) { index in tab(index) }
                if !overflow.isEmpty {
                    Menu {
                        ForEach(overflow, id: \.self) { index in
                            Button {
                                selection = index
                            } label: {
                                Label(items[index].title, systemImage: items[index].symbol)
                            }
                        }
                    } label: {
                        Image(systemName: "ellipsis")
                            .font(.system(size: VLIcon.medium, weight: .semibold))
                            .foregroundStyle(overflow.contains(selection) ? VLColor.white : VLColor.mute)
                            .frame(minWidth: 44, minHeight: 44)
                            .contentShape(Rectangle())
                    }
                    .accessibilityLabel("More tabs")
                }
            }
            .padding(6)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
        .accessibilityElement(children: .contain)
    }

    private func tab(_ index: Int) -> some View {
        let item = items[index]
        let on = selection == index
        return Button {
            selection = index
        } label: {
            VStack(spacing: 2) {
                Image(systemName: item.symbol)
                    .font(.system(size: VLIcon.medium, weight: .semibold))
                    .overlay(alignment: .topTrailing) {
                        if let badge = item.badge {
                            Text(badge)
                                .font(.system(size: 9, weight: .bold))
                                .monospacedDigit()
                                .foregroundStyle(VLColor.black)
                                .padding(.horizontal, 4)
                                .frame(minWidth: 16, minHeight: 16)
                                .background(VLColor.white, in: Capsule())
                                .offset(x: 10, y: -6)
                        } else if item.dot {
                            Circle().fill(VLColor.white).frame(width: 7, height: 7).offset(x: 4, y: -2)
                        }
                    }
                if showsLabels {
                    Text(item.title)
                        .font(.system(size: VLTypography.caption, weight: on ? .semibold : .regular))
                        .lineLimit(1)
                }
            }
            .foregroundStyle(on ? VLColor.white : VLColor.mute)
            .padding(.horizontal, showsLabels ? 8 : 0)
            .frame(minWidth: 44, minHeight: 44)
            .background(on ? Color.white.opacity(0.10) : Color.clear, in: Capsule())
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(item.title + (item.badge.map { ", \($0) new" } ?? "") + (item.dot ? ", unread" : ""))
        .accessibilityAddTraits(on ? [.isButton, .isSelected] : [.isButton])
    }
}
