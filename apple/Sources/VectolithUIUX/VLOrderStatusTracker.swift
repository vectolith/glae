import SwiftUI

/// Order status tracker: horizontal or vertical steps with done, active, failed and pending states.
public struct VLOrderStatusTracker: View {
    @Environment(\.vlTheme) private var theme
    private let steps: [String]
    private let current: Int
    private let failed: Bool
    private let vertical: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(_ steps: [String], current: Int, failed: Bool = false, vertical: Bool = false) {
        self.steps = steps
        self.current = current
        self.failed = failed
        self.vertical = vertical
    }

    private func state(_ index: Int) -> String {
        if index < current { return "done" }
        if index == current { return failed ? "failed" : "active" }
        return "pending"
    }

    private func label(_ index: Int) -> String {
        switch state(index) {
        case "done": return "Done"
        case "failed": return "Failed"
        case "active": return "In progress"
        default: return "Pending"
        }
    }

    private func dot(_ index: Int) -> some View {
        let status = state(index)
        return ZStack {
            switch status {
            case "done":
                Circle().fill(theme.accent)
                Image(systemName: "checkmark")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(theme.onAccent)
            case "failed":
                Circle().fill(theme.danger)
                Image(systemName: "xmark")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(theme.onDanger)
            case "active":
                Circle().strokeBorder(theme.accent, lineWidth: 2)
                Circle().fill(theme.accent).frame(width: 8, height: 8)
            default:
                Circle().strokeBorder(theme.lineStrong, lineWidth: 1)
            }
        }
        .frame(width: 22, height: 22)
        .accessibilityHidden(true)
    }

    public var body: some View {
        Group {
            if vertical {
                VStack(alignment: .leading, spacing: 0) {
                    ForEach(steps.indices, id: \.self) { index in
                        HStack(alignment: .top, spacing: VLSpace.s3) {
                            VStack(spacing: 0) {
                                dot(index)
                                if index < steps.count - 1 {
                                    Rectangle()
                                        .fill(index < current ? theme.accent : theme.line)
                                        .frame(width: 2)
                                        .frame(minHeight: 28)
                                }
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(steps[index])
                                    .font(.system(size: VLTypography.body, weight: index == current ? .semibold : .regular))
                                    .foregroundStyle(index <= current ? theme.ink : theme.inkMuted)
                                Text(label(index))
                                    .font(.system(size: captionSize))
                                    .foregroundStyle(state(index) == "failed" ? theme.danger : theme.inkMuted)
                            }
                            .padding(.bottom, index < steps.count - 1 ? VLSpace.s4 : 0)
                            Spacer(minLength: 0)
                        }
                        .accessibilityElement(children: .ignore)
                        .accessibilityLabel("Step \(index + 1) of \(steps.count): \(steps[index]), \(label(index).lowercased())")
                    }
                }
            } else {
                VStack(alignment: .leading, spacing: VLSpace.s2) {
                    HStack(spacing: 0) {
                        ForEach(steps.indices, id: \.self) { index in
                            dot(index)
                            if index < steps.count - 1 {
                                Rectangle()
                                    .fill(index < current ? theme.accent : theme.line)
                                    .frame(height: 2)
                                    .frame(maxWidth: .infinity)
                            }
                        }
                    }
                    HStack(alignment: .top, spacing: VLSpace.s1) {
                        ForEach(steps.indices, id: \.self) { index in
                            Text(steps[index])
                                .font(.system(size: captionSize, weight: index == current ? .semibold : .regular))
                                .foregroundStyle(index <= current ? theme.ink : theme.inkMuted)
                                .lineLimit(1)
                                .minimumScaleFactor(0.7)
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(steps.indices.map { "\(steps[$0]): \(label($0).lowercased())" }.joined(separator: ", "))
            }
        }
    }
}
