import SwiftUI

/// In-call control bar with mute, camera, speaker and end-call buttons.
public struct VLCallControls: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var muted: Bool
    @State private var cameraOn: Bool
    @State private var speakerOn: Bool
    private let onEnd: (() -> Void)?

    public init(
        muted: Bool = false,
        cameraOn: Bool = true,
        speakerOn: Bool = false,
        onEnd: (() -> Void)? = nil
    ) {
        self.onEnd = onEnd
        self._muted = State(initialValue: muted)
        self._cameraOn = State(initialValue: cameraOn)
        self._speakerOn = State(initialValue: speakerOn)
    }

    private func control(_ icon: VLSymbol, on: Bool, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            ZStack {
                Circle().fill(on ? theme.accent : theme.surfaceRaised)
                VLIconView(icon, size: VLIcon.large, tint: on ? theme.onAccent : theme.ink)
            }
            .frame(width: 52, height: 52)
            .frame(minWidth: 44, minHeight: 44)
        }
        .buttonStyle(VLPressableStyle())
        .disabled(!isEnabled)
        .accessibilityLabel(label)
        .accessibilityAddTraits(on ? [.isSelected] : [])
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            control(muted ? .micOff : .mic, on: muted, label: muted ? "Unmute" : "Mute") {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { muted.toggle() }
            }
            control(.videocam, on: cameraOn, label: cameraOn ? "Turn camera off" : "Turn camera on") {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { cameraOn.toggle() }
            }
            control(speakerOn ? .volumeUp : .volumeOff, on: speakerOn, label: speakerOn ? "Speaker off" : "Speaker on") {
                withAnimation(reduceMotion ? nil : VLMotion.easing) { speakerOn.toggle() }
            }
            Button {
                onEnd?()
            } label: {
                ZStack {
                    Circle().fill(theme.danger)
                    VLIconView(.callEnd, size: VLIcon.large, tint: theme.onDanger)
                }
                .frame(width: 52, height: 52)
            }
            .buttonStyle(VLPressableStyle())
            .disabled(!isEnabled)
            .accessibilityLabel("End call")
        }
        .padding(VLSpace.s3)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
    }
}
