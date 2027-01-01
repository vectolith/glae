import SwiftUI

/// Kanban column: a titled glass column with a count against its work-in-progress limit, a collapse
/// control, an add button and card content.
public struct VLKanbanColumn<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var isCollapsed: Bool
    private let title: String
    private let count: Int
    private let limit: Int
    private let onAdd: (() -> Void)?
    private let content: Content
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "In progress",
        count: Int = 3,
        limit: Int = 5,
        collapsed: Bool = false,
        onAdd: (() -> Void)? = nil,
        @ViewBuilder content: () -> Content
    ) {
        self.title = title
        self.count = count
        self.limit = limit
        self.onAdd = onAdd
        self.content = content()
        self._isCollapsed = State(initialValue: collapsed)
    }

    private var atLimit: Bool { limit > 0 && count >= limit }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s2) {
                HStack(spacing: VLSpace.s2) {
                    Text(title)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                    Text(limit > 0 ? "\(count)/\(limit)" : "\(count)")
                        .font(.system(size: captionSize, weight: .semibold))
                        .monospacedDigit()
                        .foregroundStyle(atLimit ? theme.danger : theme.inkMuted)
                        .padding(.horizontal, VLSpace.s2)
                        .padding(.vertical, 2)
                        .background(theme.surfaceRaised, in: Capsule())
                        .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    Spacer(minLength: VLSpace.s2)
                    if onAdd != nil {
                        Button {
                            onAdd?()
                        } label: {
                            VLIconView(.add, size: VLIcon.medium, tint: theme.ink)
                                .frame(width: 44, height: 44)
                        }
                        .buttonStyle(VLPressableStyle())
                        .disabled(!isEnabled)
                        .accessibilityLabel("Add card to \(title)")
                    }
                    Button {
                        withAnimation(.easeOut(duration: VLMotion.fast)) { isCollapsed.toggle() }
                    } label: {
                        VLIconView(isCollapsed ? .chevronRight : .chevronDown, size: VLIcon.small, tint: theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(isCollapsed ? "Expand \(title)" : "Collapse \(title)")
                }
                if !isCollapsed {
                    VStack(alignment: .leading, spacing: VLSpace.s2) {
                        content
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .padding(VLSpace.s3)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("\(title) column, \(count) of \(limit) cards")
    }
}
