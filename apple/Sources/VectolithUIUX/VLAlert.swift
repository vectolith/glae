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
    private let title: String
    private let message: String?
    private let actions: [VLAlertAction]
    @Binding private var isPresented: Bool

    public init(title: String, message: String? = nil, isPresented: Binding<Bool>, actions: [VLAlertAction]) {
        self.title = title
        self.message = message
        self._isPresented = isPresented
        self.actions = actions
    }

    public var body: some View {
        if isPresented {
            ZStack {
                Color.black.opacity(VLOpacity.scrim).ignoresSafeArea()
                    .onTapGesture { isPresented = false }
                VLGlassSurface(.surface) {
                    VStack(alignment: .leading, spacing: VLSpace.s3) {
                        Text(title)
                            .font(.system(size: VLTypography.body, weight: .semibold))
                            .foregroundStyle(VLColor.white)
                        if let message {
                            Text(message)
                                .font(.system(size: VLTypography.caption))
                                .foregroundStyle(VLColor.mute)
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
                .frame(maxWidth: 300)
                .padding(.horizontal, VLSpace.s6)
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
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(primary ? VLColor.black : (item.destructive ? VLColor.danger : VLColor.white))
                .frame(maxWidth: .infinity, minHeight: 44)
                .background {
                    if primary {
                        Capsule().fill(VLColor.white)
                    } else {
                        Capsule().fill(Color.white.opacity(0.06))
                            .overlay { Capsule().strokeBorder(VLColor.line, lineWidth: 1) }
                    }
                }
        }
        .buttonStyle(.plain)
    }
}
