package tachiyomi.presentation.core.components

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Space reserved by the floating navigation dock that lives above the screen
 * Scaffolds. Screens add it to their content padding so lists can scroll clear
 * of the dock without knowing which navigation layout is in use.
 */
data class NavigationDockInsets(
    val start: Dp = 0.dp,
    val bottom: Dp = 0.dp,
)

val LocalNavigationDockInsets = staticCompositionLocalOf { NavigationDockInsets() }
