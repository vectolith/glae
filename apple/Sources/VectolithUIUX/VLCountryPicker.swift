import SwiftUI

/// Country picker: a search field over a list of countries with their dial codes, a check on the
/// selected row and a no-results state.
public struct VLCountryPicker: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    @State private var current: String
    @State private var query: String = ""
    private let title: String
    private let placeholder: String
    private let onSelect: ((String) -> Void)?
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    private static let all: [(iso: String, name: String, dial: String)] = [
        ("NG", "Nigeria", "+234"), ("GH", "Ghana", "+233"), ("KE", "Kenya", "+254"), ("ZA", "South Africa", "+27"),
        ("EG", "Egypt", "+20"), ("GB", "United Kingdom", "+44"), ("US", "United States", "+1"), ("CA", "Canada", "+1"),
        ("FR", "France", "+33"), ("DE", "Germany", "+49"), ("IN", "India", "+91"), ("JP", "Japan", "+81"),
        ("BR", "Brazil", "+55"), ("AU", "Australia", "+61"), ("AE", "United Arab Emirates", "+971"), ("CN", "China", "+86")
    ]

    public init(
        selected: String = "NG",
        title: String = "Country",
        placeholder: String = "Search country",
        onSelect: ((String) -> Void)? = nil
    ) {
        self.title = title
        self.placeholder = placeholder
        self.onSelect = onSelect
        self._current = State(initialValue: selected)
    }

    private var matches: [(iso: String, name: String, dial: String)] {
        let q = query.trimmingCharacters(in: .whitespaces).lowercased()
        if q.isEmpty { return Self.all }
        return Self.all.filter { $0.name.lowercased().contains(q) || $0.iso.lowercased().contains(q) || $0.dial.contains(q) }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s2) {
            Text(title.uppercased())
                .font(.system(size: captionSize, weight: .semibold))
                .foregroundStyle(theme.inkMuted)
            HStack(spacing: VLSpace.s2) {
                VLIconView(.search, size: VLIcon.medium, tint: theme.inkMuted)
                TextField(placeholder, text: $query)
                    .textFieldStyle(.plain)
                    .font(.system(size: bodySize))
                    .foregroundStyle(theme.ink)
                    .frame(minHeight: 44)
                    .accessibilityLabel(placeholder)
                if !query.isEmpty {
                    Button { query = "" } label: {
                        VLIconView(.close, size: VLIcon.small, tint: theme.inkMuted)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(VLPressableStyle())
                    .accessibilityLabel("Clear search")
                }
            }
            .padding(.leading, VLSpace.s3)
            .padding(.trailing, query.isEmpty ? VLSpace.s3 : 0)
            .background(theme.surfaceRaised, in: Capsule())
            .overlay(Capsule().strokeBorder(theme.line, lineWidth: VLStroke.hairline))
            if matches.isEmpty {
                VStack(spacing: VLSpace.s2) {
                    VLIconView(.search, size: VLIcon.large, tint: theme.inkMuted)
                    Text("No countries match “\(query)”")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                        .multilineTextAlignment(.center)
                }
                .frame(maxWidth: .infinity, minHeight: 140)
                .accessibilityElement(children: .combine)
            } else {
                ScrollView {
                    LazyVStack(spacing: 0) {
                        ForEach(matches, id: \.iso) { item in
                            Button {
                                current = item.iso
                                onSelect?(item.iso)
                            } label: {
                                HStack(spacing: VLSpace.s2) {
                                    Text(item.name)
                                        .font(.system(size: bodySize))
                                        .foregroundStyle(theme.ink)
                                        .lineLimit(1)
                                    Text(item.dial)
                                        .font(.system(size: captionSize))
                                        .monospacedDigit()
                                        .foregroundStyle(theme.inkMuted)
                                    Spacer(minLength: VLSpace.s2)
                                    if current == item.iso {
                                        VLIconView(.check, size: VLIcon.medium, tint: theme.accent)
                                    }
                                }
                                .padding(.horizontal, VLSpace.s3)
                                .frame(minHeight: 44)
                                .contentShape(Rectangle())
                            }
                            .buttonStyle(VLPressableStyle())
                            .disabled(!isEnabled)
                            .accessibilityLabel("\(item.name), \(item.dial)")
                            .accessibilityAddTraits(current == item.iso ? [.isSelected] : [])
                            Divider().overlay(theme.line)
                        }
                    }
                }
                .frame(height: 220)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .disabled(!isEnabled)
    }
}
