import SwiftUI

/// Sortable table: a header row whose columns toggle ascending and descending order with a sort
/// chevron, hairlines between rows, an optional selected row and an empty state.
public struct VLTable: View {
    @Environment(\.vlTheme) private var theme
    private let columns: [String]
    private let rows: [[String]]
    private let selectable: Bool
    private let emptyMessage: String
    @State private var sortColumn: Int?
    @State private var ascending = true
    @State private var selected: Int?

    public init(columns: [String], rows: [[String]], selectable: Bool = false, emptyMessage: String = "Nothing to show") {
        self.columns = columns
        self.rows = rows
        self.selectable = selectable
        self.emptyMessage = emptyMessage
    }

    private func value(_ row: Int, _ column: Int) -> String {
        column < rows[row].count ? rows[row][column] : ""
    }

    private var order: [Int] {
        guard let column = sortColumn else { return Array(rows.indices) }
        return rows.indices.sorted { a, b in
            let left = value(a, column)
            let right = value(b, column)
            if let ln = Double(left), let rn = Double(right) {
                return ascending ? ln < rn : ln > rn
            }
            let cmp = left.localizedCaseInsensitiveCompare(right)
            return ascending ? cmp == .orderedAscending : cmp == .orderedDescending
        }
    }

    private func header(_ column: Int) {
        let active = sortColumn == column
        Button {
            withAnimation(.easeOut(duration: VLMotion.fast)) {
                if active {
                    if ascending { ascending = false } else { sortColumn = nil }
                } else {
                    sortColumn = column
                    ascending = true
                }
            }
        } label: {
            HStack(spacing: 4) {
                Text(columns[column])
                    .font(.system(size: VLTypography.caption, weight: .semibold))
                    .lineLimit(1)
                if active {
                    Image(systemName: ascending ? "chevron.up" : "chevron.down")
                        .font(.system(size: VLIcon.small, weight: .semibold))
                }
                Spacer(minLength: 0)
            }
            .foregroundStyle(active ? theme.ink : theme.inkMuted)
            .padding(.horizontal, VLSpace.s3)
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Sort by \(columns[column])")
        .accessibilityValue(active ? (ascending ? "Ascending" : "Descending") : "Unsorted")
    }

    private func row(_ index: Int) -> some View {
        let on = selectable && selected == index
        return Button {
            if selectable { selected = on ? nil : index }
        } label: {
            HStack(spacing: 0) {
                ForEach(columns.indices, id: \.self) { column in
                    Text(value(index, column))
                        .font(.system(size: VLTypography.numeric))
                        .foregroundStyle(column == 0 ? theme.ink : theme.inkBody)
                        .lineLimit(1)
                        .padding(.horizontal, VLSpace.s3)
                        .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
                }
            }
            .background(on ? theme.surfaceRaised : Color.clear)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(!selectable)
        .accessibilityLabel(columns.indices.map { value(index, $0) }.joined(separator: ", "))
        .accessibilityAddTraits(on ? [.isSelected] : [])
    }

    public var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 0) {
                ForEach(columns.indices, id: \.self) { column in header(column) }
            }
            Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
            if rows.isEmpty {
                Text(emptyMessage)
                    .font(.system(size: VLTypography.body))
                    .foregroundStyle(theme.inkMuted)
                    .frame(maxWidth: .infinity, minHeight: 88)
            } else {
                ForEach(order, id: \.self) { index in
                    row(index)
                    Rectangle().fill(theme.line).frame(height: VLStroke.hairline)
                }
            }
        }
        .background(theme.surface)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
    }
}
