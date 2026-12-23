package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.i18n.stringsFor

private val AthlonDarkScheme = darkColorScheme(
    primary = BlazeOrange,
    onPrimary = Color.White,
    primaryContainer = BlazeOrangeSoftDark,
    onPrimaryContainer = Color(0xFFFFB596),
    secondary = AlpineTealLight,
    onSecondary = Color(0xFF00201F),
    secondaryContainer = AlpineTealContainerDark,
    onSecondaryContainer = AlpineTealLight,
    tertiary = CobaltPulseLight,
    onTertiary = Color(0xFF091B3A),
    tertiaryContainer = CobaltContainerDark,
    onTertiaryContainer = CobaltPulseLight,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceElevated,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Color(0xFF283040),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = CrimsonLight,
    onError = Color(0xFF2D0606)
)

private val AthlonLightScheme = lightColorScheme(
    primary = BlazeOrange,
    onPrimary = Color.White,
    primaryContainer = BlazeOrangeSoft,
    onPrimaryContainer = Color(0xFF6B1E00),
    secondary = AlpineTeal,
    onSecondary = Color.White,
    secondaryContainer = AlpineTealContainer,
    onSecondaryContainer = Color(0xFF063D3B),
    tertiary = CobaltPulse,
    onTertiary = Color.White,
    tertiaryContainer = CobaltContainer,
    onTertiaryContainer = Color(0xFF0E2C73),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFE2E6EC),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = CrimsonAlert,
    onError = Color.White
)

private val AthlonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AthlonTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (darkTheme) AthlonDarkScheme else AthlonLightScheme
    val layoutDirection = if (language.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildAthlonTypography(language.isArabic)
    val strings = stringsFor(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAthlonStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AthlonShapes,
            content = content
        )
    }
}

// Keep template preview function name compiling cleanly
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    AthlonTheme(
        themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
        content = content
    )
}
