package com.golnaz.fridgelist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

// --- Thyme green palette (Material You seed: #1B6B45) ---

private val md_primary            = Color(0xFF1B6B45)
private val md_onPrimary          = Color(0xFFFFFFFF)
private val md_primaryContainer   = Color(0xFFA7F2C5)
private val md_onPrimaryContainer = Color(0xFF002112)

private val md_secondary            = Color(0xFF4C6356)
private val md_onSecondary          = Color(0xFFFFFFFF)
private val md_secondaryContainer   = Color(0xFFCEE9D8)
private val md_onSecondaryContainer = Color(0xFF092017)

private val md_tertiary            = Color(0xFF3A6179)
private val md_onTertiary          = Color(0xFFFFFFFF)
private val md_tertiaryContainer   = Color(0xFFBEE5FD)
private val md_onTertiaryContainer = Color(0xFF001F2D)

private val md_error            = Color(0xFFBA1A1A)
private val md_onError          = Color(0xFFFFFFFF)
private val md_errorContainer   = Color(0xFFFFDAD6)
private val md_onErrorContainer = Color(0xFF410002)

private val md_background              = Color(0xFFF4FBF6)
private val md_onBackground            = Color(0xFF191C1A)
private val md_surface                 = Color(0xFFE8F5ED)  // TopAppBar default
private val md_onSurface               = Color(0xFF191C1A)
private val md_surfaceVariant          = Color(0xFFCDE8D6)
private val md_onSurfaceVariant        = Color(0xFF3C4840)
private val md_surfaceContainer        = Color(0xFFD5E8DC)  // NavigationBar default
private val md_surfaceContainerLow     = Color(0xFFE0EFEA)  // ElevatedCard default
private val md_surfaceContainerHigh    = Color(0xFFC8DFCF)
private val md_surfaceContainerLowest  = Color(0xFFEEF8F2)
private val md_surfaceContainerHighest = Color(0xFFBDD7C6)
private val md_outline           = Color(0xFF5E7A69)
private val md_outlineVariant    = Color(0xFFB0CEB9)
private val md_inverseSurface    = Color(0xFF2B3330)
private val md_inverseOnSurface  = Color(0xFFECF3EE)
private val md_inversePrimary    = Color(0xFF8BCEA3)

// Dark variants
private val md_dark_primary            = Color(0xFF8BCEA3)
private val md_dark_onPrimary          = Color(0xFF003920)
private val md_dark_primaryContainer   = Color(0xFF005230)
private val md_dark_onPrimaryContainer = Color(0xFFA7F2C5)

private val md_dark_secondary            = Color(0xFFB2CCBB)
private val md_dark_onSecondary          = Color(0xFF1E352A)
private val md_dark_secondaryContainer   = Color(0xFF354B3F)
private val md_dark_onSecondaryContainer = Color(0xFFCEE9D8)

private val md_dark_tertiary            = Color(0xFFA3CAE2)
private val md_dark_onTertiary          = Color(0xFF043347)
private val md_dark_tertiaryContainer   = Color(0xFF1F4A5F)
private val md_dark_onTertiaryContainer = Color(0xFFBEE5FD)

private val md_dark_error            = Color(0xFFFFB4AB)
private val md_dark_onError          = Color(0xFF690005)
private val md_dark_errorContainer   = Color(0xFF93000A)
private val md_dark_onErrorContainer = Color(0xFFFFDAD6)

private val md_dark_background              = Color(0xFF101410)
private val md_dark_onBackground            = Color(0xFFE1E3DF)
private val md_dark_surface                 = Color(0xFF141A15)  // TopAppBar default dark
private val md_dark_onSurface               = Color(0xFFE1E3DF)
private val md_dark_surfaceVariant          = Color(0xFF2A332B)
private val md_dark_onSurfaceVariant        = Color(0xFFB8C4BB)
private val md_dark_surfaceContainer        = Color(0xFF1C2520)  // NavigationBar default dark
private val md_dark_surfaceContainerLow     = Color(0xFF181F1A)
private val md_dark_surfaceContainerHigh    = Color(0xFF212B23)
private val md_dark_surfaceContainerLowest  = Color(0xFF121A13)
private val md_dark_surfaceContainerHighest = Color(0xFF273029)
private val md_dark_outline           = Color(0xFF7A9480)
private val md_dark_outlineVariant    = Color(0xFF2A332B)
private val md_dark_inverseSurface    = Color(0xFFE1E3DF)
private val md_dark_inverseOnSurface  = Color(0xFF2E312F)
private val md_dark_inversePrimary    = Color(0xFF1B6B45)

