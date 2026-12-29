import SwiftUI

/// Wheel-style hour and minute selector in a glass panel.
public struct VLTimePicker: View {
    @Environment(\.vlTheme) private var theme
    @Binding private var hour: Int
    @Binding private var minute: Int
    private let use24Hour: Bool
    @Environment(\.isEnabled) private var isEnabled

    public init(hour: Binding<Int>, minute: Binding<Int>, use24Hour: Bool = true) {
        self._hour = hour
        self._minute = minute
        self.use24Hour = use24Hour
    }

    private var hours: [Int] { use24Hour ? Array(0..<24) : Array(1...12) }

    private var selectedHour: Int {
        use24Hour ? hour : (hour % 12 == 0 ? 12 : hour % 12)
    }

    private func setHour(_ value: Int) {
        if use24Hour { hour = value }
        else if hour < 12 { hour = value % 12 }
        else { hour = (value % 12) + 12 }
    }

    public var body: some View {
        VLGlassSurface(.surface) {
            HStack(spacing: VLSpace.s2) {
                wheel(values: hours, current: selectedHour, label: "Hour") { setHour($0) }
                Text(":").font(.system(size: VLTypography.title, weight: .semibold)).foregroundStyle(theme.inkMuted).accessibilityHidden(true)
                wheel(values: Array(0..<60), current: minute, label: "Minute") { minute = $0 }
                if !use24Hour {
                    Button {
                        withAnimation(VLMotion.easing) { hour = (hour + 12) % 24 }
                    } label: {
                        Text(hour < 12 ? "AM" : "PM")
                            .font(.system(size: VLTypography.caption, weight: .semibold))
                            .foregroundStyle(theme.onAccent)
                            .padding(.horizontal, VLSpace.s3)
                            .frame(minWidth: 44, minHeight: 44)
                            .background(theme.accent, in: Capsule())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("AM or PM, currently \(hour < 12 ? "AM" : "PM")")
                    .accessibilityHint("Double tap to switch")
                }
            }
            .padding(VLSpace.s4)
        }
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .contain)
    }

    private func wheel(values: [Int], current: Int, label: String, onPick: @escaping (Int) -> Void) -> some View {
        ScrollViewReader { proxy in
            ScrollView(.vertical, showsIndicators: false) {
                VStack(spacing: VLSpace.s1) {
                    ForEach(values, id: \.self) { value in
                        let on = current == value
                        Button {
                            withAnimation(VLMotion.easing) { onPick(value) }
                        } label: {
                            Text(String(format: "%02d", value))
                                .font(.system(size: VLTypography.title, weight: .semibold))
                                .monospacedDigit()
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .foregroundStyle(on ? theme.onAccent : theme.ink)
                                .background(on ? theme.accent : Color.clear, in: Capsule())
                        }
                        .buttonStyle(.plain)
                        .disabled(!isEnabled)
                        .id(value)
                        .accessibilityLabel("\(label) \(value)")
                        .accessibilityAddTraits(on ? [.isSelected] : [])
                    }
                }
                .padding(.vertical, VLSpace.s3)
            }
            .frame(height: 154)
            .onAppear { proxy.scrollTo(current, anchor: .center) }
            .onChange(of: current) { newValue in
                withAnimation(VLMotion.easing) { proxy.scrollTo(newValue, anchor: .center) }
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel(label)
    }
}
