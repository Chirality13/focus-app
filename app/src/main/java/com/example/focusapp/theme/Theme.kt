package com.example.focusapp.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ── Focus App Color Palette ──────────────────────────────────────────────────
// Primary: Deep violet-indigo
val FocusPrimary        = Color(0xFF7C5CFC)
val FocusPrimaryVariant = Color(0xFF9B7FF8)
val FocusOnPrimary      = Color(0xFFFFFFFF)

// Secondary: Cyan-teal accent
val FocusSecondary      = Color(0xFF00D4FF)
val FocusOnSecondary    = Color(0xFF003344)

// Tertiary: Warm amber for alerts
val FocusTertiary       = Color(0xFFFFB84C)
val FocusOnTertiary     = Color(0xFF3D2500)

// Background (dark)
val FocusBackground     = Color(0xFF0D0D1A)
val FocusSurface        = Color(0xFF141428)
val FocusSurfaceVariant = Color(0xFF1E1E38)
val FocusOnBackground   = Color(0xFFE8E8FF)
val FocusOnSurface      = Color(0xFFCFCFEA)

// Error
val FocusError          = Color(0xFFFF5C6A)
val FocusOnError        = Color(0xFF690006)

// OLED StandBy colors
val OledBlack           = Color(0xFF000000)
val OledWhite           = Color(0xFFFFFFFF)
val OledAccent          = Color(0xFF7C5CFC)
val OledSubtle          = Color(0xFF2A2A40)

private val FocusDarkColorScheme = darkColorScheme(
    primary = FocusPrimary,
    onPrimary = FocusOnPrimary,
    primaryContainer = Color(0xFF3A1FA8),
    onPrimaryContainer = Color(0xFFE2D9FF),
    secondary = FocusSecondary,
    onSecondary = FocusOnSecondary,
    secondaryContainer = Color(0xFF004D5C),
    onSecondaryContainer = Color(0xFFB0F0FF),
    tertiary = FocusTertiary,
    onTertiary = FocusOnTertiary,
    tertiaryContainer = Color(0xFF5C3A00),
    onTertiaryContainer = Color(0xFFFFDDB3),
    error = FocusError,
    onError = FocusOnError,
    background = FocusBackground,
    onBackground = FocusOnBackground,
    surface = FocusSurface,
    onSurface = FocusOnSurface,
    surfaceVariant = FocusSurfaceVariant,
    onSurfaceVariant = Color(0xFFB0B0CC),
    outline = Color(0xFF4A4A70)
)

@Composable
fun FocusAppTheme(
    darkTheme: Boolean = true, // Force dark theme for focus app
    dynamicColor: Boolean = false, // Disabled — use our curated palette
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> FocusDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FocusTypography,
        content = content
    )
}
