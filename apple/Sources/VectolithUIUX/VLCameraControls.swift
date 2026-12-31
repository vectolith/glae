import SwiftUI

/// Camera capture controls: a mode switch between photo and video, a cycling flash control, a
/// zoom readout, a large shutter with busy state and a flip-camera button on glass pills.
public struct VLCameraControls: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    public enum Flash { case off, auto, on }
    public enum Mode { case photo, video }
    @State private var flashState: Flash
    @State private var modeState: Mode
    private let zoomLabel: String
    private let busy: Bool
    private let onShutter: (() -> Void)?
    private let onFlip: (() -> Void)?
    private let onFlashChange: ((Flash) -> Void)?
    private let onModeChange: ((Mode) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        flash: Flash = .auto,
        mode: Mode = .photo,
        zoomLabel: String = "1×",
        busy: Bool = false,
        onShutter: (() -> Void)? = nil,
        onFlip: (() -> Void)? = nil,
        onFlashChange: ((Flash) -> Void)? = nil,
        onModeChange: ((Mode) -> Void)? = nil
    ) {
        self.zoomLabel = zoomLabel
        self.busy = busy
        self.onShutter = onShutter
        self.onFlip = onFlip
        self.onFlashChange = onFlashChange
        self.onModeChange = onModeChange
        self._flashState = State(initialValue: flash)
        self._modeState = State(initialValue: mode)
    }

    private var flashLabel: String {
        switch flashState {
        case .off: return "Off"
        case .auto: return "Auto"
        case .on: return "On"
        }
    }

    private func cycleFlash() {
        switch flashState {
        case .off: flashState = .auto
        case .auto: flashState = .on
        case .on: flashState = .off
        }
        onFlashChange?(flashState)
    }

    public var body: some View {
        VStack(spacing: VLSpace.s4) {
            GlassEffectContainer(spacing: VLSpace.s2) {
                HStack(spacing: VLSpace.s2) {
                    Button(action: cycleFlash) {
                        HStack(spacing: VLSpace.s1) {
                            VLIconView(.bolt, size: VLIcon.small, tint: flashState == .on ? theme.accent : theme.ink)
                            Text(flashLabel)
                                .font(.system(size: captionSize, weight: .semibold))
                                .foregroundStyle(theme.ink)
                        }
                        .padding(.horizontal, VLSpace.s3)
                        .frame(minHeight: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || busy)
                    .accessibilityLabel("Flash \(flashLabel)")
                    .accessibilityHint("Cycles flash off, auto and on")

                    VLGlassSurface(.pill) {
                        Text(zoomLabel)
                            .font(.system(size: captionSize, weight: .semibold))
                            .monospacedDigit()
                            .foregroundStyle(theme.ink)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minHeight: 44)
                    }
                    .accessibilityLabel("Zoom \(zoomLabel)")
                }
            }
            HStack(spacing: VLSpace.s2) {
                ForEach([Mode.photo, Mode.video], id: \.self) { mode in
                    let isOn = modeState == mode
                    Button {
                        modeState = mode
                        onModeChange?(mode)
                    } label: {
                        Text(mode == .photo ? "Photo" : "Video")
                            .font(.system(size: captionSize, weight: .semibold))
                            .foregroundStyle(isOn ? theme.onAccent : theme.inkMuted)
                            .padding(.horizontal, VLSpace.s4)
                            .frame(minHeight: 44)
                            .background(isOn ? theme.accent : theme.surfaceRaised, in: Capsule())
                            .overlay(Capsule().strokeBorder(isOn ? theme.accent : theme.line, lineWidth: VLStroke.hairline))
                    }
                    .buttonStyle(VLPressableStyle())
                    .disabled(!isEnabled || busy)
                    .accessibilityLabel(mode == .photo ? "Photo mode" : "Video mode")
                    .accessibilityAddTraits(isOn ? [.isSelected] : [])
                }
            }
            HStack(spacing: VLSpace.s6) {
                Button { onFlip?() } label: {
                    VLIconView(.refresh, size: VLIcon.large, tint: theme.ink)
                        .frame(width: 48, height: 48)
                        .background(theme.surfaceRaised, in: Circle())
                        .overlay(Circle().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || busy)
                .accessibilityLabel("Flip camera")

                Button { onShutter?() } label: {
                    ZStack {
                        Circle()
                            .strokeBorder(theme.ink, lineWidth: 4)
                            .frame(width: 76, height: 76)
                        if busy {
                            ProgressView()
                                .progressViewStyle(.circular)
                                .tint(theme.ink)
                                .accessibilityHidden(true)
                        } else if modeState == .video {
                            RoundedRectangle(cornerRadius: 6, style: .continuous)
                                .fill(theme.danger)
                                .frame(width: 30, height: 30)
                        } else {
                            Circle()
                                .fill(theme.accent)
                                .frame(width: 58, height: 58)
                        }
                    }
                    .frame(width: 80, height: 80)
                }
                .buttonStyle(VLPressableStyle())
                .disabled(!isEnabled || busy)
                .accessibilityLabel(busy ? "Capturing" : (modeState == .video ? "Start recording" : "Take photo"))

                Color.clear.frame(width: 48, height: 48).accessibilityHidden(true)
            }
        }
        .padding(VLSpace.s4)
        .frame(maxWidth: .infinity)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
