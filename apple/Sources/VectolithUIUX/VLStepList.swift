import SwiftUI

/// Numbered steps: a circled index beside a title and a short body, one per row.
public struct VLStepList: View {
    public struct Step: Identifiable {
        public let id = UUID()
        public let title: String
        public let body: String
        public init(title: String, body: String) { self.title = title; self.body = body }
    }

    private let steps: [Step]

    public init(_ steps: [Step]) { self.steps = steps }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            ForEach(Array(steps.enumerated()), id: \.element.id) { index, step in
                HStack(alignment: .top, spacing: VLSpace.s3) {
                    Text("\(index + 1)")
                        .font(.system(size: VLTypography.caption, weight: .semibold))
                        .foregroundStyle(VLColor.white)
                        .frame(width: 24, height: 24)
                        .background(VLColor.surface2, in: Circle())
                        .overlay { Circle().strokeBorder(VLColor.line, lineWidth: VLStroke.hairline) }
                    VStack(alignment: .leading, spacing: 2) {
                        Text(step.title).font(.system(size: VLTypography.body, weight: .semibold)).foregroundStyle(VLColor.white)
                        Text(step.body).font(.system(size: VLTypography.caption)).foregroundStyle(VLColor.body)
                    }
                }
            }
        }
    }
}
