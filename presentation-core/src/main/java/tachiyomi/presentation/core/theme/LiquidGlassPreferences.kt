package tachiyomi.presentation.core.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * When true the app paints the Liquid Glass visual layer: real backdrop
 * refraction on bars, dock, and sheets, plus translucent grouped surfaces.
 *
 * Lives in presentation-core so shared scaffolds can become transparent without
 * depending on the app module.
 */
val LocalLiquidGlass = staticCompositionLocalOf { false }

/**
 * When true decorative motion is removed or shortened. Mirrors the app-level
 * preference so presentation-core controls animate consistently.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }
