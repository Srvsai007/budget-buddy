package com.budgetbuddy.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = PrimaryCocoa,
    onPrimary = SurfaceWhite,
    primaryContainer = SurfaceSoft,
    onPrimaryContainer = OnSurfaceStrong,
    secondary = AccentSage,
    onSecondary = SurfaceWhite,
    secondaryContainer = SurfaceMist,
    onSecondaryContainer = OnSurfaceStrong,
    tertiary = AccentApricot,
    onTertiary = SurfaceWhite,
    background = WarmBackground,
    onBackground = OnSurfaceStrong,
    surface = SurfaceWhite,
    onSurfaceVariant = OnSurfaceSoft,
    surfaceVariant = SurfaceMist,
    surfaceContainer = SurfaceSoft,
    surfaceContainerHighest = SurfaceMist,
    onSurface = OnSurfaceStrong,
)

private val DarkScheme = darkColorScheme(
    primary = PrimaryClay,
    onPrimary = SurfaceWhite,
    primaryContainer = Color(0xFF4C3529),
    onPrimaryContainer = Color(0xFFF2DFD2),
    secondary = AccentSage,
    onSecondary = Color(0xFF112117),
    secondaryContainer = Color(0xFF294033),
    onSecondaryContainer = Color(0xFFD5E8D7),
    tertiary = AccentApricot,
    onTertiary = Color(0xFF2A1A10),
    background = Color(0xFF191411),
    onBackground = Color(0xFFF4E8DD),
    surface = Color(0xFF221B17),
    onSurface = Color(0xFFF4E8DD),
    surfaceVariant = Color(0xFF3C3129),
    onSurfaceVariant = Color(0xFFD4C1B3),
    surfaceContainer = Color(0xFF2A221D),
    surfaceContainerHighest = Color(0xFF342922),
)

@Composable
fun BudgetBuddyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography,
        content = content,
    )
}
