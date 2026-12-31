import SwiftUI

/// Scroll container that triggers an async refresh when pulled past the threshold.
public struct VLPullToRefresh<Content: View>: View {
    @Environment(\.vlTheme) private var theme
    private let refreshing: Bool
    private let onRefresh: () -> Void
    private let content: Content
    @State private var progress: CGFloat = 0

    public init(
        refreshing: Bool,
        onRefresh: @escaping () -> Void,
        @ViewBuilder content: () -> Content
    ) {
        self.refreshing = refreshing
        self.onRefresh = onRefresh
        self.content = content()
    }

    public var body: some View {
        ScrollView {
            VStack(spacing: VLSpace.s2) {
                indicator
                    .frame(height: 32)
                content
            }
            .background(GeometryReader { proxy in
                Color.clear.preference(key: VLPullKey.self, value: proxy.frame(in: .named("vl-pull")).minY)
            })
        }
        .coordinateSpace(name: "vl-pull")
        .onPreferenceChange(VLPullKey.self) { value in
            guard !refreshing else { return }
            let pulled = max(0, min(1, value / 80))
            if abs(pulled - progress) > 0.02 { progress = pulled }
            if pulled >= 1 { trigger() }
        }
        .accessibilityElement(children: .contain)
    }

    @ViewBuilder private var indicator: some View {
        if refreshing {
            ProgressView().tint(theme.ink)
                .accessibilityLabel("Refreshing")
        } else {
            Image(systemName: "arrow.down")
                .font(.system(size: VLIcon.medium, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
                .rotationEffect(.degrees(Double(progress) * 180))
                .opacity(Double(min(1, progress * 2)))
                .animation(.easeOut(duration: VLMotion.fast), value: progress)
                .accessibilityLabel(progress >= 1 ? "Release to refresh" : "Pull down to refresh")
        }
    }

    private func trigger() {
        onRefresh()
        withAnimation(VLMotion.easing) {
            progress = 0
        }
    }
}

private struct VLPullKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}
