import SwiftUI

/// Modal dialog over a scrim asking the user to confirm: title, message, an optional destructive style,
/// loading and disabled states and a 44pt confirm and cancel action.
public struct VLConfirmDialog: View {
    private let title: String
    private let message: String
    private let confirmTitle: String
    private let cancelTitle: String
    private let destructive: Bool
    private let loading: Bool
    private let presented: Bool
    private let onConfirm: () -> Void
    private let onCancel: () -> Void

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
                VLColor.black.opacity(VLOpacity.scrim)
                    .ignoresSafeArea()
                    .onTapGesture { if !loading { onCancel() } }
                    .accessibilityHidden(true)
                VLGlassSurface(.surface) {
                    VStack(alignment: .leading, spacing: VLSpace.s3) {
                        Text(title)
                            .font(.system(size: VLTypography.title, weight: .semibold))
                            .foregroundStyle(VLColor.white)
                            .accessibilityAddTraits(.isHeader)
                        Text(message)
                            .font(.system(size: VLTypography.body))
                            .foregroundStyle(VLColor.body)
                            .fixedSize(horizontal: false, vertical: true)
                        VStack(spacing: VLSpace.s2) {
                            Button {
                                onConfirm()
                            } label: {
                                HStack(spacing: VLSpace.s2) {
                                    if loading {
                                        ProgressView().tint(destructive ? VLColor.white : VLColor.black).scaleEffect(0.8)
                                    }
                                    Text(confirmTitle).font(.system(size: 13, weight: .semibold))
                                }
                                .foregroundStyle(destructive ? VLColor.white : VLColor.black)
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(destructive ? VLColor.danger : VLColor.white, in: Capsule())
                            }
                            .buttonStyle(.plain)
                            .disabled(loading)
                            .accessibilityLabel(confirmTitle)
                            .accessibilityValue(loading ? "Loading" : "")
                            Button(cancelTitle) { onCancel() }
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(VLColor.mute)
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(Color.white.opacity(0.06), in: Capsule())
                                .overlay(Capsule().strokeBorder(VLColor.line, lineWidth: 1))
                                .buttonStyle(.plain)
                                .disabled(loading)
                                .opacity(loading ? VLOpacity.disabled : 1)
                        }
                        .padding(.top, VLSpace.s1)
                    }
                    .padding(VLSpace.s4)
                    .frame(maxWidth: 320)
                }
                .padding(VLSpace.s4)
            }
            .accessibilityElement(children: .contain)
        }
    }
}
