package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Liquid Glass palette: near-black graphite with an electric blue accent, a
 * violet secondary, and a mint tertiary. The translucent surfaces are painted
 * by the glass layer rather than by Material, so the containers stay dark and
 * quiet.
 */
internal object GrayGlassColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFF6AA9FF),
        onPrimary = Color(0xFF001B3D),
        primaryContainer = Color(0xFF123A66),
        onPrimaryContainer = Color(0xFFD6E7FF),
        inversePrimary = Color(0xFF9CC7FF),
        secondary = Color(0xFFA9C7FF),
        onSecondary = Color(0xFF0A2540),
        secondaryContainer = Color(0xFF1B2B3F),
        onSecondaryContainer = Color(0xFFDCE7F8),
        tertiary = Color(0xFF7FE0D0),
        onTertiary = Color(0xFF003731),
        tertiaryContainer = Color(0xFF0E4F47),
        onTertiaryContainer = Color(0xFFB8F5EA),
        background = Color(0xFF05060A),
        onBackground = Color(0xFFF4F5FA),
        surface = Color(0xFF05060A),
        onSurface = Color(0xFFF4F5FA),
        surfaceVariant = Color(0xFF2A3040),
        onSurfaceVariant = Color(0xFF9A9FB2),
        surfaceTint = Color(0xFF6AA9FF),
        inverseSurface = Color(0xFFF4F5FA),
        inverseOnSurface = Color(0xFF10131C),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF6E7484),
        outlineVariant = Color(0xFF2A3040),
        surfaceContainerLowest = Color(0xFF030409),
        surfaceContainerLow = Color(0xFF0B0D14),
        surfaceContainer = Color(0xFF10131C),
        surfaceContainerHigh = Color(0xFF171B26),
        surfaceContainerHighest = Color(0xFF1E2330),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF0A6CFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD7E7FF),
        onPrimaryContainer = Color(0xFF001B3D),
        inversePrimary = Color(0xFF6AA9FF),
        secondary = Color(0xFF3D5F91),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDCE7F8),
        onSecondaryContainer = Color(0xFF0A2540),
        tertiary = Color(0xFF00695F),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFB8F5EA),
        onTertiaryContainer = Color(0xFF003731),
        background = Color(0xFFEEF0F6),
        onBackground = Color(0xFF0B0B10),
        surface = Color(0xFFEEF0F6),
        onSurface = Color(0xFF0B0B10),
        surfaceVariant = Color(0xFFD9DDE7),
        onSurfaceVariant = Color(0xFF5D6070),
        surfaceTint = Color(0xFF0A6CFF),
        inverseSurface = Color(0xFF10131C),
        inverseOnSurface = Color(0xFFF4F5FA),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF8A90A0),
        outlineVariant = Color(0xFFD9DDE7),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F8FC),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFF1F3F9),
        surfaceContainerHighest = Color(0xFFE7EAF2),
    )
}
