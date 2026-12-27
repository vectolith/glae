import SwiftUI

/// Page header: an uppercase eyebrow, a large title and an optional one-paragraph lead.
public struct VLPageHeader: View {
    private let eyebrow: String
    private let title: String
    private let lead: String?

    public init(eyebrow: String, title: String, lead: String? = nil) {
        self.eyebrow = eyebrow
        self.title = title
        self.lead = lead
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            Text(eyebrow.uppercased())
                .font(.system(size: VLTypography.caption, weight: .semibold))
                .tracking(1.6)
                .foregroundStyle(VLColor.mute)
            Text(title)
                .font(.system(size: VLTypography.display, weight: .semibold))
                .foregroundStyle(VLColor.white)
            if let lead {
                Text(lead)
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(VLColor.body)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
