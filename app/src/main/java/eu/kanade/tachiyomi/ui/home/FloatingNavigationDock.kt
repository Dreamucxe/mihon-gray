package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import eu.kanade.presentation.components.pressScale
import eu.kanade.presentation.theme.LocalReduceMotion

/**
 * Floating navigation for the top-level destinations.
 *
 * Phones get a bottom pill that expands the selected destination into a labelled
 * chip; tablets get a compact floating rail with a label under every icon.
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
            )
        } else {
            DockBar(
                tabs = tabs,
                selectedTab = selectedTab,
                onSelect = onSelect,
                badge = badge,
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
) {
    Surface(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                DockItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onSelect(tab) },
                    badge = badge,
                )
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
) {
    val options = tab.options(selected)
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = if (reduceMotion) snap() else spring(),
        label = "dockItemContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (reduceMotion) snap() else spring(),
        label = "dockItemContent",
    )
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
        label = "dockIconScale",
    )

    Row(
        modifier = Modifier
            .pressScale(interactionSource, pressedScale = 0.9f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            )
            .background(containerColor)
            .padding(
                horizontal = if (selected) 14.dp else 11.dp,
                vertical = 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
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
        AnimatedVisibility(
            visible = selected,
            enter = if (reduceMotion) {
                EnterTransition.None
            } else {
                expandHorizontally(expandFrom = Alignment.Start) + fadeIn()
            },
            exit = if (reduceMotion) {
                ExitTransition.None
            } else {
                shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
            },
        ) {
            Text(
                text = options.title,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .widthIn(max = 96.dp),
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DockRail(
    tabs: List<TopLevelRoute>,
    selectedTab: NavKey,
    onSelect: (TopLevelRoute) -> Unit,
    badge: @Composable (TopLevelRoute) -> Unit,
) {
    Surface(
        modifier = Modifier
            .padding(start = 12.dp)
            .width(88.dp),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEach { tab ->
                RailItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onSelect(tab) },
                    badge = badge,
                )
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
) {
    val options = tab.options(selected)
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = if (reduceMotion) snap() else spring(),
        label = "railItemContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (reduceMotion) snap() else spring(),
        label = "railItemContent",
    )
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.92f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            )
            .background(containerColor)
            .padding(horizontal = 4.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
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
        Spacer(modifier = Modifier.size(4.dp))
        Text(
            text = options.title,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
