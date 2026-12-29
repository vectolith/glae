import SwiftUI

/// Small Liquid Glass bubble with an arrow, one line of text and an optional action.
public struct VLPopover: View {
    private let text: String
    private let actionTitle: String?
    private let action: (() -> Void)?
    private let arrowUp: Bool

    public init(
        _ text: String,
        actionTitle: String? = nil,
        action: (() -> Void)? = nil,
        arrowUp: Bool = true
    ) {
        self.text = text
        self.actionTitle = actionTitle
        self.action = action
        self.arrowUp = arrowUp
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if arrowUp { arrow }
            VLGlassSurface(.surface) {
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    Text(text)
                        .font(.system(size: VLTypography.caption))
                        .foregroundStyle(VLColor.white)
                        .fixedSize(horizontal: false, vertical: true)
                    if let actionTitle, let action {
                        Button(actionTitle, action: action)
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(VLColor.white)
                            .buttonStyle(.plain)
                    }
                }
                .padding(VLSpace.s3)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            if !arrowUp { arrow }
        }
        .frame(maxWidth: 220, alignment: .leading)
    }

    private var arrow: some View {
        VLTriangle()
            .fill(Color.white.opacity(0.07))
            .frame(width: 14, height: 7)
            .padding(.leading, VLSpace.s6)
            .rotationEffect(arrowUp ? .degrees(0) : .degrees(180))
    }
}

struct VLTriangle: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.midX, y: rect.minY))
        path.addLine(to: CGPoint(x: rect.maxX, y: rect.maxY))
        path.addLine(to: CGPoint(x: rect.minX, y: rect.maxY))
        path.closeSubpath()
        return path
    }
}
