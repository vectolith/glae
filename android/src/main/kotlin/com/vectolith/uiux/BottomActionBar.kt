package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Fixed bottom bar with a primary action, optional secondary action, loading state and destructive tone. */
@Composable
fun VLBottomActionBar(
    modifier: Modifier = Modifier,
    primaryTitle: String = "Continue",
    secondaryTitle: String? = null,
    destructive: Boolean = false,
    loading: Boolean = false,
    enabled: Boolean = true,
    onPrimary: (() -> Unit)? = null,
    onSecondary: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val active = enabled && !loading
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            if (secondaryTitle != null && onSecondary != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .clickable(enabled = active, role = Role.Button, onClick = onSecondary)
                        .padding(horizontal = VLSpace.s4.dp)
                        .semantics { contentDescription = secondaryTitle },
                ) {
                    Text(secondaryTitle, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (destructive) theme.danger else theme.accent)
                    .clickable(enabled = active, role = Role.Button) { onPrimary?.invoke() }
                    .padding(horizontal = VLSpace.s4.dp)
                    .semantics { contentDescription = if (loading) "Working" else primaryTitle },
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        color = if (destructive) theme.onDanger else theme.onAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(VLSpace.s2.dp))
                }
                Text(
                    if (loading) "Working…" else primaryTitle,
                    color = if (destructive) theme.onDanger else theme.onAccent,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
