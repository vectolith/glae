import SwiftUI

/// Glass top bar: wordmark on the left, actions on the right, one hairline under it.
public struct VLTopBar<Leading: View, Trailing: View>: View {
    private let leading: Leading
    private let trailing: Trailing

    public init(@ViewBuilder leading: () -> Leading, @ViewBuilder trailing: () -> Trailing) {
        self.leading = leading()
        self.trailing = trailing()
    }

    public var body: some View {
        HStack(spacing: VLSpace.s3) {
            leading
            Spacer(minLength: VLSpace.s2)
            trailing
        }
        .padding(.horizontal, VLSpace.s4)
        .frame(minHeight: 52)
        .background(.thinMaterial)
        .overlay(alignment: .bottom) { Color.white.opacity(0.08).frame(height: 1) }
    }
}
