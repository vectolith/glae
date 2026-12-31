import SwiftUI

/// Boarding pass: airline and flight, route codes with cities, a dashed tear line, date, boarding
/// time, gate, seat, passenger and a barcode.
public struct VLBoardingPass: View {
    @Environment(\.vlTheme) private var theme
    @Environment(\.isEnabled) private var isEnabled
    private let airline: String
    private let flight: String
    private let from: String
    private let to: String
    private let fromCity: String
    private let toCity: String
    private let date: String
    private let boarding: String
    private let gate: String
    private let seat: String
    private let passenger: String
    @ScaledMetric(relativeTo: .title) private var titleSize: CGFloat = VLTypography.title
    @ScaledMetric(relativeTo: .display) private var displaySize: CGFloat = VLTypography.display
    @ScaledMetric(relativeTo: .body) private var bodySize: CGFloat = VLTypography.body
    @ScaledMetric(relativeTo: .caption) private var captionSize: CGFloat = VLTypography.caption

    public init(
        airline: String = "Air Peace",
        flight: String = "P4 7102",
        from: String = "LOS",
        to: String = "ABV",
        fromCity: String = "Lagos",
        toCity: String = "Abuja",
        date: String = "Thu, 8 Jan",
        boarding: String = "10:25",
        gate: String = "B12",
        seat: String = "14A",
        passenger: String = "G. SHITTU"
    ) {
        self.airline = airline
        self.flight = flight
        self.from = from
        self.to = to
        self.fromCity = fromCity
        self.toCity = toCity
        self.date = date
        self.boarding = boarding
        self.gate = gate
        self.seat = seat
        self.passenger = passenger
    }

    private let bars: [CGFloat] = [3, 1, 2, 1, 3, 2, 1, 1, 3, 1, 2, 3, 1, 2, 1, 3, 2, 1, 2, 1, 3, 1, 2, 1, 3, 2, 1, 3, 1, 2]

    private func detail(_ label: String, _ value: String, align: HorizontalAlignment = .leading) -> some View {
        VStack(alignment: align, spacing: 2) {
            Text(label)
                .font(.system(size: captionSize))
                .foregroundStyle(theme.inkMuted)
            Text(value)
                .font(.system(size: bodySize, weight: .semibold))
                .foregroundStyle(theme.ink)
                .lineLimit(1)
        }
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: VLSpace.s3) {
            HStack(alignment: .firstTextBaseline) {
                Text(airline)
                    .font(.system(size: bodySize, weight: .semibold))
                    .foregroundStyle(theme.ink)
                Spacer(minLength: VLSpace.s2)
                Text(flight)
                    .font(.system(size: captionSize, weight: .semibold))
                    .monospacedDigit()
                    .foregroundStyle(theme.inkMuted)
            }
            HStack(alignment: .center, spacing: VLSpace.s3) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(from)
                        .font(.system(size: displaySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(fromCity)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
                VLIconView(.arrowForward, size: VLIcon.medium, tint: theme.inkMuted)
                Spacer(minLength: 0)
                VStack(alignment: .trailing, spacing: 2) {
                    Text(to)
                        .font(.system(size: displaySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                    Text(toCity)
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                }
            }
            HStack(spacing: 4) {
                ForEach(0..<22, id: \.self) { _ in
                    Rectangle()
                        .fill(theme.lineStrong)
                        .frame(height: 1)
                        .frame(maxWidth: .infinity)
                }
            }
            .accessibilityHidden(true)
            HStack(alignment: .top, spacing: VLSpace.s2) {
                detail("Date", date)
                detail("Boards", boarding)
                detail("Gate", gate)
                detail("Seat", seat)
            }
            HStack(alignment: .center, spacing: VLSpace.s3) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Passenger")
                        .font(.system(size: captionSize))
                        .foregroundStyle(theme.inkMuted)
                    Text(passenger)
                        .font(.system(size: bodySize, weight: .semibold))
                        .foregroundStyle(theme.ink)
                        .lineLimit(1)
                }
                Spacer(minLength: VLSpace.s2)
                HStack(alignment: .bottom, spacing: 2) {
                    ForEach(bars.indices, id: \.self) { index in
                        Rectangle()
                            .fill(theme.ink)
                            .frame(width: bars[index], height: 40)
                    }
                }
                .accessibilityHidden(true)
            }
        }
        .padding(VLSpace.s4)
        .background(theme.surface, in: RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: VLRadius.card, style: .continuous).strokeBorder(theme.line, lineWidth: VLStroke.hairline))
        .opacity(isEnabled ? 1 : VLOpacity.disabled)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(airline) \(flight), \(fromCity) \(from) to \(toCity) \(to), \(date), boarding \(boarding), gate \(gate), seat \(seat), passenger \(passenger)")
    }
}
