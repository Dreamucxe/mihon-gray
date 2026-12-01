package eu.kanade.presentation.theme.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.Shadow
import eu.kanade.presentation.theme.LocalReduceMotion
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import tachiyomi.presentation.core.theme.LocalLiquidGlass
import kotlin.math.roundToInt

/**
 * Backdrop captured behind the current screen. Glass surfaces draw this layer
 * through blur, vibrancy, and (on API 33+) a lens shader.
 */
val LocalGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

enum class GlassRefraction {
    None,
    Regular,
    Strong,
}

object GlassTokens {
    val GroupShape = RoundedCornerShape(26.dp)
    val CardShape = RoundedCornerShape(20.dp)
    val BarShape = RoundedCornerShape(24.dp)
    val SheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    val ChipShape = CircleShape
    val CoverShape = RoundedCornerShape(14.dp)
}

@Composable
fun isGlassDark(): Boolean = isSystemInDarkTheme()

@Composable
fun glassTint(alpha: Float = 1f): Color {
    val base = if (isGlassDark()) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.55f)
    return base.copy(alpha = base.alpha * alpha)
}

@Composable
fun glassGroupTint(): Color =
    if (isGlassDark()) Color.White.copy(alpha = 0.065f) else Color.White.copy(alpha = 0.62f)

@Composable
fun glassIconContainer(): Color =
    if (isGlassDark()) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

@Composable
fun glassBorderColor(alpha: Float = 1f): Color =
    if (isGlassDark()) {
        Color.White.copy(alpha = 0.16f * alpha)
    } else {
        Color.White.copy(alpha = 0.9f * alpha)
    }

@Composable
fun glassRimBrush(): Brush {
    val strong = glassBorderColor()
    val soft = glassBorderColor(0.25f)
    return Brush.linearGradient(
        colors = listOf(strong, soft, strong.copy(alpha = strong.alpha * 0.6f)),
        start = Offset.Zero,
        end = Offset(900f, 900f),
    )
}

@Composable
fun glassSheen(): Brush =
    if (isGlassDark()) {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.09f), Color.Transparent, Color.Black.copy(alpha = 0.06f)),
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.03f)),
        )
    }

/**
 * Paints the ambient colour field that every glass surface refracts. It is a
 * handful of large radial gradients, so it costs one draw call per frame and
 * gives the blur something worth blurring.
 */
@Composable
fun AmbientBackground(modifier: Modifier = Modifier) {
    val dark = isGlassDark()
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "ambient")
    val drift by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ambientDrift",
        )
    }

    val base = if (dark) Color(0xFF05060A) else Color(0xFFEEF0F6)
    val blue = if (dark) Color(0xFF2F6BFF) else Color(0xFF7FA8FF)
    val violet = if (dark) Color(0xFF7A4DFF) else Color(0xFFC7B4FF)
    val mint = if (dark) Color(0xFF19C7B7) else Color(0xFF8BE3D8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(base)
            .drawBehind {
                val w = size.width
                val h = size.height
                val shift = (drift - 0.5f) * w * 0.12f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(blue.copy(alpha = if (dark) 0.26f else 0.34f), Color.Transparent),
                        center = Offset(w * 0.86f + shift, h * 0.10f),
                        radius = w * 0.9f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(violet.copy(alpha = if (dark) 0.22f else 0.28f), Color.Transparent),
                        center = Offset(w * 0.08f - shift, h * 0.46f),
                        radius = w * 0.8f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(mint.copy(alpha = if (dark) 0.14f else 0.20f), Color.Transparent),
                        center = Offset(w * 0.72f - shift, h * 0.92f),
                        radius = w * 0.75f,
                    ),
                )
                if (dark) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.18f), Color.Transparent),
                        ),
                    )
                }
            },
    )
}

/**
 * Draws the ambient field and exposes its layer as the backdrop for in-screen
 * glass. The dock uses a separate, content-aware backdrop.
 */
@Composable
fun AmbientBackdropHost(content: @Composable () -> Unit) {
    val ambientBackdrop = rememberLayerBackdrop()
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(ambientBackdrop),
        ) {
            AmbientBackground()
        }
        CompositionLocalProvider(LocalGlassBackdrop provides ambientBackdrop) {
            content()
        }
    }
}

/**
 * A real glass panel. On API 33+ the backdrop is refracted through a lens
 * shader; on API 31–32 it keeps the blur and vibrancy; older devices fall back
 * to a translucent surface with a rim.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = GlassTokens.BarShape,
    tint: Color = glassTint(),
    refraction: GlassRefraction = GlassRefraction.Regular,
    shadow: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val backdrop = LocalGlassBackdrop.current
    val enabled = LocalLiquidGlass.current && backdrop != null
    val dark = isGlassDark()
    val rim = glassRimBrush()
    val sheen = glassSheen()

    val glassModifier = if (enabled) {
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    blur(if (refraction == GlassRefraction.Strong) 26.dp.toPx() else 18.dp.toPx())
                    vibrancy()
                    if (refraction != GlassRefraction.None) {
                        lens(
                            refractionHeight = if (refraction == GlassRefraction.Strong) 24.dp.toPx() else 16.dp.toPx(),
                            refractionAmount = if (refraction == GlassRefraction.Strong) 22.dp.toPx() else 12.dp.toPx(),
                            chromaticAberration = refraction == GlassRefraction.Strong,
                        )
                    }
                },
                highlight = {
                    Highlight(
                        width = 1.dp,
                        alpha = 0.72f,
                        style = HighlightStyle.Default,
                    )
                },
                shadow = if (shadow) {
                    {
                        Shadow(
                            radius = 26.dp,
                            color = Color.Black.copy(alpha = if (dark) 0.52f else 0.20f),
                            alpha = 0.9f,
                        )
                    }
                } else {
                    null
                },
                onDrawSurface = {
                    drawRect(tint)
                    drawRect(brush = sheen)
                },
            )
            .clip(shape)
            .border(BorderStroke(1.dp, rim), shape)
    } else {
        modifier
            .clip(shape)
            .background(tint)
            .border(BorderStroke(1.dp, rim), shape)
    }

    Box(modifier = glassModifier, content = content)
}

/**
 * Cheap grouped surface used for settings, chapter lists, and cards. It does
 * not sample the backdrop, which keeps long lists at a stable frame time.
 */
