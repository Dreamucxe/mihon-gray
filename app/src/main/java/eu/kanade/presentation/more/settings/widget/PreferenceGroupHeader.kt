package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.theme.LocalLiquidGlass

@Composable
fun PreferenceGroupHeader(title: String, highlighted: Boolean = false) {
    val glass = LocalLiquidGlass.current
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .highlightBackground(highlighted)
            .padding(
                start = if (glass) 28.dp else PrefsHorizontalPadding,
                end = PrefsHorizontalPadding,
                bottom = if (glass) 7.dp else 8.dp,
                top = if (glass) 16.dp else 14.dp,
            ),
    ) {
        Text(
            text = if (glass) title.uppercase() else title,
            color = if (glass) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            } else {
                MaterialTheme.colorScheme.secondary
            },
            style = if (glass) {
                MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
            } else {
                MaterialTheme.typography.bodyMedium
            },
        )
    }
}
