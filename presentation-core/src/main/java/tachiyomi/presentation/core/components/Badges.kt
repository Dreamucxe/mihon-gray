package tachiyomi.presentation.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.LocalLiquidGlass

@Composable
fun BadgeGroup(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraSmall,
    content: @Composable RowScope.() -> Unit,
) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = if (glass) modifier else modifier.clip(shape),
        horizontalArrangement = if (glass) Arrangement.spacedBy(4.dp) else Arrangement.Start,
        content = content,
    )
}

@Composable
fun Badge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    textColor: Color = MaterialTheme.colorScheme.onSecondary,
    shape: Shape = RectangleShape,
) {
    val glass = LocalLiquidGlass.current
    val resolvedShape = if (glass) CircleShape else shape
    Text(
        text = text,
        modifier = modifier
            .then(if (glass) Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp) else Modifier)
            .clip(resolvedShape)
            .background(color)
            .then(if (glass) Modifier.border(1.dp, Color.White.copy(alpha = 0.28f), resolvedShape) else Modifier)
            .padding(
                horizontal = if (glass) 6.dp else 3.dp,
                vertical = if (glass) 2.dp else 1.dp,
            ),
        color = textColor,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        textAlign = if (glass) TextAlign.Center else null,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
fun Badge(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    iconColor: Color = MaterialTheme.colorScheme.onSecondary,
    shape: Shape = RectangleShape,
) {
    val iconContentPlaceholder = "[icon]"
    val text = buildAnnotatedString {
        appendInlineContent(iconContentPlaceholder)
    }
    val inlineContent = mapOf(
        Pair(
            iconContentPlaceholder,
            InlineTextContent(
                Placeholder(
                    width = MaterialTheme.typography.bodySmall.fontSize,
                    height = MaterialTheme.typography.bodySmall.fontSize,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                ),
            ) {
                Icon(
                    imageVector = imageVector,
                    tint = iconColor,
                    contentDescription = null,
                )
            },
        ),
    )

    val glass = LocalLiquidGlass.current
    val resolvedShape = if (glass) CircleShape else shape
    Text(
        text = text,
        inlineContent = inlineContent,
        modifier = modifier
            .then(if (glass) Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp) else Modifier)
            .clip(resolvedShape)
            .background(color)
            .then(if (glass) Modifier.border(1.dp, Color.White.copy(alpha = 0.28f), resolvedShape) else Modifier)
            .padding(
                horizontal = if (glass) 5.dp else 3.dp,
                vertical = if (glass) 2.dp else 1.dp,
            ),
        color = iconColor,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        textAlign = if (glass) TextAlign.Center else null,
        style = MaterialTheme.typography.bodySmall,
    )
}
