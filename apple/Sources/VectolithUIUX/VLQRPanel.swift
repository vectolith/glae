import SwiftUI
import CoreGraphics
import CoreImage.CIFilterBuiltins

/// Receive panel: QR block in a rounded light square, short address and two 44pt glass buttons
/// with share and copy icons. Copy confirms in place; an empty address shows an error state.
public struct VLQRPanel: View {
    @Environment(\.vlTheme) private var theme
    private let address: String
    private let enabled: Bool
    private let loading: Bool
    private let onShare: (() -> Void)?
    private let onCopy: (() -> Void)?

    @State private var copied = false
    @State private var copyTask: Task<Void, Never>?
    @FocusState private var shareFocused: Bool
    @FocusState private var copyFocused: Bool
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption
    @Namespace private var glass

    public init(
        address: String,
        enabled: Bool = true,
        loading: Bool = false,
        onShare: (() -> Void)? = nil,
        onCopy: (() -> Void)? = nil
    ) {
        self.address = address
        self.enabled = enabled
        self.loading = loading
        self.onShare = onShare
        self.onCopy = onCopy
    }

    private var hasError: Bool { address.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }
    private var short: String {
        guard address.count > 10 else { return address }
        return String(address.prefix(6)) + "…" + String(address.suffix(4))
    }

    private var qr: CGImage? {
        guard !hasError else { return nil }
        let filter = CIFilter.qrCodeGenerator()
        filter.message = Data(address.utf8)
        guard let output = filter.outputImage?.transformed(by: CGAffineTransform(scaleX: 8, y: 8)) else { return nil }
        return CIContext().createCGImage(output, from: output.extent)
    }

    public var body: some View {
        GlassEffectContainer(spacing: VLSpace.s2) {
            VLGlassSurface(.surface) {
                VStack(spacing: VLSpace.s3) {
                    ZStack {
                        RoundedRectangle(cornerRadius: 12, style: .continuous).fill(theme.qrBackground)
                        if loading {
                            ProgressView().tint(theme.qrForeground).accessibilityLabel("Loading QR code")
                        } else if hasError {
                            Image(systemName: "exclamationmark.triangle")
                                .font(.system(size: VLIcon.large, weight: .medium))
                                .foregroundStyle(theme.qrForeground)
                        } else if let qr {
                            Image(decorative: qr, scale: 1, orientation: .up)
                                .interpolation(.none)
                                .resizable()
                                .scaledToFit()
                                .padding(10)
                                .colorMultiply(theme.qrForeground)
                        }
                    }
                    .frame(width: 148, height: 148)
                    .accessibilityElement(children: .ignore)
                    .accessibilityLabel(hasError ? "No address to show" : "QR code for \(address)")

                    Text(hasError ? "No address to show" : short)
                        .font(.system(size: captionSize, design: .monospaced))
                        .foregroundStyle(hasError ? theme.danger : theme.inkMuted)
                        .accessibilityLabel(hasError ? "Error, no address to show" : "Address \(address)")

                    HStack(spacing: VLSpace.s2) {
                        pill("Share", symbol: "square.and.arrow.up", focused: shareFocused, action: onShare)
                            .focused($shareFocused)
                            .disabled(!enabled || hasError || loading)
                        pill(
                            copied ? "Copied" : "Copy",
                            symbol: copied ? "checkmark" : "doc.on.doc",
                            focused: copyFocused,
                            action: {
                                VLClipboard.copy(address)
                                onCopy?()
                                copied = true
                                copyTask?.cancel()
                                copyTask = Task {
                                    try? await Task.sleep(nanoseconds: 1_500_000_000)
                                    if !Task.isCancelled { copied = false }
                                }
                            }
                        )
                        .focused($copyFocused)
                        .disabled(!enabled || hasError || loading)
                    }
                }
                .padding(VLSpace.s4)
                .frame(maxWidth: .infinity)
            }
            .overlay {
                RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous)
                    .strokeBorder(hasError ? theme.danger : Color.clear, lineWidth: VLStroke.hairline)
            }
            .glassEffectID("qr-panel", in: glass)
        }
        .opacity(enabled ? 1 : VLOpacity.disabled)
        .animation(.easeOut(duration: VLMotion.fast), value: copied)
        .onDisappear { copyTask?.cancel() }
    }

    private func pill(_ title: String, symbol: String, focused: Bool, action: (() -> Void)?) -> some View {
        Button { action?() } label: {
            VLGlassSurface(.pill, interactive: true) {
                HStack(spacing: 6) {
                    Image(systemName: symbol).font(.system(size: VLIcon.small, weight: .semibold))
                    Text(title).font(.system(size: captionSize, weight: .semibold))
                }
                .foregroundStyle(theme.ink)
                .padding(.horizontal, VLSpace.s4)
                .frame(minHeight: 44)
                .frame(minWidth: 44)
            }
            .glassEffectID(title, in: glass)
            .overlay {
                if focused {
                    Capsule().strokeBorder(theme.accent, lineWidth: VLFocus.width).padding(-VLFocus.offset)
                }
            }
        }
        .buttonStyle(VLQRPanelPressStyle())
        .accessibilityLabel(title)
    }
}

private struct VLQRPanelPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.96 : 1)
            .opacity(configuration.isPressed ? 0.85 : 1)
            .animation(.easeOut(duration: VLMotion.fast), value: configuration.isPressed)
    }
}
