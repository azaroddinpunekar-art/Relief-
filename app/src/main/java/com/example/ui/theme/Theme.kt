package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import com.example.data.preferences.ThemeMode

data class ReliefExtendedColors(
    val quranAccent: Color,
    val quranContainer: Color,
    val gitaAccent: Color,
    val gitaContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val cardElevated: Color
)

val LocalReliefColors = staticCompositionLocalOf {
    ReliefExtendedColors(
        quranAccent = QuranEmerald,
        quranContainer = QuranEmeraldBg,
        gitaAccent = GitaSaffron,
        gitaContainer = GitaSaffronBg,
        goldAccent = BurnishedGold,
        goldContainer = GoldWashContainer,
        cardElevated = WarmElevatedCard
    )
}

private val ReliefLightColorScheme = lightColorScheme(
    primary = DeepIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftIndigoContainer,
    onPrimaryContainer = DeepIndigoPrimary,
    secondary = QuranEmerald,
    onSecondary = Color.White,
    secondaryContainer = QuranEmeraldBg,
    onSecondaryContainer = QuranEmerald,
    tertiary = BurnishedGold,
    onTertiary = Color.White,
    tertiaryContainer = GoldWashContainer,
    onTertiaryContainer = Color(0xFF4D3803),
    background = WarmParchmentBg,
    onBackground = InkPrimary,
    surface = WarmLinenSurface,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFEBE2D2),
    onSurfaceVariant = InkSecondary,
    outline = WarmOutline
)

private val ReliefDarkColorScheme = darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = DarkSanctuaryBg,
    primaryContainer = DarkIndigoContainer,
    onPrimaryContainer = DarkMoonlightInk,
    secondary = DarkQuranEmerald,
    onSecondary = Color(0xFF0A261D),
    secondaryContainer = DarkQuranEmeraldBg,
    onSecondaryContainer = DarkQuranEmerald,
    tertiary = DarkGoldAccent,
    onTertiary = Color(0xFF2B2106),
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = DarkGoldAccent,
    background = DarkSanctuaryBg,
    onBackground = DarkMoonlightInk,
    surface = DarkSurface,
    onSurface = DarkMoonlightInk,
    surfaceVariant = DarkElevatedCard,
    onSurfaceVariant = DarkMutedInk,
    outline = DarkOutline
)

private val ReliefShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ReliefTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: Float = 1.05f,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) ReliefDarkColorScheme else ReliefLightColorScheme
    val extendedColors = if (useDark) {
        ReliefExtendedColors(
            quranAccent = DarkQuranEmerald,
            quranContainer = DarkQuranEmeraldBg,
            gitaAccent = DarkGitaSaffron,
            gitaContainer = DarkGitaSaffronBg,
            goldAccent = DarkGoldAccent,
            goldContainer = DarkGoldContainer,
            cardElevated = DarkElevatedCard
        )
    } else {
        ReliefExtendedColors(
            quranAccent = QuranEmerald,
            quranContainer = QuranEmeraldBg,
            gitaAccent = GitaSaffron,
            gitaContainer = GitaSaffronBg,
            goldAccent = BurnishedGold,
            goldContainer = GoldWashContainer,
            cardElevated = WarmElevatedCard
        )
    }

    CompositionLocalProvider(LocalReliefColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildReliefTypography(fontScale),
            shapes = ReliefShapes,
            content = content
        )
    }
}
