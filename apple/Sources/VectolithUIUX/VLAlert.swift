import SwiftUI

/// One action in an alert: a plain or destructive button.
public struct VLAlertAction {
    public let title: String
    public let destructive: Bool
    public let action: () -> Void

    public init(_ title: String, destructive: Bool = false, action: @escaping () -> Void = {}) {
        self.title = title
        self.destructive = destructive
        self.action = action
    }
}

/// Centered Liquid Glass dialog over a scrim: title, message and stacked actions.
public struct VLAlert: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let message: String?
    private let actions: [VLAlertAction]
    @Binding private var isPresented: Bool
    @Namespace private var glass

    public init(
        title: String,
        message: String? = nil,
        actions: [VLAlertAction],
        isPresented: Binding<Bool>
    ) {
        self.title = title
        self.message = message
        self._isPresented = isPresented
        self.actions = actions
    }

    public var body: some View {
        if isPresented {
            ZStack {
                theme.scrim.opacity(VLOpacity.scrim).ignoresSafeArea()
                    .onTapGesture { isPresented = false }
                GlassEffectContainer(spacing: VLSpace.s2) {
                    VLGlassSurface(.surface) {
                        VStack(alignment: .leading, spacing: VLSpace.s3) {
                            Text(title)
                                .vlFont(VLTypography.body, weight: .semibold)
                                .foregroundStyle(theme.ink)
                            if let message {
                                Text(message)
                                    .vlFont(VLTypography.caption)
                                    .foregroundStyle(theme.inkMuted)
                            }
                            VStack(spacing: VLSpace.s2) {
                                ForEach(actions.indices, id: \.self) { index in
                                    actionButton(actions[index], primary: index == 0 && !actions[index].destructive)
                                }
                            }
                            .padding(.top, VLSpace.s1)
                        }
                        .padding(18)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .glassEffectID("alert", in: glass)
                    .glassEffectTransition(.materialize)
                }
                .frame(maxWidth: 300)
                .padding(.horizontal, VLSpace.s6)
                .accessibilityElement(children: .contain)
                .accessibilityAddTraits(.isModal)
            }
            .zIndex(Double(VLZ.dialog))
        }
    }

    private func actionButton(_ item: VLAlertAction, primary: Bool) -> some View {
        Button {
            isPresented = false
            item.action()
        } label: {
            Text(item.title)
                .vlFont(14, weight: .semibold)
                .foregroundStyle(primary ? theme.onAccent : (item.destructive ? theme.danger : theme.ink))
                .frame(maxWidth: .infinity, minHeight: 44)
                .background {
                    if primary {
                        Capsule().fill(theme.accent)
                    } else {
                        Capsule().fill(theme.ink.opacity(0.06))
                            .overlay { Capsule().strokeBorder(theme.line, lineWidth: 1) }
                    }
                }
        }
        .buttonStyle(.plain)
    }
}
