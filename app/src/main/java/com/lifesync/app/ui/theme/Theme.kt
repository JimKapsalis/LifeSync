package com.lifesync.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PulseDayAccentColors(
    val savings: Color,
    val fasting: Color,
    val hydration: Color,
    val weight: Color,
    val noteCream: Color,
    val noteSage: Color,
    val noteTerracotta: Color,
    val noteSky: Color,
    val noteOchre: Color
) {
    fun noteTint(key: String): Color = when (key) {
        "sage" -> noteSage
        "terracotta" -> noteTerracotta
        "sky" -> noteSky
        "ochre" -> noteOchre
        else -> noteCream
    }
}

val LocalPulseDayAccents = staticCompositionLocalOf {
    PulseDayAccentColors(
        savings = SavingsGreenLight,
        fasting = FastingAmberLight,
        hydration = HydrationBlueLight,
        weight = WeightPlumLight,
        noteCream = NoteCreamLight,
        noteSage = NoteSageLight,
        noteTerracotta = NoteTerracottaLight,
        noteSky = NoteSkyLight,
        noteOchre = NoteOchreLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimaryLight,
    onPrimary = OnForestPrimaryLight,
    primaryContainer = ForestContainerLight,
    onPrimaryContainer = OnForestContainerLight,
    secondary = TerracottaSecondaryLight,
    onSecondary = OnTerracottaSecondaryLight,
    secondaryContainer = TerracottaContainerLight,
    onSecondaryContainer = OnTerracottaContainerLight,
    tertiary = CobaltTertiaryLight,
    onTertiary = OnCobaltTertiaryLight,
    tertiaryContainer = CobaltContainerLight,
    onTertiaryContainer = OnCobaltTertiaryContainerLight,
    background = AlabasterBackgroundLight,
    onBackground = CharcoalOnBackgroundLight,
    surface = WarmSurfaceLight,
    onSurface = CharcoalOnBackgroundLight,
    surfaceVariant = WarmSurfaceVariantLight,
    onSurfaceVariant = MutedOnSurfaceVariantLight,
    surfaceContainerLowest = WarmSurfaceLight,
    surfaceContainerLow = AlabasterBackgroundLight,
    surfaceContainer = WarmSurfaceLight,
    surfaceContainerHigh = WarmSurfaceVariantLight,
    outline = SandOutlineLight,
    outlineVariant = SandOutlineVariantLight,
    error = CrimsonErrorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestPrimaryDark,
    onPrimary = OnForestPrimaryDark,
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = OnForestContainerDark,
    secondary = TerracottaSecondaryDark,
    onSecondary = OnTerracottaSecondaryDark,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = OnTerracottaContainerDark,
    tertiary = CobaltTertiaryDark,
    onTertiary = OnCobaltTertiaryDark,
    tertiaryContainer = CobaltContainerDark,
    onTertiaryContainer = OnCobaltContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = LinenOnBackgroundDark,
    surface = DeepMossSurfaceDark,
    onSurface = LinenOnBackgroundDark,
    surfaceVariant = DeepMossSurfaceVariantDark,
    onSurfaceVariant = SageOnSurfaceVariantDark,
    surfaceContainerLowest = ObsidianBackgroundDark,
    surfaceContainerLow = DeepMossSurfaceDark,
    surfaceContainer = DeepMossSurfaceDark,
    surfaceContainerHigh = DeepMossSurfaceVariantDark,
    outline = PineOutlineDark,
    outlineVariant = PineOutlineVariantDark,
    error = CoralErrorDark
)

private val LightAccents = PulseDayAccentColors(
    savings = SavingsGreenLight,
    fasting = FastingAmberLight,
    hydration = HydrationBlueLight,
    weight = WeightPlumLight,
    noteCream = NoteCreamLight,
    noteSage = NoteSageLight,
    noteTerracotta = NoteTerracottaLight,
    noteSky = NoteSkyLight,
    noteOchre = NoteOchreLight
)

private val DarkAccents = PulseDayAccentColors(
    savings = SavingsGreenDark,
    fasting = FastingAmberDark,
    hydration = HydrationBlueDark,
    weight = WeightPlumDark,
    noteCream = NoteCreamDark,
    noteSage = NoteSageDark,
    noteTerracotta = NoteTerracottaDark,
    noteSky = NoteSkyDark,
    noteOchre = NoteOchreDark
)

val PulseDayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PulseDayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val accents = if (darkTheme) DarkAccents else LightAccents

    CompositionLocalProvider(LocalPulseDayAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PulseDayTypography,
            shapes = PulseDayShapes,
            content = content
        )
    }
}