@Composable
fun GlassGroup(
    modifier: Modifier = Modifier,
    shape: Shape = GlassTokens.GroupShape,
    content: @Composable ColumnScope.() -> Unit,
) {
    val rim = glassRimBrush()
    Column(
        modifier = modifier
            .clip(shape)
            .background(glassGroupTint())
            .background(glassSheen())
            .border(BorderStroke(1.dp, rim), shape),
        content = content,
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = GlassTokens.CardShape,
    elevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val rim = glassRimBrush()
    val dark = isGlassDark()
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (dark) 0.4f else 0.12f),
                spotColor = Color.Black.copy(alpha = if (dark) 0.5f else 0.18f),
            )
            .clip(shape)
            .background(glassGroupTint())
            .background(glassSheen())
            .border(BorderStroke(1.dp, rim), shape),
        content = content,
    )
}

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
    leading: @Composable (() -> Unit)? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val container by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            glassTint(0.9f)
        },
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassChipContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassChipContent",
    )
    val rim = if (selected) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
            ),
        )
    } else {
        glassRimBrush()
    }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 38.dp)
            .clip(GlassTokens.ChipShape)
            .background(container)
            .border(BorderStroke(1.dp, rim), GlassTokens.ChipShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            leading?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (badgeCount != null && badgeCount > 0) {
                Text(
                    text = badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 40.dp,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .clip(CircleShape)
            .background(glassTint(0.9f))
            .border(BorderStroke(1.dp, glassRimBrush()), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.38f),
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * iOS-style checkbox: a rounded square that fills with the accent and pops a
 * check mark in with a spring.
 */
@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (!LocalLiquidGlass.current) {
        androidx.compose.material3.Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
        return
    }

    val reduceMotion = LocalReduceMotion.current
    val shape = RoundedCornerShape(7.dp)
    val fill by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassCheckboxFill",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassCheckboxBorder",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.5f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "glassCheckboxScale",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(120),
        label = "glassCheckboxAlpha",
    )

    val toggleModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(toggleModifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(shape)
                .background(fill)
                .border(BorderStroke(1.5.dp, borderColor), shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                        alpha = checkAlpha
                    },
            )
        }
    }
}

/**
 * iOS-style radio button: a thin ring with a spring-loaded dot.
 */
@Composable
fun GlassRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (!LocalLiquidGlass.current) {
        androidx.compose.material3.RadioButton(
            selected = selected,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        )
        return
    }

    val reduceMotion = LocalReduceMotion.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassRadioBorder",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "glassRadioDot",
    )

    val selectModifier = if (onClick != null) {
        Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(selectModifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .border(BorderStroke(1.5.dp, borderColor), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .graphicsLayer {
                        scaleX = dotScale
                        scaleY = dotScale
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

/**
 * iOS-style switch. The 48dp touch target is kept even though the track is
 * 51×31dp.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (!LocalLiquidGlass.current) {
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
        return
    }

    val reduceMotion = LocalReduceMotion.current
    val track by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            if (isGlassDark()) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.12f)
        },
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassSwitchTrack",
    )
    val thumbOffset by animateFloatAsState(
        targetValue = if (checked) 20f else 0f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "glassSwitchThumb",
    )
    val density = LocalDensity.current

    val toggleModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(toggleModifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 51.dp, height = 31.dp)
                .clip(CircleShape)
                .background(track)
                .border(BorderStroke(1.dp, glassRimBrush()), CircleShape)
                .padding(2.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(with(density) { thumbOffset.dp.toPx() }.roundToInt(), 0) }
                    .size(27.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .heightIn(min = 20.dp)
            .widthIn(min = 20.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(BorderStroke(1.dp, glassRimBrush()), CircleShape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = TextStyle(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 1,
            modifier = if (contentDescription != null) {
                Modifier.semantics { this.contentDescription = contentDescription }
            } else {
                Modifier
            },
        )
    }
}

@Composable
fun GlassDivider(modifier: Modifier = Modifier, startPadding: Dp = 60.dp) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(1.dp)
            .background(
                if (isGlassDark()) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
            ),
    )
}

/**
 * Exact iOS disclosure chevron. Drawn rather than icon-pack dependent so the
 * stroke weight and angle match Apple's.
 */
@Composable
fun GlassChevron(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val stroke = 1.7.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.34f, size.height * 0.24f),
            end = Offset(size.width * 0.66f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.66f, size.height * 0.5f),
            end = Offset(size.width * 0.34f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Small label used above grouped cards, e.g. "Appearance" or "Data".
 */
@Composable
fun GlassSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier.padding(horizontal = 22.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
        ),
    )
}

@Composable
fun GlassScreenPadding(): Modifier = Modifier
    .statusBarsPadding()
    .navigationBarsPadding()
