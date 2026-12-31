import SwiftUI

/// Signature pad: an empty signing area with a baseline and hint, a drawn signature stroke once
/// signed with a Clear action, and signed and unsigned states.
public struct VLSignaturePad: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var signed: Bool
    private let title: String
    private let hint: String
    private let clearLabel: String
    private let onChange: ((Bool) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        title: String = "Signature",
        hint: String = "Sign inside the box",
        clearLabel: String = "Clear",
        signedInitially: Bool = false,
        onChange: ((Bool) -> Void)? = nil
    ) {
        self.title = title
        self.hint = hint
        self.clearLabel = clearLabel
        self.onChange = onChange
        self._signed = State(initialValue: signedInitially)
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            HStack(spacing: VLSpace.s2) {
                Text(title)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer(minLength: VLSpace.s2)
                Text(signed ? "Signed" : "Unsigned")
                    .font(.system(size: captionSize, weight: .medium))
                    .foregroundStyle(signed ? theme.inkBody : theme.inkMuted)
            }
            ZStack(alignment: .bottomLeading) {
                RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                    .fill(theme.surface)
                if signed {
                    Canvas { context, size in
                        let w = size.width
                        let h = size.height
                        var path = Path()
                        path.move(to: CGPoint(x: w * 0.10, y: h * 0.66))
                        path.addCurve(to: CGPoint(x: w * 0.30, y: h * 0.42), control1: CGPoint(x: w * 0.16, y: h * 0.40), control2: CGPoint(x: w * 0.24, y: h * 0.74))
                        path.addCurve(to: CGPoint(x: w * 0.52, y: h * 0.56), control1: CGPoint(x: w * 0.38, y: h * 0.30), control2: CGPoint(x: w * 0.44, y: h * 0.78))
                        path.addCurve(to: CGPoint(x: w * 0.88, y: h * 0.44), control1: CGPoint(x: w * 0.62, y: h * 0.34), control2: CGPoint(x: w * 0.76, y: h * 0.70))
                        context.stroke(path, with: .color(theme.ink), style: StrokeStyle(lineWidth: 2, lineCap: .round, lineJoin: .round))
                    }
                    .accessibilityHidden(true)
                } else {
                    VStack(alignment: .leading, spacing: VLSpace.s2) {
                        Text(hint)
                            .font(.system(size: captionSize))
                            .foregroundStyle(theme.inkMuted)
                        Rectangle()
                            .fill(theme.lineStrong)
                            .frame(height: VLStroke.hairline)
                    }
                    .padding(VLSpace.s3)
                }
            }
            .frame(height: 132)
            .overlay(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous).strokeBorder(signed ? theme.lineStrong : theme.line, lineWidth: VLStroke.hairline))
            .contentShape(Rectangle())
            .onTapGesture {
                guard isEnabled, !signed else { return }
                withAnimation(reduceMotion ? nil : .easeOut(duration: VLMotion.fast)) { signed = true }
                onChange?(true)
            }
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("\(title), \(signed ? "signed" : "empty, \(hint)")")
            .accessibilityAddTraits(.isButton)
            if signed {
                HStack {
                    Spacer(minLength: 0)
                    Button {
                        withAnimation(reduceMotion ? nil : .easeOut(duration: VLMotion.fast)) { signed = false }
                        onChange?(false)
                    } label: {
                        HStack(spacing: VLSpace.s2) {
                            VLIconView(.undo, size: VLIcon.small, tint: theme.ink)
                            Text(clearLabel)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                        }
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                        .background(theme.surfaceRaised, in: Capsule())
                        .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled)
                    .accessibilityLabel(clearLabel)
                }
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
