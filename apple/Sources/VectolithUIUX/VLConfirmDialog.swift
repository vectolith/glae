import SwiftUI

/// Modal dialog over a scrim asking the user to confirm: title, message, an optional destructive style,
/// loading and disabled states and a 44pt confirm and cancel action.
public struct VLConfirmDialog: View {
    @Environment(\.vlTheme) private var theme
    private let title: String
    private let message: String
    private let confirmTitle: String
    private let cancelTitle: String
    private let destructive: Bool
    private let loading: Bool
    private let presented: Bool
    private let onConfirm: () -> Void
    private let onCancel: () -> Void
    @Namespace private var glass

    public init(
        title: String,
        message: String,
        confirmTitle: String = "Confirm",
        cancelTitle: String = "Cancel",
        destructive: Bool = false,
        loading: Bool = false,
        presented: Bool = true,
        onConfirm: @escaping () -> Void,
        onCancel: @escaping () -> Void
    ) {
        self.title = title
        self.message = message
        self.confirmTitle = confirmTitle
        self.cancelTitle = cancelTitle
        self.destructive = destructive
        self.loading = loading
        self.presented = presented
        self.onConfirm = onConfirm
        self.onCancel = onCancel
    }

    public var body: some View {
        if presented {
            ZStack {
                theme.scrim.opacity(VLOpacity.scrim)
                    .ignoresSafeArea()
                    .onTapGesture { if !loading { onCancel() } }
                    .accessibilityHidden(true)
                GlassEffectContainer(spacing: VLSpace.s2) {
                    VLGlassSurface(.surface) {
                        VStack(alignment: .leading, spacing: VLSpace.s3) {
                            Text(title)
                                .font(.system(size: VLTypography.title, weight: .semibold))
                                .foregroundStyle(theme.ink)
                                .accessibilityAddTraits(.isHeader)
                            Text(message)
                                .font(.system(size: VLTypography.body))
                                .foregroundStyle(theme.inkBody)
                                .fixedSize(horizontal: false, vertical: true)
                            VStack(spacing: VLSpace.s2) {
                                Button {
                                    onConfirm()
                                } label: {
                                    HStack(spacing: VLSpace.s2) {
                                        if loading {
                                            ProgressView().tint(destructive ? theme.onDanger : theme.onAccent).scaleEffect(0.8)
                                        }
                                        Text(confirmTitle).font(.system(size: 13, weight: .semibold))
                                    }
                                    .foregroundStyle(destructive ? theme.onDanger : theme.onAccent)
                                    .frame(maxWidth: .infinity, minHeight: 44)
                                    .background(destructive ? theme.danger : theme.accent, in: Capsule())
                                }
                                .buttonStyle(.plain)
                                .disabled(loading)
                                .accessibilityLabel(confirmTitle)
                                .accessibilityValue(loading ? "Loading" : "")
                                Button(cancelTitle) { onCancel() }
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(theme.inkMuted)
                                    .frame(maxWidth: .infinity, minHeight: 44)
                                    .background(theme.ink.opacity(0.06), in: Capsule())
                                    .overlay(Capsule().strokeBorder(theme.line, lineWidth: 1))
                                    .buttonStyle(.plain)
                                    .disabled(loading)
                                    .opacity(loading ? VLOpacity.disabled : 1)
                            }
                            .padding(.top, VLSpace.s1)
                        }
                        .padding(VLSpace.s4)
                        .frame(maxWidth: 320)
                    }
                    .glassEffectID("confirm", in: glass)
                    .glassEffectTransition(.materialize)
                }
                .padding(VLSpace.s4)
            }
            .accessibilityElement(children: .contain)
        }
    }
}
