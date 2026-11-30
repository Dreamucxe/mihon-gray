package eu.kanade.presentation.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * When true the app renders the upstream Mihon layout, navigation, and palette
 * instead of the Gray redesign.
 */
val LocalClassicDesign = staticCompositionLocalOf { false }

/**
 * When true decorative motion is removed or shortened while the redesign stays
 * enabled.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }
