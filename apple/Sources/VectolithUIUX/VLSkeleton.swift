import SwiftUI

/// Loading placeholder rows: outlined glass cards holding a square block and two bars of uneven
/// length, gently pulsing; pauses under reduced motion and exposes a loading label.
public struct VLSkeleton: View {
    @Environment(\.vlTheme) private var theme
    public enum Variant { case row, card }
    private let rows: Int
    private let variant: Variant
    private let paused: Bool

    @State private var dim = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    public init(rows: Int = 3, variant: Variant = .row, paused: Bool = false) {
        self.rows = rows
        self.variant = variant
        self.paused = paused
    }

    private var pulsing: Bool { !paused && !reduceMotion }

    public var body: some View {
        Group {
            if variant == .card {
                cardPlaceholder
            } else {
                VStack(spacing: VLSpace.s2) {
                    ForEach(0..<rows, id: \.self) { _ in rowPlaceholder }
                }
            }
        }
        .opacity(dim ? 0.55 : 1)
        .onAppear {
            guard pulsing else { return }
            withAnimation(.easeInOut(duration: 0.9).repeatForever(autoreverses: true)) { dim = true }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Loading")
        .accessibilityValue(paused || reduceMotion ? "Paused" : "Loading")
    }

    private var rowPlaceholder: some View {
        HStack(spacing: 10) {
            RoundedRectangle(cornerRadius: 8).fill(theme.line).frame(width: 34, height: 34)
            VStack(alignment: .leading, spacing: 6) {
                Capsule().fill(theme.line).frame(width: 110, height: 8)
                Capsule().fill(theme.line).frame(width: 64, height: 8)
            }
            Spacer(minLength: 0)
        }
        .padding(VLSpace.s2)
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
        }
    }

    private var cardPlaceholder: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            RoundedRectangle(cornerRadius: VLRadius.medium, style: .continuous)
                .fill(theme.line)
                .frame(maxWidth: .infinity, minHeight: 112, maxHeight: 112)
            Capsule().fill(theme.line).frame(width: 150, height: 10)
            Capsule().fill(theme.line).frame(width: 96, height: 10)
        }
        .padding(VLSpace.s3)
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous))
        .overlay {
            RoundedRectangle(cornerRadius: VLRadius.large, style: .continuous)
                .strokeBorder(theme.line, lineWidth: VLStroke.hairline)
        }
    }
}
