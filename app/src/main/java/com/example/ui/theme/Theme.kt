package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

// Figma "Theme" collection mapped onto Material 3 roles.
// Teal is the single brand primary in BOTH modes (v46 flipped navy -> amber between modes).
// Selected style everywhere = primaryContainer fill + 2dp primary border + check icon + onPrimaryContainer text.
private val LightColorScheme = lightColorScheme(
    primary = VitalPalette.Teal700,                 // color/bg/brand
    onPrimary = VitalPalette.White,                 // color/text/on-brand
    primaryContainer = VitalPalette.Teal100,        // color/selected/bg, bg/brand-subtle
    onPrimaryContainer = VitalPalette.Teal800,      // color/selected/text
    inversePrimary = VitalPalette.Teal400,
    secondary = VitalPalette.Slate600,
    onSecondary = VitalPalette.White,
    secondaryContainer = VitalPalette.Slate100,
    onSecondaryContainer = VitalPalette.Slate900,
    tertiary = VitalPalette.Amber600,               // accent: PRs, running timer
    onTertiary = VitalPalette.Amber990,
    tertiaryContainer = VitalPalette.Amber100,      // color/bg/accent-subtle
    onTertiaryContainer = VitalPalette.Amber900,
    background = VitalPalette.Slate50,              // color/bg/canvas
    onBackground = VitalPalette.Slate900,
    surface = VitalPalette.White,                   // color/bg/surface
    onSurface = VitalPalette.Slate900,              // color/text/primary
    surfaceVariant = VitalPalette.Slate100,         // color/bg/surface-raised
    onSurfaceVariant = VitalPalette.Slate600,       // color/text/secondary
    surfaceTint = VitalPalette.Teal700,
    inverseSurface = VitalPalette.Slate900,
    inverseOnSurface = VitalPalette.Slate50,
    outline = VitalPalette.Slate500,                // color/border/strong (4.8:1, meets 3:1 non-text)
    outlineVariant = VitalPalette.Slate200,         // color/border/default (decorative)
    surfaceContainerLowest = VitalPalette.White,
    surfaceContainerLow = VitalPalette.Slate50,
    surfaceContainer = VitalPalette.Slate100,
    surfaceContainerHigh = VitalPalette.Slate100,
    surfaceContainerHighest = VitalPalette.Slate200,
    error = VitalPalette.Red700,
    onError = VitalPalette.White,
    errorContainer = VitalPalette.Red100,
    onErrorContainer = VitalPalette.Red990,
    scrim = VitalPalette.Slate900
)

private val DarkColorScheme = darkColorScheme(
    primary = VitalPalette.Teal400,
    onPrimary = VitalPalette.Teal950,
    primaryContainer = VitalPalette.Teal900,
    onPrimaryContainer = VitalPalette.Teal200,
    inversePrimary = VitalPalette.Teal700,
    secondary = VitalPalette.Slate300,
    onSecondary = VitalPalette.Slate900,
    secondaryContainer = VitalPalette.Carbon800,
    onSecondaryContainer = VitalPalette.Slate50,
    tertiary = VitalPalette.Amber500,
    onTertiary = VitalPalette.Amber990,
    tertiaryContainer = VitalPalette.Amber950,
    onTertiaryContainer = VitalPalette.Amber200,
    background = VitalPalette.Carbon950,
    onBackground = VitalPalette.Slate50,
    surface = VitalPalette.Carbon900,
    onSurface = VitalPalette.Slate50,
    surfaceVariant = VitalPalette.Carbon850,
    onSurfaceVariant = VitalPalette.Slate400,
    surfaceTint = VitalPalette.Teal400,
    inverseSurface = VitalPalette.Slate50,
    inverseOnSurface = VitalPalette.Slate900,
    outline = VitalPalette.Slate400,
    outlineVariant = VitalPalette.Carbon750,
    surfaceContainerLowest = VitalPalette.Carbon950,
    surfaceContainerLow = VitalPalette.Carbon900,
    surfaceContainer = VitalPalette.Carbon850,
    surfaceContainerHigh = VitalPalette.Carbon850,
    surfaceContainerHighest = VitalPalette.Carbon800,
    error = VitalPalette.Red400,
    onError = VitalPalette.Red990,
    errorContainer = VitalPalette.Red900,
    onErrorContainer = VitalPalette.Red100,
    scrim = VitalPalette.Carbon950
)

@Composable
fun VitalStrengthTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    },
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // enableEdgeToEdge() follows the *system* setting, so with the in-app theme set to
    // Light on a dark-mode phone the status-bar icons were white on white. Follow the app theme.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    },
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    VitalStrengthTheme(themeMode = themeMode, darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}


