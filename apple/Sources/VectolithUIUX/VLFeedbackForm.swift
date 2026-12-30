import SwiftUI

/// Feedback form with category chips, a message field, a character count and a send action.
public struct VLFeedbackForm: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var category: String
    @State private var message = ""
    @State private var sent = false
    @FocusState private var focused: Bool
    private let categories: [String]
    private let limit: Int
    private let onSend: ((String, String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        categories: [String] = ["Bug", "Idea", "Other"],
        limit: Int = 240,
        onSend: ((String, String) -> Void)? = nil
    ) {
        self.categories = categories
        self.limit = limit
        self.onSend = onSend
        self._category = State(initialValue: categories.first ?? "Idea")
    }

    private var hasError: Bool { !sent && message.isEmpty }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                if sent {
                    Text("Thanks for the feedback")
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                } else {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: VLSpace.s2) {
                            ForEach(categories, id: \.self) { item in
                                Button {
                                    category = item
                                } label: {
                                    Text(item)
                                        .font(.system(size: captionSize, weight: .semibold))
                                        .foregroundStyle(category == item ? theme.onAccent : theme.ink)
                                        .frame(minHeight: 44)
                                        .padding(.horizontal, VLSpace.s3)
                                        .background(category == item ? theme.accent : theme.surfaceRaised, in: Capsule())
                                }
                                .buttonStyle(VLPressableStyle())
                                .accessibilityLabel("Category \(item)")
                                .accessibilityAddTraits(category == item ? [.isSelected] : [])
                            }
                        }
                    }
                    TextField("Tell us what happened", text: $message, axis: .vertical)
                        .font(.system(size: bodySize))
                        .foregroundStyle(theme.ink)
                        .padding(VLSpace.s3)
                        .frame(minHeight: 88, alignment: .topLeading)
                        .background(theme.surfaceRaised, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                                .strokeBorder(focused ? theme.accent : theme.line, lineWidth: focused ? VLStroke.underline : VLStroke.hairline)
                        )
                        .focused($focused)
                        .onChange(of: message) { _, newValue in
                            if newValue.count > limit { message = String(newValue.prefix(limit)) }
                        }
                        .accessibilityLabel("Feedback message")
                    HStack {
                        Text("\(message.count) / \(limit)")
                            .font(.system(size: captionSize))
                            .monospacedDigit()
                            .foregroundStyle(theme.inkMuted)
                        Spacer()
                        if hasError {
                            Text("Add a short message")
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.danger)
                        }
                    }
                    Button {
                        guard !message.isEmpty else { return }
                        onSend?(category, message)
                        withAnimation(reduceMotion ? nil : VLMotion.easing) { sent = true }
                    } label: {
                        Text("Send feedback")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(message.isEmpty ? theme.inkMuted : theme.accent, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || message.isEmpty)
                    .accessibilityLabel("Send feedback")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
