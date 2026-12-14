package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.ResolvedGraphicsTier

private val NoirDarkColorScheme = darkColorScheme(
    primary = NoirAmber,
    onPrimary = NoirNight,
    primaryContainer = NoirAmberDim,
    onPrimaryContainer = NoirIvory,
    secondary = NoirEmerald,
    onSecondary = NoirNight,
    secondaryContainer = NoirEmeraldDark,
    onSecondaryContainer = NoirEmerald,
    tertiary = NoirAmberBright,
    onTertiary = NoirNight,
    background = NoirNight,
    onBackground = NoirIvory,
    surface = NoirSurface,
    onSurface = NoirIvory,
    surfaceVariant = NoirCard,
    onSurfaceVariant = NoirMuted,
    surfaceContainer = NoirCard,
    surfaceContainerHigh = NoirCardElevated,
    outline = NoirBorder,
    error = NoirCrimson,
    onError = Color.White,
    errorContainer = NoirCrimsonDark,
    onErrorContainer = Color(0xFFFFC5C8)
)

private val NoirLightColorScheme = lightColorScheme(
    primary = DossierAmber,
    onPrimary = Color.White,
    primaryContainer = DossierAmberContainer,
    onPrimaryContainer = DossierInk,
    secondary = DossierEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8EFEA),
    onSecondaryContainer = DossierInk,
    tertiary = DossierAmber,
    onTertiary = Color.White,
    background = DossierParchment,
    onBackground = DossierInk,
    surface = DossierPaper,
    onSurface = DossierInk,
    surfaceVariant = DossierCard,
    onSurfaceVariant = DossierInkMuted,
    surfaceContainer = DossierPaper,
    surfaceContainerHigh = DossierCard,
    outline = DossierBorder,
    error = DossierCrimson,
    onError = Color.White,
    errorContainer = Color(0xFFFFD9DC),
    onErrorContainer = Color(0xFF6B0F17)
)

val CaseCrackerShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

data class NoirVisualConfig(
    val isDarkNoir: Boolean = true,
    val reduceEffects: Boolean = false,
    val tier: ResolvedGraphicsTier = ResolvedGraphicsTier.NORMAL,
    val vfxPaused: Boolean = false
) {
    /** Low: no particles or background animation at all */
    val allowAnimations: Boolean
        get() = tier != ResolvedGraphicsTier.LOW && !reduceEffects

    /** Medium and Low use flat colors instead of paper/film textures */
    val useTextures: Boolean
        get() = !reduceEffects && (tier == ResolvedGraphicsTier.HIGH || tier == ResolvedGraphicsTier.NORMAL)

    /** Medium+: stamp slam, correct/wrong flash, coin counter, slow static drift */
    val allowImportantEffects: Boolean
        get() = allowAnimations

    /** Normal+: coin fly, timer pulse, simple confetti (20), Home light rain & fog */
    val allowParticles: Boolean
        get() = !vfxPaused && !reduceEffects && (tier == ResolvedGraphicsTier.NORMAL || tier == ResolvedGraphicsTier.HIGH)

    val confettiCount: Int
        get() = when {
            !allowParticles -> 0
            tier == ResolvedGraphicsTier.HIGH -> 40
            tier == ResolvedGraphicsTier.NORMAL -> 20
            else -> 0
        }

    val homeRainCount: Int
        get() = when {
            !allowParticles -> 0
            tier == ResolvedGraphicsTier.HIGH -> 30
            tier == ResolvedGraphicsTier.NORMAL -> 15
            else -> 0
        }

    val allowHomeFog: Boolean
        get() = !vfxPaused && !reduceEffects && (tier == ResolvedGraphicsTier.NORMAL || tier == ResolvedGraphicsTier.HIGH)

    /** High: lightning, spotlight beams, glow, shimmer loops, sparkles, dust puff */
    val allowHighVfx: Boolean
        get() = !vfxPaused && !reduceEffects && tier == ResolvedGraphicsTier.HIGH

    val transitionDurationMs: Int
        get() = when {
            tier == ResolvedGraphicsTier.LOW || reduceEffects -> 120
            tier == ResolvedGraphicsTier.MEDIUM -> 200
            else -> 280
        }
}

val LocalNoirVisualConfig = staticCompositionLocalOf { NoirVisualConfig() }

@Composable
fun CaseCrackerTheme(
    darkTheme: Boolean = true,
    reduceEffects: Boolean = false,
    tier: ResolvedGraphicsTier = ResolvedGraphicsTier.NORMAL,
    vfxPaused: Boolean = false,
    languageCode: String = "en",
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NoirDarkColorScheme else NoirLightColorScheme
    val strings = noirStringsFor(languageCode)
    CompositionLocalProvider(
        LocalNoirVisualConfig provides NoirVisualConfig(
            isDarkNoir = darkTheme,
            reduceEffects = reduceEffects,
            tier = tier,
            vfxPaused = vfxPaused
        ),
        LocalNoirStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CaseCrackerTypography,
            shapes = CaseCrackerShapes,
            content = content
        )
    }
}
