import SwiftUI

/// Trace span: service, operation and duration bar positioned on a timeline, with error state and selection.
public struct VLTraceSpan: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var selected = false
    private let service: String
    private let operation: String
    private let duration: String
    private let start: Double
    private let width: Double
    private let isError: Bool
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        service: String = "api-gateway",
        operation: String = "GET /v1/items",
        duration: String = "128 ms",
        start: Double = 0.08,
        width: Double = 0.42,
        error: Bool = false,
        onSelect: ((String) -> Void)? = nil
    ) {
        self.service = service
        self.operation = operation
        self.duration = duration
        self.start = min(max(start, 0), 1)
        self.width = min(max(width, 0.04), 1 - min(max(start, 0), 1))
        self.isError = error
        self.onSelect = onSelect
    }

    public var body: some View {
        Button {
            withAnimation(reduceMotion ? nil : VLMotion.easing) { selected.toggle() }
            onSelect?(operation)
        } label: {
            VStack(alignment: .leading, spacing: VLSpace.s1) {
                HStack(spacing: VLSpace.s2) {
                    Text(service)
                        .font(.system(size: captionSize, weight: .semibold))
                        .foregroundStyle(isError ? theme.danger : theme.ink)
                        .lineLimit(1)
                    Text(operation)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkMuted)
                        .lineLimit(1)
                    Spacer()
                    Text(duration)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(theme.inkBody)
                }
                GeometryReader { geo in
                    ZStack(alignment: .leading) {
                        Capsule().fill(theme.surfaceRaised)
                        Capsule()
                            .fill(isError ? theme.danger : (selected ? theme.accent : theme.lineStrong))
                            .frame(width: max(8, geo.size.width * CGFloat(width)))
                            .offset(x: geo.size.width * CGFloat(start))
                    }
                }
                .frame(height: 14)
                .accessibilityHidden(true)
            }
            .padding(.horizontal, VLSpace.s3)
            .padding(.vertical, VLSpace.s2)
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .background(selected ? theme.surfaceRaised : theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).stroke(selected ? theme.lineStrong : theme.line, lineWidth: VLStroke.hairline))
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityLabel("\(service), \(operation), \(duration)\(isError ? ", error" : "")")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }
}
