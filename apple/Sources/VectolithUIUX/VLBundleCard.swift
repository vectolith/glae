import SwiftUI

/// Bundle offer card: the items grouped in a deal, the bundle total and saving, and an add button
/// that switches to an added state.
public struct VLBundleCard: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var added = false
    private let title: String
    private let items: [String]
    private let total: String
    private let saving: String
    private let onAdd: (() -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Frequently bought together",
        items: [String] = ["Glass tumbler", "Pour-over kettle", "Filter pack"],
        total: String = "$64.00",
        saving: String = "Save $8.00",
        onAdd: (() -> Void)? = nil
    ) {
        self.title = title
        self.items = items
        self.total = total
        self.saving = saving
        self.onAdd = onAdd
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text(title)
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(theme.ink)
            if items.isEmpty {
                Text("No items in this bundle")
                    .font(.system(size: captionSize))
                    .foregroundStyle(theme.inkMuted)
            } else {
                VStack(alignment: .leading, spacing: VLSpace.s1) {
                    ForEach(items, id: \.self) { item in
                        HStack(spacing: VLSpace.s2) {
                            VLIconView(.check, size: VLIcon.small, tint: theme.accent)
                            Text(item)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkBody)
                                .lineLimit(1)
                            Spacer(minLength: 0)
                        }
                        .frame(minHeight: 28)
                    }
                }
            }
            HStack(alignment: .center, spacing: VLSpace.s2) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(total)
                        .font(.system(size: bodySize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(theme.ink)
                    if !saving.isEmpty {
                        Text(saving)
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.accent)
                    }
                }
                Spacer(minLength: VLSpace.s2)
                Button {
                    added = true
                    onAdd?()
                } label: {
                    HStack(spacing: VLSpace.s1) {
                        VLIconView(added ? .check : .add, size: VLIcon.small, tint: added ? theme.ink : theme.onAccent)
                        Text(added ? "Added" : "Add bundle")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(added ? theme.ink : theme.onAccent)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 44)
                    .background(added ? theme.surfaceRaised : theme.accent, in: Capsule())
                    .overlay(Capsule().strokeBorder(added ? theme.line : theme.accent, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled)
                .accessibilityLabel(added ? "Bundle added" : "Add bundle to cart")
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
