import SwiftUI

/// Glass capsule holding a monospaced value with a 44pt copy control; copying flips the icon to a
/// check and announces "Copied", with focused, disabled and error states.
public struct VLCopyField: View {
    @Environment(\.vlTheme) private var theme
    private let value: String
    private let label: String?
    private let inline: Bool
    private let enabled: Bool
    private let error: Bool
    private let onCopy: ((String) -> Void)?

    @State private var copied = false
    @State private var copyTask: Task<Void, Never>?
    @FocusState private var focused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        _ value: String,
        label: String? = nil,
        inline: Bool = false,
        enabled: Bool = true,
        error: Bool = false,
        onCopy: ((String) -> Void)? = nil
    ) {
        self.value = value
        self.label = label
        self.inline = inline
        self.enabled = enabled
        self.error = error
        self.onCopy = onCopy
    }

    private var spoken: String {
        if error { return "Error" }
        if copied { return "Copied" }
        return value
    }

    public var body: some View {
        Group {
            if inline {
                HStack(spacing: VLSpace.s2) {
                    Text(value)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(error ? theme.danger : theme.ink)
                        .lineLimit(1)
                        .truncationMode(.middle)
                        .textSelection(.enabled)
                    copyButton
                }
            } else {
                VLGlassSurface(.pill) {
                    HStack(spacing: 10) {
                        if let label {
                            Text(label)
                                .font(.system(size: captionSize))
                                .foregroundStyle(theme.inkMuted)
                                .lineLimit(1)
                        }
                        Text(value)
                            .font(.system(size: captionSize, design: .monospaced))
                            .foregroundStyle(error ? theme.danger : theme.ink)
                            .lineLimit(1)
                            .truncationMode(.middle)
                            .textSelection(.enabled)
                        Spacer(minLength: 0)
                        copyButton
                    }
                    .padding(.leading, VLSpace.s4)
                    .padding(.trailing, 2)
                    .padding(.vertical, 2)
                }
                .overlay {
                    Capsule().strokeBorder(
                        focused ? theme.accent : (error ? theme.danger : Color.clear),
                        lineWidth: focused ? VLFocus.width : VLStroke.hairline
                    )
                }
            }
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
        .accessibilityLabel(label ?? "Value")
        .accessibilityValue(spoken)
        .onDisappear { copyTask?.cancel() }
    }

    private var copyButton: some View {
        Button(role: .none) {
            guard enabled, !error else { return }
            UIPasteboard.general.string = value
            onCopy?(value)
            copied = true
            copyTask?.cancel()
            copyTask = Task {
                try? await Task.sleep(nanoseconds: 1_500_000_000)
                if !Task.isCancelled { copied = false }
            }
        } label: {
            Image(systemName: error ? "exclamationmark" : (copied ? "checkmark" : "doc.on.doc"))
                .font(.system(size: VLIcon.medium, weight: .semibold))
                .foregroundStyle(error ? theme.danger : theme.onAccent)
                .frame(width: 44, height: 44)
                .background((error ? theme.danger : theme.accent), in: Circle())
                .overlay {
                    if focused {
                        Circle().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(2)
                    }
                }
                .scaleEffect(copied ? 0.94 : 1)
        }
        .buttonStyle(.plain)
        .focused($focused)
        .disabled(!enabled || error)
        .animation(.easeOut(duration: VLMotion.fast), value: copied)
        .accessibilityLabel("Copy")
        .accessibilityValue(copied ? "Copied" : "")
        .accessibilityHint("Copies \(value)")
    }
}
