package com.example.focusapp.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ── Minimalist Pitch-Black & Aurora Prism Palette (FocusFlight-inspired) ─────
// Primary: Crisp White CTA & high-contrast accents on pure black
val GlassPrimary        = Color(0xFFFFFFFF)
val GlassPrimaryVariant = Color(0xFFE5E5EA)
val GlassOnPrimary      = Color(0xFF000000)

// Aurora Prism Glow accents (Indigo -> Cyan/Emerald -> Warm Amber)
val AuroraIndigo        = Color(0xFF6366F1)
val AuroraViolet        = Color(0xFF8B5CF6)
val AuroraCyan          = Color(0xFF22D3EE)
val AuroraEmerald       = Color(0xFF10B981)
val AuroraYellow        = Color(0xFFFDE047)
val AuroraAmber         = Color(0xFFF59E0B)

// Secondary: Soft Cyan-Teal
val GlassSecondary      = AuroraCyan
val GlassOnSecondary    = Color(0xFF002A33)

// Tertiary: Warm Amber for warnings/prompts
val GlassTertiary       = AuroraAmber
val GlassOnTertiary     = Color(0xFF331D00)

// Background: Pure OLED Pitch-Black
val GlassBackground     = Color(0xFF000000)
val GlassSurface        = Color(0xFF0C0C0F)
val GlassSurfaceVariant = Color(0xFF16161B)
val GlassOnBackground   = Color(0xFFFFFFFF)
val GlassOnSurface      = Color(0xFFB0B0B8)

// Error
val GlassError          = Color(0xFFFF453A)
val GlassOnError        = Color(0xFFFFFFFF)

// Minimalist hairline surfaces
val GlassCardBackground = Color(0xFF0C0C0F)
val GlassCardBorder     = Color(0x1FFFFFFF)
val GlassCardBlur       = 32f

private val FocusDarkColorScheme = darkColorScheme(
    primary = GlassPrimary,
    onPrimary = GlassOnPrimary,
    primaryContainer = Color(0xFF1C1C22),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = GlassSecondary,
    onSecondary = GlassOnSecondary,
    secondaryContainer = Color(0xFF0B2A30),
    onSecondaryContainer = Color(0xFFB5F2FA),
    tertiary = GlassTertiary,
    onTertiary = GlassOnTertiary,
    tertiaryContainer = Color(0xFF33220A),
    onTertiaryContainer = Color(0xFFFFE2B3),
    error = GlassError,
    onError = GlassOnError,
    background = GlassBackground,
    onBackground = GlassOnBackground,
    surface = GlassSurface,
    onSurface = GlassOnSurface,
    surfaceVariant = GlassSurfaceVariant,
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = GlassCardBorder
)

@Composable
fun FocusAppTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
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
