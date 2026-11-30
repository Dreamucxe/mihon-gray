package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for the Mihon Gray fork.
 *
 * Graphite neutrals with a sage accent, generated around the fork's grey brand
 * instead of the upstream blue.
 *
 * Key colors:
 * Primary #B8D4B0 (sage)
 * Secondary #C2C9BD (warm grey)
 * Tertiary #E8C57A (sand)
 * Neutral #101310 (graphite)
 */
internal object TachiyomiColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFFB8D4B0),
        onPrimary = Color(0xFF17351C),
        primaryContainer = Color(0xFF2D4E33),
        onPrimaryContainer = Color(0xFFD4EFCB),
        inversePrimary = Color(0xFF4A6B4E),
        secondary = Color(0xFFC2C9BD), // Unread badge
        onSecondary = Color(0xFF2C332B), // Unread badge text
        secondaryContainer = Color(0xFF3A4239), // Dock selection pill
        onSecondaryContainer = Color(0xFFDEE5DA), // Dock selection icon
        tertiary = Color(0xFFE8C57A), // Downloaded badge
        onTertiary = Color(0xFF3F2E00), // Downloaded badge text
        tertiaryContainer = Color(0xFF594400),
        onTertiaryContainer = Color(0xFFFFE08F),
        background = Color(0xFF101310),
        onBackground = Color(0xFFE1E4DC),
        surface = Color(0xFF101310),
        onSurface = Color(0xFFE1E4DC),
        surfaceVariant = Color(0xFF414941),
        onSurfaceVariant = Color(0xFFC1C9BF),
        surfaceTint = Color(0xFFB8D4B0),
        inverseSurface = Color(0xFFE1E4DC),
        inverseOnSurface = Color(0xFF2E322D),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF8B9389),
        outlineVariant = Color(0xFF414941),
        surfaceContainerLowest = Color(0xFF0B0E0B),
        surfaceContainerLow = Color(0xFF181C18),
        surfaceContainer = Color(0xFF1C201C),
        surfaceContainerHigh = Color(0xFF262B26),
        surfaceContainerHighest = Color(0xFF313631),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF3F6B45),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC0EDBF),
        onPrimaryContainer = Color(0xFF00210A),
        inversePrimary = Color(0xFFB8D4B0),
        secondary = Color(0xFF52634F), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFD5E8CF), // Dock selection pill
        onSecondaryContainer = Color(0xFF101F0F), // Dock selection icon
        tertiary = Color(0xFF755B00), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFFFE08F),
        onTertiaryContainer = Color(0xFF241A00),
        background = Color(0xFFF8FAF3),
        onBackground = Color(0xFF191D18),
        surface = Color(0xFFF8FAF3),
        onSurface = Color(0xFF191D18),
        surfaceVariant = Color(0xFFDEE5DA),
        onSurfaceVariant = Color(0xFF424940),
        surfaceTint = Color(0xFF3F6B45),
        inverseSurface = Color(0xFF2E322D),
        inverseOnSurface = Color(0xFFEFF2EA),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF72796F),
        outlineVariant = Color(0xFFC2C9BD),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F5EC),
        surfaceContainer = Color(0xFFECEFE6),
        surfaceContainerHigh = Color(0xFFE6E9E1),
        surfaceContainerHighest = Color(0xFFE0E4DB),
    )
}
