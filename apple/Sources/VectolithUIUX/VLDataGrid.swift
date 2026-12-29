import SwiftUI

/// Data grid: a pinned header row over vertically scrollable rows on a shared column grid,
/// numeric alignment for value columns, a selectable cell highlight and hairlines on every edge.
public struct VLDataGrid: View {
    private let columns: [String]
    private let rows: [[String]]
    private let height: CGFloat
    private let compact: Bool
    @State private var selected: String?

    public init(columns: [String], rows: [[String]], height: CGFloat = 240, compact: Bool = false) {
        self.columns = columns
        self.rows = rows
        self.height = height
        self.compact = compact
    }

    private func value(_ row: Int, _ column: Int) -> String {
        column < rows[row].count ? rows[row][column] : ""
    }

    private func headerCell(_ column: Int) -> some View {
        Text(columns[column])
            .font(.system(size: VLTypography.caption, weight: .semibold))
            .foregroundStyle(VLColor.mute)
            .lineLimit(1)
            .padding(.horizontal, VLSpace.s2)
            .frame(maxWidth: .infinity, minHeight: compact ? 36 : 44, alignment: column == 0 ? .leading : .trailing)
            .background(VLColor.surface)
            .accessibilityAddTraits(.isHeader)
    }

    private func cell(_ row: Int, _ column: Int) -> some View {
        let key = "\(row):\(column)"
        let on = selected == key
        return Button {
            selected = on ? nil : key
        } label: {
            Text(value(row, column))
                .font(.system(size: VLTypography.numeric, design: .monospaced))
                .foregroundStyle(on ? VLColor.white : VLColor.body)
                .lineLimit(1)
                .padding(.horizontal, VLSpace.s2)
                .frame(maxWidth: .infinity, minHeight: compact ? 36 : 44, alignment: column == 0 ? .leading : .trailing)
                .background(on ? VLColor.surface2 : Color.clear)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(columns[column]), \(value(row, column))")
        .accessibilityAddTraits(on ? [.isSelected] : [])
    }

    public var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 0) {
                ForEach(columns.indices, id: \.self) { column in headerCell(column) }
            }
            Rectangle().fill(VLColor.lineStrong).frame(height: VLStroke.hairline)
            ScrollView(.vertical, showsIndicators: false) {
                VStack(spacing: 0) {
                    ForEach(rows.indices, id: \.self) { row in
                        HStack(spacing: 0) {
                            ForEach(columns.indices, id: \.self) { column in cell(row, column) }
                        }
                        Rectangle().fill(VLColor.line).frame(height: VLStroke.hairline)
                    }
                }
            }
        }
        .frame(height: height)
        .background(VLColor.surface)
        .clipShape(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(VLColor.line, lineWidth: VLStroke.hairline))
    }
}
