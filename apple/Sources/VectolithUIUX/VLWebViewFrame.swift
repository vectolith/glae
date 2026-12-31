import SwiftUI
import WebKit

/// Hosts a WKWebView for a URL with loading and failure states.
public struct VLWebViewFrame: View {
    @Environment(\.vlTheme) private var theme
    private let url: String
    private let onStateChange: (Bool) -> Void
    @State private var isLoading = true
    @State private var failed = false
    @State private var reloadToken = 0
    @Namespace private var glass

    public init(url: String, onStateChange: @escaping (Bool) -> Void = { _ in }) {
        self.url = url
        self.onStateChange = onStateChange
    }

    public var body: some View {
        ZStack(alignment: .top) {
            VLWebViewRepresentable(url: URL(string: url) ?? URL(string: "about:blank")!, reloadToken: reloadToken, isLoading: $isLoading, failed: $failed)
                .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: 1))
            if isLoading {
                ProgressView().tint(theme.ink).padding(.top, VLSpace.s4)
                    .accessibilityLabel("Loading page")
            }
            if failed {
                GlassEffectContainer(spacing: VLSpace.s2) {
                    VLGlassSurface(.surface) {
                        VStack(spacing: VLSpace.s2) {
                            Text("Could not load page").font(.system(size: VLTypography.body, weight: .semibold)).foregroundStyle(theme.ink)
                            Text(URL(string: url)?.host ?? "").font(.system(size: VLTypography.caption)).foregroundStyle(theme.inkMuted)
                            Button {
                                failed = false
                                isLoading = true
                                reloadToken += 1
                            } label: {
                                Text("Retry").font(.system(size: VLTypography.caption, weight: .semibold))
                                    .foregroundStyle(theme.onAccent).padding(.horizontal, 14).frame(minHeight: 44)
                                    .background(theme.accent, in: Capsule())
                            }
                            .buttonStyle(.plain)
                            .accessibilityLabel("Retry loading page")
                        }
                        .padding(VLSpace.s4)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    }
                    .padding(VLSpace.s2)
                    .glassEffectID("error", in: glass)
                    .glassEffectTransition(.materialize)
                }
            }
        }
        .frame(minHeight: 180)
        .accessibilityElement(children: .contain)
        .onChange(of: isLoading) { _, loading in onStateChange(loading) }
        .onChange(of: failed) { _, failed in if failed { onStateChange(false) } }
    }
}

private struct VLWebViewRepresentable: UIViewRepresentable {
    let url: URL
    let reloadToken: Int
    @Binding var isLoading: Bool
    @Binding var failed: Bool

    func makeCoordinator() -> Coordinator { Coordinator(self) }

    func makeUIView(context: Context) -> WKWebView {
        let view = WKWebView()
        view.navigationDelegate = context.coordinator
        view.isOpaque = false
        view.backgroundColor = .clear
        view.load(URLRequest(url: url))
        return view
    }

    func updateUIView(_ view: WKWebView, context: Context) {
        if context.coordinator.lastToken != reloadToken {
            context.coordinator.lastToken = reloadToken
            view.load(URLRequest(url: url))
        }
    }

    final class Coordinator: NSObject, WKNavigationDelegate {
        var parent: VLWebViewRepresentable
        var lastToken = 0
        init(_ parent: VLWebViewRepresentable) { self.parent = parent; self.lastToken = parent.reloadToken }
        func webViewDidStartLoad(_ webView: WKWebView) { parent.isLoading = true }
        func webViewDidFinishLoad(_ webView: WKWebView) { parent.isLoading = false; parent.failed = false }
        func webView(_ webView: WKWebView, didFail nav: WKNavigation!, withError error: Error) { parent.isLoading = false; parent.failed = true }
        func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) { parent.isLoading = false; parent.failed = true }
    }
}
