import SwiftUI

/// One action in an action sheet.
public struct VLActionSheetAction {
    public let title: String
    public let destructive: Bool
    public let action: () -> Void

    public init(_ title: String, destructive: Bool = false, action: @escaping () -> Void = {}) {
        self.title = title
        self.destructive = destructive
        self.action = action
    }
}

/// Glass sheet of stacked actions anchored to the bottom edge, with a separate cancel button.
public struct VLActionSheet: View {
    @Environment(\.vlTheme) private var theme
    private let title: String?
    private let message: String?
    private let actions: [VLActionSheetAction]
    @Binding private var isPresented: Bool
    @Namespace private var glass

    public init(
        title: String? = nil,
        message: String? = nil,
        isPresented: Binding<Bool>,
        actions: [VLActionSheetAction]
    ) {
        self.title = title
        self.message = message
        self._isPresented = isPresented
        self.actions = actions
    }

    public var body: some View {
        if isPresented {
            ZStack(alignment: .bottom) {
                theme.scrim.opacity(VLOpacity.scrim).ignoresSafeArea()
                    .onTapGesture { isPresented = false }
                GlassEffectContainer(spacing: VLSpace.s2) {
                    VStack(spacing: VLSpace.s2) {
                        VLGlassSurface(.surface) {
                            VStack(spacing: 0) {
                                if title != nil || message != nil {
                                    VStack(spacing: 2) {
                                        if let title {
                                            Text(title).font(.system(size: 12, weight: .semibold)).foregroundStyle(theme.ink)
                                        }
                                        if let message {
                                            Text(message).font(.system(size: 11)).foregroundStyle(theme.inkMuted)
                                        }
                                    }
                                    .frame(maxWidth: .infinity)
                                    .padding(.horizontal, 16)
                                    .padding(.vertical, 12)
                                    Rectangle().fill(theme.line).frame(height: 1)
                                }
                                ForEach(actions.indices, id: \.self) { index in
                                    if index > 0 {
                                        Rectangle().fill(theme.line).frame(height: 1)
                                    }
                                    Button {
                                        isPresented = false
                                        actions[index].action()
                                    } label: {
                                        Text(actions[index].title)
                                            .font(.system(size: VLTypography.body, weight: .semibold))
                                            .foregroundStyle(actions[index].destructive ? theme.danger : theme.ink)
                                            .frame(maxWidth: .infinity, minHeight: 48)
                                            .contentShape(Rectangle())
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                        .glassEffectID("actions", in: glass)
                        .glassEffectTransition(.materialize)
                        VLGlassSurface(.pill) {
                            Button {
                                isPresented = false
                            } label: {
                                Text("Cancel")
                                    .font(.system(size: VLTypography.body, weight: .semibold))
                                    .foregroundStyle(theme.ink)
                                    .frame(maxWidth: .infinity, minHeight: 48)
                                    .contentShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                        }
                        .glassEffectID("cancel", in: glass)
                        .glassEffectTransition(.materialize)
                    }
                    .padding(.horizontal, VLSpace.s3)
                    .padding(.bottom, VLSpace.s6)
                }
            }
            .zIndex(Double(VLZ.sheet))
        }
    }
}
