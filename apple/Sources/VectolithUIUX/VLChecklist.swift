import SwiftUI

/// Tick list: a check circle beside each item, filled white when done and a hairline ring when not.
public struct VLChecklist: View {
    public struct Item: Identifiable {
        public let id = UUID()
        public let text: String
        public let done: Bool
        public init(_ text: String, done: Bool = false) { self.text = text; self.done = done }
    }

    private let items: [Item]

    public init(_ items: [Item]) { self.items = items }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            ForEach(items) { item in
                HStack(spacing: VLSpace.s2) {
                    Circle()
                        .fill(item.done ? VLColor.white : Color.clear)
                        .frame(width: 16, height: 16)
                        .overlay { Circle().strokeBorder(item.done ? Color.clear : VLColor.line, lineWidth: 1) }
                        .overlay {
                            if item.done {
                                Image(systemName: "checkmark").font(.system(size: 8, weight: .bold)).foregroundStyle(VLColor.black)
                            }
                        }
                    Text(item.text).font(.system(size: VLTypography.body)).foregroundStyle(VLColor.body)
                    Spacer(minLength: 0)
                }
            }
        }
    }
}
