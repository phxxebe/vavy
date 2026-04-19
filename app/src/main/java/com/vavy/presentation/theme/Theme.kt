package com.vavy.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private fun lightColorSchemeFor(primary: Long) = when (primary) {
    0xFFDC5978L -> lightColorScheme(
        primary = Pink40, onPrimary = Pink10, primaryContainer = Pink90, onPrimaryContainer = Pink20,
        secondary = Lavender40, onSecondary = Lavender10, secondaryContainer = Lavender90, onSecondaryContainer = Lavender20,
        tertiary = Beige40, onTertiary = Beige10, tertiaryContainer = Beige90, onTertiaryContainer = Beige20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Pink90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFF9B5CDCL -> lightColorScheme(
        primary = Lavender40, onPrimary = Lavender10, primaryContainer = Lavender90, onPrimaryContainer = Lavender20,
        secondary = Pink40, onSecondary = Pink10, secondaryContainer = Pink90, onSecondaryContainer = Pink20,
        tertiary = Pink40, onTertiary = Pink10, tertiaryContainer = Pink90, onTertiaryContainer = Pink20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Lavender90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFF9B8077L -> lightColorScheme(
        primary = Beige40, onPrimary = Beige10, primaryContainer = Beige90, onPrimaryContainer = Beige20,
        secondary = Lavender40, onSecondary = Lavender10, secondaryContainer = Lavender90, onSecondaryContainer = Lavender20,
        tertiary = Pink40, onTertiary = Pink10, tertiaryContainer = Pink90, onTertiaryContainer = Pink20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Beige90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFF5D8CDCL -> lightColorScheme(
        primary = Blue40, onPrimary = Blue10, primaryContainer = Blue90, onPrimaryContainer = Blue20,
        secondary = Mint40, onSecondary = Mint10, secondaryContainer = Mint90, onSecondaryContainer = Mint20,
        tertiary = Lavender40, onTertiary = Lavender10, tertiaryContainer = Lavender90, onTertiaryContainer = Lavender20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Blue90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFFDC5959L -> lightColorScheme(
        primary = Coral40, onPrimary = Coral10, primaryContainer = Coral90, onPrimaryContainer = Coral20,
        secondary = Peach40, onSecondary = Peach10, secondaryContainer = Peach90, onSecondaryContainer = Peach20,
        tertiary = Pink40, onTertiary = Pink10, tertiaryContainer = Pink90, onTertiaryContainer = Pink20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Coral90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFFDC9C5CL -> lightColorScheme(
        primary = Peach40, onPrimary = Peach10, primaryContainer = Peach90, onPrimaryContainer = Peach20,
        secondary = Coral40, onSecondary = Coral10, secondaryContainer = Coral90, onSecondaryContainer = Coral20,
        tertiary = Mint40, onTertiary = Mint10, tertiaryContainer = Mint90, onTertiaryContainer = Mint20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Peach90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFF5D9B7AL -> lightColorScheme(
        primary = Mint40, onPrimary = Mint10, primaryContainer = Mint90, onPrimaryContainer = Mint20,
        secondary = Blue40, onSecondary = Blue10, secondaryContainer = Blue90, onSecondaryContainer = Blue20,
        tertiary = Coral40, onTertiary = Coral10, tertiaryContainer = Coral90, onTertiaryContainer = Coral20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Mint90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    0xFFDC4A4AL -> lightColorScheme(
        primary = Blood40, onPrimary = Blood10, primaryContainer = Blood90, onPrimaryContainer = Blood20,
        secondary = Pink40, onSecondary = Pink10, secondaryContainer = Pink90, onSecondaryContainer = Pink20,
        tertiary = Coral40, onTertiary = Coral10, tertiaryContainer = Coral90, onTertiaryContainer = Coral20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Blood90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
    else -> lightColorScheme(
        primary = Pink40, onPrimary = Pink10, primaryContainer = Pink90, onPrimaryContainer = Pink20,
        secondary = Lavender40, onSecondary = Lavender10, secondaryContainer = Lavender90, onSecondaryContainer = Lavender20,
        tertiary = Beige40, onTertiary = Beige10, tertiaryContainer = Beige90, onTertiaryContainer = Beige20,
        background = BackgroundLight, onBackground = OnBackgroundLight, surface = SurfaceLight, onSurface = OnSurfaceLight,
        surfaceVariant = Pink90, onSurfaceVariant = TextSecondary, error = Red40, onError = SurfaceLight
    )
}

private fun darkColorSchemeFor(primary: Long) = when (primary) {
    0xFFDC5978L -> darkColorScheme(
        primary = Pink80, onPrimary = Pink10, primaryContainer = Pink20, onPrimaryContainer = Pink90,
        secondary = Lavender80, onSecondary = Lavender10, secondaryContainer = Lavender20, onSecondaryContainer = Lavender90,
        tertiary = Beige80, onTertiary = Beige10, tertiaryContainer = Beige20, onTertiaryContainer = Beige90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Pink20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFF9B5CDCL -> darkColorScheme(
        primary = Lavender80, onPrimary = Lavender10, primaryContainer = Lavender20, onPrimaryContainer = Lavender90,
        secondary = Pink80, onSecondary = Pink10, secondaryContainer = Pink20, onSecondaryContainer = Pink90,
        tertiary = Pink80, onTertiary = Pink10, tertiaryContainer = Pink20, onTertiaryContainer = Pink90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Lavender20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFF9B8077L -> darkColorScheme(
        primary = Beige80, onPrimary = Beige10, primaryContainer = Beige20, onPrimaryContainer = Beige90,
        secondary = Lavender80, onSecondary = Lavender10, secondaryContainer = Lavender20, onSecondaryContainer = Lavender90,
        tertiary = Pink80, onTertiary = Pink10, tertiaryContainer = Pink20, onTertiaryContainer = Pink90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Beige20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFF5D8CDCL -> darkColorScheme(
        primary = Blue80, onPrimary = Blue10, primaryContainer = Blue20, onPrimaryContainer = Blue90,
        secondary = Mint80, onSecondary = Mint10, secondaryContainer = Mint20, onSecondaryContainer = Mint90,
        tertiary = Lavender80, onTertiary = Lavender10, tertiaryContainer = Lavender20, onTertiaryContainer = Lavender90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Blue20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFFDC5959L -> darkColorScheme(
        primary = Coral80, onPrimary = Coral10, primaryContainer = Coral20, onPrimaryContainer = Coral90,
        secondary = Peach80, onSecondary = Peach10, secondaryContainer = Peach20, onSecondaryContainer = Peach90,
        tertiary = Pink80, onTertiary = Pink10, tertiaryContainer = Pink20, onTertiaryContainer = Pink90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Coral20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFFDC9C5CL -> darkColorScheme(
        primary = Peach80, onPrimary = Peach10, primaryContainer = Peach20, onPrimaryContainer = Peach90,
        secondary = Coral80, onSecondary = Coral10, secondaryContainer = Coral20, onSecondaryContainer = Coral90,
        tertiary = Mint80, onTertiary = Mint10, tertiaryContainer = Mint20, onTertiaryContainer = Mint90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Peach20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFF5D9B7AL -> darkColorScheme(
        primary = Mint80, onPrimary = Mint10, primaryContainer = Mint20, onPrimaryContainer = Mint90,
        secondary = Blue80, onSecondary = Blue10, secondaryContainer = Blue20, onSecondaryContainer = Blue90,
        tertiary = Coral80, onTertiary = Coral10, tertiaryContainer = Coral20, onTertiaryContainer = Coral90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Mint20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    0xFFDC4A4AL -> darkColorScheme(
        primary = Blood80, onPrimary = Blood10, primaryContainer = Blood20, onPrimaryContainer = Blood90,
        secondary = Pink80, onSecondary = Pink10, secondaryContainer = Pink20, onSecondaryContainer = Pink90,
        tertiary = Coral80, onTertiary = Coral10, tertiaryContainer = Coral20, onTertiaryContainer = Coral90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Blood20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
    else -> darkColorScheme(
        primary = Pink80, onPrimary = Pink10, primaryContainer = Pink20, onPrimaryContainer = Pink90,
        secondary = Lavender80, onSecondary = Lavender10, secondaryContainer = Lavender20, onSecondaryContainer = Lavender90,
        tertiary = Beige80, onTertiary = Beige10, tertiaryContainer = Beige20, onTertiaryContainer = Beige90,
        background = BackgroundDark, onBackground = OnBackgroundDark, surface = SurfaceDark, onSurface = OnSurfaceDark,
        surfaceVariant = Pink20, onSurfaceVariant = TextTertiary, error = Red80, onError = Red90
    )
}

enum class AppTheme(val displayName: String, val color: Long) {
    PINK("Soft Pink", 0xFFDC5978L),
    LAVENDER("Lavender", 0xFF9B5CDCL),
    BEIGE("Neutral Beige", 0xFF9B8077L),
    BLUE("Ocean Blue", 0xFF5D8CDCL),
    CORAL("Coral", 0xFFDC5959L),
    PEACH("Peach", 0xFFDC9C5CL),
    MINT("Fresh Mint", 0xFF5D9B7AL),
    BLOOD("Blood Red", 0xFFDC4A4AL)
}

@Composable
fun VavyTheme(
    theme: AppTheme = AppTheme.PINK,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkColorSchemeFor(theme.color) else lightColorSchemeFor(theme.color)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