private val ThymeLightColors = lightColorScheme(
    primary = md_primary,
    onPrimary = md_onPrimary,
    primaryContainer = md_primaryContainer,
    onPrimaryContainer = md_onPrimaryContainer,
    secondary = md_secondary,
    onSecondary = md_onSecondary,
    secondaryContainer = md_secondaryContainer,
    onSecondaryContainer = md_onSecondaryContainer,
    tertiary = md_tertiary,
    onTertiary = md_onTertiary,
    tertiaryContainer = md_tertiaryContainer,
    onTertiaryContainer = md_onTertiaryContainer,
    error = md_error,
    onError = md_onError,
    errorContainer = md_errorContainer,
    onErrorContainer = md_onErrorContainer,
    background = md_background,
    onBackground = md_onBackground,
    surface = md_surface,
    onSurface = md_onSurface,
    surfaceVariant = md_surfaceVariant,
    onSurfaceVariant = md_onSurfaceVariant,
    surfaceContainer = md_surfaceContainer,
    surfaceContainerLow = md_surfaceContainerLow,
    surfaceContainerHigh = md_surfaceContainerHigh,
    surfaceContainerLowest = md_surfaceContainerLowest,
    surfaceContainerHighest = md_surfaceContainerHighest,
    outline = md_outline,
    outlineVariant = md_outlineVariant,
    inverseSurface = md_inverseSurface,
    inverseOnSurface = md_inverseOnSurface,
    inversePrimary = md_inversePrimary,
)

private val ThymeDarkColors = darkColorScheme(
    primary = md_dark_primary,
    onPrimary = md_dark_onPrimary,
    primaryContainer = md_dark_primaryContainer,
    onPrimaryContainer = md_dark_onPrimaryContainer,
    secondary = md_dark_secondary,
    onSecondary = md_dark_onSecondary,
    secondaryContainer = md_dark_secondaryContainer,
    onSecondaryContainer = md_dark_onSecondaryContainer,
    tertiary = md_dark_tertiary,
    onTertiary = md_dark_onTertiary,
    tertiaryContainer = md_dark_tertiaryContainer,
    onTertiaryContainer = md_dark_onTertiaryContainer,
    error = md_dark_error,
    onError = md_dark_onError,
    errorContainer = md_dark_errorContainer,
    onErrorContainer = md_dark_onErrorContainer,
    background = md_dark_background,
    onBackground = md_dark_onBackground,
    surface = md_dark_surface,
    onSurface = md_dark_onSurface,
    surfaceVariant = md_dark_surfaceVariant,
    onSurfaceVariant = md_dark_onSurfaceVariant,
    surfaceContainer = md_dark_surfaceContainer,
    surfaceContainerLow = md_dark_surfaceContainerLow,
    surfaceContainerHigh = md_dark_surfaceContainerHigh,
    surfaceContainerLowest = md_dark_surfaceContainerLowest,
    surfaceContainerHighest = md_dark_surfaceContainerHighest,
    outline = md_dark_outline,
    outlineVariant = md_dark_outlineVariant,
    inverseSurface = md_dark_inverseSurface,
    inverseOnSurface = md_dark_inverseOnSurface,
    inversePrimary = md_dark_inversePrimary,
)

private val ThymeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val ThymeTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W300, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.W300, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)

@Composable
fun ThymeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) ThymeDarkColors else ThymeLightColors,
        shapes = ThymeShapes,
        typography = ThymeTypography,
        content = content,
    )
}
