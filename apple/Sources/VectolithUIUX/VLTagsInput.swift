import SwiftUI

/// Tag field holding removable chips with an inline input.
public struct VLTagsInput: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var tags: [String]
    private let placeholder: String
    @State private var draft = ""
    @FocusState private var focused: Bool
    @Environment(\.isEnabled) private var isEnabled

    public init(tags: Binding<[String]>, placeholder: String = "Add a tag") {
        self._tags = tags
        self.placeholder = placeholder
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            FlowLayout(spacing: VLSpace.s2) {
                ForEach(tags, id: \.self) { tag in
                    HStack(spacing: VLSpace.s1) {
                        Text(tag).font(.system(size: VLTypography.caption))
                        Button { withAnimation(VLMotion.fast) { tags.removeAll { $0 == tag } } } label: {
                            Image(systemName: "xmark").font(.system(size: 10, weight: .bold))
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Remove \(tag)")
                    }
                    .foregroundStyle(theme.onAccent)
                    .padding(.horizontal, VLSpace.s3)
                    .frame(minHeight: 30)
                    .background(theme.accent, in: Capsule())
                }
                TextField(placeholder, text: $draft)
                    .focused($focused)
                    .submitLabel(.done)
                    .onSubmit(commit)
                    .font(.system(size: VLTypography.caption))
                    .foregroundStyle(theme.ink)
                    .frame(minWidth: 100, minHeight: 44)
                    .accessibilityLabel("Add a tag")
            }
            .padding(VLSpace.s3)
            .background { VLGlassSurface(.surface) { Color.clear } }
            .overlay(RoundedRectangle(cornerRadius: VLRadius.card).stroke(focused ? theme.lineStrong : Color.clear, lineWidth: 1))
        }
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .onTapGesture { focused = true }
    }

    private func commit() {
        let tag = draft.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !tag.isEmpty, !tags.contains(tag) else { draft = ""; return }
        withAnimation(VLMotion.fast) { tags.append(tag) }
        draft = ""
    }
}

/// Wrapping row layout for chips.
public struct FlowLayout: Layout {
    public var spacing: CGFloat
    public init(spacing: CGFloat = 8) { self.spacing = spacing }
    public func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let width = proposal.width ?? .infinity
        var x: CGFloat = 0, y: CGFloat = 0, row: CGFloat = 0
        for view in subviews {
            let s = view.sizeThatFits(.unspecified)
            if x + s.width > width, x > 0 { x = 0; y += row + spacing; row = 0 }
            x += s.width + spacing
            row = max(row, s.height)
        }
        return CGSize(width: width == .infinity ? x : width, height: y + row)
    }
    public func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var x = bounds.minX, y = bounds.minY, row: CGFloat = 0
        for view in subviews {
            let s = view.sizeThatFits(.unspecified)
            if x + s.width > bounds.maxX, x > bounds.minX { x = bounds.minX; y += row + spacing; row = 0 }
            view.place(at: CGPoint(x: x, y: y), proposal: ProposedViewSize(s))
            x += s.width + spacing
            row = max(row, s.height)
        }
    }
}
