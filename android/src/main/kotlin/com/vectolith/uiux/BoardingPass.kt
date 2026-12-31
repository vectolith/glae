package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Boarding pass: airline and flight, route codes with cities, a dashed tear line, date, boarding
 *  time, gate, seat, passenger and a barcode. */
@Composable
fun VLBoardingPass(
    modifier: Modifier = Modifier,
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
    passenger: String = "G. SHITTU",
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val bars = listOf(3, 1, 2, 1, 3, 2, 1, 1, 3, 1, 2, 3, 1, 2, 1, 3, 2, 1, 2, 1, 3, 1, 2, 1, 3, 2, 1, 3, 1, 2)
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp)
            .semantics { contentDescription = "$airline $flight, $fromCity $from to $toCity $to, $date, boarding $boarding, gate $gate, seat $seat, passenger $passenger" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(airline, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(flight, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(from, color = theme.ink, fontSize = VLTypography.display.sp, fontWeight = FontWeight.SemiBold)
                Text(fromCity, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            VLIconView(VLIcons.arrowForward, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(to, color = theme.ink, fontSize = VLTypography.display.sp, fontWeight = FontWeight.SemiBold)
                Text(toCity, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(22) {
                Box(Modifier.weight(1f).height(1.dp).background(theme.lineStrong))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Date" to date, "Boards" to boarding, "Gate" to gate, "Seat" to seat).forEach { pair ->
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(pair.first, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    Text(pair.second, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Passenger", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                Text(passenger, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                bars.forEach { width ->
                    Box(Modifier.width(width.dp).height(40.dp).background(theme.ink))
                }
            }
        }
    }
}
