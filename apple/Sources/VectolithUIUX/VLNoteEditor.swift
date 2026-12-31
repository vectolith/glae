import SwiftUI

/// Note editor with title and body fields, a live word count and save / discard actions.
public struct VLNoteEditor: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var titleText: String
    @State private var bodyText: String
    @State private var saved = false
    private let onSave: ((String, String) -> Void)?
    private let onDiscard: (() -> Void)?
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Release notes",
        body: String = "Added new components and refreshed the showcase.",
        onSave: ((String, String) -> Void)? = nil,
        onDiscard: (() -> Void)? = nil
    ) {
        self.onSave = onSave
        self.onDiscard = onDiscard
        self._titleText = State(initialValue: title)
        self._bodyText = State(initialValue: body)
    }

    private var words: Int {
        bodyText.split { $0 == " " || $0 == "\n" }.count
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                TextField("Note title", text: $titleText)
                    .font(.system(size: titleSize * 0.8, weight: .semibold))
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .accessibilityLabel("Note title")
                TextField("Write a note", text: $bodyText, axis: .vertical)
                    .font(.system(size: bodySize))
                    .foregroundStyle(theme.inkBody)
                    .padding(VLSpace.s3)
                    .frame(minHeight: 96, alignment: .topLeading)
                    .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                            .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
                    )
                    .accessibilityLabel("Note body")
                HStack {
                    Text("\(words) words · \(bodyText.count) characters")
                        .font(.system(size: captionSize))
                        .monospacedDigit()
                        .foregroundStyle(theme.inkMuted)
                    Spacer()
                    if saved {
                        HStack(spacing: 4) {
                            VLIconView(.check, size: VLIcon.small, tint: theme.ink)
                            Text("Saved")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                        }
                    }
                }
                HStack(spacing: VLSpace.s2) {
                    Button {
                        onSave?(titleText, bodyText)
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { saved = true }
                    } label: {
                        Text("Save note")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || bodyText.isEmpty)
                    .accessibilityLabel("Save note")
                    Spacer()
                    Button {
                        onDiscard?()
                    } label: {
                        Text("Discard")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Discard changes")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
