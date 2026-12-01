package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.Shadow
import eu.kanade.presentation.components.pressScale
import eu.kanade.presentation.theme.LocalReduceMotion
import eu.kanade.presentation.theme.glass.GlassRefraction
import eu.kanade.presentation.theme.glass.GlassSurface
import eu.kanade.presentation.theme.glass.GlassTokens
import eu.kanade.presentation.theme.glass.LocalGlassBackdrop
import eu.kanade.presentation.theme.glass.glassTint
import eu.kanade.presentation.theme.glass.isGlassDark
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.theme.LocalLiquidGlass
import kotlin.math.abs
import kotlin.math.roundToInt

private val DockHeight = 68.dp
private val LensSize = 58.dp
private val RailWidth = 86.dp
private val RailItemHeight = 60.dp

/**
 * Floating navigation for the top-level destinations.
 *
 * Phones get a glass pill with a draggable lens: the lens follows the finger,
 * stretches with velocity, springs onto the nearest tab, and switches the tab
 * live with a haptic tick. Tablets get the same treatment on a vertical rail.
 */
@Composable
fun FloatingNavigationDock(
    tabs: List<TopLevelRoute>,
    selectedTab: NavKey,
    onSelect: (TopLevelRoute) -> Unit,
    visible: Boolean,
    tablet: Boolean,
    badge: @Composable (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    val enter = if (reduceMotion) {
        EnterTransition.None
    } else if (tablet) {
        slideInHorizontally(initialOffsetX = { -it }) + fadeIn()
    } else {
        slideInVertically(initialOffsetY = { it }) + fadeIn()
    }
    val exit = if (reduceMotion) {
        ExitTransition.None
    } else if (tablet) {
        slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
    } else {
        slideOutVertically(targetOffsetY = { it }) + fadeOut()
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter,
        exit = exit,
    ) {
        if (tablet) {
            DockRail(
                tabs = tabs,
                selectedTab = selectedTab,
                onSelect = onSelect,
                badge = badge,
                backdrop = backdrop,
            )
        } else {
            DockBar(
                tabs = tabs,
                selectedTab = selectedTab,
                onSelect = onSelect,
                badge = badge,
                backdrop = backdrop,
            )
        }
    }
}

@Composable
private fun DockBar(
    tabs: List<TopLevelRoute>,
    selectedTab: NavKey,
    onSelect: (TopLevelRoute) -> Unit,
    badge: @Composable (TopLevelRoute) -> Unit,
    backdrop: Backdrop?,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    var dockWidthPx by remember { mutableIntStateOf(0) }
    val contentWidthPx = (dockWidthPx - with(density) { 10.dp.toPx() }).coerceAtLeast(0f)
    val slotWidthPx = if (tabs.isEmpty()) 0f else contentWidthPx / tabs.size
    val lensSizePx = with(density) { LensSize.toPx() }
    val maxLensOffset = (contentWidthPx - lensSizePx).coerceAtLeast(0f)
    val lensOffset = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableIntStateOf(selectedIndex) }
    var stretch by remember { mutableFloatStateOf(0f) }

    fun targetOffset(index: Int): Float {
        if (slotWidthPx <= 0f) return 0f
        return (slotWidthPx * index + (slotWidthPx - lensSizePx) / 2f).coerceIn(0f, maxLensOffset)
    }

    LaunchedEffect(selectedIndex, slotWidthPx, dragging) {
        if (dragging || slotWidthPx <= 0f) return@LaunchedEffect
        dragIndex = selectedIndex
        val target = targetOffset(selectedIndex)
        if (reduceMotion) {
            lensOffset.snapTo(target)
        } else {
            lensOffset.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    val glassBackdrop = backdrop ?: LocalGlassBackdrop.current
    val dark = isGlassDark()

    GlassSurface(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .onSizeChanged { dockWidthPx = it.width },
        shape = RoundedCornerShape(34.dp),
        tint = glassTint(),
        refraction = GlassRefraction.Strong,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DockHeight)
                .padding(5.dp)
                .pointerInput(tabs.size, slotWidthPx) {
                    if (slotWidthPx <= 0f) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            dragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val raw = (offset.x - lensSizePx / 2f).coerceIn(0f, maxLensOffset)
                            scope.launch { lensOffset.snapTo(raw) }
                            val index = ((raw + lensSizePx / 2f) / slotWidthPx)
                                .toInt()
                                .coerceIn(0, tabs.lastIndex)
                            if (index != dragIndex) {
                                dragIndex = index
                                onSelect(tabs[index])
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val raw = (lensOffset.value + dragAmount).coerceIn(0f, maxLensOffset)
                            scope.launch { lensOffset.snapTo(raw) }
                            stretch = (abs(dragAmount) / slotWidthPx).coerceIn(0f, 0.24f)
                            val index = ((raw + lensSizePx / 2f) / slotWidthPx)
                                .toInt()
                                .coerceIn(0, tabs.lastIndex)
                            if (index != dragIndex) {
                                dragIndex = index
                                onSelect(tabs[index])
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            dragging = false
                            stretch = 0f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch {
                                lensOffset.animateTo(
                                    targetValue = targetOffset(dragIndex),
                                    animationSpec = spring(
                                        dampingRatio = 0.58f,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        },
                        onDragCancel = {
                            dragging = false
                            stretch = 0f
                            scope.launch {
                                lensOffset.animateTo(
                                    targetValue = targetOffset(selectedIndex),
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        },
                    )
                },
        ) {
            if (glassBackdrop != null && LocalLiquidGlass.current) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(lensOffset.value.roundToInt(), 0) }
                        .size(LensSize)
                        .graphicsLayer {
                            val s = 1f + stretch
                            scaleX = s
                            scaleY = 2f - s
                        }
                        .drawBackdrop(
                            backdrop = glassBackdrop,
                            shape = { CircleShape },
                            effects = {
                                blur(14.dp.toPx())
                                vibrancy()
                                lens(
                                    refractionHeight = 22.dp.toPx(),
                                    refractionAmount = 18.dp.toPx(),
                                    chromaticAberration = true,
                                )
                            },
                            highlight = {
                                Highlight(
                                    width = 1.dp,
                                    alpha = 0.9f,
                                    style = HighlightStyle.Default,
                                )
                            },
                            shadow = {
                                Shadow(
                                    radius = 14.dp,
                                    color = Color.Black.copy(alpha = if (dark) 0.5f else 0.2f),
                                )
                            },
                            onDrawSurface = {
                                drawRect(
                                    Color.White.copy(alpha = if (dark) 0.10f else 0.34f),
                                )
                            },
                        )
                        .clip(CircleShape),
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    DockItem(
                        tab = tab,
                        selected = index == selectedIndex,
                        onClick = { onSelect(tab) },
                        badge = badge,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DockItem(
    tab: TopLevelRoute,
    selected: Boolean,
    onClick: () -> Unit,
    badge: @Composable (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = tab.options(selected)
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "dockIconScale",
    )
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
    }

    Box(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.9f)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box {
            Icon(
                painter = options.icon,
                contentDescription = options.title,
                tint = contentColor,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-6).dp),
            ) {
                badge(tab)
            }
        }
    }
}

@Composable
private fun DockRail(
    tabs: List<TopLevelRoute>,
    selectedTab: NavKey,
    onSelect: (TopLevelRoute) -> Unit,
    badge: @Composable (TopLevelRoute) -> Unit,
    backdrop: Backdrop?,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    var railHeightPx by remember { mutableIntStateOf(0) }
    val slotHeightPx = if (tabs.isEmpty()) 0f else railHeightPx.toFloat() / tabs.size
    val lensSizePx = with(density) { LensSize.toPx() }
    val maxLensOffset = (railHeightPx - lensSizePx).coerceAtLeast(0f)
    val lensOffset = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableIntStateOf(selectedIndex) }
    var stretch by remember { mutableFloatStateOf(0f) }

    fun targetOffset(index: Int): Float {
        if (slotHeightPx <= 0f) return 0f
        return (slotHeightPx * index + (slotHeightPx - lensSizePx) / 2f).coerceIn(0f, maxLensOffset)
    }

    LaunchedEffect(selectedIndex, slotHeightPx, dragging) {
        if (dragging || slotHeightPx <= 0f) return@LaunchedEffect
        dragIndex = selectedIndex
        val target = targetOffset(selectedIndex)
        if (reduceMotion) {
            lensOffset.snapTo(target)
        } else {
            lensOffset.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    val glassBackdrop = backdrop ?: LocalGlassBackdrop.current
    val dark = isGlassDark()

    GlassSurface(
        modifier = Modifier
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            .width(RailWidth),
        shape = RoundedCornerShape(34.dp),
        tint = glassTint(),
        refraction = GlassRefraction.Strong,
    ) {
        Box(
            modifier = Modifier
                .width(RailWidth)
                .height(RailItemHeight * tabs.size + 10.dp)
                .padding(5.dp)
                .onSizeChanged { railHeightPx = it.height }
                .pointerInput(tabs.size, slotHeightPx) {
                    if (slotHeightPx <= 0f) return@pointerInput
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            dragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val raw = (offset.y - lensSizePx / 2f).coerceIn(0f, maxLensOffset)
                            scope.launch { lensOffset.snapTo(raw) }
                            val index = ((raw + lensSizePx / 2f) / slotHeightPx)
                                .toInt()
                                .coerceIn(0, tabs.lastIndex)
                            if (index != dragIndex) {
                                dragIndex = index
                                onSelect(tabs[index])
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val raw = (lensOffset.value + dragAmount).coerceIn(0f, maxLensOffset)
                            scope.launch { lensOffset.snapTo(raw) }
                            stretch = (abs(dragAmount) / slotHeightPx).coerceIn(0f, 0.24f)
                            val index = ((raw + lensSizePx / 2f) / slotHeightPx)
                                .toInt()
                                .coerceIn(0, tabs.lastIndex)
                            if (index != dragIndex) {
                                dragIndex = index
                                onSelect(tabs[index])
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            dragging = false
                            stretch = 0f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch {
                                lensOffset.animateTo(
                                    targetValue = targetOffset(dragIndex),
                                    animationSpec = spring(
                                        dampingRatio = 0.58f,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        },
                        onDragCancel = {
                            dragging = false
                            stretch = 0f
                            scope.launch {
                                lensOffset.animateTo(
                                    targetValue = targetOffset(selectedIndex),
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        },
                    )
                },
        ) {
            if (glassBackdrop != null && LocalLiquidGlass.current) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(0, lensOffset.value.roundToInt()) }
                        .size(LensSize)
                        .graphicsLayer {
                            val s = 1f + stretch
                            scaleX = 2f - s
                            scaleY = s
                        }
                        .drawBackdrop(
                            backdrop = glassBackdrop,
                            shape = { CircleShape },
                            effects = {
                                blur(14.dp.toPx())
                                vibrancy()
                                lens(
                                    refractionHeight = 22.dp.toPx(),
                                    refractionAmount = 18.dp.toPx(),
                                    chromaticAberration = true,
                                )
                            },
                            highlight = {
                                Highlight(
                                    width = 1.dp,
                                    alpha = 0.9f,
                                    style = HighlightStyle.Default,
                                )
                            },
                            shadow = {
                                Shadow(
                                    radius = 14.dp,
                                    color = Color.Black.copy(alpha = if (dark) 0.5f else 0.2f),
                                )
                            },
                            onDrawSurface = {
                                drawRect(
                                    Color.White.copy(alpha = if (dark) 0.10f else 0.34f),
                                )
                            },
                        )
                        .clip(CircleShape),
                )
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                tabs.forEachIndexed { index, tab ->
                    RailItem(
                        tab = tab,
                        selected = index == selectedIndex,
                        onClick = { onSelect(tab) },
                        badge = badge,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun RailItem(
    tab: TopLevelRoute,
    selected: Boolean,
    onClick: () -> Unit,
    badge: @Composable (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = tab.options(selected)
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "railIconScale",
    )
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
    }

    Box(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.9f)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box {
            Icon(
                painter = options.icon,
                contentDescription = options.title,
                tint = contentColor,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-6).dp),
            ) {
                badge(tab)
            }
        }
    }
}
