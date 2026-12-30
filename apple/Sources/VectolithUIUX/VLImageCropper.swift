import SwiftUI

/// Image crop frame with aspect ratio presets, a rotate control and a reset action.
public struct VLImageCropper: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var aspect: String
    @State private var rotated = false
    private let aspects: [String]
    private let onAspect: ((String) -> Void)?
    private let onRotate: (() -> Void)?
    private let onReset: (() -> Void)?
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        aspects: [String] = ["1:1", "4:3", "16:9"],
        selectedAspect: String = "1:1",
        rotated: Bool = false,
        onAspect: ((String) -> Void)? = nil,
        onRotate: (() -> Void)? = nil,
        onReset: (() -> Void)? = nil
    ) {
        self.aspects = aspects
        self.onAspect = onAspect
        self.onRotate = onRotate
        self.onReset = onReset
        self._aspect = State(initialValue: selectedAspect)
        self._rotated = State(initialValue: rotated)
    }

    private var ratio: CGFloat {
        switch aspect {
        case "4:3": return 4 / 3
        case "16:9": return 16 / 9
        default: return 1
        }
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            VStack(spacing: VLSpace.s3) {
                ZStack {
                    RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                        .fill(theme.surfaceRaised)
                    GeometryReader { geo in
                        Path { path in
                            let w = geo.size.width, h = geo.size.height
                            for i in 1..<3 {
                                let x = w * CGFloat(i) / 3
                                path.move(to: CGPoint(x: x, y: 0))
                                path.addLine(to: CGPoint(x: x, y: h))
                                let y = h * CGFloat(i) / 3
                                path.move(to: CGPoint(x: 0, y: y))
                                path.addLine(to: CGPoint(x: w, y: y))
                            }
                        }
                        .stroke(theme.line, lineWidth: VLStroke.hairline)
                    }
                    .clipShape(RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous))
                    Text("Crop area")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                .aspectRatio(1 / max(0.2, min(ratio, 3)), contentMode: .fit)
                .frame(maxWidth: 280)
                .rotationEffect(.degrees(rotated ? 90 : 0))
                .animation(reduceMotion ? nil : VLMotion.easing, value: rotated)
                .accessibilityLabel("Crop frame, aspect \(aspect)\(rotated ? ", rotated" : "")")
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: VLSpace.s2) {
                        ForEach(aspects, id: \.self) { item in
                            Button {
                                aspect = item
                                onAspect?(item)
                            } label: {
                                Text(item)
                                    .font(.system(size: captionSize, weight: .semibold))
                                    .foregroundStyle(aspect == item ? theme.onAccent : theme.ink)
                                    .frame(minHeight: 44)
                                    .padding(.horizontal, VLSpace.s3)
                                    .background(aspect == item ? theme.accent : theme.surfaceRaised, in: Capsule())
                            }
                            .buttonStyle(VLPressableStyle())
                            .accessibilityLabel("Aspect ratio \(item)")
                            .accessibilityAddTraits(aspect == item ? [.isSelected] : [])
                        }
                    }
                }
                HStack(spacing: VLSpace.s2) {
                    Button {
                        rotated.toggle()
                        onRotate?()
                    } label: {
                        Text("Rotate")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.ink)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                            .background(theme.surfaceRaised, in: Capsule())
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Rotate image")
                    Button {
                        withAnimation(reduceMotion ? nil : VLMotion.easing) {
                            aspect = aspects.first ?? "1:1"
                            rotated = false
                        }
                        onReset?()
                    } label: {
                        Text("Reset")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(theme.inkMuted)
                            .frame(minHeight: 44)
                            .padding(.horizontal, VLSpace.s3)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Reset crop")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
