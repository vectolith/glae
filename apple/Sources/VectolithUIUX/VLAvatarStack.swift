import SwiftUI

/// Overlapping circular avatars with a count badge for the people beyond the first three.
public struct VLAvatarStack: View {
    private let initials: [String]
    private let maxVisible: Int

    public init(_ initials: [String], maxVisible: Int = 3) {
        self.initials = initials
        self.maxVisible = maxVisible
    }

    private var visible: [String] { Array(initials.prefix(maxVisible)) }
    private var overflow: Int { max(0, initials.count - maxVisible) }

    public var body: some View {
        HStack(spacing: -10) {
            ForEach(visible.indices, id: \.self) { index in
                Text(visible[index].prefix(1).uppercased())
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(VLColor.white)
                    .frame(width: 32, height: 32)
                    .background(VLColor.surface2)
                    .clipShape(Circle())
                    .overlay { Circle().strokeBorder(VLColor.line, lineWidth: 1) }
            }
            if overflow > 0 {
                Text("+\(overflow)")
                    .font(.system(size: 10, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(VLColor.white)
                    .frame(width: 32, height: 32)
                    .background(VLColor.surface2)
                    .clipShape(Circle())
                    .overlay { Circle().strokeBorder(VLColor.line, lineWidth: 1) }
            }
        }
    }
}
