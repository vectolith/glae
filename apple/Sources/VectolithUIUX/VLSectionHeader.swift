import SwiftUI

/// Uppercase caption above a group of rows, with an optional trailing action and a hairline under it.
public struct VLSectionHeader: View {
    private let title: String
    private let actionTitle: String?
    private let onAction: (() -> Void)?

    public init(_ title: String, actionTitle: String? = nil, onAction: (() -> Void)? = nil) {
        self.title = title
        self.actionTitle = actionTitle
        self.onAction = onAction
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack {
                Text(title.uppercased())
                    .font(.system(size: VLTypography.caption, weight: .semibold))
                    .tracking(1.2)
                    .foregroundStyle(VLColor.mute)
                Spacer(minLength: VLSpace.s2)
                if let actionTitle, let onAction {
                    Button(actionTitle, action: onAction)
                        .font(.system(size: VLTypography.caption, weight: .semibold))
                        .foregroundStyle(VLColor.white)
                        .buttonStyle(.plain)
                }
            }
            Rectangle().fill(VLColor.line).frame(height: VLStroke.hairline)
        }
        .padding(.horizontal, VLSpace.s4)
    }
}
