import SwiftUI

/// Row of tabs with an underline marking the active one, on 44pt targets.
public struct VLSegmentedTabs: View {
    private let items: [String]
    @Binding private var selection: Int

    public init(items: [String], selection: Binding<Int>) {
        self.items = items
        self._selection = selection
    }

    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 20) {
                ForEach(items.indices, id: \.self) { index in
                    let on = selection == index
                    Button {
                        withAnimation(.easeOut(duration: VLMotion.fast)) { selection = index }
                    } label: {
                        Text(items[index])
                            .font(.system(size: 13, weight: on ? .semibold : .regular))
                            .foregroundStyle(on ? VLColor.white : VLColor.mute)
                            .padding(.horizontal, 2)
                            .frame(minHeight: 44)
                            .overlay(alignment: .bottom) {
                                if on { Rectangle().fill(VLColor.white).frame(height: VLStroke.underline) }
                            }
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(items[index])
                    .accessibilityAddTraits(on ? [.isButton, .isSelected] : [.isButton])
                }
            }
        }
        .overlay(alignment: .bottom) { Rectangle().fill(VLColor.line).frame(height: 1) }
    }
}
