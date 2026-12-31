import SwiftUI

/// Card of label/value rows with hairline dividers.
public typealias VLKeyValue = VLKeyValueList.Item

public struct VLKeyValueList: View {
    @Environment(\.vlTheme) private var theme
    public struct Item: Identifiable {
        public let id = UUID()
        public let key: String
        public let value: String
        public let mono: Bool
        public init(_ key: String, _ value: String, mono: Bool = false) {
            self.key = key; self.value = value; self.mono = mono
        }
    }
    private let items: [VLKeyValue]

    public init(items: [VLKeyValue]) { self.items = items }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(spacing: 0) {
                ForEach(Array(items.enumerated()), id: \.element.id) { index, item in
                    HStack(alignment: .firstTextBaseline) {
                        Text(item.key).font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                        Spacer(minLength: VLSpace.s3)
                        Text(item.value)
                            .font(.system(size: VLTypography.caption, weight: .semibold, design: item.mono ? .monospaced : .default))
                            .monospacedDigit()
                            .foregroundStyle(theme.ink)
                            .multilineTextAlignment(.trailing)
                    }
                    .padding(.horizontal, VLSpace.s4)
                    .frame(minHeight: 44)
                    .accessibilityElement(children: .combine)
                    .accessibilityLabel("\(item.key): \(item.value)")
                    if index < items.count - 1 {
                        Divider().overlay(theme.line).padding(.leading, VLSpace.s4)
                    }
                }
            }
        }
    }
}
